package com.example.dms_01

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Matrix
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.MediaStore
import android.util.Log
import android.util.Size
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.*
import androidx.camera.video.VideoCapture
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker
import com.example.dms_01.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/**
 * Optimized Main Activity for Driver Monitoring System
 * Includes frame throttling and better image processing
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var cameraExecutor: ExecutorService
    private var imageAnalyzer: ImageAnalysis? = null
    private var camera: Camera? = null
    private var cameraProvider: ProcessCameraProvider? = null
    
    private lateinit var driverClassifier: DriverClassifier
    private val isMonitoring = AtomicBoolean(false)
    
    // Frame throttling to avoid processing every frame
    private val lastProcessedTime = AtomicLong(0)
    private val frameProcessingInterval = 100L // Process every 100ms (10 FPS)
    
    // Alert system for dangerous/warning states
    private var currentState: String = "Focused"
    private var stateStartTime: Long = 0
    private var isAlertActive = false
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private val alertHandler = Handler(Looper.getMainLooper())
    private var alertRunnable: Runnable? = null
    
    // Video recording
    private var videoCapture: VideoCapture<Recorder>? = null
    private var recording: Recording? = null
    private var currentVideoUri: Uri? = null

    companion object {
        private const val TAG = "MainActivity"
        private const val CAMERA_PERMISSION = Manifest.permission.CAMERA
        private const val PHONE_PERMISSION = Manifest.permission.CALL_PHONE
        private const val ALERT_THRESHOLD_MS = 10000L // 10 seconds - alarm starts
        private const val CALL_THRESHOLD_MS = 20000L // 20 seconds - auto-call triggers
        
        // States that should trigger alerts
        private val ALERT_STATES = setOf(
            "Looking Left",
            "Looking Right", 
            "Looking Down",
            "Sleeping"
        )
        
        // Critical states that should trigger emergency call (not just alarm)
        private val CRITICAL_STATES = setOf(
            "Sleeping",
            "Looking Down"
        )
    }

    // Camera Permission launcher
    private val requestCameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            setupCamera()
        } else {
            showPermissionDeniedMessage()
        }
    }
    
    // Phone Permission launcher
    private val requestPhonePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Log.d(TAG, "✅ Phone permission granted")
        } else {
            Log.w(TAG, "⚠️ Phone permission denied - auto-call will not work")
            Toast.makeText(
                this,
                "⚠️ Phone permission denied. Auto-call feature disabled.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize executor for camera operations
        cameraExecutor = Executors.newSingleThreadExecutor()

        // Initialize classifier
        driverClassifier = DriverClassifier(this)

        // Check if model exists
        if (!driverClassifier.isModelAvailable()) {
            showError(getString(R.string.error_model_not_found))
            return
        }

        // Initialize the classifier
        if (!driverClassifier.initialize()) {
            showError("Failed to initialize model")
            return
        }

        // Initialize alert system
        initializeAlertSystem()

        // Setup UI
        setupButtons()

        // Check and request camera permission
        checkCameraPermission()
    }
    
    /**
     * Initialize alert system (sound and vibration)
     */
    private fun initializeAlertSystem() {
        try {
            // Initialize MediaPlayer for custom alarm sound
            // Place your alarm.mp3 file in app/src/main/res/raw/ folder
            mediaPlayer = MediaPlayer.create(this, R.raw.alarm)?.apply {
                isLooping = false // We'll handle looping manually for control
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build()
                )
                setVolume(1.0f, 1.0f) // Full volume
            }
            
            // Initialize vibrator
            vibrator = getSystemService(VIBRATOR_SERVICE) as? Vibrator
            
            Log.d(TAG, "🔔 Alert system initialized with custom MP3")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to initialize alert system: ${e.message}")
            Log.e(TAG, "Make sure alarm.mp3 is in app/src/main/res/raw/ folder")
        }
    }

    /**
     * Setup button click listeners
     */
    private fun setupButtons() {
        binding.btnStartMonitoring.setOnClickListener {
            startMonitoring()
        }

        binding.btnStopMonitoring.setOnClickListener {
            stopMonitoring()
        }
        
        binding.btnSettings.setOnClickListener {
            openSettings()
        }
    }
    
    /**
     * Open settings activity
     */
    private fun openSettings() {
        val intent = Intent(this, SettingsActivity::class.java)
        startActivity(intent)
    }

    /**
     * Check camera permission and request if needed
     */
    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                CAMERA_PERMISSION
            ) == PackageManager.PERMISSION_GRANTED -> {
                setupCamera()
                checkPhonePermission() // Also check phone permission
            }
            shouldShowRequestPermissionRationale(CAMERA_PERMISSION) -> {
                Snackbar.make(
                    binding.root,
                    getString(R.string.permission_camera_rationale),
                    Snackbar.LENGTH_LONG
                ).setAction("Grant") {
                    requestCameraPermissionLauncher.launch(CAMERA_PERMISSION)
                }.show()
            }
            else -> {
                requestCameraPermissionLauncher.launch(CAMERA_PERMISSION)
            }
        }
    }
    
    /**
     * Check phone permission for auto-call feature
     */
    private fun checkPhonePermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                PHONE_PERMISSION
            ) == PackageManager.PERMISSION_GRANTED -> {
                Log.d(TAG, "✅ Phone permission already granted")
            }
            shouldShowRequestPermissionRationale(PHONE_PERMISSION) -> {
                Snackbar.make(
                    binding.root,
                    "Phone permission needed for auto-call feature",
                    Snackbar.LENGTH_LONG
                ).setAction("Grant") {
                    requestPhonePermissionLauncher.launch(PHONE_PERMISSION)
                }.show()
            }
            else -> {
                requestPhonePermissionLauncher.launch(PHONE_PERMISSION)
            }
        }
    }

    /**
     * Setup camera with optimized settings
     */
    private fun setupCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            try {
                cameraProvider = cameraProviderFuture.get()
                bindCameraUseCases()
            } catch (e: Exception) {
                Log.e(TAG, "Error setting up camera: ${e.message}")
                showError(getString(R.string.error_camera_init))
            }
        }, ContextCompat.getMainExecutor(this))
    }

    /**
     * Bind camera use cases with optimized resolution
     */
    private fun bindCameraUseCases() {
        val cameraProvider = cameraProvider ?: run {
            Log.e(TAG, "Camera provider is null")
            return
        }

        cameraProvider.unbindAll()

        // Front camera selector
        val cameraSelector = CameraSelector.Builder()
            .requireLensFacing(CameraSelector.LENS_FACING_FRONT)
            .build()

        // Preview use case - mirrored for natural selfie view
        val preview = Preview.Builder()
            .setTargetResolution(Size(720, 1280)) // Good quality preview
            .build()
            .also {
                it.setSurfaceProvider(binding.viewFinder.surfaceProvider)
            }
        
        // Mirror preview for natural selfie mode (user sees themselves as in a mirror)
        binding.viewFinder.scaleX = -1f

        // Image analysis use case - optimized for ML
        imageAnalyzer = ImageAnalysis.Builder()
            .setTargetResolution(Size(640, 480)) // Smaller for faster processing
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888) // Better format
            .build()
            .also {
                it.setAnalyzer(cameraExecutor, OptimizedImageAnalyzer())
            }
        
        // Video capture use case - optimized for low storage
        val recorder = Recorder.Builder()
            .setQualitySelector(QualitySelector.from(Quality.SD)) // SD quality for smaller files
            .build()
        videoCapture = VideoCapture.withOutput(recorder)

        try {
            // Bind use cases (preview, analysis, and video capture)
            camera = cameraProvider.bindToLifecycle(
                this,
                cameraSelector,
                preview,
                imageAnalyzer,
                videoCapture
            )
            
            Log.d(TAG, "✅ Camera bound successfully with optimized video recording (SD, video-only)")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Use case binding failed: ${e.message}")
            showError("Failed to start camera: ${e.message}")
        }
    }

    /**
     * Start monitoring with reset
     */
    private fun startMonitoring() {
        isMonitoring.set(true)
        binding.btnStartMonitoring.isEnabled = false
        binding.btnStopMonitoring.isEnabled = true
        
        // Reset classifier history for fresh start
        driverClassifier.resetHistory()
        lastProcessedTime.set(0)
        
        // Reset alert state
        currentState = "Focused"
        stateStartTime = System.currentTimeMillis()
        isAlertActive = false
        stopAlert()
        
        // Start video recording
        startVideoRecording()
        
        updateUI(
            status = getString(R.string.status_monitoring),
            confidence = getString(R.string.confidence_na),
            inferenceTime = getString(R.string.inference_time_na),
            statusColor = Color.WHITE
        )
        
        Toast.makeText(this, "🚀 Monitoring started - Recording video (optimized)", Toast.LENGTH_SHORT).show()
        Log.d(TAG, "🚀 Monitoring started with optimized video recording (video-only, SD quality)")
    }

    /**
     * Stop monitoring
     */
    private fun stopMonitoring() {
        isMonitoring.set(false)
        binding.btnStartMonitoring.isEnabled = true
        binding.btnStopMonitoring.isEnabled = false
        
        // Stop any active alerts
        stopAlert()
        
        // Stop video recording and save
        stopVideoRecording()
        
        updateUI(
            status = getString(R.string.status_stopped),
            confidence = getString(R.string.confidence_na),
            inferenceTime = getString(R.string.inference_time_na),
            statusColor = Color.WHITE
        )
        
        Toast.makeText(this, "⏹️ Monitoring stopped - Saving video...", Toast.LENGTH_SHORT).show()
        Log.d(TAG, "⏹️ Monitoring stopped")
    }

    /**
     * Update UI with classification results and check for alerts
     */
    private fun updateUI(status: String, confidence: String, inferenceTime: String, statusColor: Int) {
        runOnUiThread {
            binding.tvStatus.text = status
            binding.tvStatus.setTextColor(statusColor)
            binding.tvConfidence.text = confidence
            binding.tvInferenceTime.text = inferenceTime
            
            // Check for state change and alert conditions
            checkAlertConditions(status)
        }
    }
    
    /**
     * Check if alert should be triggered based on state duration
     */
    private fun checkAlertConditions(newState: String) {
        val currentTime = System.currentTimeMillis()
        
        // State changed - reset timer
        if (newState != currentState) {
            currentState = newState
            stateStartTime = currentTime
            
            // If returning to safe state, stop alert
            if (newState == "Focused") {
                stopAlert()
            }
            
            Log.d(TAG, "🔄 State changed to: $newState")
            return
        }
        
        // State is same - check duration
        val stateDuration = currentTime - stateStartTime
        
        // Get user's call threshold from settings (default 20 seconds)
        val callThreshold = SettingsActivity.getCallThreshold(this) * 1000L
        
        // CRITICAL: Check if auto-call should be triggered (20+ seconds)
        if (CRITICAL_STATES.contains(currentState) && stateDuration >= callThreshold) {
            // Only trigger call once
            if (isMonitoring.get()) {
                triggerEmergencyCall(currentState, stateDuration)
            }
            return
        }
        
        // Check if we should trigger alert (10+ seconds)
        if (ALERT_STATES.contains(currentState) && !isAlertActive) {
            if (stateDuration >= ALERT_THRESHOLD_MS) {
                triggerAlert(currentState, stateDuration)
            }
        }
    }
    
    /**
     * Trigger alert (sound + vibration)
     */
    private fun triggerAlert(state: String, duration: Long) {
        if (isAlertActive) return
        
        isAlertActive = true
        Log.w(TAG, "⚠️ ALERT! Driver $state for ${duration / 1000}s")
        
        // Show alert toast
        runOnUiThread {
            Toast.makeText(
                this,
                "⚠️ ALERT: Driver $state for ${duration / 1000} seconds!",
                Toast.LENGTH_LONG
            ).show()
        }
        
        // Start repeating alert sound and vibration
        startRepeatingAlert()
    }
    
    /**
     * Trigger emergency call after critical state duration
     */
    private fun triggerEmergencyCall(state: String, duration: Long) {
        Log.e(TAG, "🚨 EMERGENCY! Driver $state for ${duration / 1000}s - Triggering auto-call")
        
        // Stop monitoring first
        stopMonitoring()
        
        // Show critical alert
        runOnUiThread {
            Toast.makeText(
                this,
                "🚨 EMERGENCY CALL! Driver $state for ${duration / 1000}s",
                Toast.LENGTH_LONG
            ).show()
        }
        
        // Check if auto-call is enabled
        if (!SettingsActivity.isAutoCallEnabled(this)) {
            Log.w(TAG, "⚠️ Auto-call is disabled in settings")
            Toast.makeText(this, "⚠️ Auto-call disabled in settings", Toast.LENGTH_LONG).show()
            return
        }
        
        // Get emergency phone number
        val emergencyPhone = SettingsActivity.getEmergencyPhone(this)
        
        if (emergencyPhone.isNullOrEmpty()) {
            Log.w(TAG, "⚠️ No emergency phone number configured")
            runOnUiThread {
                Toast.makeText(
                    this,
                    "⚠️ No emergency number! Go to Settings",
                    Toast.LENGTH_LONG
                ).show()
            }
            return
        }
        
        // Make the call
        makeEmergencyCall(emergencyPhone)
    }
    
    /**
     * Make emergency call to configured number
     */
    private fun makeEmergencyCall(phoneNumber: String) {
        try {
            // Check permission
            if (ContextCompat.checkSelfPermission(
                    this,
                    PHONE_PERMISSION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                Log.w(TAG, "⚠️ Phone permission not granted")
                Toast.makeText(
                    this,
                    "⚠️ Phone permission required. Grant it in Settings.",
                    Toast.LENGTH_LONG
                ).show()
                return
            }
            
            // Create call intent
            val callIntent = Intent(Intent.ACTION_CALL).apply {
                data = Uri.parse("tel:$phoneNumber")
            }
            
            Log.d(TAG, "📞 Calling emergency number: $phoneNumber")
            
            // Show confirmation before call
            runOnUiThread {
                Toast.makeText(
                    this,
                    "📞 Calling: $phoneNumber",
                    Toast.LENGTH_LONG
                ).show()
            }
            
            // Make the call
            startActivity(callIntent)
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to make emergency call: ${e.message}")
            runOnUiThread {
                Toast.makeText(
                    this,
                    "❌ Failed to call: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    
    /**
     * Start repeating alert (sound + vibration)
     */
    private fun startRepeatingAlert() {
        alertRunnable = object : Runnable {
            override fun run() {
                if (isAlertActive && isMonitoring.get()) {
                    // Play custom MP3 alarm
                    try {
                        mediaPlayer?.let { player ->
                            if (!player.isPlaying) {
                                player.seekTo(0) // Start from beginning
                                player.start()
                                
                                Log.d(TAG, "🔊 Playing alarm sound")
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "❌ Failed to play alarm: ${e.message}")
                    }
                    
                    // Vibrate
                    try {
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                            vibrator?.vibrate(
                                VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE)
                            )
                        } else {
                            @Suppress("DEPRECATION")
                            vibrator?.vibrate(500)
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "❌ Failed to vibrate: ${e.message}")
                    }
                    
                    // Repeat alarm - wait for MP3 to finish or use fixed interval
                    // Get MP3 duration, if not available use 2 seconds default
                    val repeatDelay = try {
                        mediaPlayer?.duration?.toLong() ?: 2000L
                    } catch (e: Exception) {
                        2000L
                    }
                    
                    alertHandler.postDelayed(this, repeatDelay)
                }
            }
        }
        
        alertRunnable?.let { alertHandler.post(it) }
    }
    
    /**
     * Stop alert
     */
    private fun stopAlert() {
        if (isAlertActive) {
            Log.d(TAG, "✅ Alert stopped")
        }
        
        isAlertActive = false
        
        // Cancel repeating alert
        alertRunnable?.let { alertHandler.removeCallbacks(it) }
        
        // Stop MP3 playback
        try {
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    player.pause()
                    player.seekTo(0) // Reset to beginning for next alert
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to stop alarm: ${e.message}")
        }
        
        // Cancel vibration
        try {
            vibrator?.cancel()
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to cancel vibration: ${e.message}")
        }
    }

    /**
     * Show error message
     */
    private fun showError(message: String) {
        runOnUiThread {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Show permission denied message
     */
    private fun showPermissionDeniedMessage() {
        Snackbar.make(
            binding.root,
            getString(R.string.error_camera_permission),
            Snackbar.LENGTH_INDEFINITE
        ).setAction("Settings") {
            requestCameraPermissionLauncher.launch(CAMERA_PERMISSION)
        }.show()
    }

    /**
     * Optimized image analyzer with frame throttling
     */
    private inner class OptimizedImageAnalyzer : ImageAnalysis.Analyzer {
        
        override fun analyze(imageProxy: ImageProxy) {
            // Check if monitoring is active
            if (!isMonitoring.get()) {
                imageProxy.close()
                return
            }

            // Throttle frame processing
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastProcessedTime.get() < frameProcessingInterval) {
                imageProxy.close()
                return
            }
            
            lastProcessedTime.set(currentTime)

            try {
                // Convert to bitmap with proper orientation
                val bitmap = imageProxyToBitmapOptimized(imageProxy)
                
                // Run classification
                val result = driverClassifier.classify(bitmap)
                
                result?.let {
                    // Update UI with results
                    val confidenceText = getString(R.string.confidence, it.confidence * 100)
                    val inferenceTimeText = getString(R.string.inference_time, it.inferenceTime)
                    val statusColor = driverClassifier.getStatusColor(it.label)
                    
                    updateUI(
                        status = it.label,
                        confidence = confidenceText,
                        inferenceTime = inferenceTimeText,
                        statusColor = statusColor
                    )
                }
                
                // Clean up bitmap
                bitmap.recycle()
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error analyzing image: ${e.message}")
                e.printStackTrace()
            } finally {
                imageProxy.close()
            }
        }

        /**
         * Optimized bitmap conversion with proper orientation
         * MIRROR the image to match Teachable Machine training (mirrored webcam)
         */
        private fun imageProxyToBitmapOptimized(imageProxy: ImageProxy): Bitmap {
            val bitmap = imageProxy.toBitmap()
            
            // Get rotation angle
            val rotationDegrees = imageProxy.imageInfo.rotationDegrees
            
            // Create transformation matrix with mirroring
            val matrix = Matrix().apply {
                // Rotate if needed
                if (rotationDegrees != 0) {
                    postRotate(rotationDegrees.toFloat())
                }
                
                // Mirror horizontally - Teachable Machine uses mirrored webcam
                postScale(-1f, 1f, bitmap.width / 2f, bitmap.height / 2f)
            }
            
            // Apply transformation
            val transformedBitmap = Bitmap.createBitmap(
                bitmap,
                0,
                0,
                bitmap.width,
                bitmap.height,
                matrix,
                true // Use bilinear filtering for better quality
            )
            
            // Recycle original if it's different
            if (transformedBitmap != bitmap) {
                bitmap.recycle()
            }
            
            return transformedBitmap
        }
    }
    
    /**
     * Start video recording to device storage
     */
    private fun startVideoRecording() {
        val videoCapture = videoCapture ?: run {
            Log.e(TAG, "❌ VideoCapture not initialized")
            return
        }
        
        if (recording != null) {
            Log.w(TAG, "⚠️ Recording already in progress")
            return
        }
        
        // Create filename with timestamp
        val name = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
            .format(System.currentTimeMillis())
        val fileName = "DMS_${name}.mp4"
        
        // Create content values for MediaStore
        val contentValues = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/DriverMonitor")
            }
        }
        
        // Create output options with MediaStore
        val mediaStoreOutput = MediaStoreOutputOptions.Builder(
            contentResolver,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        )
            .setContentValues(contentValues)
            .build()
        
        // Prepare recording (video only, no audio for smaller file size)
        try {
            recording = videoCapture.output
                .prepareRecording(this, mediaStoreOutput)
                // No audio recording to save storage space
                .start(ContextCompat.getMainExecutor(this)) { recordEvent ->
                    when (recordEvent) {
                        is VideoRecordEvent.Start -> {
                            Log.d(TAG, "🎬 Video recording started: $fileName")
                        }
                        is VideoRecordEvent.Finalize -> {
                            if (recordEvent.hasError()) {
                                recording = null
                                Log.e(TAG, "❌ Video recording error: ${recordEvent.error}")
                                runOnUiThread {
                                    Toast.makeText(
                                        this@MainActivity,
                                        "❌ Video recording failed: ${recordEvent.cause?.message}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            } else {
                                currentVideoUri = recordEvent.outputResults.outputUri
                                recording = null
                                Log.d(TAG, "✅ Video saved: ${currentVideoUri}")
                                runOnUiThread {
                                    Toast.makeText(
                                        this@MainActivity,
                                        "✅ Video saved successfully! (Optimized for storage)\n$fileName",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    
                                    // Offer to open the video
                                    Snackbar.make(
                                        binding.root,
                                        "Video saved: Movies/DriverMonitor (SD quality, video-only)",
                                        Snackbar.LENGTH_LONG
                                    ).setAction("Open") {
                                        currentVideoUri?.let { uri ->
                                            try {
                                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                                    setDataAndType(uri, "video/mp4")
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                }
                                                startActivity(intent)
                                            } catch (e: Exception) {
                                                Toast.makeText(
                                                    this@MainActivity,
                                                    "Cannot open video: ${e.message}",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    }.show()
                                }
                            }
                        }
                    }
                }
                
            Log.d(TAG, "📹 Recording prepared and started")
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to start recording: ${e.message}")
            e.printStackTrace()
            Toast.makeText(
                this,
                "❌ Failed to start recording: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
    
    /**
     * Stop video recording
     */
    private fun stopVideoRecording() {
        recording?.let { activeRecording ->
            activeRecording.stop()
            Log.d(TAG, "⏹️ Stopping video recording...")
        } ?: run {
            Log.d(TAG, "ℹ️ No active recording to stop")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        
        // Stop any active alerts
        stopAlert()
        
        // Stop video recording if active
        stopVideoRecording()
        
        // Release MediaPlayer resources
        try {
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    player.stop()
                }
                player.release()
            }
            mediaPlayer = null
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to release MediaPlayer: ${e.message}")
        }
        
        // Remove any pending alert callbacks
        alertRunnable?.let { alertHandler.removeCallbacks(it) }
        
        // Shutdown executor
        cameraExecutor.shutdown()
        
        // Release classifier resources
        driverClassifier.close()
        
        // Unbind camera
        cameraProvider?.unbindAll()
        
        Log.d(TAG, "🔒 Resources released")
    }

    override fun onPause() {
        super.onPause()
        // Stop monitoring when app goes to background
        if (isMonitoring.get()) {
            stopMonitoring()
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "📱 Activity resumed")
    }
}

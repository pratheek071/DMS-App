//
//  DriverMonitoringViewModel.swift
//  DriverMonitoringSystem
//
//  ViewModel that uses SHARED KOTLIN LOGIC from KMM
//  Same validation rules as Android!
//

import Foundation
import AVFoundation
import shared  // Your shared Kotlin framework!

class DriverMonitoringViewModel: NSObject, ObservableObject {
    // MARK: - Published Properties
    @Published var currentState = "Focused"
    @Published var confidence: Float = 0.0
    @Published var inferenceTime: Int64 = 0
    @Published var isMonitoring = false
    
    // MARK: - Shared Kotlin Objects (65% of code reuse!)
    // These are the SAME objects as Android uses!
    private let validator = DetectionValidator()
    private let alertManager = AlertManager()
    
    // MARK: - Camera
    var captureSession: AVCaptureSession?
    private var videoOutput: AVCaptureVideoDataOutput?
    private let videoQueue = DispatchQueue(label: "videoQueue")
    
    // MARK: - Audio & Alerts
    private var audioPlayer: AVAudioPlayer?
    private var alarmTimer: Timer?
    private var lastAlertCheck: Date = Date()
    
    // MARK: - Initialization
    override init() {
        super.init()
        setupCamera()
        print("✅ DriverMonitoringViewModel initialized with shared Kotlin logic")
    }
    
    // MARK: - Monitoring Control
    
    func startMonitoring() {
        print("🚀 Starting monitoring with shared Kotlin validation...")
        
        isMonitoring = true
        
        // Reset shared Kotlin validators
        validator.reset()
        alertManager.reset()
        
        // Reset local state
        currentState = "Focused"
        confidence = 0.0
        lastAlertCheck = Date()
        
        // Start camera
        DispatchQueue.global(qos: .userInitiated).async { [weak self] in
            self?.captureSession?.startRunning()
        }
        
        print("✅ Monitoring started - using KMM shared logic!")
    }
    
    func stopMonitoring() {
        print("⏹️ Stopping monitoring...")
        
        isMonitoring = false
        
        // Stop camera
        captureSession?.stopRunning()
        
        // Stop alarm
        stopAlarm()
        
        print("✅ Monitoring stopped")
    }
    
    // MARK: - Detection Processing (Using Shared Kotlin Logic!)
    
    func processDetection(predictedIndex: Int32, confidence: Float, probabilities: [Float], inferenceTime: Int64) {
        guard isMonitoring else { return }
        
        // ✅ USE SHARED KOTLIN VALIDATION LOGIC
        // This is the EXACT SAME logic as Android:
        // - 85% confidence for Sleeping
        // - 5 consecutive frames required
        // - 70% history agreement
        // - All 7 validation layers
        let recognition = validator.validateDetection(
            predictedIndex: predictedIndex,
            confidence: confidence,
            probabilities: probabilities,
            inferenceTime: inferenceTime
        )
        
        // Update UI on main thread
        DispatchQueue.main.async { [weak self] in
            self?.currentState = recognition.state.displayName
            self?.confidence = recognition.confidence
            self?.inferenceTime = recognition.inferenceTime
        }
        
        // Check alert conditions (debounce to every 500ms)
        let now = Date()
        if now.timeIntervalSince(lastAlertCheck) >= 0.5 {
            lastAlertCheck = now
            checkAlertConditions(state: recognition.state)
        }
    }
    
    // MARK: - Alert Management (Using Shared Kotlin Logic!)
    
    private func checkAlertConditions(state: DriverState) {
        let currentTime = Int64(Date().timeIntervalSince1970 * 1000)
        
        // Get call threshold from settings
        let callThreshold = Int32(UserDefaults.standard.integer(forKey: "callThreshold"))
        let threshold = callThreshold > 0 ? callThreshold : 20
        
        // ✅ USE SHARED KOTLIN ALERT LOGIC
        // Same 10s alarm, 20s auto-call as Android!
        let alertAction = alertManager.checkAlertConditions(
            newState: state,
            currentTimeMillis: currentTime,
            callThresholdSeconds: threshold
        )
        
        // Handle alert action
        handleAlertAction(alertAction)
    }
    
    private func handleAlertAction(_ action: AlertAction) {
        if let trigger = action as? AlertAction.TriggerAlarm {
            DispatchQueue.main.async { [weak self] in
                self?.triggerAlarm(state: trigger.state, duration: trigger.duration)
            }
        }
        else if let trigger = action as? AlertAction.TriggerEmergencyCall {
            DispatchQueue.main.async { [weak self] in
                self?.triggerEmergencyCall(state: trigger.state, duration: trigger.duration)
            }
        }
        else if action is AlertAction.StopAlarm {
            DispatchQueue.main.async { [weak self] in
                self?.stopAlarm()
            }
        }
        else if action is AlertAction.ContinueAlarm {
            // Alarm continues playing
        }
    }
    
    private func triggerAlarm(state: DriverState, duration: Int64) {
        print("🚨 Alarm triggered: \(state.displayName) for \(duration/1000)s")
        playAlarm()
        vibrate()
    }
    
    private func triggerEmergencyCall(state: DriverState, duration: Int64) {
        print("🚨 EMERGENCY CALL: \(state.displayName) for \(duration/1000)s")
        
        // Stop monitoring
        stopMonitoring()
        
        // Make call
        makeEmergencyCall()
    }
    
    // MARK: - Audio
    
    private func playAlarm() {
        // Try to load alarm sound
        guard let url = Bundle.main.url(forResource: "alarm", withExtension: "mp3") else {
            print("⚠️ Alarm sound not found - using system sound")
            // Fallback to system sound
            AudioServicesPlaySystemSound(1005) // Two beeps
            return
        }
        
        do {
            audioPlayer = try AVAudioPlayer(contentsOf: url)
            audioPlayer?.numberOfLoops = -1  // Loop forever
            audioPlayer?.play()
            
            // Schedule repeating vibration
            alarmTimer?.invalidate()
            alarmTimer = Timer.scheduledTimer(withTimeInterval: 2.0, repeats: true) { [weak self] _ in
                self?.vibrate()
            }
            
            print("🔊 Alarm playing with shared Kotlin timing logic")
        } catch {
            print("❌ Failed to play alarm: \(error)")
        }
    }
    
    private func stopAlarm() {
        audioPlayer?.stop()
        audioPlayer = nil
        alarmTimer?.invalidate()
        alarmTimer = nil
        print("🔇 Alarm stopped")
    }
    
    private func vibrate() {
        AudioServicesPlaySystemSound(kSystemSoundID_Vibrate)
    }
    
    // MARK: - Emergency Call
    
    private func makeEmergencyCall() {
        let emergencyNumber = UserDefaults.standard.string(forKey: "emergencyNumber") ?? ""
        let autoCallEnabled = UserDefaults.standard.bool(forKey: "autoCallEnabled")
        
        guard autoCallEnabled else {
            print("⚠️ Auto-call is disabled")
            return
        }
        
        guard !emergencyNumber.isEmpty else {
            print("⚠️ No emergency number configured")
            return
        }
        
        guard let url = URL(string: "tel://\(emergencyNumber)") else {
            print("❌ Invalid phone number")
            return
        }
        
        if UIApplication.shared.canOpenURL(url) {
            print("📞 Calling emergency number: \(emergencyNumber)")
            UIApplication.shared.open(url)
        } else {
            print("❌ Cannot make phone call")
        }
    }
    
    // MARK: - Camera Setup
    
    private func setupCamera() {
        captureSession = AVCaptureSession()
        captureSession?.sessionPreset = .medium
        
        guard let frontCamera = AVCaptureDevice.default(
            .builtInWideAngleCamera,
            for: .video,
            position: .front
        ) else {
            print("❌ Front camera not available")
            return
        }
        
        do {
            let input = try AVCaptureDeviceInput(device: frontCamera)
            
            if captureSession?.canAddInput(input) == true {
                captureSession?.addInput(input)
            }
            
            // Setup video output
            videoOutput = AVCaptureVideoDataOutput()
            videoOutput?.setSampleBufferDelegate(self, queue: videoQueue)
            
            if let videoOutput = videoOutput,
               captureSession?.canAddOutput(videoOutput) == true {
                captureSession?.addOutput(videoOutput)
            }
            
            print("✅ Camera setup complete")
            
        } catch {
            print("❌ Camera setup failed: \(error)")
        }
    }
    
    deinit {
        stopMonitoring()
        print("🧹 DriverMonitoringViewModel cleaned up")
    }
}

// MARK: - Video Frame Processing

extension DriverMonitoringViewModel: AVCaptureVideoDataOutputSampleBufferDelegate {
    func captureOutput(
        _ output: AVCaptureOutput,
        didOutput sampleBuffer: CMSampleBuffer,
        from connection: AVCaptureConnection
    ) {
        guard isMonitoring else { return }
        
        // TODO: Add ML inference here
        // For now, simulate detection for testing
        simulateDetection()
    }
    
    // Temporary simulation for testing (replace with real ML)
    private func simulateDetection() {
        // Simulate focused state
        let probabilities: [Float] = [0.95, 0.01, 0.01, 0.02, 0.01]
        processDetection(
            predictedIndex: 0,  // Focused
            confidence: 0.95,
            probabilities: probabilities,
            inferenceTime: 50
        )
    }
}



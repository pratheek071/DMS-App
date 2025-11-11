package com.example.dms_01

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.dms_01.databinding.ActivitySettingsBinding

/**
 * Settings Activity for configuring emergency contact
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefs: SharedPreferences

    companion object {
        private const val PREFS_NAME = "DMSPreferences"
        const val KEY_EMERGENCY_PHONE = "emergency_phone"
        const val KEY_AUTO_CALL_ENABLED = "auto_call_enabled"
        const val KEY_CALL_THRESHOLD_SECONDS = "call_threshold_seconds"
        
        /**
         * Get saved emergency phone number
         */
        fun getEmergencyPhone(context: Context): String? {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getString(KEY_EMERGENCY_PHONE, null)
        }
        
        /**
         * Check if auto-call is enabled
         */
        fun isAutoCallEnabled(context: Context): Boolean {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getBoolean(KEY_AUTO_CALL_ENABLED, true)
        }
        
        /**
         * Get call threshold in seconds
         */
        fun getCallThreshold(context: Context): Int {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getInt(KEY_CALL_THRESHOLD_SECONDS, 20)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup action bar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Emergency Settings"

        // Initialize SharedPreferences
        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Load saved settings
        loadSettings()

        // Setup listeners
        setupListeners()
    }

    private fun loadSettings() {
        // Load emergency phone
        val savedPhone = prefs.getString(KEY_EMERGENCY_PHONE, "")
        binding.etEmergencyPhone.setText(savedPhone)

        // Load auto-call enabled status
        val autoCallEnabled = prefs.getBoolean(KEY_AUTO_CALL_ENABLED, true)
        binding.switchAutoCall.isChecked = autoCallEnabled

        // Load call threshold
        val threshold = prefs.getInt(KEY_CALL_THRESHOLD_SECONDS, 20)
        binding.etCallThreshold.setText(threshold.toString())
    }

    private fun setupListeners() {
        // Save button
        binding.btnSave.setOnClickListener {
            saveSettings()
        }

        // Test call button
        binding.btnTestCall.setOnClickListener {
            testEmergencyCall()
        }

        // Clear button
        binding.btnClear.setOnClickListener {
            clearSettings()
        }
    }

    private fun saveSettings() {
        val phone = binding.etEmergencyPhone.text.toString().trim()
        val threshold = binding.etCallThreshold.text.toString().toIntOrNull() ?: 20
        val autoCallEnabled = binding.switchAutoCall.isChecked

        // Validate phone number
        if (phone.isEmpty()) {
            Toast.makeText(this, "⚠️ Please enter a phone number", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isValidPhoneNumber(phone)) {
            Toast.makeText(this, "⚠️ Please enter a valid phone number", Toast.LENGTH_SHORT).show()
            return
        }

        // Validate threshold
        if (threshold < 15 || threshold > 60) {
            Toast.makeText(this, "⚠️ Threshold must be between 15-60 seconds", Toast.LENGTH_SHORT).show()
            return
        }

        // Save to preferences
        prefs.edit().apply {
            putString(KEY_EMERGENCY_PHONE, phone)
            putBoolean(KEY_AUTO_CALL_ENABLED, autoCallEnabled)
            putInt(KEY_CALL_THRESHOLD_SECONDS, threshold)
            apply()
        }

        Toast.makeText(this, "✅ Settings saved successfully!", Toast.LENGTH_SHORT).show()
        finish() // Return to main activity
    }

    private fun testEmergencyCall() {
        val phone = binding.etEmergencyPhone.text.toString().trim()

        if (phone.isEmpty()) {
            Toast.makeText(this, "⚠️ Please enter a phone number first", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isValidPhoneNumber(phone)) {
            Toast.makeText(this, "⚠️ Please enter a valid phone number", Toast.LENGTH_SHORT).show()
            return
        }

        // Show confirmation
        Toast.makeText(
            this,
            "📞 Test call would dial: $phone\n(Actual calling disabled in test mode)",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun clearSettings() {
        binding.etEmergencyPhone.setText("")
        binding.etCallThreshold.setText("20")
        binding.switchAutoCall.isChecked = true
        
        Toast.makeText(this, "🔄 Settings cleared", Toast.LENGTH_SHORT).show()
    }

    private fun isValidPhoneNumber(phone: String): Boolean {
        // Remove spaces and special characters for validation
        val cleaned = phone.replace(Regex("[\\s\\-()]"), "")
        
        // Check if it contains only digits and has reasonable length
        return cleaned.matches(Regex("^\\+?[0-9]{10,15}$"))
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}



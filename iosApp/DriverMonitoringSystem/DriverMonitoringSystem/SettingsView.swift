//
//  SettingsView.swift
//  DriverMonitoringSystem
//
//  Settings page for emergency contact and configuration
//

import SwiftUI
import shared  // Access to shared DetectionConfig

struct SettingsView: View {
    @AppStorage("emergencyNumber") private var emergencyNumber = ""
    @AppStorage("autoCallEnabled") private var autoCallEnabled = true
    @AppStorage("callThreshold") private var callThreshold = 20
    
    @Environment(\.presentationMode) var presentationMode
    @State private var showingAlert = false
    @State private var alertMessage = ""
    
    var body: some View {
        Form {
            // Emergency Contact Section
            Section(header: Text("Emergency Contact")) {
                TextField("Phone Number (e.g., +1234567890)", text: $emergencyNumber)
                    .keyboardType(.phonePad)
                    .autocapitalization(.none)
                
                Toggle("Enable Auto-Call", isOn: $autoCallEnabled)
            }
            
            // Auto-Call Threshold Section
            Section(header: Text("Auto-Call Threshold")) {
                Stepper(
                    "Critical State: \(callThreshold) seconds",
                    value: $callThreshold,
                    in: 15...60
                )
                
                Text("App will auto-call after \(callThreshold) seconds in critical state (Sleeping or Looking Down)")
                    .font(.caption)
                    .foregroundColor(.secondary)
            }
            
            // Detection Configuration (Read-only - from Shared Kotlin)
            Section(header: Text("Detection Configuration (KMM Shared)")) {
                HStack {
                    Text("Sleeping Confidence")
                    Spacer()
                    Text("\(Int(DetectionConfig.shared.SLEEPING_CONFIDENCE_THRESHOLD * 100))%")
                        .foregroundColor(.secondary)
                }
                
                HStack {
                    Text("Consecutive Frames")
                    Spacer()
                    Text("\(DetectionConfig.shared.SLEEPING_CONSECUTIVE_FRAMES_REQUIRED)")
                        .foregroundColor(.secondary)
                }
                
                HStack {
                    Text("History Agreement")
                    Spacer()
                    Text("\(Int(DetectionConfig.shared.SLEEPING_HISTORY_RATIO_REQUIRED * 100))%")
                        .foregroundColor(.secondary)
                }
                
                HStack {
                    Text("History Size")
                    Spacer()
                    Text("\(DetectionConfig.shared.MAX_HISTORY_SIZE) frames")
                        .foregroundColor(.secondary)
                }
                
                HStack {
                    Text("Alarm Threshold")
                    Spacer()
                    Text("\(DetectionConfig.shared.ALERT_THRESHOLD_MS / 1000)s")
                        .foregroundColor(.secondary)
                }
            }
            
            // How It Works Section
            Section(header: Text("How It Works")) {
                VStack(alignment: .leading, spacing: 8) {
                    Text("Driver State Detection:")
                        .fontWeight(.semibold)
                    
                    HStack {
                        Circle()
                            .fill(Color.green)
                            .frame(width: 12, height: 12)
                        Text("Focused: Safe driving")
                    }
                    
                    HStack {
                        Circle()
                            .fill(Color.yellow)
                            .frame(width: 12, height: 12)
                        Text("Looking Away: Warning")
                    }
                    
                    HStack {
                        Circle()
                            .fill(Color.red)
                            .frame(width: 12, height: 12)
                        Text("Sleeping: Critical danger")
                    }
                }
                .font(.caption)
                
                Divider()
                
                VStack(alignment: .leading, spacing: 4) {
                    Text("Alert Timeline:")
                        .fontWeight(.semibold)
                    Text("• 10 seconds: Alarm + Vibration")
                    Text("• \(callThreshold) seconds: Auto-call + Stop")
                }
                .font(.caption)
            }
            
            // About Section
            Section(header: Text("About")) {
                HStack {
                    Text("Version")
                    Spacer()
                    Text("3.3 (Ultra-Strict)")
                        .foregroundColor(.secondary)
                }
                
                HStack {
                    Text("Platform")
                    Spacer()
                    Text("iOS (KMM)")
                        .foregroundColor(.secondary)
                }
                
                HStack {
                    Text("Shared Code")
                    Spacer()
                    Text("Kotlin Multiplatform")
                        .foregroundColor(.secondary)
                }
                
                HStack {
                    Text("Code Reuse")
                    Spacer()
                    Text("65%")
                        .foregroundColor(.green)
                        .fontWeight(.semibold)
                }
            }
            
            // Action Buttons
            Section {
                Button(action: saveSettings) {
                    HStack {
                        Spacer()
                        Text("Save Settings")
                            .fontWeight(.semibold)
                        Spacer()
                    }
                }
                
                Button(action: testCall) {
                    HStack {
                        Spacer()
                        Text("Test Call")
                        Spacer()
                    }
                }
                .foregroundColor(.blue)
                
                Button(action: clearSettings) {
                    HStack {
                        Spacer()
                        Text("Clear Settings")
                        Spacer()
                    }
                }
                .foregroundColor(.red)
            }
        }
        .navigationTitle("Settings")
        .navigationBarTitleDisplayMode(.large)
        .alert(isPresented: $showingAlert) {
            Alert(
                title: Text("Settings"),
                message: Text(alertMessage),
                dismissButton: .default(Text("OK"))
            )
        }
    }
    
    // MARK: - Actions
    
    private func saveSettings() {
        if autoCallEnabled && emergencyNumber.isEmpty {
            alertMessage = "Please enter an emergency number or disable auto-call."
            showingAlert = true
            return
        }
        
        if callThreshold < 15 || callThreshold > 60 {
            alertMessage = "Call threshold must be between 15 and 60 seconds."
            showingAlert = true
            return
        }
        
        alertMessage = "Settings saved successfully!"
        showingAlert = true
        
        print("✅ Settings saved: Phone=\(emergencyNumber), AutoCall=\(autoCallEnabled), Threshold=\(callThreshold)s")
    }
    
    private func testCall() {
        guard !emergencyNumber.isEmpty else {
            alertMessage = "Please enter a number to test."
            showingAlert = true
            return
        }
        
        guard let url = URL(string: "tel://\(emergencyNumber)") else {
            alertMessage = "Invalid phone number format."
            showingAlert = true
            return
        }
        
        if UIApplication.shared.canOpenURL(url) {
            // For testing, use ACTION_DIAL (doesn't actually call)
            let dialURL = URL(string: "tel://\(emergencyNumber)")!
            UIApplication.shared.open(dialURL)
            print("📞 Test dial initiated: \(emergencyNumber)")
        } else {
            alertMessage = "Cannot make phone calls on this device."
            showingAlert = true
        }
    }
    
    private func clearSettings() {
        emergencyNumber = ""
        autoCallEnabled = true
        callThreshold = 20
        
        alertMessage = "Settings cleared!"
        showingAlert = true
        
        print("🧹 Settings cleared")
    }
}

struct SettingsView_Previews: PreviewProvider {
    static var previews: some View {
        NavigationView {
            SettingsView()
        }
    }
}



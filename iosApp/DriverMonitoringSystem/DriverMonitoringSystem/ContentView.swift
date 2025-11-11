//
//  ContentView.swift
//  DriverMonitoringSystem
//
//  Main UI for Driver Monitoring System
//  Uses shared Kotlin logic from KMM
//

import SwiftUI
import shared  // Your shared Kotlin framework!

struct ContentView: View {
    @StateObject private var viewModel = DriverMonitoringViewModel()
    
    var body: some View {
        NavigationView {
            ZStack {
                // Background
                Color.black.ignoresSafeArea()
                
                // Camera Preview
                if viewModel.isMonitoring {
                    CameraPreview(viewModel: viewModel)
                        .edgesIgnoringSafeArea(.all)
                }
                
                VStack {
                    // Top Bar with Settings
                    HStack {
                        Spacer()
                        NavigationLink(destination: SettingsView()) {
                            Image(systemName: "gearshape.fill")
                                .font(.title2)
                                .foregroundColor(.white)
                                .padding()
                                .background(Circle().fill(Color.black.opacity(0.6)))
                        }
                        .padding()
                    }
                    
                    Spacer()
                    
                    // Status Card
                    StatusCard(
                        state: viewModel.currentState,
                        confidence: viewModel.confidence,
                        inferenceTime: viewModel.inferenceTime,
                        isMonitoring: viewModel.isMonitoring
                    )
                    .padding(.horizontal, 16)
                    .padding(.bottom, 16)
                    
                    // Control Buttons
                    HStack(spacing: 16) {
                        // Start Button
                        Button(action: {
                            viewModel.startMonitoring()
                        }) {
                            Label("Start Monitoring", systemImage: "play.fill")
                                .frame(maxWidth: .infinity)
                                .padding()
                                .background(
                                    viewModel.isMonitoring ? 
                                        Color.gray : Color.green
                                )
                                .foregroundColor(.white)
                                .cornerRadius(12)
                        }
                        .disabled(viewModel.isMonitoring)
                        
                        // Stop Button
                        Button(action: {
                            viewModel.stopMonitoring()
                        }) {
                            Label("Stop Monitoring", systemImage: "stop.fill")
                                .frame(maxWidth: .infinity)
                                .padding()
                                .background(
                                    viewModel.isMonitoring ? 
                                        Color.red : Color.gray
                                )
                                .foregroundColor(.white)
                                .cornerRadius(12)
                        }
                        .disabled(!viewModel.isMonitoring)
                    }
                    .padding(.horizontal, 24)
                    .padding(.bottom, 32)
                }
            }
            .navigationTitle("")
            .navigationBarHidden(true)
        }
        .navigationViewStyle(StackNavigationViewStyle())
    }
}

// MARK: - Status Card
struct StatusCard: View {
    let state: String
    let confidence: Float
    let inferenceTime: Int64
    let isMonitoring: Bool
    
    var stateColor: Color {
        switch state {
        case "Focused":
            return Color.green
        case "Looking Left", "Looking Right", "Looking Down":
            return Color.yellow
        case "Sleeping":
            return Color.red
        default:
            return Color.white
        }
    }
    
    var body: some View {
        VStack(spacing: 12) {
            // Status Icon
            Image(systemName: statusIcon)
                .font(.system(size: 40))
                .foregroundColor(stateColor)
            
            // State Text
            Text(state)
                .font(.title)
                .fontWeight(.bold)
                .foregroundColor(.white)
            
            if isMonitoring {
                // Confidence
                Text("Confidence: \(String(format: "%.1f", confidence * 100))%")
                    .font(.subheadline)
                    .foregroundColor(.white.opacity(0.8))
                
                // Inference Time
                Text("Inference: \(inferenceTime)ms")
                    .font(.caption)
                    .foregroundColor(.white.opacity(0.6))
            } else {
                Text("Ready to Monitor")
                    .font(.subheadline)
                    .foregroundColor(.white.opacity(0.8))
            }
        }
        .frame(maxWidth: .infinity)
        .padding(20)
        .background(
            RoundedRectangle(cornerRadius: 16)
                .fill(Color.black.opacity(0.7))
        )
    }
    
    var statusIcon: String {
        switch state {
        case "Focused":
            return "eye.fill"
        case "Looking Left":
            return "arrow.left.circle.fill"
        case "Looking Right":
            return "arrow.right.circle.fill"
        case "Looking Down":
            return "arrow.down.circle.fill"
        case "Sleeping":
            return "moon.zzz.fill"
        default:
            return "eye.fill"
        }
    }
}

// MARK: - Preview
struct ContentView_Previews: PreviewProvider {
    static var previews: some View {
        ContentView()
    }
}



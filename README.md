# Driver Monitoring System (DMS) Android App

A real-time driver monitoring system that uses TensorFlow Lite to detect driver behavior through the front camera. The app can classify 6 different driver states to help prevent accidents caused by distraction or drowsiness.

## 📱 Features

- **Real-time Detection**: Live monitoring using the device's front camera
- **6 Classification States**:
  - ✅ **Focused** - Driver is paying attention (Green)
  - ⚠️ **Looking Left** - Driver looking to the left (Yellow)
  - ⚠️ **Looking Right** - Driver looking to the right (Yellow)
  - ⚠️ **Looking Down** - Driver looking down (Yellow)
  - 🚨 **Eyes Closed** - Driver's eyes are closed (Red)
  - 🚨 **Sleeping** - Driver appears to be sleeping (Red)

- **Modern UI**: Material Design with color-coded status indicators
- **Performance Metrics**: Shows confidence percentage and inference time
- **Simple Controls**: Easy Start/Stop monitoring buttons

## 🎯 Requirements

- Android device running **Android 7.0 (API 24)** or higher
- Front-facing camera
- **TensorFlow Lite model** (see setup instructions below)

## 🚀 Setup Instructions

### 1. Clone or Download the Project

```bash
git clone <your-repo-url>
cd DMS01
```

### 2. Add Your TensorFlow Lite Model

This is the **most important step**! The app requires your Teachable Machine model.

#### Option A: Create assets folder and add model

1. In Android Studio, right-click on `app/src/main/`
2. Select **New → Folder → Assets Folder**
3. Click **Finish**
4. Copy your `model.tflite` file from Teachable Machine into the `app/src/main/assets/` folder

#### Option B: Using File Explorer (if assets folder exists)

1. Navigate to `app/src/main/assets/`
2. If the folder doesn't exist, create it
3. Place your `model.tflite` file there

**Important**: 
- The model file **must** be named exactly `model.tflite`
- If your model has a different name, either rename it or update the `MODEL_NAME` constant in `DriverClassifier.kt`

### 3. Verify Model Classes

The app expects these 6 classes in this order:
1. Focused
2. Looking_left (or Looking Left)
3. Looking_Right (or Looking Right)
4. Looking_Down (or Looking Down)
5. Eyes_Closed (or Eyes Closed)
6. Sleeping

If your Teachable Machine model has different class names or order, update the `labels` list in `DriverClassifier.kt`:

```kotlin
private val labels = listOf(
    "Your_Class_1",
    "Your_Class_2",
    "Your_Class_3",
    "Your_Class_4",
    "Your_Class_5",
    "Your_Class_6"
)
```

### 4. Sync and Build

1. Open the project in **Android Studio**
2. Wait for Gradle sync to complete
3. Build the project: **Build → Make Project**
4. Fix any sync errors if they appear

### 5. Run on Device

1. Connect your Android device via USB (enable USB debugging)
2. Or use an Android Emulator (must have camera support)
3. Click **Run** (▶️) button in Android Studio
4. Grant camera permission when prompted

## 📖 How to Use

1. **Launch the App**: Open the Driver Monitor System app
2. **Grant Camera Permission**: Allow camera access when prompted
3. **Position Device**: Mount your device where it can see your face (like a dashboard mount)
4. **Start Monitoring**: Tap the green "Start Monitoring" button
5. **View Results**: Watch real-time classification with:
   - Current behavior status
   - Confidence percentage
   - Inference time in milliseconds
   - Color-coded alerts (Green = Safe, Yellow = Warning, Red = Danger)
6. **Stop Monitoring**: Tap the red "Stop Monitoring" button when done

## 🏗️ Project Structure

```
DMS01/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── assets/
│   │   │   │   └── model.tflite          # ⚠️ Add your TFLite model here!
│   │   │   ├── java/com/example/dms_01/
│   │   │   │   ├── MainActivity.kt        # Main activity with camera
│   │   │   │   └── DriverClassifier.kt    # TFLite inference helper
│   │   │   ├── res/
│   │   │   │   ├── layout/
│   │   │   │   │   └── activity_main.xml  # UI layout
│   │   │   │   ├── values/
│   │   │   │   │   ├── colors.xml         # Color resources
│   │   │   │   │   └── strings.xml        # String resources
│   │   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── gradle/
│   └── libs.versions.toml                 # Dependency versions
└── README.md
```

## 🔧 Technical Details

### Dependencies

- **CameraX**: For camera preview and image capture
- **TensorFlow Lite**: For on-device ML inference
- **Material Components**: For modern UI design

### Architecture

- **MainActivity**: Handles UI, camera setup, permissions, and coordinates monitoring
- **DriverClassifier**: Encapsulates TFLite model loading, preprocessing, and inference
- **Image Processing**: Converts camera frames to bitmap, applies preprocessing (resize, normalize)
- **Real-time Analysis**: Processes frames continuously when monitoring is active

### Performance

- **Inference Speed**: Typically 30-100ms per frame (device dependent)
- **Threading**: Uses background executor for camera operations
- **Memory**: Efficient bitmap handling and resource cleanup

## 🎓 Training Your Own Model

If you want to train your own model:

1. Go to [Teachable Machine](https://teachablemachine.withgoogle.com/train/image)
2. Create an **Image Project**
3. Add 6 classes with the names listed above
4. Capture training images for each class (aim for 200+ images per class)
5. Train the model
6. Export as **TensorFlow Lite**
7. Download the `model.tflite` file
8. Place it in `app/src/main/assets/`

**Tips for Better Accuracy**:
- Use diverse lighting conditions
- Include different face angles
- Capture images with different people
- Use consistent image quality
- Balance dataset (similar number of images per class)

## 🐛 Troubleshooting

### Model Not Found Error
- **Problem**: "Model file not found" error on app launch
- **Solution**: Make sure `model.tflite` is in `app/src/main/assets/` folder

### Camera Not Working
- **Problem**: Black screen or camera not starting
- **Solution**: 
  - Check camera permission is granted
  - Try restarting the app
  - Verify device has a front camera

### Low Confidence Scores
- **Problem**: All predictions show low confidence
- **Solution**: 
  - Verify model was trained properly
  - Check that class names match exactly
  - Ensure good lighting conditions
  - Train model with more diverse data

### App Crashes on Start
- **Problem**: App crashes immediately
- **Solution**: 
  - Check logcat for error messages
  - Verify all dependencies synced properly
  - Ensure targetSdk is compatible
  - Check model file is not corrupted

## 📝 Customization

### Change Model Input Size
If your model uses a different input size (default is 224x224):

```kotlin
// In DriverClassifier.kt
companion object {
    private const val DEFAULT_IMAGE_SIZE = 224 // Change this
}
```

### Modify Colors
Edit `app/src/main/res/values/colors.xml` to customize the UI colors:

```xml
<color name="button_start">#FF4CAF50</color>  <!-- Start button -->
<color name="button_stop">#FFF44336</color>   <!-- Stop button -->
```

### Add More Classes
1. Update the `labels` list in `DriverClassifier.kt`
2. Retrain your model with additional classes
3. Replace the model file

## 📄 License

This project is provided as-is for educational purposes.

## 🤝 Contributing

Feel free to fork this project and submit pull requests with improvements!

## 📧 Support

If you encounter issues:
1. Check the Troubleshooting section above
2. Review Android Studio logcat for detailed errors
3. Verify model compatibility with TensorFlow Lite 2.14.0

## 🌟 Acknowledgments

- Built with Android CameraX
- Powered by TensorFlow Lite
- Trained using Google's Teachable Machine
- Material Design components

---

**⚠️ Safety Warning**: This is a demonstration app for educational purposes. Do not rely on this app as your only safety measure while driving. Always practice safe driving habits and stay alert on the road.




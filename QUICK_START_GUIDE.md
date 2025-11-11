# 🚀 Quick Start Guide - Driver Monitoring System

## ⚡ 5-Minute Setup

### Step 1: Get Your Model (2 minutes)
1. Open [Teachable Machine](https://teachablemachine.withgoogle.com/)
2. Choose "Image Project" → "Standard image model"
3. Create 6 classes:
   - Focused
   - Looking_left
   - Looking_Right
   - Looking_Down
   - Eyes_Closed
   - Sleeping
4. Upload/capture training images for each class (~200 per class)
5. Click "Train Model"
6. Click "Export Model" → "TensorFlow Lite" → "Download"

### Step 2: Add Model to Project (30 seconds)
```bash
# Copy your model file to:
app/src/main/assets/model.tflite
```

### Step 3: Build & Run (2 minutes)
1. Open project in Android Studio
2. Wait for Gradle sync
3. Click Run (▶️)
4. Grant camera permission

### Step 4: Start Monitoring! (1 second)
- Tap "Start Monitoring" button
- Watch real-time detection!

---

## 📱 App Flow

```
App Launch
    ↓
Check Camera Permission
    ↓
Initialize Camera (Front-facing)
    ↓
Load TFLite Model
    ↓
User Taps "Start Monitoring"
    ↓
Camera Frames → Preprocessing → TFLite Inference → Display Results
    ↓
User Taps "Stop Monitoring"
```

---

## 🎨 UI Elements

1. **Camera Preview** (Top) - Live selfie view
2. **Status Card** (Middle) - Shows:
   - Current behavior (Focused, Looking Left, etc.)
   - Confidence percentage
   - Inference time
3. **Control Buttons** (Bottom):
   - Green "Start Monitoring" button
   - Red "Stop Monitoring" button

---

## 🔍 What Each Class Means

| Class | Color | Meaning | Alert Level |
|-------|-------|---------|-------------|
| Focused | 🟢 Green | Driver is attentive | ✅ Safe |
| Looking Left | 🟡 Yellow | Driver checking mirror/blind spot | ⚠️ Warning |
| Looking Right | 🟡 Yellow | Driver checking mirror/blind spot | ⚠️ Warning |
| Looking Down | 🟡 Yellow | Looking at phone/controls | ⚠️ Warning |
| Eyes Closed | 🔴 Red | Driver's eyes closed | 🚨 Danger |
| Sleeping | 🔴 Red | Driver appears to be sleeping | 🚨 Danger |

---

## 🎯 Testing Tips

### For "Focused" class:
- Look straight at the camera
- Keep eyes open
- Neutral expression

### For "Looking Left/Right":
- Turn head to the side
- Keep eyes open
- Maintain position for 2-3 seconds

### For "Looking Down":
- Tilt head down
- Look at lap area
- Keep eyes open

### For "Eyes Closed":
- Close eyes completely
- Keep head facing forward

### For "Sleeping":
- Close eyes
- Tilt head slightly down or to side
- Relaxed posture

---

## 🐛 Common Issues & Quick Fixes

### Issue: "Model file not found"
**Fix**: Copy `model.tflite` to `app/src/main/assets/`

### Issue: Camera shows black screen
**Fix**: Go to Settings → Apps → Driver Monitor System → Permissions → Enable Camera

### Issue: Low confidence scores
**Fix**: 
- Ensure good lighting
- Face the camera directly
- Retrain model with more diverse images

### Issue: App crashes
**Fix**: Check Android Studio Logcat for errors, verify model file is valid .tflite format

---

## 📊 Performance Expectations

- **Inference Time**: 30-100ms per frame (depends on device)
- **Frame Rate**: ~10-30 FPS analysis
- **Accuracy**: 85-95% (depends on training data quality)
- **Battery**: Moderate usage (camera + ML inference)

---

## 🔧 Advanced Configuration

### Change Inference Threads
```kotlin
// In DriverClassifier.kt, modify:
val options = Interpreter.Options().apply {
    setNumThreads(4) // Change to 2 for slower devices, 8 for faster
}
```

### Adjust Frame Analysis Rate
```kotlin
// In MainActivity.kt, ImageAnalysis config:
.setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
// This skips frames if processing is slow - good for performance
```

---

## 📱 Recommended Device Specs

**Minimum**:
- Android 7.0 (API 24)
- 2GB RAM
- Front camera
- Quad-core processor

**Recommended**:
- Android 10+ (API 29+)
- 4GB+ RAM
- HD front camera
- Octa-core processor

---

## 🎓 Next Steps

1. ✅ **Test thoroughly** with different lighting and angles
2. ✅ **Collect more training data** to improve accuracy
3. ✅ **Add alert sounds** for dangerous states
4. ✅ **Implement logging** to track driver behavior over time
5. ✅ **Add settings screen** for customization

---

## 💡 Pro Tips

1. **Mount your device securely** - Use a dashboard or windshield mount
2. **Train with your face** - Include yourself in training data for better accuracy
3. **Test in car** - Real-world conditions differ from home testing
4. **Adjust for sunglasses** - Train model with sunglasses if you wear them
5. **Night mode** - Train with low-light images if driving at night

---

**🎉 You're ready to go! Happy monitoring!**

For detailed information, see the main [README.md](README.md)




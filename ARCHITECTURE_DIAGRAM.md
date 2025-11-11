# 🏗️ Architecture & Flow Diagrams

Visual guide to understanding the Driver Monitoring System architecture.

---

## 📱 High-Level Architecture

```
┌─────────────────────────────────────────────────────────┐
│                     USER INTERFACE                       │
│  ┌────────────────────────────────────────────────┐    │
│  │         Camera Preview (PreviewView)            │    │
│  │           [Live driver face view]               │    │
│  └────────────────────────────────────────────────┘    │
│                                                          │
│  ┌────────────────────────────────────────────────┐    │
│  │            Status Card (MaterialCard)           │    │
│  │  • Current State: "Focused"                     │    │
│  │  • Confidence: 95.2%                            │    │
│  │  • Inference Time: 45ms                         │    │
│  └────────────────────────────────────────────────┘    │
│                                                          │
│  ┌───────────────────┐  ┌───────────────────────┐     │
│  │  [Start Monitor]  │  │   [Stop Monitor]      │     │
│  │   (Green Button)  │  │   (Red Button)        │     │
│  └───────────────────┘  └───────────────────────┘     │
└─────────────────────────────────────────────────────────┘
                          │
                          │ User Action
                          ↓
┌─────────────────────────────────────────────────────────┐
│                   MAIN ACTIVITY                          │
│  • Lifecycle Management                                  │
│  • Permission Handling                                   │
│  • Camera Control                                        │
│  • UI Updates                                            │
└──────────────┬─────────────────────────┬────────────────┘
               │                         │
               │ Camera Setup            │ Classification
               ↓                         ↓
┌──────────────────────────┐  ┌────────────────────────┐
│    CAMERAX LIBRARY       │  │  DRIVER CLASSIFIER     │
│  • Preview UseCase       │  │  • Model Loading       │
│  • ImageAnalysis UseCase │  │  • Preprocessing       │
│  • Frame Capture         │  │  • TFLite Inference    │
└──────────────────────────┘  └────────────────────────┘
               │                         │
               │ Image Frames            │ TFLite Model
               ↓                         ↓
┌──────────────────────────┐  ┌────────────────────────┐
│   IMAGE PROCESSOR        │  │  TENSORFLOW LITE       │
│  • Rotation              │  │  • Interpreter         │
│  • Mirroring             │  │  • GPU Delegate        │
│  • Format Conversion     │  │  • Optimization        │
└──────────────────────────┘  └────────────────────────┘
```

---

## 🔄 Application Flow Diagram

```
                    ┌─────────────┐
                    │  App Start  │
                    └──────┬──────┘
                           │
                           ↓
                ┌──────────────────────┐
                │  onCreate()          │
                │  - Initialize UI     │
                │  - Setup Classifier  │
                └──────┬───────────────┘
                       │
                       ↓
          ┌────────────────────────────┐
          │ Check Camera Permission     │
          └────┬──────────────────┬────┘
               │                   │
        ┌──────↓──────┐     ┌─────↓──────┐
        │   Granted   │     │   Denied   │
        └──────┬──────┘     └─────┬──────┘
               │                   │
               │                   ↓
               │          ┌─────────────────┐
               │          │ Show Rationale  │
               │          │ & Request Again │
               │          └─────────────────┘
               │
               ↓
        ┌─────────────────┐
        │  Setup Camera    │
        │  - Front lens    │
        │  - Preview       │
        │  - Image Analyze │
        └─────┬────────────┘
              │
              ↓
        ┌─────────────────┐
        │ Load TFLite      │
        │ Model            │
        └─────┬────────────┘
              │
              ↓
        ┌─────────────────────┐
        │ Display Preview      │
        │ Wait for User Input  │
        └─────┬───────────────┘
              │
              │ User Clicks "Start"
              ↓
        ┌──────────────────────────┐
        │  Start Monitoring        │
        │  isMonitoring = true     │
        └──────┬───────────────────┘
               │
               ↓
        ┌─────────────────────────────────┐
        │  Frame Analysis Loop            │
        │  ┌───────────────────────────┐  │
        │  │ 1. Capture Frame          │  │
        │  │ 2. Convert to Bitmap      │  │
        │  │ 3. Preprocess Image       │  │
        │  │ 4. Run TFLite Inference   │  │
        │  │ 5. Get Top Prediction     │  │
        │  │ 6. Update UI              │  │
        │  └───────────────────────────┘  │
        │  (Repeats every ~100ms)         │
        └──────┬──────────────────────────┘
               │
               │ User Clicks "Stop"
               ↓
        ┌──────────────────────────┐
        │  Stop Monitoring         │
        │  isMonitoring = false    │
        └──────┬───────────────────┘
               │
               ↓
        ┌──────────────────────────┐
        │  Wait or onDestroy()     │
        │  - Release Camera        │
        │  - Close Classifier      │
        │  - Shutdown Executor     │
        └──────────────────────────┘
```

---

## 🖼️ Image Processing Pipeline

```
Camera Frame (YUV)
    │
    │ ImageProxy.toBitmap()
    ↓
Bitmap (ARGB_8888)
    │
    │ Apply Matrix Transformation
    ↓
Rotated Bitmap (0°/90°/180°/270°)
    │
    │ Mirror for Front Camera
    ↓
Mirrored Bitmap
    │
    │ TensorImage.load()
    ↓
TensorImage
    │
    │ ImageProcessor
    │  - Resize to 224x224
    │  - Normalize [0, 1]
    ↓
Preprocessed TensorImage
    │
    │ Send to TFLite Interpreter
    ↓
Float Array [224, 224, 3]
    │
    │ Model Inference
    ↓
Output Float Array [6]
    │
    │ Find Max Index
    ↓
Classification Result
    │
    │ Return to UI
    ↓
Display: Label, Confidence, Time
```

---

## 🧠 TensorFlow Lite Inference Flow

```
┌──────────────────────────────────────┐
│    Driver Classifier                  │
│                                       │
│  ┌────────────────────────────────┐  │
│  │  1. initialize()               │  │
│  │     • Load model from assets   │  │
│  │     • Create Interpreter       │  │
│  │     • Configure options        │  │
│  │     • Get input dimensions     │  │
│  └────────────────────────────────┘  │
│                                       │
│  ┌────────────────────────────────┐  │
│  │  2. classify(bitmap)           │  │
│  │     ┌──────────────────────┐   │  │
│  │     │ Preprocess Image     │   │  │
│  │     │  • Resize 224x224    │   │  │
│  │     │  • Normalize 0-1     │   │  │
│  │     └──────────────────────┘   │  │
│  │                                │  │
│  │     ┌──────────────────────┐   │  │
│  │     │ Run Inference        │   │  │
│  │     │  • Input: [1,224,    │   │  │
│  │     │           224,3]     │   │  │
│  │     │  • Output: [1,6]     │   │  │
│  │     └──────────────────────┘   │  │
│  │                                │  │
│  │     ┌──────────────────────┐   │  │
│  │     │ Parse Results        │   │  │
│  │     │  • Get probabilities │   │  │
│  │     │  • Find max index    │   │  │
│  │     │  • Map to label      │   │  │
│  │     └──────────────────────┘   │  │
│  │                                │  │
│  │     ┌──────────────────────┐   │  │
│  │     │ Return Recognition   │   │  │
│  │     │  • Label             │   │  │
│  │     │  • Confidence        │   │  │
│  │     │  • Inference Time    │   │  │
│  │     └──────────────────────┘   │  │
│  └────────────────────────────────┘  │
│                                       │
│  ┌────────────────────────────────┐  │
│  │  3. close()                    │  │
│  │     • Release interpreter      │  │
│  │     • Free resources           │  │
│  └────────────────────────────────┘  │
└──────────────────────────────────────┘
```

---

## 📊 Data Flow Diagram

```
USER                MAIN           IMAGE          DRIVER         TFLITE
                  ACTIVITY       ANALYZER      CLASSIFIER       MODEL
  │                  │              │              │              │
  │ Tap Start        │              │              │              │
  ├─────────────────>│              │              │              │
  │                  │              │              │              │
  │                  │ Start        │              │              │
  │                  │ Analysis     │              │              │
  │                  ├─────────────>│              │              │
  │                  │              │              │              │
  │                  │              │ Camera Frame │              │
  │                  │              │<─────────────┤              │
  │                  │              │              │              │
  │                  │              │ Bitmap       │              │
  │                  │              ├─────────────>│              │
  │                  │              │              │              │
  │                  │              │              │ Preprocess   │
  │                  │              │              │ & Infer      │
  │                  │              │              ├─────────────>│
  │                  │              │              │              │
  │                  │              │              │ Probabilities│
  │                  │              │              │<─────────────┤
  │                  │              │              │              │
  │                  │              │ Recognition  │              │
  │                  │              │<─────────────┤              │
  │                  │              │              │              │
  │                  │ Update UI    │              │              │
  │                  │<─────────────┤              │              │
  │                  │              │              │              │
  │ Display Result   │              │              │              │
  │<─────────────────┤              │              │              │
  │                  │              │              │              │
  │ (Loop continues until Stop)     │              │              │
  │                  │              │              │              │
  │ Tap Stop         │              │              │              │
  ├─────────────────>│              │              │              │
  │                  │              │              │              │
  │                  │ Stop         │              │              │
  │                  │ Analysis     │              │              │
  │                  ├─────────────>│              │              │
  │                  │              │              │              │
```

---

## 🔧 Component Dependencies

```
                    MainActivity.kt
                          │
          ┌───────────────┼───────────────┐
          │               │               │
          ↓               ↓               ↓
    ViewBinding      CameraX Libs   DriverClassifier
          │               │               │
          │               │               ↓
          │               │         TFLite Libs
          │               │         • Interpreter
          │               │         • ImageProcessor
          │               │         • TensorImage
          ↓               ↓               ↓
    activity_main.xml  Camera HAL    model.tflite
          │                              │
          ↓                              ↓
    Material Design              6 Output Classes:
    Components:                  1. Focused
    • PreviewView               2. Looking Left
    • MaterialCard              3. Looking Right
    • MaterialButton            4. Looking Down
                                5. Eyes Closed
                                6. Sleeping
```

---

## 🎨 UI Component Hierarchy

```
ConstraintLayout (root)
│
├─ PreviewView (viewFinder)
│  └─ [Camera Preview Surface]
│
├─ MaterialCardView (statusCard)
│  └─ LinearLayout
│     ├─ TextView (tvStatus)
│     │  └─ "Focused" / "Looking Left" / etc.
│     │
│     ├─ TextView (tvConfidence)
│     │  └─ "Confidence: 95.2%"
│     │
│     └─ TextView (tvInferenceTime)
│        └─ "Inference Time: 45ms"
│
└─ LinearLayout (controlsLayout)
   │
   ├─ MaterialButton (btnStartMonitoring)
   │  └─ "Start Monitoring" [Green]
   │
   └─ MaterialButton (btnStopMonitoring)
      └─ "Stop Monitoring" [Red]
```

---

## 🔀 State Machine Diagram

```
        ┌─────────────────┐
        │   APP_LAUNCH    │
        └────────┬────────┘
                 │
                 ↓
        ┌─────────────────┐
        │  INITIALIZING   │──── Error ───> [Error State]
        └────────┬────────┘
                 │
                 ↓
        ┌─────────────────┐
        │  READY          │<────────────┐
        │  (Camera Live)  │             │
        └────────┬────────┘             │
                 │                      │
          Click Start                   │
                 │                      │
                 ↓                      │
        ┌─────────────────┐             │
        │  MONITORING     │             │
        │  (Active)       │      Click Stop
        └────────┬────────┘             │
                 │                      │
          Frame Analysis                │
                 │                      │
                 ├──────────────────────┘
                 │
          App Background
                 │
                 ↓
        ┌─────────────────┐
        │   PAUSED        │
        └────────┬────────┘
                 │
          App Resume
                 │
                 ↓
           [Return to READY]
```

---

## 🔒 Permission Flow

```
┌──────────────────────────────────────────┐
│  Check Camera Permission                 │
└──────────────┬───────────────────────────┘
               │
        ┌──────┴──────┐
        │             │
   [Granted]      [Denied]
        │             │
        │             ↓
        │      ┌─────────────────────────┐
        │      │ shouldShowRationale?    │
        │      └──────┬──────────────────┘
        │             │
        │      ┌──────┴──────┐
        │      │             │
        │    [Yes]        [No]
        │      │             │
        │      ↓             ↓
        │   ┌────────┐   ┌────────────┐
        │   │ Show   │   │ Request    │
        │   │Snackbar│   │Permission  │
        │   └───┬────┘   └─────┬──────┘
        │       │              │
        │   [Grant]         [Grant]
        │       │              │
        │       └──────┬───────┘
        ↓              ↓
   ┌────────────────────────┐
   │  Setup Camera          │
   │  Start Preview         │
   └────────────────────────┘
```

---

## ⚡ Performance Optimization Points

```
1. CAMERA CAPTURE
   └─> BackpressureStrategy: KEEP_ONLY_LATEST
       (Skips frames if processing is slow)

2. IMAGE PROCESSING
   └─> Background Executor
       (Off main thread)

3. BITMAP HANDLING
   └─> Reuse & Recycle
       (Minimize allocations)

4. TFLITE INFERENCE
   ├─> 4 Threads
   ├─> GPU Delegate (optional)
   └─> Model Quantization (optional)

5. UI UPDATES
   └─> runOnUiThread
       (Batch updates)
```

---

## 🎯 Key Design Decisions

```
┌─────────────────────────────────────────────┐
│  DECISION: Front Camera                     │
│  REASON: Driver faces forward               │
│  IMPACT: Simple mounting, natural use       │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│  DECISION: Portrait Orientation             │
│  REASON: Typical phone mounting             │
│  IMPACT: Consistent layout                  │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│  DECISION: Local TFLite Model              │
│  REASON: No network latency/privacy        │
│  IMPACT: Fast, offline, secure             │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│  DECISION: Real-time Classification        │
│  REASON: Immediate feedback needed         │
│  IMPACT: Higher CPU/battery usage          │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│  DECISION: 6 Behavior Classes              │
│  REASON: Balance detail vs complexity      │
│  IMPACT: Good accuracy, manageable         │
└─────────────────────────────────────────────┘
```

---

This architecture provides:
✅ Clear separation of concerns
✅ Efficient resource management
✅ Scalable design
✅ Easy to debug
✅ Maintainable codebase




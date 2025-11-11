# 🎓 Model Training Guide for Driver Monitoring System

## 📚 Complete Guide to Training Your TFLite Model

This guide will help you train a high-quality TensorFlow Lite model using Google's Teachable Machine specifically for the Driver Monitoring System.

---

## 🎯 Overview

You need to create a model that can classify 6 different driver behaviors:
1. **Focused** - Normal, attentive driving
2. **Looking Left** - Checking left mirror/blind spot
3. **Looking Right** - Checking right mirror/blind spot
4. **Looking Down** - Looking at phone, controls, or lap
5. **Eyes Closed** - Temporarily closed eyes
6. **Sleeping** - Drowsy/sleeping with eyes closed

---

## 🚀 Step-by-Step Training Process

### Step 1: Setup Teachable Machine

1. Go to [teachablemachine.withgoogle.com](https://teachablemachine.withgoogle.com/)
2. Click **"Get Started"**
3. Choose **"Image Project"**
4. Select **"Standard image model"**

### Step 2: Create Classes

Create 6 classes with these **exact names** (or update your code to match):

```
Class 1: Focused
Class 2: Looking_left
Class 3: Looking_Right
Class 4: Looking_Down
Class 5: Eyes_Closed
Class 6: Sleeping
```

**Important**: Class order matters! The model outputs predictions in the order you create them.

### Step 3: Capture Training Data

#### Option A: Webcam (Recommended for Quick Start)

For each class, click **"Webcam"** and:

**Focused** (~200 images):
- Look directly at camera
- Keep eyes open and alert
- Slight head movements (left, right, up, down slightly)
- Different facial expressions (neutral, slight smile)
- Hold position and click "Hold to Record"

**Looking Left** (~150 images):
- Turn head to the left (30-45 degrees)
- Eyes should follow head direction
- Vary the angle slightly (some more, some less)
- Keep eyes open

**Looking Right** (~150 images):
- Turn head to the right (30-45 degrees)
- Eyes should follow head direction
- Vary the angle slightly
- Keep eyes open

**Looking Down** (~150 images):
- Tilt head down 30-45 degrees
- Look down at lap area
- Simulate looking at phone
- Eyes open but looking down

**Eyes Closed** (~100 images):
- Close eyes completely
- Face forward
- Vary head position slightly
- Include gentle blinks

**Sleeping** (~100 images):
- Close eyes
- Tilt head slightly (left, right, or down)
- Relaxed facial muscles
- Simulate drowsy posture

#### Option B: Upload Images

If you have existing images or want to use multiple people:

1. Click **"Upload"** for each class
2. Select multiple images
3. Ensure images are diverse (lighting, angles, people)

#### Pro Tips for Data Collection:

✅ **DO:**
- Use good lighting (but vary it)
- Include different people if possible
- Vary distance from camera slightly
- Include different backgrounds
- Wear different clothes/accessories
- Include sunglasses if you'll wear them while driving
- Test in similar lighting to where you'll use it (car interior)

❌ **DON'T:**
- Use only one lighting condition
- Have other people in frame
- Include extreme angles
- Use blurry images
- Have inconsistent class definitions

### Step 4: Balance Your Dataset

Aim for these image counts:

| Class | Recommended Images | Minimum |
|-------|-------------------|---------|
| Focused | 250-300 | 150 |
| Looking Left | 150-200 | 100 |
| Looking Right | 150-200 | 100 |
| Looking Down | 150-200 | 100 |
| Eyes Closed | 100-150 | 75 |
| Sleeping | 100-150 | 75 |

**Total: 900-1200 images** (600 minimum)

### Step 5: Train the Model

1. Click **"Train Model"** button
2. **Advanced Settings** (optional):
   - Epochs: 50 (default) - increase to 100 for better accuracy
   - Batch size: 16 (default)
   - Learning rate: 0.001 (default)
3. Wait for training (usually 5-10 minutes)
4. Watch the accuracy metrics

**Target Accuracy**: Aim for >90% per class

### Step 6: Test Your Model

Teachable Machine provides a preview:

1. Test each class live with your webcam
2. Verify predictions are accurate
3. Look for misclassifications
4. If accuracy is low (<80%), add more training images

### Step 7: Export Model

1. Click **"Export Model"**
2. Select **"TensorFlow Lite"** tab
3. Choose **"Floating point"** (more accurate) or **"Quantized"** (smaller, faster)
4. Click **"Download my model"**
5. Extract the ZIP file
6. Find `model.tflite`

### Step 8: Add to Android Project

```bash
# Copy model.tflite to:
YourProject/app/src/main/assets/model.tflite
```

---

## 📊 Improving Model Accuracy

### If "Focused" is confused with other classes:

**Solution**: Add more focused images with slight variations
- Looking straight ahead at various angles
- Different facial expressions
- Vary eye gaze slightly (still forward, but not perfectly centered)

### If "Looking Left" and "Looking Right" are confused:

**Solution**: 
- Make head turns more pronounced (45 degrees)
- Ensure eyes follow head direction
- Add more images at boundary angles

### If "Eyes Closed" and "Sleeping" are confused:

**Solution**:
- Sleeping should include tilted head
- Eyes Closed should be face-forward
- Add more distinct posture differences

### If confidence is low for all classes:

**Solution**:
- Add 100 more images per class
- Improve lighting consistency
- Remove blurry images
- Ensure backgrounds are consistent

---

## 🔬 Advanced Training Techniques

### Data Augmentation in Teachable Machine

Teachable Machine automatically applies:
- Random rotations (±15 degrees)
- Random brightness adjustments
- Random horizontal flips
- Random zooms

You don't need to manually augment images!

### Multi-Person Training

To make the model work for different drivers:

1. Collect data from 3-5 different people
2. Include diverse:
   - Genders
   - Ages
   - Ethnicities
   - Face shapes
   - With/without glasses
   - With/without facial hair

### Environment-Specific Training

If using in a car:

1. Take a laptop to your parked car
2. Collect training images in actual car interior
3. Include various times of day:
   - Morning (bright)
   - Afternoon (neutral)
   - Evening (sunset glare)
   - Night (low light)

---

## 🧪 Testing Your Model

### Before Deployment:

Create a test checklist:

- [ ] Test all 6 classes show correct predictions
- [ ] Confidence >70% for typical examples
- [ ] No frequent misclassifications
- [ ] Works in different lighting
- [ ] Works with glasses (if applicable)
- [ ] Works with hat/headwear (if applicable)

### In the App:

Monitor these metrics:
- Inference time should be <100ms
- Confidence should average >75%
- False positives should be rare (<5%)

---

## 📝 Model Specifications

Your exported model will have:

```
Input Shape: [1, 224, 224, 3]
- 1: Batch size
- 224x224: Image dimensions (Teachable Machine default)
- 3: RGB channels

Output Shape: [1, 6]
- 1: Batch size  
- 6: Number of classes (probabilities)

Format: TensorFlow Lite FlatBuffer
Size: ~5-10 MB (floating point), ~2-3 MB (quantized)
```

---

## 🐛 Troubleshooting Training Issues

### Issue: Training stuck at low accuracy

**Solutions**:
- Add more training images (aim for 200+ per class)
- Remove inconsistent images
- Ensure clear class boundaries
- Increase epochs to 100

### Issue: One class always has low accuracy

**Solutions**:
- Double the training images for that class
- Make the class more distinct
- Check for mislabeled images
- Review class definition clarity

### Issue: Model is too large

**Solutions**:
- Use quantized export instead of floating point
- Trade-off: ~3% accuracy loss for 50% size reduction

---

## 📚 Alternative Training Methods

### TensorFlow Lite Model Maker

For advanced users who want more control:

```python
# Example using TFLite Model Maker
import tensorflow as tf
from tflite_model_maker import image_classifier
from tflite_model_maker.image_classifier import DataLoader

# Load data
data = DataLoader.from_folder('training_data/')
train_data, test_data = data.split(0.8)

# Create model
model = image_classifier.create(train_data, 
    model_spec='mobilenet_v2',
    epochs=50,
    validation_data=test_data)

# Evaluate
loss, accuracy = model.evaluate(test_data)

# Export
model.export(export_dir='.')
```

### Transfer Learning with MobileNet

Use pre-trained MobileNetV2 for better accuracy with less data.

---

## ✅ Final Checklist

Before deploying your model:

- [ ] Model file is named `model.tflite`
- [ ] File size is reasonable (<10MB)
- [ ] Tested on device (not just Teachable Machine)
- [ ] Accuracy >85% on all classes
- [ ] Inference time <100ms
- [ ] Works in target environment (car)
- [ ] Documented any special considerations
- [ ] Created backup of training data

---

## 🎯 Performance Benchmarks

**Good Model**:
- Overall accuracy: >85%
- Per-class accuracy: >80%
- Inference time: 30-70ms
- Model size: 5-8MB

**Excellent Model**:
- Overall accuracy: >92%
- Per-class accuracy: >88%
- Inference time: 20-50ms
- Model size: 3-5MB (quantized)

---

## 📞 Need Help?

Common resources:
- [Teachable Machine Documentation](https://teachablemachine.withgoogle.com/train)
- [TensorFlow Lite Guide](https://www.tensorflow.org/lite/guide)
- [Image Classification Tutorial](https://www.tensorflow.org/lite/models/image_classification/overview)

---

**💡 Pro Tip**: Start with a quick model (50 images per class) to test your app, then improve it iteratively with more data!

Good luck with your training! 🚀




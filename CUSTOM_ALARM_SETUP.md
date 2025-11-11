# 🔊 Custom MP3 Alarm Setup Guide

## ✅ Code Updated for Custom MP3 Alarm!

Your Driver Monitoring System now uses **your custom MP3 file** instead of the default system beep!

---

## 📁 Where to Place Your MP3 File

### Step-by-Step:

1. **Locate the raw folder**:
   ```
   app/src/main/res/raw/
   ```
   ✅ This folder has been created for you!

2. **Add your MP3 file**:
   - Take your alarm MP3 file
   - Rename it to: `alarm.mp3`
   - Copy it to: `app/src/main/res/raw/alarm.mp3`

3. **File Requirements**:
   - ✅ **Format**: MP3
   - ✅ **Name**: `alarm.mp3` (lowercase, no spaces)
   - ✅ **Duration**: 2-5 seconds recommended
   - ✅ **Size**: Keep under 500KB for best performance
   - ✅ **Bitrate**: 128-320 kbps recommended

---

## 🎵 File Naming Rules

### ✅ VALID Names:
```
alarm.mp3
alert_sound.mp3
warning_beep.mp3
siren123.mp3
```

### ❌ INVALID Names:
```
Alarm Sound.mp3     ❌ No spaces
Alert-Sound.mp3     ❌ No hyphens  
ALARM.MP3           ❌ Must be lowercase
My Alarm (1).mp3    ❌ No special characters
```

**Rule**: Only lowercase letters, numbers, and underscores (_)

---

## 🔧 Setup Instructions

### Method 1: Using Provided Name (Recommended)

1. **Rename your MP3** to `alarm.mp3`

2. **Copy to folder**:
   ```
   app/src/main/res/raw/alarm.mp3
   ```

3. **Sync & Build**:
   - Click "Sync Project with Gradle Files" (🐘)
   - Build → Rebuild Project
   - Run the app

### Method 2: Using Your Own Name

If you want to keep your original filename:

1. **Copy your file** to `app/src/main/res/raw/`
   - Example: `my_siren.mp3`

2. **Update MainActivity.kt** (line 124):
   ```kotlin
   // Change from:
   mediaPlayer = MediaPlayer.create(this, R.raw.alarm)
   
   // To (use your filename without .mp3):
   mediaPlayer = MediaPlayer.create(this, R.raw.my_siren)
   ```

3. **Sync & Build**

---

## 🎯 How It Works

### Alert System Flow:

```
Driver in warning state for 10 seconds
           ↓
    🔊 Play alarm.mp3
           ↓
    📳 Vibrate phone
           ↓
    💬 Show toast notification
           ↓
    Wait for MP3 to finish
           ↓
    Repeat alarm again
           ↓
    (Continues until driver focused)
```

### Audio Settings:

```kotlin
✅ Stream Type: ALARM (plays even on silent)
✅ Volume: 100% (maximum)
✅ Priority: High (overrides other sounds)
✅ Repeating: Automatic based on MP3 duration
```

---

## 📱 Testing Your Custom Alarm

### Test Procedure:

1. **Add your alarm.mp3 file**
2. **Rebuild project**
3. **Run app**
4. **Start monitoring**
5. **Trigger alert**:
   ```
   - Look down for 10+ seconds
   - Expected: Your custom MP3 plays!
   - Expected: Phone vibrates
   - Expected: Toast shows "ALERT!"
   ```
6. **Return to focused**:
   ```
   - Look at camera
   - Expected: Alarm stops immediately
   ```

---

## 🔍 Verify File is Loaded

Check Android Studio Logcat:

```bash
adb logcat | grep MainActivity
```

### Success Message:
```
🔔 Alert system initialized with custom MP3
```

### Error Message:
```
❌ Failed to initialize alert system: [error details]
Make sure alarm.mp3 is in app/src/main/res/raw/ folder
```

---

## 🎛️ Customization Options

### Change Alarm Volume

```kotlin
// In initializeAlertSystem() method
mediaPlayer?.setVolume(1.0f, 1.0f)  // Full volume

// Options:
// 0.5f = 50% volume
// 0.7f = 70% volume  
// 1.0f = 100% volume (maximum)
```

### Change Repeat Behavior

The alarm automatically repeats based on MP3 duration:

```kotlin
// In startRepeatingAlert() method
val repeatDelay = try {
    mediaPlayer?.duration?.toLong() ?: 2000L
} catch (e: Exception) {
    2000L  // Default 2 seconds if duration not available
}

// To force a specific repeat interval:
val repeatDelay = 3000L  // Always 3 seconds
```

### Use Different Audio Stream

```kotlin
// In initializeAlertSystem()
setAudioAttributes(
    AudioAttributes.Builder()
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .setUsage(AudioAttributes.USAGE_ALARM)  // Current: ALARM
        .build()
)

// Other options:
// USAGE_NOTIFICATION_RINGTONE - Like a phone call
// USAGE_NOTIFICATION - Like a notification
// USAGE_MEDIA - Like music (respects volume)
```

---

## 📂 Folder Structure

After adding your MP3:

```
app/
├── src/
│   └── main/
│       ├── assets/
│       │   └── model_dms.tflite  ✅
│       ├── res/
│       │   ├── raw/
│       │   │   ├── alarm.mp3  ⬅️ YOUR MP3 HERE!
│       │   │   └── README_ALARM.txt
│       │   ├── layout/
│       │   └── values/
│       └── java/
```

---

## 🎵 Recommended Alarm Sounds

### Characteristics of Good Alarm:

✅ **Duration**: 2-5 seconds
- Too short: May not be noticed
- Too long: Annoying and wastes battery

✅ **Frequency**: Mid to high frequency
- Easier to hear in noisy car environment

✅ **Pattern**: Progressive or pulsing
- Grabs attention better than constant tone

✅ **Volume Level**: Normalized/consistent
- Prevents sudden loud spikes

### Example Alarm Types:

1. **Beep-Beep-Beep**: Classic alert (2-3 seconds)
2. **Rising Siren**: Escalating urgency (3-4 seconds)
3. **Alarm Clock Sound**: Familiar wake-up sound (2-3 seconds)
4. **Car Horn**: Attention-grabbing (1-2 seconds)
5. **Emergency Siren**: Critical alert (3-5 seconds)

---

## 🐛 Troubleshooting

### Issue: "Failed to initialize alert system"

**Possible Causes:**
1. File not in correct folder
2. File name incorrect
3. File format not MP3
4. File corrupted

**Solutions:**
```bash
# Check file exists
ls app/src/main/res/raw/

# Verify it shows:
alarm.mp3

# If not, copy your file there and rebuild
```

### Issue: No sound plays during alert

**Solutions:**
1. Check phone volume (alarm volume, not media)
2. Verify file is valid MP3
3. Check logcat for errors
4. Try different MP3 file
5. Verify file size < 500KB

### Issue: Sound plays but cuts off

**Possible Causes:**
- MP3 encoding issue
- File too large
- Memory issue

**Solutions:**
1. Re-encode MP3 at lower bitrate (128 kbps)
2. Reduce file size
3. Shorten duration to 2-3 seconds

### Issue: Build error "R.raw.alarm cannot be resolved"

**Solutions:**
1. Ensure file is named exactly: `alarm.mp3`
2. Sync Gradle: File → Sync Project with Gradle Files
3. Clean build: Build → Clean Project
4. Rebuild: Build → Rebuild Project

---

## 🔄 Code Changes Summary

### Files Modified:

1. ✅ **MainActivity.kt**
   - Replaced `ToneGenerator` with `MediaPlayer`
   - Added custom MP3 loading
   - Updated audio attributes for ALARM stream
   - Automatic repeat based on MP3 duration
   - Proper resource management

### Key Changes:

```kotlin
// Before (System beep):
toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 100)
toneGenerator?.startTone(TONE_CDMA_EMERGENCY_RINGBACK, 500)

// After (Custom MP3):
mediaPlayer = MediaPlayer.create(this, R.raw.alarm)
mediaPlayer?.start()
```

---

## 📊 Performance Impact

| Aspect | System Beep | Custom MP3 |
|--------|------------|-----------|
| **File Size** | 0 KB | ~100-500 KB |
| **Memory Usage** | Minimal | Low (~1-2 MB) |
| **CPU Usage** | Very Low | Low |
| **Quality** | Basic | High Quality |
| **Customization** | None | Full Control |
| **Battery Impact** | Minimal | Low |

**Result**: Minimal performance impact with much better user experience!

---

## 🎯 Quick Checklist

Before running:
- [ ] MP3 file added to `app/src/main/res/raw/`
- [ ] File named `alarm.mp3` (lowercase)
- [ ] File is valid MP3 format
- [ ] File size under 500KB
- [ ] Project synced with Gradle
- [ ] Project rebuilt
- [ ] No build errors

After running:
- [ ] Check logs for "Alert system initialized with custom MP3"
- [ ] Test 10-second alert trigger
- [ ] Verify custom sound plays
- [ ] Verify vibration works
- [ ] Verify alert stops when focused

---

## 💡 Pro Tips

1. **Test in Safe Environment**: Try alarm in parked car first
2. **Adjust Volume**: Make sure alarm volume is comfortable
3. **Short Duration**: 2-3 seconds is optimal
4. **Clear Audio**: Use high-quality recording
5. **Backup File**: Keep original MP3 file safe

---

## 📚 Additional Resources

### Convert Audio to MP3:
- Online: [cloudconvert.com](https://cloudconvert.com/wav-to-mp3)
- Desktop: Audacity (free)

### Find Alarm Sounds:
- [freesound.org](https://freesound.org/)
- [zapsplat.com](https://www.zapsplat.com/)
- Record your own!

### Optimize MP3:
- Bitrate: 128 kbps (good balance)
- Sample Rate: 44.1 kHz
- Channels: Mono (saves space)
- Format: Constant Bit Rate (CBR)

---

## 🎉 Summary

Your Driver Monitoring System now features:

✅ **Custom MP3 alarm** (your choice!)
✅ **High-quality audio** (no more beeps!)
✅ **Automatic repetition** (based on MP3 length)
✅ **Alarm volume stream** (plays even on silent)
✅ **Full control** (customize as needed)
✅ **Easy to update** (just replace the file)
✅ **Professional sound** (production-ready)

---

**🔊 Ready to Use Your Custom Alarm!**

Just add your `alarm.mp3` file and rebuild! 🎵🚗



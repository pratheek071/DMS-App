# 🚨 Auto-Call Emergency Feature - Complete Guide

## 📋 Overview

The Driver Monitoring System now includes an **automatic emergency call feature** that triggers when the driver is in a critical state for an extended period.

---

## 🎯 How It Works

### Timeline:

```
0s          10s                    20s
|-----------|----------------------|
  Normal      🔔 Alarm Starts       📞 Auto-Call Triggered
                                      ⛔ Monitoring STOPS
```

1. **0-10 seconds**: Driver state monitored (no alerts)
2. **10 seconds**: Alarm beeps + vibration starts (if in warning/danger state)
3. **20 seconds**: **Emergency call triggered automatically** + monitoring stops

### Critical States (Trigger Auto-Call):
- 🛌 **Sleeping**
- ⬇️ **Looking Down**

### Warning States (Trigger Alarm Only):
- ⬅️ Looking Left
- ➡️ Looking Right

---

## ⚙️ Setup Instructions

### Step 1: Configure Emergency Contact

1. Open the app
2. Tap the **⚙️ Settings** button (top-right corner)
3. Enter **Emergency Phone Number** (e.g., +1234567890 or 9876543210)
4. Configure **Auto-Call Settings**:
   - Enable/Disable Auto-Call (toggle)
   - Set call threshold (default: 20 seconds, range: 15-60 seconds)
5. Tap **💾 Save Settings**

### Step 2: Grant Permissions

The app requires two permissions:

1. **📷 Camera Permission**: For driver monitoring (required)
2. **📞 Phone Permission**: For auto-call feature (required)

**How to Grant:**
- App will automatically request permissions on first launch
- If denied, go to: Settings → Apps → DMS01 → Permissions
- Enable both Camera and Phone permissions

---

## 🎛️ Settings Page Features

### Emergency Contact Number
- Format: International (+1234567890) or local (9876543210)
- Validation: Must be 10-15 digits
- Test feature: "📞 Test Call" button (shows number but doesn't actually call)

### Auto-Call Settings
- **Enable/Disable**: Turn auto-call feature on/off
- **Call Threshold**: Customize when call triggers (15-60 seconds)
- **Default**: 20 seconds after alarm starts (30s total from danger state)

### Buttons:
- **💾 Save Settings**: Save and return to main screen
- **📞 Test Call**: Preview the number that would be called
- **🔄 Clear Settings**: Reset all settings to default

---

## 📱 How Auto-Call Works

### When Driver is in Critical State (Sleeping/Looking Down):

**After 10 seconds:**
```
🔔 Alarm sound plays (custom MP3)
📳 Phone vibrates
⚠️ Toast: "ALERT: Driver [state] for 10 seconds!"
```

**After 20 seconds (or custom threshold):**
```
🚨 Emergency alert
⛔ Monitoring STOPS automatically
📞 Auto-call to emergency number
💬 Toast: "EMERGENCY CALL! Driver [state] for 20s"
📱 Phone dialer opens with emergency number
```

### What Happens During Auto-Call:

1. ✅ Monitoring stops immediately
2. ✅ Alarm sound stops
3. ✅ Phone dialer opens with emergency number
4. ✅ Call is initiated automatically
5. ✅ Toast notification shows which number is being called

---

## 🔐 Permissions & Privacy

### Phone Permission (CALL_PHONE)

**Why needed?**
- To automatically dial emergency number without user interaction

**Privacy:**
- Only calls the number YOU configure in settings
- Only triggers in critical situations (20+ seconds of danger)
- Can be disabled anytime in settings
- Phone number stored locally on device only

**Alternative:**
- If you don't grant phone permission, the app will still:
  - ✅ Monitor driver
  - ✅ Play alarm at 10 seconds
  - ❌ Cannot auto-call (will show warning message)

---

## 🛡️ Safety Features

### Multiple Safeguards:

1. **State Validation**: Only calls for critical states (Sleeping, Looking Down)
2. **Time Threshold**: Requires sustained danger (20+ seconds)
3. **One-Time Call**: Only calls once per monitoring session
4. **User Control**: Can enable/disable in settings
5. **Phone Validation**: Checks for valid phone number format
6. **Permission Check**: Verifies phone permission before calling

### What Doesn't Trigger Auto-Call:

- ❌ Looking Left/Right (warning only, no call)
- ❌ Brief glances down (< 20 seconds)
- ❌ Normal focused driving
- ❌ When monitoring is stopped
- ❌ When auto-call is disabled in settings

---

## 📲 Testing the Feature

### Safe Testing (Without Actual Call):

1. Go to Settings
2. Enter a test number (your own phone or a dummy number)
3. Click "📞 Test Call" button
4. **Result**: Shows which number would be called (doesn't actually call)

### Full System Test (Will Make Real Call):

⚠️ **WARNING**: This will make an actual phone call!

1. Enter your own phone number in settings
2. Enable auto-call
3. Start monitoring
4. Simulate "Looking Down" for 20+ seconds:
   - Point camera at something other than a face
   - Wait 10 seconds → alarm starts
   - Wait 10 more seconds → auto-call triggers
5. **Result**: Your phone will receive a call from itself

### Production Use:

1. Enter the vehicle owner's/fleet manager's phone number
2. Keep auto-call enabled
3. Start monitoring normally
4. If driver is in danger for 20+ seconds → owner receives automatic call

---

## 🎨 UI Changes

### Main Screen:

**New Element:**
- ⚙️ **Settings Button** (floating, top-right corner)
  - Opens emergency contact settings
  - Always accessible (even during monitoring)

**Existing Elements:**
- 📹 Camera preview (front-facing)
- 📊 Status card (shows current state, confidence, inference time)
- ▶️ Start Monitoring button
- ⏹️ Stop Monitoring button

### Settings Screen:

**New Screen:**
- 📞 Emergency contact configuration
- ⚙️ Auto-call settings
- ℹ️ How-it-works guide
- 💾 Save/test/clear buttons

---

## 🔧 Troubleshooting

### Auto-Call Not Working?

**Check these:**

1. **Phone Permission**
   - Settings → Apps → DMS01 → Permissions → Phone: ✅ Allowed

2. **Emergency Number Configured**
   - Open Settings in app
   - Verify phone number is saved
   - Format: +1234567890 or 9876543210

3. **Auto-Call Enabled**
   - Settings → "Enable Auto-Call" toggle: ✅ ON

4. **Critical State**
   - Only "Sleeping" and "Looking Down" trigger calls
   - "Looking Left/Right" only trigger alarms

5. **Time Threshold**
   - Must be in critical state for 20+ seconds (or custom threshold)
   - Check Settings → "Call After (seconds)"

6. **Still Monitoring**
   - Auto-call only works while monitoring is active
   - If monitoring stops before 20s, no call

### Alarm Works But No Call?

**This is expected if:**
- ✅ Alarm at 10s: Works for ALL warning states
- ❌ Call at 20s: Only for CRITICAL states (Sleeping, Looking Down)

**Example:**
```
Looking Left → 10s alarm ✅ → 20s no call ❌ (not critical)
Sleeping → 10s alarm ✅ → 20s auto-call ✅ (critical!)
```

### Testing Issues?

**"Test Call" button doesn't call:**
- ✅ **This is correct!** Test button only shows the number
- 📝 It's a preview feature, not actual calling
- 🧪 For real test, see "Full System Test" above

---

## 📊 Technical Details

### Architecture:

```
MainActivity
├── State Tracking (currentState, stateStartTime)
├── Alert System (10s threshold)
└── Emergency Call System (20s threshold)
    ├── triggerEmergencyCall()
    ├── makeEmergencyCall()
    └── SettingsActivity.getEmergencyPhone()

SettingsActivity
├── SharedPreferences Storage
├── Phone Validation
└── Settings UI
```

### State Flow:

```
Driver State Change
    ↓
checkAlertConditions()
    ↓
if (duration >= 10s) → triggerAlert() → Alarm + Vibration
    ↓
if (duration >= 20s AND critical state)
    ↓
triggerEmergencyCall()
    ↓
    ├── Stop Monitoring
    ├── Check Settings
    ├── Verify Permission
    └── makeEmergencyCall()
        ↓
    Intent.ACTION_CALL → Phone Dialer
```

### Data Storage:

**SharedPreferences** (local only):
- `emergency_phone`: String (phone number)
- `auto_call_enabled`: Boolean (default: true)
- `call_threshold_seconds`: Int (default: 20)

---

## 🚀 Best Practices

### For Fleet Managers:

1. **Pre-configure** emergency numbers before deploying
2. **Test** the system with your own number first
3. **Train** drivers on the alarm system (10s warning)
4. **Monitor** call logs to analyze driver behavior
5. **Set appropriate threshold** (20s recommended for most cases)

### For Drivers:

1. **Understand** the 10s warning → 20s call timeline
2. **Respond** to alarms immediately
3. **Don't cover** the camera or face away for extended periods
4. **Report** any false positives/negatives

### For Developers:

1. **Test** with various phone number formats
2. **Handle** permission denial gracefully
3. **Log** all auto-call events for debugging
4. **Monitor** battery impact
5. **Consider** adding SMS fallback if call fails

---

## 📝 Summary

| Feature | Status | Threshold | Action |
|---------|--------|-----------|--------|
| Driver Monitoring | ✅ Always On | N/A | Real-time detection |
| Alarm | ✅ All Warning States | 10 seconds | Sound + Vibration |
| Auto-Call | ⚙️ Configurable | 20 seconds | Call + Stop |
| Settings | ✅ Available | N/A | Configure & Test |

---

## 🆘 Emergency Contacts

For issues or questions:
- Check logs: `logcat | grep MainActivity`
- Review settings: App → Settings → Emergency Settings
- Test permissions: Settings → Apps → DMS01 → Permissions

---

**🎉 You're all set! The auto-call feature will help keep drivers safe by alerting owners to critical situations automatically.**



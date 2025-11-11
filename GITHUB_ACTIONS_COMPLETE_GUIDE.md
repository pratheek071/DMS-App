# 🚀 **GitHub Actions - Complete Setup Guide**

## ✅ **What You Get With GitHub Actions**

```
╔═══════════════════════════════════════════════════════════════════════╗
║                    GITHUB ACTIONS BENEFITS                            ║
╚═══════════════════════════════════════════════════════════════════════╝

✅ FREE Mac in the cloud (builds iOS)
✅ FREE Linux for Android builds
✅ 2000 minutes/month FREE (enough for ~200 builds)
✅ Automatic builds on every push
✅ Download APK/Framework anytime
✅ NO Mac computer needed
✅ Works forever (FREE tier)
✅ Professional CI/CD setup
```

---

## 📋 **Prerequisites**

Before starting, you need:
- [ ] GitHub account (free at github.com)
- [ ] Git installed on Windows
- [ ] Your DMS01 project

---

## 🎯 **Step-by-Step Setup**

### **STEP 1: Create GitHub Account** (5 minutes)

```
1. Go to: https://github.com
2. Click "Sign up"
3. Enter email, password, username
4. Verify email
5. Complete setup

✅ Free account is perfect! No payment needed.
```

---

### **STEP 2: Create Repository** (2 minutes)

```
On GitHub Website:

1. Click "+" in top right → "New repository"
2. Fill in:
   ┌─────────────────────────────────────────┐
   │ Repository name: DMS01                  │
   │ Description: Driver Monitoring System   │
   │ Private ✓ (or Public - your choice)    │
   │ Don't add README/gitignore/license      │
   └─────────────────────────────────────────┘
3. Click "Create repository"

✅ You'll see a page with commands - ignore for now!
```

---

### **STEP 3: Install Git** (if not installed)

**Check if Git is installed:**
```powershell
git --version
```

**If not installed:**
```
1. Download: https://git-scm.com/download/win
2. Run installer
3. Click "Next" through all options (defaults are fine)
4. Finish installation
5. Close and reopen PowerShell/Terminal
```

---

### **STEP 4: Push Code to GitHub** (5 minutes)

**Open PowerShell in your project folder:**

```powershell
# Navigate to project
cd "C:\Users\PratheekRaj(G10XIND)\AndroidStudioProjects\DMS01"

# Initialize Git (if not already done)
git init

# Add all files
git add .

# Commit files
git commit -m "Initial commit - Driver Monitoring System"

# Add GitHub remote
# ⚠️ REPLACE with your actual GitHub username and repo name!
git remote add origin https://github.com/YOUR_USERNAME/DMS01.git

# Push to GitHub
git branch -M main
git push -u origin main
```

**If you get authentication error:**

GitHub now requires Personal Access Token instead of password!

**Create Token:**
```
1. GitHub → Click your profile (top right) → Settings
2. Scroll down → Developer settings
3. Personal access tokens → Tokens (classic)
4. Generate new token (classic)
5. Note: "DMS01 access"
6. Select scopes:
   ✅ repo (all)
   ✅ workflow
7. Generate token
8. COPY THE TOKEN! (You won't see it again)

When git asks for password, PASTE THIS TOKEN!
```

---

### **STEP 5: Verify Upload** (1 minute)

```
1. Go to: https://github.com/YOUR_USERNAME/DMS01
2. You should see all your files!
3. Check:
   ✅ app/ folder
   ✅ shared/ folder
   ✅ iosApp/ folder
   ✅ .github/workflows/ folder (with workflow files)

If you see all these ✅ SUCCESS!
```

---

### **STEP 6: Enable GitHub Actions** (1 minute)

```
1. In your repository → Click "Actions" tab
2. If it says "Workflows found":
   ✅ GitHub Actions is ready!
3. If it says "Get started with Actions":
   Click "I understand my workflows, enable them"

✅ Actions enabled!
```

---

### **STEP 7: Run Your First Build** (2 minutes)

```
In GitHub:

1. Click "Actions" tab
2. Left side: Click "🚀 Build All Platforms"
3. Right side: Click "Run workflow" button
4. Select branch: main
5. Click green "Run workflow" button

✅ Build started! You'll see it in progress!
```

---

## 📊 **Understanding the Workflow**

### **What Happens When You Push Code:**

```
You push code
     │
     ├──> GitHub detects push
     │
     ├──> Starts Linux runner
     │    ├─> Downloads your code
     │    ├─> Installs Java
     │    ├─> Runs: ./gradlew assembleDebug
     │    └─> Uploads app-debug.apk
     │
     ├──> Starts Mac runner (in parallel!)
     │    ├─> Downloads your code
     │    ├─> Installs Java
     │    ├─> Runs: ./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
     │    └─> Uploads shared.framework
     │
     └──> ✅ Both builds complete!
          └─> Download from "Artifacts" section
```

---

## 📥 **How to Download Your Apps**

### **After Build Completes:**

```
1. Go to your repository on GitHub
2. Click "Actions" tab
3. You'll see list of workflow runs
4. Click on the latest run (green ✓ checkmark)
5. Scroll down to "Artifacts" section
6. You'll see:
   
   ┌─────────────────────────────────────────┐
   │ Artifacts                               │
   ├─────────────────────────────────────────┤
   │ 📱 android-debug-apk (5.2 MB)          │
   │    ↓ Download                           │
   │                                         │
   │ 🍎 ios-framework (2.1 MB)              │
   │    ↓ Download                           │
   └─────────────────────────────────────────┘

7. Click "Download" on each one
8. Extract ZIP files
9. Share!
```

---

## 🎯 **Three Workflows Explained**

### **Workflow 1: Build All Platforms** (Recommended)
```yaml
File: .github/workflows/build-all-platforms.yml
Runs on: Push/PR to main branch
Builds: Android + iOS
Time: ~10-15 minutes
Best for: Regular development
```

### **Workflow 2: Build Android Only** (Fast)
```yaml
File: .github/workflows/build-android.yml
Runs on: Manual trigger only
Builds: Android only
Time: ~3-5 minutes
Best for: Quick Android testing
```

### **Workflow 3: Build iOS Only**
```yaml
File: .github/workflows/build-ios.yml
Runs on: Manual trigger only
Builds: iOS framework only
Time: ~5-7 minutes
Best for: iOS framework updates
```

---

## 🎮 **How to Use Each Workflow**

### **Automatic Builds (Workflow 1):**
```
Just push code!

git add .
git commit -m "Update feature"
git push

→ Build starts automatically
→ Check Actions tab to see progress
```

### **Manual Builds (Workflows 2 & 3):**
```
1. GitHub → Actions tab
2. Left sidebar → Select workflow
   - "📱 Build Android Only" or
   - "🍎 Build iOS Only"
3. Click "Run workflow" button
4. Select branch: main
5. Click green "Run workflow"
```

---

## 📱 **Sharing Your Apps**

### **Share Android APK:**
```
1. Download: android-debug-apk.zip
2. Extract: app-debug.apk
3. Upload to:
   - Google Drive
   - WhatsApp
   - Dropbox
   - Email
4. Send link to friends!

Friends:
1. Enable "Unknown Sources"
2. Install APK
3. Done!
```

### **Share iOS Framework:**
```
1. Download: ios-framework.zip
2. Extract: shared.framework
3. On Mac:
   - Open Xcode project
   - Add framework
   - Build iOS app
4. Share via TestFlight

Friends:
1. Install TestFlight app
2. Open invite link
3. Install app
4. Done!
```

---

## 🔄 **Daily Workflow**

### **Your Development Cycle:**

```
┌─────────────────────────────────────────┐
│ 1. Code on Windows                      │
│    Edit MainActivity.kt, etc.           │
└────────────────┬────────────────────────┘
                 │
┌────────────────▼────────────────────────┐
│ 2. Commit Changes                       │
│    git add .                            │
│    git commit -m "Add feature"          │
│    git push                             │
└────────────────┬────────────────────────┘
                 │
┌────────────────▼────────────────────────┐
│ 3. GitHub Actions Builds Automatically  │
│    - Android APK                        │
│    - iOS Framework                      │
│    (in parallel, ~10 min)               │
└────────────────┬────────────────────────┘
                 │
┌────────────────▼────────────────────────┐
│ 4. Download Artifacts                   │
│    - app-debug.apk (Android)            │
│    - shared.framework (iOS)             │
└────────────────┬────────────────────────┘
                 │
┌────────────────▼────────────────────────┐
│ 5. Share with Friends!                  │
│    - Android: Direct APK install        │
│    - iOS: Build on Mac → TestFlight     │
└─────────────────────────────────────────┘

✅ No manual building needed!
✅ Always have latest APK ready!
✅ FREE forever!
```

---

## 💡 **Pro Tips**

### **Tip 1: Check Build Status**
```
In GitHub:
- Green ✓ = Build successful
- Yellow ○ = Build in progress
- Red ✗ = Build failed

Click on run to see logs!
```

### **Tip 2: Build Faster**
```
Only need Android?
Use "Build Android Only" workflow
→ Saves time (3 min vs 10 min)
```

### **Tip 3: Artifact Retention**
```
Artifacts are kept for 30 days
Download within 30 days or they're deleted
(You can always rebuild by rerunning workflow!)
```

### **Tip 4: Email Notifications**
```
GitHub will email you:
✅ When build succeeds
❌ When build fails

Check your email!
```

### **Tip 5: Badge in README**
```
Add build status badge to show off!

[![Build](https://github.com/YOUR_USERNAME/DMS01/actions/workflows/build-all-platforms.yml/badge.svg)](https://github.com/YOUR_USERNAME/DMS01/actions)
```

---

## 🐛 **Troubleshooting**

### **Problem: Build Failed ❌**

```
1. Click on failed run
2. Click on failed job (red ✗)
3. Expand steps to see error
4. Common issues:

   Error: "Permission denied"
   Fix: Run locally: chmod +x gradlew
        git add gradlew
        git commit -m "Fix gradlew permissions"
        git push

   Error: "Could not find or load main class"
   Fix: Check app/build.gradle.kts syntax

   Error: "Task ':shared:linkDebugFrameworkIosSimulatorArm64' not found"
   Fix: Check shared/build.gradle.kts exists
```

### **Problem: Can't Push to GitHub**

```
Error: "Authentication failed"
Solution: Use Personal Access Token (see Step 4)

Error: "Remote origin already exists"
Solution: 
  git remote remove origin
  git remote add origin https://github.com/YOUR_USERNAME/DMS01.git
  git push -u origin main
```

### **Problem: No Artifacts**

```
If build succeeds but no artifacts:
1. Check workflow ran to completion
2. Scroll to very bottom of run page
3. Look for "Artifacts" section
4. If still not there, check workflow file has upload-artifact steps
```

---

## 📊 **Free Tier Limits**

```
╔═══════════════════════════════════════════════════════════════════════╗
║                    GITHUB ACTIONS FREE TIER                           ║
╚═══════════════════════════════════════════════════════════════════════╝

✅ 2000 minutes/month (FREE public repos)
✅ 2000 minutes/month (FREE private repos)
✅ Unlimited storage for artifacts (30 days retention)
✅ Linux runners: 1x multiplier
✅ Mac runners: 10x multiplier (counts as 10 minutes)

Example:
├─ Android build (Linux): 3 minutes = 3 minutes used
├─ iOS build (Mac): 5 minutes = 50 minutes used
└─ Total: 53 minutes per full build

2000 minutes ÷ 53 = ~37 full builds/month FREE!

More than enough for your project! 🎉
```

---

## 🎉 **Success Checklist**

After setup, you should have:

- [ ] GitHub account created
- [ ] Repository created
- [ ] Code pushed to GitHub
- [ ] .github/workflows/ folder with 3 workflow files
- [ ] Actions tab showing workflows
- [ ] First build completed successfully
- [ ] Downloaded artifacts (APK + Framework)
- [ ] Shared Android APK with friends

**All checked? ✅ YOU'RE A PRO!** 🏆

---

## 🚀 **Next Steps**

### **Now You Can:**

```
✅ Code on Windows
✅ Push to GitHub
✅ GitHub builds automatically
✅ Download APK anytime
✅ Share with friends
✅ Update app easily (just push!)
✅ Never need Mac for iOS framework
✅ Professional CI/CD setup

Perfect workflow! 🎉
```

### **Advanced (Optional):**

```
□ Add release workflow
□ Auto-increment version numbers
□ Sign APK automatically
□ Deploy to Google Play
□ Create TestFlight builds
□ Add automated tests
□ Multi-environment builds
```

---

## 📚 **Quick Reference Commands**

### **Daily Commands:**
```bash
# Check status
git status

# Add changes
git add .

# Commit
git commit -m "Your message"

# Push (triggers build)
git push

# View logs
git log --oneline

# Create branch
git checkout -b feature-name

# Switch branch
git checkout main
```

### **Useful Git Commands:**
```bash
# See what changed
git diff

# Undo last commit (keep changes)
git reset --soft HEAD~1

# Discard local changes
git checkout .

# Update from GitHub
git pull

# View remote URL
git remote -v
```

---

## 🎯 **Summary**

```
╔═══════════════════════════════════════════════════════════════════════╗
║                    WHAT YOU ACHIEVED                                  ║
╚═══════════════════════════════════════════════════════════════════════╝

✅ Free Mac in the cloud for iOS builds
✅ Automatic Android APK builds
✅ Automatic iOS framework builds
✅ No Mac computer needed
✅ Professional CI/CD pipeline
✅ Can share apps anytime
✅ Version controlled code
✅ Collaborative development ready

Total Cost: $0 (FREE forever!)
Setup Time: 20 minutes
Value: Priceless! 🏆
```

---

## 📞 **Need Help?**

### **GitHub Actions Not Working?**
```
1. Check workflow syntax (YAML indentation)
2. Look at run logs in Actions tab
3. Ensure gradlew has execute permissions
4. Verify Java version (should be 17)
```

### **Can't Access GitHub?**
```
1. Check internet connection
2. Verify GitHub is up: githubstatus.com
3. Try different browser
```

### **Build Taking Too Long?**
```
Normal times:
- Android: 3-5 minutes
- iOS: 5-7 minutes
- Both: 10-15 minutes

If longer than 20 min, check logs for issues.
```

---

## 🎊 **CONGRATULATIONS!**

```
╔═══════════════════════════════════════════════════════════════════════╗
║                                                                       ║
║            🎉 GITHUB ACTIONS SETUP COMPLETE! 🎉                       ║
║                                                                       ║
║  You now have:                                                        ║
║  ✅ Free Mac builds (iOS framework)                                  ║
║  ✅ Free Linux builds (Android APK)                                  ║
║  ✅ Automatic CI/CD pipeline                                         ║
║  ✅ Professional development workflow                                ║
║                                                                       ║
║  Push code → GitHub builds → Download → Share!                       ║
║                                                                       ║
║            🏆 YOU'RE A PRO DEVELOPER NOW! 🏆                          ║
║                                                                       ║
╚═══════════════════════════════════════════════════════════════════════╝
```

---

**Version:** 1.0  
**Created:** November 2025  
**Status:** ✅ Complete  
**Cost:** FREE Forever  
**Builds:** Unlimited (within 2000 min/month)

**🚀 Happy Building! 🚀**



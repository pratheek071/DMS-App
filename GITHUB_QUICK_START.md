# ⚡ **GITHUB ACTIONS - 5 MINUTE QUICK START**

## 🎯 **Just Copy & Paste These Commands!**

---

## ✅ **STEP 1: Create GitHub Account** (if you don't have one)

```
Go to: https://github.com
Click: Sign up
```

---

## ✅ **STEP 2: Create Repository**

```
On GitHub:
1. Click "+" → New repository
2. Name: DMS01
3. Private ✓
4. Create repository

✅ Leave the page open!
```

---

## ✅ **STEP 3: Get Your GitHub URL**

```
Your repository URL will be:
https://github.com/YOUR_USERNAME/DMS01.git

Example:
https://github.com/johndoe/DMS01.git

Copy this URL!
```

---

## ✅ **STEP 4: Run These Commands in PowerShell**

**Open PowerShell and paste ONE BY ONE:**

```powershell
# 1. Navigate to your project
cd "C:\Users\PratheekRaj(G10XIND)\AndroidStudioProjects\DMS01"

# 2. Initialize Git
git init

# 3. Add all files
git add .

# 4. Commit files
git commit -m "Initial commit with GitHub Actions"

# 5. Add your GitHub repository
# ⚠️ REPLACE YOUR_USERNAME with your actual username!
git remote add origin https://github.com/YOUR_USERNAME/DMS01.git

# 6. Push to GitHub
git branch -M main
git push -u origin main
```

**When it asks for credentials:**
- Username: `your_github_username`
- Password: Use **Personal Access Token** (see below)

---

## 🔑 **Create Personal Access Token** (First time only)

```
GitHub needs a token instead of password:

1. GitHub → Your profile picture → Settings
2. Scroll to bottom → Developer settings
3. Personal access tokens → Tokens (classic)
4. Generate new token (classic)
5. Name: "DMS01"
6. Check boxes:
   ✅ repo (all)
   ✅ workflow
7. Generate token
8. COPY THE TOKEN!

When git asks for password, paste this token!

✅ Save token somewhere safe (you'll need it again)
```

---

## ✅ **STEP 5: Verify Upload**

```
Go to: https://github.com/YOUR_USERNAME/DMS01

You should see:
✅ app/ folder
✅ shared/ folder
✅ iosApp/ folder
✅ .github/ folder

If you see all ✅ SUCCESS!
```

---

## ✅ **STEP 6: Run First Build**

```
On GitHub:

1. Click "Actions" tab
2. Click "I understand my workflows, enable them" (if shown)
3. Left side: Click "🚀 Build All Platforms"
4. Right side: Click "Run workflow"
5. Click green "Run workflow" button

✅ Build started! Wait ~10 minutes...
```

---

## 📥 **STEP 7: Download Your Apps**

```
After build completes (green ✓):

1. Click on the workflow run
2. Scroll to "Artifacts" at bottom
3. Download:
   📱 android-debug-apk
   🍎 ios-framework
4. Extract ZIP files
5. Share with friends!

✅ Done!
```

---

## 🎉 **That's It!**

```
From now on:

1. Make changes in code
2. Run:
   git add .
   git commit -m "Update"
   git push

3. GitHub builds automatically!
4. Download from Actions tab

✅ FREE builds forever!
✅ No Mac needed!
✅ Automatic CI/CD!
```

---

## 🐛 **Common Issues**

### **Issue: "Permission denied"**
```bash
# Run this once:
git config --global user.email "your_email@example.com"
git config --global user.name "Your Name"
```

### **Issue: "Remote origin already exists"**
```bash
git remote remove origin
git remote add origin https://github.com/YOUR_USERNAME/DMS01.git
git push -u origin main
```

### **Issue: "Authentication failed"**
```
Use Personal Access Token, not your GitHub password!
See "Create Personal Access Token" above.
```

---

## 📊 **What You Get**

```
✅ Android APK built automatically
✅ iOS Framework built automatically
✅ 2000 free minutes/month
✅ ~37 full builds/month FREE
✅ No Mac needed
✅ Professional CI/CD
✅ Download anytime

Total Cost: $0
Total Time: 5 minutes setup
Value: Priceless! 🏆
```

---

## 🎯 **Next Build**

```powershell
# Make any changes to your code
# Then run:

git add .
git commit -m "Your changes"
git push

# ✅ GitHub builds automatically!
# ✅ Download from Actions tab!
```

---

## 📚 **Full Guide**

For detailed explanation, see:
**GITHUB_ACTIONS_COMPLETE_GUIDE.md**

---

## ✅ **Checklist**

- [ ] GitHub account created
- [ ] Repository created  
- [ ] Personal access token created
- [ ] Code pushed to GitHub
- [ ] Actions enabled
- [ ] First build running
- [ ] Artifacts downloaded

**All checked? 🎉 YOU'RE DONE!**

---

**🚀 Happy Building!**

**FREE Mac builds forever! No Mac computer needed!** 🍎



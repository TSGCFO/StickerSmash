# AI Assistant - Complete Setup Instructions

## 🎯 **Choose Your Setup Path**

---

## 🏆 **OPTION 1: Android Studio (RECOMMENDED - Easiest)**

### **Why This is Best:**
- ✅ Everything automated (SDK, Gradle, dependencies)
- ✅ Full IDE with debugging, code completion, refactoring
- ✅ Built-in emulator
- ✅ Visual UI designer
- ✅ One-click build and run
- ✅ Handles all complexity for you

### **Time Required:** 30-45 minutes (mostly automated downloads)

### **Steps:**

#### **1. Download Android Studio (5 minutes)**
```
1. Visit: https://developer.android.com/studio
2. Click: "Download Android Studio"
3. Accept terms and conditions
4. Download starts: android-studio-2025.1.4.8-windows.exe (~1.2 GB)
5. Wait for download to complete
```

#### **2. Install Android Studio (10 minutes)**
```
1. Double-click downloaded installer
2. Click "Next" through welcome screen
3. Choose components (keep all defaults):
   ✅ Android Studio
   ✅ Android Virtual Device
4. Choose install location:
   Default: C:\Program Files\Android\Android Studio
   (or choose custom location)
5. Click "Install"
6. Wait for installation (~5-7 minutes)
7. Click "Finish" (don't launch yet if unchecked)
```

#### **3. First Launch Configuration (15 minutes)**
```
1. Launch Android Studio
2. "Import Android Studio Settings?" → Do not import settings
3. Click OK
4. Android Studio Setup Wizard appears
5. Choose "Standard" installation type
6. Select UI theme (Darcula or Light)
7. Verify Settings screen shows:
   ✅ Android SDK Location: C:\Users\Hassan\AppData\Local\Android\Sdk
   ✅ Android SDK Platform 35 (API 35)
   ✅ Android SDK Build-Tools 35.0.0
   ✅ Performance: Intel HAXM or Windows Hypervisor Platform
   ✅ Android Virtual Device
8. Click "Finish"
9. Wait for downloads (~10-15 minutes):
   - Downloading Android SDK...
   - Downloading Android SDK Platform 35...
   - Downloading Android Emulator...
   - Installing components...
10. Click "Finish" when complete
```

#### **4. Open Project (5 minutes)**
```
1. Android Studio welcome screen → "Open"
2. Navigate to: C:\Users\Hassan\Projects\StickerSmash
3. Click "OK"
4. Trust project → Click "Trust Project"
5. Gradle sync starts automatically:
   - Downloading Gradle 8.9... (if not cached)
   - Downloading dependencies...
   - Building project...
6. Watch progress in bottom status bar
7. Wait for "Gradle sync finished" message (~5-10 minutes first time)
```

#### **5. Configure SDK (if needed)**
```
If Gradle sync fails with SDK errors:

1. File → Project Structure (Ctrl+Alt+Shift+S)
2. SDK Location tab:
   - Android SDK location: Should auto-populate
   - If empty, set to: C:\Users\Hassan\AppData\Local\Android\Sdk
3. Modules tab → App:
   - Compile SDK Version: 35
   - Build Tools Version: 35.0.0
4. Click "Apply" → "OK"
5. File → Sync Project with Gradle Files
```

#### **6. Create Emulator (5 minutes)**
```
1. Tools → Device Manager (or AVD Manager)
2. Click "Create Device"
3. Select hardware:
   - Recommended: Pixel 8 Pro
   - Or any device with API 26+
4. Click "Next"
5. Select system image:
   - Release Name: Android 15.0 (API 35)
   - ABI: x86_64
   - Click "Download" if not downloaded
6. Click "Next"
7. Configure AVD:
   - Name: Pixel_8_Pro_API_35
   - Startup orientation: Portrait
   - Enable Device Frame: Yes
8. Click "Finish"
```

#### **7. Run the App! (2 minutes)**
```
1. Click green "Run" button (▶) in toolbar
   - Or press: Shift+F10
2. Select device:
   - Choose your created emulator
   - Or select connected physical device
3. Click "OK"
4. Wait for build:
   - Building APK...
   - Installing on emulator/device...
   - Launching app...
5. App opens → Navigate to Settings → Enter API key → Save
6. Return to Chat → Start chatting with GPT-5!
```

**🎉 DONE! App is running!**

---

## 💻 **OPTION 2: Command-Line Build (ADVANCED)**

### **Why Choose This:**
- ⚠️ No IDE bloat
- ⚠️ Faster builds (if you know what you're doing)
- ⚠️ Good for CI/CD or headless servers
- ⚠️ **Much more complex setup**

### **Requirements:**
- Android SDK Command-Line Tools
- Manual dependency management
- Terminal/shell expertise

### **Steps:**

#### **1. Install Android SDK Command-Line Tools**
```bash
# Download from:
https://developer.android.com/studio#command-line-tools-only

# Extract to:
C:\Users\Hassan\Android\Sdk\cmdline-tools\latest

# Add to PATH:
set PATH=%PATH%;C:\Users\Hassan\Android\Sdk\cmdline-tools\latest\bin
set PATH=%PATH%;C:\Users\Hassan\Android\Sdk\platform-tools

# Install required components:
sdkmanager "platform-tools" "platforms;android-35" "platforms;android-26" "build-tools;35.0.0"
sdkmanager --licenses  # Accept all licenses
```

#### **2. Create local.properties**
```bash
cd C:\Users\Hassan\Projects\StickerSmash

# Create file with SDK path:
echo sdk.dir=C:\\Users\\Hassan\\Android\\Sdk > local.properties
```

#### **3. Download Gradle Wrapper**
```bash
# Download Gradle distribution:
curl -L https://services.gradle.org/distributions/gradle-8.9-all.zip -o gradle.zip

# Extract gradle-wrapper.jar manually or let Gradle bootstrap:
# (Complex - not recommended)
```

#### **4. Build Project**
```bash
# Build debug APK:
./gradlew assembleDebug

# Output:
# app/build/outputs/apk/debug/app-debug.apk

# Install on device:
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Launch app:
adb shell am start -n com.ai.assistant/.presentation.MainActivity
```

**⚠️ This path is MUCH harder. Only for experts.**

---

## 🐳 **OPTIONAL: Qdrant Setup**

For semantic memory feature (AI recalls relevant past conversations).

### **Using Docker:**

```bash
# 1. Ensure Docker Desktop is running
# Check system tray → Docker icon should be green

# 2. Pull Qdrant image:
docker pull qdrant/qdrant

# 3. Run Qdrant container:
docker run -d \
  --name qdrant \
  -p 6333:6333 \
  -p 6334:6334 \
  -v qdrant_storage:/qdrant/storage \
  qdrant/qdrant

# 4. Verify running:
docker ps | grep qdrant

# 5. Test API:
curl http://localhost:6333/collections

# 6. View dashboard:
# Open browser: http://localhost:6333/dashboard
```

### **Configure in App:**
```
1. Open app
2. Settings screen
3. Qdrant URL: http://localhost:6333 (for Windows host)
4. For emulator: http://10.0.2.2:6333
5. Save settings
```

---

## ✅ **VERIFICATION CHECKLIST**

Run these commands to verify your environment:

```bash
# ✅ Java installed and correct version
java -version
# Expected: openjdk version "17" or higher

# ✅ Android Studio installed
# Check: C:\Program Files\Android\Android Studio\bin\studio64.exe exists

# ✅ Android SDK installed
dir "%LOCALAPPDATA%\Android\Sdk"
# Should show folders: build-tools, platforms, platform-tools, etc.

# ✅ ADB accessible
adb version
# Expected: Android Debug Bridge version...

# ✅ Gradle wrapper ready
./gradlew --version
# Should download Gradle 8.9 and show version

# ✅ Docker running (optional)
docker ps
# Should show running containers

# ✅ Qdrant accessible (optional)
curl http://localhost:6333/collections
# Should return: {"result":{"collections":[]},"status":"ok","time":...}
```

---

## 🎓 **TROUBLESHOOTING**

### **Problem: "Android Studio won't start"**
**Solution:**
```
1. Check Java version: java -version (need JDK 17+)
2. Reinstall Android Studio
3. Check system requirements (4GB RAM minimum, 8GB recommended)
```

### **Problem: "Gradle sync failed"**
**Solution:**
```
1. File → Invalidate Caches → Invalidate and Restart
2. Check internet connection
3. File → Project Structure → Verify SDK path
4. Build → Clean Project
5. File → Sync Project with Gradle Files
```

### **Problem: "SDK not found"**
**Solution:**
```
1. File → Settings → Android SDK
2. Click "Edit" next to SDK Location
3. Let Android Studio download SDK components
4. Or manually set path to existing SDK
```

### **Problem: "Can't find ADB"**
**Solution:**
```
1. Ensure Android SDK Platform-Tools installed
2. Add to PATH:
   %LOCALAPPDATA%\Android\Sdk\platform-tools
3. Restart terminal
4. Test: adb version
```

### **Problem: "Emulator won't start"**
**Solution:**
```
1. Enable virtualization in BIOS (Intel VT-x or AMD-V)
2. Windows: Enable Hyper-V or install HAXM
3. Tools → Device Manager → Create new emulator
4. Use x86_64 system image (faster than ARM)
```

### **Problem: "Build fails with dependency errors"**
**Solution:**
```
1. Check internet connection
2. Clear Gradle cache:
   - Close Android Studio
   - Delete: C:\Users\Hassan\.gradle\caches
   - Reopen and sync
3. Build → Clean Project → Rebuild Project
```

---

## 🎯 **ESTIMATED SETUP TIMES**

### **With Android Studio (Recommended):**
- Download Android Studio: 5 minutes
- Install Android Studio: 10 minutes
- First launch setup: 15 minutes
- Open project + Gradle sync: 10 minutes
- Create emulator: 5 minutes
- **Total: 45 minutes**

### **Command-Line Build (Advanced):**
- Install SDK tools: 20 minutes
- Configure environment: 15 minutes
- Download dependencies: 15 minutes
- First build: 10 minutes
- **Total: 60 minutes + more complexity**

---

## 💡 **RECOMMENDATIONS**

1. **Install Android Studio** - Makes everything easier
2. **Use emulator** - Faster testing than physical device
3. **Set up Qdrant** - Enables semantic memory (amazing feature!)
4. **Get OpenAI API key** - Ready before running app
5. **Allocate 1-2 hours** - For comfortable, unhurried setup

---

## 📚 **ADDITIONAL RESOURCES**

- **Android Studio Guide:** https://developer.android.com/studio/install
- **SDK Manager Guide:** https://developer.android.com/studio/intro/update#sdk-manager
- **Emulator Guide:** https://developer.android.com/studio/run/emulator
- **Gradle Wrapper Docs:** https://docs.gradle.org/current/userguide/gradle_wrapper.html
- **Qdrant Quickstart:** https://qdrant.tech/documentation/quick-start/

---

**Status:** Environment check complete
**Recommendation:** Install Android Studio for easiest setup
**Ready to build:** After Android Studio installation

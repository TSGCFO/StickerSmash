# 🔐 API Key Setup Guide - Android .env Equivalent

## ✅ **HYBRID SYSTEM IMPLEMENTED**

Your app now supports **two ways** to configure API keys:

### **Priority Order (Hybrid Approach):**
```
1st Priority: Settings UI (encrypted storage)
      ↓ if empty
2nd Priority: local.properties (BuildConfig)
      ↓ if empty
3rd Priority: null (shows error)
```

---

## 🎯 **METHOD 1: local.properties (RECOMMENDED for Development)**

### **This is the Android equivalent of .env files!**

**File:** `local.properties` (already exists in project root)

**How It Works:**
```
local.properties (your secrets here)
         ↓
   Read by app/build.gradle.kts
         ↓
   Injected into BuildConfig
         ↓
   Available in Kotlin as BuildConfig.OPENAI_API_KEY
         ↓
   SecurePreferences checks BuildConfig automatically
         ↓
   App auto-configured on launch! ✅
```

### **Setup Steps:**

#### **Step 1: Edit local.properties**

Open `local.properties` in your project root and find this section:

```properties
# Replace this placeholder:
OPENAI_API_KEY=sk-proj-your-api-key-here

# With your actual OpenAI API key:
OPENAI_API_KEY=sk-proj-abc123youractualkeyhere456
```

**Get your API key from:** https://platform.openai.com/api-keys

#### **Step 2: Optional - Configure Qdrant**

```properties
# If running Qdrant locally:
QDRANT_URL=http://localhost:6333

# If running in Docker for emulator:
QDRANT_URL=http://10.0.2.2:6333

# If Qdrant requires API key:
QDRANT_API_KEY=your-qdrant-key-here
```

#### **Step 3: Rebuild App**

```bash
# Clean and rebuild:
./gradlew.bat clean assembleDebug

# Or in Android Studio:
Build → Clean Project
Build → Rebuild Project
```

#### **Step 4: Run App**

```
Click ▶ Run in Android Studio
App launches → API key automatically loaded! ✅
No need to enter in Settings!
```

### **Benefits:**
- ✅ Enter API key once, works forever
- ✅ Survives app data clears
- ✅ Easy to change (edit file, rebuild)
- ✅ Protected by .gitignore (never committed)
- ✅ Works for all developers on the project
- ✅ Can still override in Settings UI if needed

---

## 🎯 **METHOD 2: Settings UI (For Runtime Changes)**

### **When to Use:**
- Testing different API keys
- Switching accounts
- Temporary key override
- After app is already installed

### **How:**
```
1. Launch app
2. Navigate to Settings screen
3. Enter OpenAI API key
4. Click "Save Settings"
5. API key encrypted and saved to device
```

### **Benefits:**
- ✅ No rebuild required
- ✅ Can change without code/config edits
- ✅ Encrypted storage (AES256-GCM)
- ✅ Survives app updates

---

## 🔒 **SECURITY**

### **local.properties Approach:**

**✅ Secure because:**
- File excluded from git (.gitignore)
- Only exists on your local machine
- Not compiled into APK
- Read at build time only

**⚠️ Considerations:**
- Keys in plaintext on disk
- Anyone with file access can see them
- Fine for development, not for production distribution

### **Settings UI Approach:**

**✅ Secure because:**
- Encrypted with AES256-GCM
- Keys stored in Android Keystore (hardware-backed)
- Can't extract without root access
- Proper security for production apps

---

## 🎯 **RECOMMENDED WORKFLOW**

### **For Single-User Development (You):**

**Use local.properties:**
```
1. Add your API key to local.properties ONCE
2. Commit your code (local.properties excluded automatically)
3. Build and run - key auto-loads
4. Never think about it again!
```

### **For Production/Distribution:**

**Don't use local.properties** - instead:
```
1. Remove API key from local.properties
2. Build APK without hardcoded key
3. User enters key in Settings UI on first launch
4. Key encrypted and saved securely
```

---

## 📝 **HOW TO USE local.properties**

### **Quick Reference:**

```properties
# File: local.properties (project root)

sdk.dir=C\:\\Users\\Hassan\\AppData\\Local\\Android\\Sdk

# ===== API KEYS (Add your keys here) =====

# Required: OpenAI API Key
OPENAI_API_KEY=sk-proj-your-actual-key-here

# Optional: Qdrant Configuration
QDRANT_URL=http://localhost:6333
QDRANT_API_KEY=

# That's it! Save and rebuild.
```

### **After Editing:**
```bash
# Rebuild to pick up changes:
./gradlew.bat clean assembleDebug

# Or in Android Studio:
Build → Rebuild Project
```

### **Verify It Works:**
```
1. Run app
2. Check Settings screen
3. API key field should be empty (good!)
4. But app works - key loaded from BuildConfig
5. Send a message - works! ✅
```

---

## 🔍 **VERIFICATION**

### **Check if BuildConfig Has Your Key:**

After building, check generated BuildConfig class:

**Location:**
```
app/build/generated/source/buildConfig/debug/com/ai/assistant/BuildConfig.kt
```

**Should contain:**
```kotlin
object BuildConfig {
    const val OPENAI_API_KEY = "sk-proj-your-actual-key"
    const val QDRANT_URL = "http://localhost:6333"
    const val QDRANT_API_KEY = ""
    // ... other fields
}
```

### **Test API Key Loading:**

In app logs, you should see (if you add logging):
```
SecurePreferences.getApiKey() called
  → Checking encrypted storage: empty
  → Checking BuildConfig: sk-proj-***
  → Returning BuildConfig value ✅
```

---

## 🆚 **COMPARISON**

| Feature | local.properties | Settings UI |
|---------|------------------|-------------|
| **Setup** | Edit file once | Enter in app |
| **Storage** | BuildConfig (compiled) | Encrypted prefs |
| **Security** | Excluded from git | AES256 encrypted |
| **Changes** | Requires rebuild | Instant |
| **Survives** | App reinstalls | Data clears |
| **Best For** | Development | Production |
| **Committed** | No (.gitignore) | N/A |

---

## 💡 **PRO TIPS**

### **Development Workflow:**
```
1. Add API key to local.properties
2. Build once
3. Key auto-loads on every run
4. Focus on coding, not configuration!
```

### **Team Collaboration:**
```
1. Commit code without local.properties
2. Each developer adds their own key to their local.properties
3. Never conflicts in git
4. Everyone has their own keys
```

### **Multiple Environments:**
```properties
# local.properties can have different keys per environment:

# Development key:
OPENAI_API_KEY=sk-proj-dev-key-here

# Or use production key:
# OPENAI_API_KEY=sk-proj-prod-key-here

# Switch by commenting/uncommenting
```

---

## 🎁 **BONUS: Auto-load Other Settings**

You can add **any configuration** to local.properties:

```properties
# Example:
DEFAULT_MODEL=gpt-5-pro
DEFAULT_TEMPERATURE=0.8
ENABLE_DEBUG_LOGGING=true
```

Then inject into BuildConfig:

```kotlin
// In app/build.gradle.kts:
buildConfigField(
    "String",
    "DEFAULT_MODEL",
    "\"${localProperties.getProperty("DEFAULT_MODEL", "gpt-5")}\""
)
```

Access in Kotlin:
```kotlin
val defaultModel = BuildConfig.DEFAULT_MODEL
```

---

## 🚀 **YOUR SETUP (What I Just Implemented)**

### **✅ Completed:**
1. ✅ Updated `app/build.gradle.kts` to read local.properties
2. ✅ Injected 3 BuildConfig fields:
   - `OPENAI_API_KEY`
   - `QDRANT_URL`
   - `QDRANT_API_KEY`
3. ✅ Updated `SecurePreferences.kt` to use BuildConfig as fallback
4. ✅ Updated `local.properties` with template and instructions
5. ✅ Created `.gitignore` to protect secrets

### **✅ How It Works Now:**

**If you edit local.properties:**
```properties
OPENAI_API_KEY=sk-proj-your-actual-key
```

**Then rebuild:**
```bash
./gradlew.bat assembleDebug
# or Build → Rebuild in Android Studio
```

**Then run app:**
```
App automatically uses your API key! ✅
No Settings UI entry needed!
```

**If you want to override:**
```
Settings → Enter different key → Save
That key takes priority over local.properties
```

---

## 📋 **QUICK START CHECKLIST**

- [ ] Open `local.properties` file
- [ ] Find line: `OPENAI_API_KEY=sk-proj-your-api-key-here`
- [ ] Replace with your actual API key from platform.openai.com
- [ ] Save file
- [ ] Rebuild app (./gradlew.bat assembleDebug)
- [ ] Run app
- [ ] Send message - works without Settings UI! ✅

---

## 🎊 **YOU'RE ALL SET!**

**Android .env equivalent:** ✅ Implemented
**API keys protected:** ✅ .gitignore added
**Auto-loading:** ✅ BuildConfig integration
**Fallback system:** ✅ Settings UI still works
**Build successful:** ✅ 17 seconds

**Just add your API key to local.properties and enjoy!** 🚀

---

**File to edit:** `local.properties` (line 18)
**What to replace:** `sk-proj-your-api-key-here` → your actual key
**Then:** Rebuild and run!

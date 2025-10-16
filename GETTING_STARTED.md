# Getting Started with AI Assistant

## 🎯 **Quick Start Guide**

This guide will help you build and run the AI Assistant application in under 10 minutes.

---

## ✅ **Step 1: Prerequisites**

### **Required Tools:**
1. **Android Studio** (Hedgehog 2023.1.1 or later)
   - Download: https://developer.android.com/studio

2. **OpenAI API Key**
   - Sign up at https://platform.openai.com
   - Create API key at https://platform.openai.com/api-keys
   - Ensure you have access to GPT-5 models

3. **Android Device or Emulator**
   - Minimum: Android 8.0 (API 26)
   - Recommended: Android 13+ (API 33) for full features

### **Optional (for advanced features):**
4. **Docker** (for Qdrant vector database)
   ```bash
   docker run -p 6333:6333 qdrant/qdrant
   ```

---

## 📦 **Step 2: Project Setup**

### **1. Open Project in Android Studio**
```
1. Launch Android Studio
2. File → Open
3. Navigate to: C:\Users\Hassan\Projects\StickerSmash
4. Click OK
5. Wait for Gradle sync to complete (~2-5 minutes first time)
```

### **2. Resolve Dependencies**
If Gradle sync fails:
```
1. File → Invalidate Caches
2. Build → Clean Project
3. Build → Rebuild Project
```

### **3. Check Configuration**
Verify these files exist:
- ✅ `build.gradle.kts` (root)
- ✅ `app/build.gradle.kts`
- ✅ `gradle/libs.versions.toml`
- ✅ `settings.gradle.kts`

---

## 🔧 **Step 3: Configuration**

### **Option A: Configure via UI (Recommended)**

1. **Build and Run:**
   - Click green Play button in Android Studio
   - Select device/emulator
   - Wait for app to install and launch

2. **Configure Settings:**
   - App launches → Click **Settings** icon (top right)
   - Enter **OpenAI API Key**: `sk-...`
   - (Optional) Enter **Qdrant URL**: `http://10.0.2.2:6333` (for emulator) or `http://localhost:6333` (for device)
   - Select **Model**: gpt-5, gpt-5-mini, gpt-5-pro, gpt-5-codex, or gpt-5-nano
   - Adjust **Temperature**: 0.7 (default)
   - Click **Save Settings**

3. **Return to Chat:**
   - Click back arrow
   - Start chatting!

### **Option B: Pre-configure (Advanced)**

Edit `SecurePreferences` defaults or use ADB:
```bash
# Install app
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Configure via adb shell (requires root or debug mode)
# Not recommended - use UI instead
```

---

## 🎮 **Step 4: Using the App**

### **Basic Chat:**
```
1. Open app → Chat screen
2. Type: "Explain quantum computing in simple terms"
3. Press Send button
4. Watch response stream in real-time
```

### **Voice Input (Whisper):**
```
1. Tap Microphone button
2. Speak your message
3. Audio transcribed to text via Whisper
4. AI responds
```

### **Real-time Voice (gpt-realtime):**
```
1. Enable in Settings
2. Press and hold voice button
3. Have natural conversation
4. AI responds with voice
5. Interrupt anytime
```

### **View History:**
```
1. Tap History icon (top right)
2. Browse past conversations
3. Search by keywords
4. Tap conversation to resume
```

### **Export Conversation:**
```
1. History screen → Find conversation
2. Tap three-dot menu
3. Select Export
4. Choose format: JSON, TXT, or PDF
5. Share or save file
```

---

## 🐛 **Troubleshooting**

### **Build Errors:**

**Error:** `Unresolved reference: hilt`
**Fix:**
```
1. File → Sync Project with Gradle Files
2. Build → Clean Project
3. Build → Rebuild Project
```

**Error:** `Failed to resolve: com.aallam.openai:openai-client`
**Fix:**
```
Check internet connection
File → Invalidate Caches → Invalidate and Restart
```

**Error:** `Gradle sync failed`
**Fix:**
```
1. Check Java version: File → Project Structure → SDK Location
2. Ensure JDK 17 is installed
3. ./gradlew clean build (in terminal)
```

### **Runtime Errors:**

**Error:** "API key not configured"
**Fix:** Go to Settings → Enter API key → Save

**Error:** "Network error"
**Fix:**
- Check internet connection
- Check OpenAI API status: https://status.openai.com
- Verify API key is valid

**Error:** "Qdrant connection failed"
**Fix:**
- Check Qdrant is running: `docker ps`
- For emulator: Use `http://10.0.2.2:6333`
- For device: Ensure Qdrant accessible on network

### **Emulator Issues:**

**App crashes on voice input:**
```
Emulator → Extended Controls → Microphone → Enable virtual microphone
```

**Qdrant not accessible:**
```
Use 10.0.2.2 instead of localhost from emulator
Or use adb reverse:
adb reverse tcp:6333 tcp:6333
```

---

## 🧪 **Testing**

### **Manual Testing Checklist:**
- [ ] Chat with GPT-5 (streaming response works)
- [ ] Create multiple conversations
- [ ] Search conversation history
- [ ] Change model settings
- [ ] Adjust temperature slider
- [ ] Delete a conversation
- [ ] App works offline (view history)

### **Run Unit Tests:**
```bash
./gradlew test
```

### **Run UI Tests:**
```bash
./gradlew connectedAndroidTest
```

---

## 📊 **Performance Tips**

### **Optimize for Low-End Devices:**
1. Settings → Select **gpt-5-nano** (fastest model)
2. Reduce **Max Tokens** to 2048
3. Set **Context Length** to 10 (fewer messages in context)

### **Optimize for Quality:**
1. Settings → Select **gpt-5-pro** or **gpt-5-codex**
2. Increase **Temperature** to 0.9 (more creative)
3. Set **Reasoning Effort** to High
4. Set **Verbosity** to High (detailed answers)

### **Save Costs:**
1. Use **gpt-5-mini** or **gpt-5-nano** (cheaper)
2. Lower **Max Tokens**
3. Reduce **Context Length**

---

## 🔐 **Security Best Practices**

1. **Never commit API keys** to version control
2. **Use separate API keys** for development and "production"
3. **Monitor OpenAI usage** dashboard regularly
4. **Revoke compromised keys** immediately
5. **Enable spending limits** on OpenAI account

---

## 📚 **Next Steps**

### **After Basic Setup:**
1. ✅ Explore GPT-5 models (try gpt-5-pro for best quality)
2. ✅ Test streaming responses
3. ✅ Create multiple conversations
4. ✅ Test search functionality
5. ✅ Export a conversation

### **Advanced Features:**
1. 🔧 Set up Qdrant for semantic memory
2. 🎤 Test voice input with Whisper
3. 🔊 Test real-time voice with gpt-realtime
4. 🛠️ Configure MCP servers for tool integration
5. 📤 Test conversation export (JSON/TXT/PDF)

### **Customization:**
1. Modify system prompts for specialized behavior
2. Adjust memory settings for your workflow
3. Configure MCP servers for your tools
4. Customize UI theme colors

---

## 🆘 **Getting Help**

### **Common Questions:**

**Q: How do I get a GPT-5 API key?**
A: GPT-5 uses the same OpenAI API key. Get it from https://platform.openai.com/api-keys

**Q: Is Qdrant required?**
A: No. The app works without Qdrant. Semantic memory (similarity search) won't work, but basic chat and episodic memory work fine.

**Q: Can I use this on a real Android phone?**
A: Yes! Works on any Android 8.0+ device.

**Q: Does this work offline?**
A: Partially. You can browse conversation history offline, but chatting requires internet (OpenAI API).

**Q: How much does it cost to use?**
A: Depends on your OpenAI usage. GPT-5 pricing varies by model:
- gpt-5-nano: Cheapest
- gpt-5-mini: Low cost
- gpt-5: Standard
- gpt-5-pro: Premium
- gpt-5-codex: Specialized for code

Check https://openai.com/api/pricing/

---

## 🎓 **Learning Path**

### **For Android Developers:**
1. Study Clean Architecture pattern
2. Learn Jetpack Compose
3. Understand MVI state management
4. Explore Kotlin Coroutines and Flow

### **For AI Developers:**
1. Read OpenAI Responses API documentation
2. Experiment with GPT-5 parameters
3. Learn prompt engineering techniques
4. Explore Model Context Protocol (MCP)

### **For DevOps:**
1. Set up Qdrant in production
2. Configure MCP servers
3. Monitor API usage and costs
4. Implement backup strategies

---

## 📖 **Additional Resources**

- **README.md** - Project overview
- **IMPLEMENTATION_STATUS.md** - Detailed progress
- **FINAL_SUMMARY.md** - Architecture summary
- **Inline KDoc** - Code documentation

---

## ✨ **Success Checklist**

After following this guide, you should have:
- ✅ App running on device/emulator
- ✅ OpenAI API key configured
- ✅ Sent at least one message to GPT-5
- ✅ Received streaming response
- ✅ Created multiple conversations
- ✅ Browsed conversation history
- ✅ Adjusted settings (model, temperature, etc.)

**Congratulations! You're ready to use your AI productivity assistant!** 🎉

---

**Last Updated:** 2025-01-14
**Version:** 1.0.0

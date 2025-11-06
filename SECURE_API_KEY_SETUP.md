# 🔐 Secure API Key Setup Guide

## ✅ Best Practices for Storing API Keys

**NEVER commit API keys to Git!** This guide shows you the secure way to store your API keys.

---

## 🎯 Method 1: local.properties (Recommended for Development)

### Step 1: Create local.properties file

In your `AndroidApp` folder, create a file named `local.properties`:

```bash
cd "/Users/nandanp/Desktop/ar app/AndroidApp"
touch local.properties
```

### Step 2: Add your API key

Open `local.properties` and add:

```properties
# OpenAI API Key
OPENAI_API_KEY=sk-your-actual-api-key-here
```

### Step 3: Verify it's in .gitignore

The `local.properties` file is **already in .gitignore**, so it won't be committed to Git.

### ✅ Advantages:
- ✅ Not committed to Git
- ✅ Easy to use during development
- ✅ Works automatically with BuildConfig
- ✅ No code changes needed

---

## 🎯 Method 2: BuildConfig (Automatically Generated)

The `build.gradle` file is already configured to read from `local.properties` and put the key in `BuildConfig.OPENAI_API_KEY`.

**No additional setup needed!** Just add the key to `local.properties`.

---

## 🎯 Method 3: Environment Variables (Alternative)

### For Mac/Linux:

Add to your `~/.zshrc` or `~/.bash_profile`:

```bash
export OPENAI_API_KEY="sk-your-api-key-here"
```

Then reload:
```bash
source ~/.zshrc
```

### For Windows:

```cmd
setx OPENAI_API_KEY "sk-your-api-key-here"
```

Then restart your terminal/Android Studio.

---

## 📁 File Structure

```
AndroidApp/
├── local.properties          ← ADD YOUR API KEY HERE (not in Git)
├── local.properties.example  ← Example file (this is safe)
├── .gitignore               ← Already includes local.properties
└── app/
    └── build.gradle          ← Already configured
```

---

## 🔧 How It Works

1. **You create `local.properties`** with your API key
2. **Gradle reads it** during build
3. **BuildConfig.OPENAI_API_KEY** is created automatically
4. **ApiKeyManager** loads it securely
5. **AIQuestionGenerator** uses it for API calls

---

## ✅ Verification

### Check if API key is loaded:

The app will automatically:
- ✅ Use API if key is found
- ✅ Fallback to local generation if key is missing
- ✅ Log status (check Logcat for "ApiKeyManager" messages)

### Test without API key:
- Just don't create `local.properties`
- App will use local question generation
- Everything works perfectly!

---

## 🚨 Security Reminders

### ✅ DO:
- ✅ Use `local.properties` (already in .gitignore)
- ✅ Add `local.properties` to .gitignore if not already
- ✅ Use different keys for development/production
- ✅ Rotate keys periodically

### ❌ DON'T:
- ❌ **NEVER commit API keys to Git**
- ❌ **NEVER hardcode keys in source code**
- ❌ **NEVER share API keys in screenshots/emails**
- ❌ **NEVER commit `local.properties`**

---

## 📝 Quick Setup

### 1. Create the file:
```bash
cd "/Users/nandanp/Desktop/ar app/AndroidApp"
echo "OPENAI_API_KEY=sk-your-key-here" > local.properties
```

### 2. Replace with your actual key:
Open `local.properties` and replace `sk-your-key-here` with your real OpenAI API key.

### 3. Rebuild:
```bash
./gradlew clean assembleDebug
```

### 4. Done!
The app will now use your API key for enhanced question generation.

---

## 🔍 Check if it's working

### Look in Logcat for:
```
ApiKeyManager: API key loaded from local.properties
AIQuestionGenerator: Using OpenAI API for question generation
```

If you see:
```
ApiKeyManager: No API key found, using local question generation
```

Then the key wasn't found, and local generation is being used (which still works great!).

---

## 🎉 Summary

**Easiest Method:**
1. Create `AndroidApp/local.properties`
2. Add: `OPENAI_API_KEY=sk-your-actual-key`
3. Rebuild app
4. Done!

**The file is already in .gitignore, so it's safe!** ✅

---

## 📚 Get Your OpenAI API Key

1. Go to https://platform.openai.com/api-keys
2. Sign up or log in
3. Click "Create new secret key"
4. Copy the key (starts with `sk-`)
5. Paste it in `local.properties`

**Note:** You'll need to add payment method for OpenAI API usage.

---

## 🆓 Free Alternatives

If you don't want to use OpenAI API:
- ✅ Local generation works great (already implemented)
- ✅ No API key needed
- ✅ Works offline
- ✅ Generates relevant questions from any PDF

**The app works perfectly without an API key!** 🎉


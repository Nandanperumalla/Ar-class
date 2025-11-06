# 🤖 API Integration Guide for Enhanced Question Generation

## Overview

The PDF upload feature now supports **AI-powered question generation** that works for **ANY topic**, not just the 3 predefined ones. The system intelligently extracts content from PDFs and generates relevant questions.

---

## 🎯 Current Implementation

### 1. **Intelligent Local Generation** (No API Key Needed)
- Extracts key sentences from PDF
- Identifies important keywords and concepts
- Generates questions based on actual content
- Works for ANY topic automatically

### 2. **AI API Integration** (Optional - For Better Results)
- OpenAI GPT API support included
- Automatic fallback to local generation
- Can be configured easily

---

## 🔧 How It Works Now

### For ANY PDF Topic:

1. **Content Extraction:**
   - Extracts text from PDF
   - Identifies key sentences (30-200 characters)
   - Finds important keywords (frequent, meaningful words)

2. **Topic Detection:**
   - Automatically detects topic from content
   - Not limited to Solar System, Heart, or Atom
   - Works for any educational content

3. **Question Generation:**
   - Creates questions from actual PDF sentences
   - Uses extracted keywords for relevance
   - Generates 3-5 questions automatically

4. **Fallback System:**
   - If local generation fails, uses basic comprehension questions
   - Always generates at least 3 questions
   - Never fails to create a quiz

---

## 🚀 API Integration Setup (Optional)

### Option 1: OpenAI API (Recommended)

1. **Get API Key:**
   - Go to https://platform.openai.com/api-keys
   - Create an account and get your API key

2. **Update Code:**
   - Open `AIQuestionGenerator.kt`
   - Replace `YOUR_OPENAI_API_KEY_HERE` with your actual key
   - Or better: Store in Android Keystore (production)

3. **Enable API:**
   - Set `USE_FREE_API = false` in `AIQuestionGenerator.kt`
   - API will automatically be used

### Option 2: Free/Alternative APIs

You can integrate:
- **Google Cloud Vision API** - For image analysis in PDFs
- **Hugging Face API** - Free AI question generation
- **Custom API** - Your own question generation service

**Example for Custom API:**

```kotlin
private fun generateWithCustomAPI(text: String): List<QuizQuestion> {
    val apiUrl = "https://your-api.com/generate-questions"
    // Your API integration code here
}
```

---

## 📝 Current Features

### ✅ Works Automatically:
- **Any PDF topic** - Not limited to specific subjects
- **Intelligent extraction** - Finds relevant content
- **Dynamic questions** - Based on actual PDF text
- **No API key required** - Works out of the box
- **Fallback system** - Always generates questions

### ✅ With API (When Configured):
- **Higher quality** questions
- **Better comprehension** testing
- **More varied** question types
- **Context-aware** generation

---

## 🧪 Testing

### Test with Different PDFs:

1. **Science PDF:**
   - Upload any science textbook
   - Questions generated about scientific concepts

2. **History PDF:**
   - Upload history content
   - Questions about historical events, dates, facts

3. **Biology PDF:**
   - Upload biology textbook
   - Questions about body parts, processes, systems

4. **Math PDF:**
   - Upload math content
   - Questions about formulas, concepts, applications

5. **Literature PDF:**
   - Upload literary content
   - Questions about themes, characters, plots

**The system automatically adapts to the content!**

---

## 🔐 Security Best Practices

### For Production:

1. **Store API Keys Securely:**
   ```kotlin
   // Use Android Keystore
   val keyStore = KeyStore.getInstance("AndroidKeyStore")
   // Store API key securely
   ```

2. **Use Environment Variables:**
   - Don't hardcode API keys
   - Use BuildConfig for different environments

3. **API Key Rotation:**
   - Implement key rotation
   - Monitor API usage

---

## 📊 How Question Generation Works

### Local Generation Process:

1. **Sentence Extraction:**
   - Finds sentences 30-200 characters long
   - Filters out questions and commands
   - Selects top 10 most informative sentences

2. **Keyword Identification:**
   - Counts word frequency
   - Identifies important concepts (longer, frequent words)
   - Filters common words (the, is, are, etc.)

3. **Question Creation:**
   - For each sentence, creates a question
   - Extracts main concept
   - Generates answer options
   - Creates distractors

4. **Quality Control:**
   - Ensures minimum 3 questions
   - Validates question structure
   - Checks answer indices

---

## 🎨 Example Output

### Input PDF (Biology - Human Digestive System):
```
The human digestive system is a complex series of organs that work together to break down food. 
The process begins in the mouth where food is chewed and mixed with saliva. The stomach uses 
acids and enzymes to further break down food...
```

### Generated Questions:
1. "What is the human digestive system?"
2. "Where does digestion begin in the human body?"
3. "What does the stomach use to break down food?"
4. "How many organs are involved in the digestive process?"
5. "According to the text, what is the first step in digestion?"

**All questions are relevant to the actual PDF content!**

---

## ⚙️ Configuration

### Enable/Disable Features:

```kotlin
// In AIQuestionGenerator.kt

// Use AI API (true) or local generation only (false)
private const val USE_FREE_API = false

// Your OpenAI API key
private const val OPENAI_API_KEY = "sk-your-key-here"
```

---

## 📚 Supported Content Types

✅ **Text-based PDFs** - Full support  
✅ **Mixed content** - Text + Images (text extraction)  
✅ **Educational content** - Best results  
✅ **Science/Technical** - Excellent  
✅ **Literature** - Good  
✅ **History** - Good  
✅ **Mathematics** - Basic (formula extraction)  

---

## 🐛 Troubleshooting

### Questions Not Relevant:
- PDF may have poor text quality
- Try a different PDF
- Check if PDF is text-based (not scanned images)

### Not Enough Questions:
- System always generates at least 3
- If less, PDF content may be too short
- Try PDFs with more content

### API Not Working:
- Check API key is correct
- Verify internet connection
- System automatically falls back to local generation

---

## 🎉 Summary

**Current Status:**
- ✅ Works for ANY topic automatically
- ✅ No API key needed (works out of the box)
- ✅ Intelligent question generation
- ✅ API integration ready (optional)
- ✅ Always generates relevant questions

**The system is ready to use with any educational PDF!** 🚀


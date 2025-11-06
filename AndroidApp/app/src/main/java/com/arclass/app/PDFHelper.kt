package com.arclass.app

import android.content.Context
import android.net.Uri
import android.util.Log
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.InputStream

/**
 * Helper class for PDF reading and text extraction
 */
class PDFHelper(private val context: Context) {

    /**
     * Extract text from PDF file
     */
    fun extractTextFromPDF(uri: Uri, onComplete: (String) -> Unit, onError: (Exception) -> Unit) {
        var inputStream: InputStream? = null
        var document: PDDocument? = null
        
        try {
            // Open input stream from URI
            inputStream = context.contentResolver.openInputStream(uri)
            
            if (inputStream == null) {
                onError(Exception("Could not open PDF file. Please try selecting the file again."))
                return
            }

            Log.d("PDFHelper", "Loading PDF from URI: $uri")
            
            // Load PDF document
            document = PDDocument.load(inputStream)
            
            if (document.numberOfPages == 0) {
                document.close()
                onError(Exception("PDF file appears to be empty"))
                return
            }
            
            Log.d("PDFHelper", "PDF loaded: ${document.numberOfPages} pages")
            
            // Extract text using PDFTextStripper
            val stripper = PDFTextStripper()
            stripper.startPage = 1
            stripper.endPage = document.numberOfPages.coerceAtMost(10) // Limit to first 10 pages for performance
            
            val text = stripper.getText(document)
            
            Log.d("PDFHelper", "Text extracted: ${text.length} characters")
            
            // Close document and stream
            document.close()
            inputStream.close()
            document = null
            inputStream = null
            
            // Clean up text
            val cleanedText = text
                .replace("\r\n", " ")
                .replace("\n", " ")
                .replace(Regex("\\s+"), " ")
                .trim()
            
            if (cleanedText.isBlank() || cleanedText.length < 10) {
                onError(Exception("No readable text found in PDF. The PDF may contain only images."))
            } else {
                onComplete(cleanedText)
            }
        } catch (e: SecurityException) {
            Log.e("PDFHelper", "Permission error: ${e.message}", e)
            onError(Exception("Permission denied. Please grant file access permission."))
        } catch (e: java.io.IOException) {
            Log.e("PDFHelper", "IO error reading PDF: ${e.message}", e)
            onError(Exception("Error reading PDF file: ${e.localizedMessage ?: e.message}"))
        } catch (e: Exception) {
            Log.e("PDFHelper", "Error reading PDF: ${e.message}", e)
            onError(Exception("Error processing PDF: ${e.localizedMessage ?: e.message}"))
        } finally {
            // Ensure resources are closed
            try {
                document?.close()
            } catch (e: Exception) {
                Log.e("PDFHelper", "Error closing document: ${e.message}")
            }
            try {
                inputStream?.close()
            } catch (e: Exception) {
                Log.e("PDFHelper", "Error closing stream: ${e.message}")
            }
        }
    }

    /**
     * Generate quiz questions from PDF text for ANY topic
     * Uses intelligent content extraction to generate relevant questions
     */
    fun generateQuestionsFromContent(text: String, topic: String?): List<QuizQuestion> {
        val questions = mutableListOf<QuizQuestion>()
        val sentences = extractKeySentences(text)
        val keywords = extractImportantKeywords(text)
        
        // Generate questions based on extracted content
        questions.addAll(generateQuestionsFromSentences(sentences, keywords, text))
        
        // Ensure minimum 3 questions
        if (questions.size < 3) {
            questions.addAll(generateFallbackQuestions(text, topic))
        }
        
        return questions.take(5) // Return max 5 questions
    }

    /**
     * Generate quiz questions from PDF text (legacy method for backward compatibility)
     */
    fun generateQuizFromText(text: String, topicId: String): List<QuizQuestion> {
        return generateQuestionsFromContent(text, topicId)
    }

    /**
     * Extract key sentences from text that can be used for questions
     */
    private fun extractKeySentences(text: String): List<String> {
        val sentences = text.split(Regex("[.!?]+"))
            .map { it.trim() }
            .filter { it.length > 30 && it.length < 200 } // Good question length
            .filter { 
                // Filter out questions, commands, and very short sentences
                !it.endsWith("?") && 
                !it.startsWith("Click") && 
                !it.startsWith("See") &&
                it.split(" ").size >= 8 // At least 8 words
            }
            .take(10) // Take top 10 sentences
        
        return sentences
    }

    /**
     * Extract important keywords and concepts from text
     */
    private fun extractImportantKeywords(text: String): List<String> {
        val words = text.lowercase()
            .split(Regex("\\s+"))
            .filter { it.length > 4 } // Filter short words
            .filter { it !in listOf("that", "this", "with", "from", "their", "there", "these", "those") }
        
        // Count word frequency
        val wordCount = words.groupingBy { it }.eachCount()
        
        // Get most frequent words (likely important concepts)
        return wordCount.entries
            .sortedByDescending { it.value }
            .take(15)
            .map { it.key }
    }

    /**
     * Generate questions from extracted sentences and keywords
     */
    private fun generateQuestionsFromSentences(
        sentences: List<String>,
        keywords: List<String>,
        fullText: String
    ): List<QuizQuestion> {
        val questions = mutableListOf<QuizQuestion>()
        
        sentences.forEachIndexed { index, sentence ->
            if (index >= 5) return@forEachIndexed // Max 5 questions
            
            // Extract main concept from sentence
            val words = sentence.split(" ")
            val mainConcept = keywords.firstOrNull { 
                sentence.lowercase().contains(it) 
            } ?: words.find { it.length > 5 } ?: ""
            
            if (mainConcept.isNotEmpty()) {
                // Generate question based on sentence
                val questionText = when {
                    sentence.lowercase().contains("is") -> {
                        val subject = sentence.split(" is ").firstOrNull()?.take(50) ?: mainConcept
                        "What is $subject?"
                    }
                    sentence.lowercase().contains("are") -> {
                        val subject = sentence.split(" are ").firstOrNull()?.take(50) ?: mainConcept
                        "What are $subject?"
                    }
                    sentence.lowercase().contains("have") || sentence.lowercase().contains("has") -> {
                        val parts = sentence.split(Regex(" (have|has) "))
                        if (parts.size > 1) {
                            "How many ${parts[1].split(" ").take(3).joinToString(" ")}?"
                        } else {
                            "What does ${mainConcept.replaceFirstChar { char -> if (char.isLowerCase()) char.titlecase() else char.toString() }} refer to?"
                        }
                    }
                    else -> {
                        // Generic question
                        val concept = sentence.split(" ").take(8).joinToString(" ")
                        "According to the text, what is $concept?"
                    }
                }
                
                // Generate options based on sentence content
                val sentenceWords = sentence.split(" ")
                val correctAnswer = sentenceWords.take(6).joinToString(" ")
                
                // Generate better distractors from text context
                val allWords = if (fullText.isNotEmpty()) {
                    fullText.split(Regex("\\s+")).filter { word: String -> word.length > 3 }.distinct()
                } else {
                    emptyList()
                }
                val distractors = allWords.shuffled().take(3).map { word: String -> 
                    word.replaceFirstChar { char: Char -> 
                        if (char.isLowerCase()) char.titlecase() else char.toString() 
                    }
                }
                
                val options = listOf(
                    correctAnswer,
                    distractors.getOrNull(0) ?: "A related concept",
                    distractors.getOrNull(1) ?: "An alternative explanation",
                    distractors.getOrNull(2) ?: "A different perspective"
                ).shuffled()
                
                val correctIndex = options.indexOf(correctAnswer).takeIf { it >= 0 } ?: 0
                
                questions.add(
                    QuizQuestion(
                        question = questionText,
                        options = options,
                        answer = correctIndex
                    )
                )
            }
        }
        
        return questions
    }

    /**
     * Generate fallback questions when content extraction fails
     */
    private fun generateFallbackQuestions(text: String, topic: String?): List<QuizQuestion> {
        val questions = mutableListOf<QuizQuestion>()
        
        // Extract first paragraph or summary
        val firstParagraph = text.split(Regex("\n\n|\\."))
            .firstOrNull { it.trim().length > 50 }
            ?.take(200)
            ?: text.take(200)
        
        // Generate basic questions
        questions.add(
            QuizQuestion(
                question = "What is the main topic discussed in this text?",
                options = listOf(
                    topic ?: "Educational Content",
                    "General Information",
                    "Historical Event",
                    "Scientific Concept"
                ),
                answer = 0
            )
        )
        
        // Extract any numbers mentioned (for quantitative questions)
        val numbers = Regex("\\d+").findAll(text).map { it.value.toIntOrNull() }.filterNotNull().take(3).toList()
        if (numbers.isNotEmpty()) {
            questions.add(
                QuizQuestion(
                    question = "According to the text, what is the approximate number mentioned?",
                    options = listOf(
                        numbers[0].toString(),
                        (numbers[0] + 10).toString(),
                        (numbers[0] - 5).toString(),
                        (numbers[0] * 2).toString()
                    ),
                    answer = 0
                )
            )
        }
        
        // Generic comprehension question
        questions.add(
            QuizQuestion(
                question = "Based on the text, which statement is most likely true?",
                options = listOf(
                    "The content discusses important concepts",
                    "The information is outdated",
                    "The text is fictional",
                    "The content has no educational value"
                ),
                answer = 0
            )
        )
        
        return questions
    }

}


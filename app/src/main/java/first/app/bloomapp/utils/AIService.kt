package first.app.bloomapp.utils

import android.graphics.Bitmap
import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AnalysisResult(val name: String, val description: String)

class AIService {
    private val apiKey = "AIzaSyBExIHM88pvVS1jd3pn0kXc6Vosy8EwTm0"
    private val model = GenerativeModel(modelName = "gemini-1.5-flash", apiKey = apiKey)

    suspend fun identifyObject(bitmap: Bitmap): AnalysisResult? {
        return withContext(Dispatchers.IO) {
            try {
                val prompt = "Analyse cet objet. Donne un NOM court et une DESCRIPTION détaillée avec des conseils."
                val inputContent = content { image(bitmap); text(prompt) }
                val response = model.generateContent(inputContent)
                val fullText = response.text ?: return@withContext null

                AnalysisResult(
                    name = fullText.lines().firstOrNull()?.replace("NAME:", "")?.trim() ?: "Objet inconnu",
                    description = fullText
                )
            } catch (e: Exception) {
                Log.e("AIService", "Error: ${e.message}")
                null
            }
        }
    }
}
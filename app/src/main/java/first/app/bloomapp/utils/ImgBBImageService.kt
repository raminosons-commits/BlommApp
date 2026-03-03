package first.app.bloomapp.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

class ImgBBImageService(private val context: Context) {

    // ✅ COLLE TA CLÉ API ImgBB ICI
    private val apiKey = "4d508a76d3f0b7f7bdb07678c18a39d3"

    private val uploadUrl = "https://api.imgbb.com/1/upload"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Upload une image vers ImgBB
     */
    suspend fun uploadImage(imageUri: Uri, userId: String): String {
        return withContext(Dispatchers.IO) {
            try {
                Log.d("ImgBB", "📤 Starting upload...")

                // 1. Convertir Uri en Base64
                val base64Image = uriToBase64(imageUri)

                // 2. Préparer la requête (TRÈS SIMPLE !)
                val requestBody = FormBody.Builder()
                    .add("key", apiKey)
                    .add("image", base64Image)
                    .add("name", "bloom_${userId}_${System.currentTimeMillis()}")
                    .build()

                val request = Request.Builder()
                    .url(uploadUrl)
                    .post(requestBody)
                    .build()

                // 3. Envoyer
                Log.d("ImgBB", "🌐 Sending request...")
                val response = client.newCall(request).execute()

                if (response.isSuccessful) {
                    val responseBody = response.body?.string() ?: ""
                    val jsonObject = JSONObject(responseBody)
                    val dataObject = jsonObject.getJSONObject("data")
                    val imageUrl = dataObject.getString("url")

                    Log.d("ImgBB", "✅ SUCCESS! URL: $imageUrl")
                    imageUrl
                } else {
                    val errorBody = response.body?.string() ?: "Unknown error"
                    Log.e("ImgBB", "❌ Upload failed: ${response.code}")
                    Log.e("ImgBB", "Error: $errorBody")
                    throw Exception("Upload échoué (${response.code})")
                }
            } catch (e: Exception) {
                Log.e("ImgBB", "💥 Exception: ${e.message}", e)
                throw Exception("Erreur upload: ${e.message}")
            }
        }
    }

    /**
     * Supprimer une image (ImgBB ne supporte pas la suppression via API)
     * Les images restent hébergées gratuitement
     */
    suspend fun deleteImage(imageUrl: String) {
        // ImgBB ne permet pas de supprimer via API
        // Les images restent en ligne (ce n'est pas un problème, c'est gratuit)
        Log.d("ImgBB", "ℹ️ ImgBB doesn't support deletion via API")
    }

    /**
     * Convertir Uri en Base64
     */
    private fun uriToBase64(uri: Uri): String {
        // Lire l'image
        val inputStream = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)

        // Compresser pour réduire la taille
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()

        // Convertir en Base64
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }
}

package com.qianqian.counter.data.repository

import android.util.Base64
import com.qianqian.counter.data.model.RecognitionResult
import com.qianqian.counter.domain.repository.RecognitionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

class OpenAiCompatibleRecognitionRepository(
    private val baseUrl: String,
    private val apiKey: String,
    private val model: String,
) : RecognitionRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    override suspend fun recognize(imagePath: String): RecognitionResult = withContext(Dispatchers.IO) {
        val imageFile = File(imagePath)
        val imageBase64 = Base64.encodeToString(imageFile.readBytes(), Base64.NO_WRAP)
        val bodyJson = buildRequestBody(imageBase64)
        val request = Request.Builder()
            .url(baseUrl.trimEnd('/') + "/chat/completions")
            .header("Authorization", "Bearer $apiKey")
            .header("Content-Type", "application/json")
            .post(bodyJson.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("Recognition API failed: HTTP ${response.code}")
            }

            val raw = response.body?.string().orEmpty()
            parseResponse(raw)
        }
    }

    private fun buildRequestBody(imageBase64: String): String {
        val messages = JSONArray().put(
            JSONObject()
                .put("role", "user")
                .put(
                    "content",
                    JSONArray()
                        .put(
                            JSONObject()
                                .put("type", "text")
                                .put(
                                    "text",
                                    "请识别图片中吃完后的竹签总数，返回简短 JSON：{\"count\": 整数, \"confidence\": \"low|medium|high\"}。只输出 JSON，不要解释。",
                                ),
                        )
                        .put(
                            JSONObject()
                                .put("type", "image_url")
                                .put(
                                    "image_url",
                                    JSONObject().put("url", "data:image/jpeg;base64,$imageBase64"),
                                ),
                        ),
                ),
        )

        return JSONObject()
            .put("model", model)
            .put("messages", messages)
            .put("temperature", 0.1)
            .toString()
    }

    private fun parseResponse(raw: String): RecognitionResult {
        val root = JSONObject(raw)
        val content = root.getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")
            .trim()

        val normalized = extractJsonObject(content)
        val json = JSONObject(normalized)
        val count = json.optInt("count", 0).coerceAtLeast(0)
        val confidenceLabel = when (json.optString("confidence", "medium").lowercase()) {
            "high" -> "置信度较高"
            "low" -> "置信度较低"
            else -> "置信度中等"
        }

        if (count <= 0) {
            error("Recognition API returned invalid count")
        }

        return RecognitionResult(
            estimatedCount = count,
            confidenceLabel = confidenceLabel,
        )
    }

    private fun extractJsonObject(content: String): String {
        val start = content.indexOf('{')
        val end = content.lastIndexOf('}')
        if (start >= 0 && end > start) {
            return content.substring(start, end + 1)
        }
        error("Recognition API returned non-JSON content")
    }
}

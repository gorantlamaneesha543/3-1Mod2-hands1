package com.example.a3_1mod2h1

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

data class HistoryItem(
    val role: String,
    val content: String
)

data class ChatRequest(
    val message: String,
    val history: List<HistoryItem>
)

data class ChatResponse(
    val reply: String? = null,
    val error: String? = null,
    val details: String? = null
)

class ApiAdapter {

    private val gson = Gson()

    private val client =
        OkHttpClient.Builder()
            .connectTimeout(
                20,
                TimeUnit.SECONDS
            )
            .readTimeout(
                60,
                TimeUnit.SECONDS
            )
            .writeTimeout(
                20,
                TimeUnit.SECONDS
            )
            .build()

    suspend fun sendMessage(
        message: String,
        history: List<HistoryItem>
    ): Result<String> = withContext(Dispatchers.IO) {

        val url =
            BuildConfig.BACKEND_URL
                .trimEnd('/') +
                    "/api/chat"

        try {

            val requestData =
                ChatRequest(
                    message = message,
                    history = history
                )

            val json =
                gson.toJson(requestData)

            val requestBody =
                json.toRequestBody(
                    "application/json; charset=utf-8"
                        .toMediaType()
                )

            val request =
                Request.Builder()
                    .url(url)
                    .post(requestBody)
                    .addHeader(
                        "Accept",
                        "application/json"
                    )
                    .addHeader(
                        "Content-Type",
                        "application/json"
                    )
                    .build()

            client
                .newCall(request)
                .execute()
                .use { response ->

                    val responseText =
                        response.body
                            ?.string()
                            .orEmpty()

                    if (!response.isSuccessful) {

                        return@withContext Result.failure(
                            IOException(
                                "Server error ${response.code}: " +
                                        responseText
                            )
                        )
                    }

                    val result =
                        gson.fromJson(
                            responseText,
                            ChatResponse::class.java
                        )

                    if (
                        !result.reply
                            .isNullOrBlank()
                    ) {

                        Result.success(
                            result.reply!!
                        )

                    } else {

                        Result.failure(
                            IOException(
                                result.error
                                    ?: "Empty response from server"
                            )
                        )
                    }
                }

        } catch (e: Exception) {

            Result.failure(e)
        }
    }
}
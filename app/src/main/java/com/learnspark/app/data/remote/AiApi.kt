package com.learnspark.app.data.remote

import com.learnspark.app.data.remote.dto.ChatRequest
import com.learnspark.app.data.remote.dto.ChatResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AiApi {
    /** OpenAI-compatible chat completions endpoint. */
    @POST("chat/completions")
    suspend fun chat(@Body request: ChatRequest): ChatResponse
}

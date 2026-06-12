package com.learnspark.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * OpenAI-compatible Chat Completions DTOs.
 *
 * Notes:
 *  - The `content` of a user message can be either a plain string OR an
 *    array of typed "parts" (text + image_url). To keep that flexible while
 *    using kotlinx.serialization we model it as a polymorphic JsonElement and
 *    build it by hand via [ChatMessage.user] / [ChatMessage.system].
 */
@Serializable
data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double = 0.4,
    @SerialName("response_format")
    val responseFormat: ResponseFormat? = null,
    @SerialName("max_tokens")
    val maxTokens: Int? = null,
)

@Serializable
data class ResponseFormat(
    val type: String = "json_object"
)

@Serializable
data class ChatMessage(
    val role: String,
    val content: JsonElement
) {
    companion object {
        fun system(text: String) = ChatMessage(
            role = "system",
            content = JsonPrimitive(text)
        )

        fun user(text: String) = ChatMessage(
            role = "user",
            content = JsonPrimitive(text)
        )

        fun assistant(text: String) = ChatMessage(
            role = "assistant",
            content = JsonPrimitive(text)
        )

        /** Vision-capable user message: text + a base64 data-URI image. */
        fun userWithImage(text: String, imageDataUri: String): ChatMessage {
            val parts = JsonArray(
                listOf(
                    buildJsonObject {
                        put("type", "text")
                        put("text", text)
                    },
                    buildJsonObject {
                        put("type", "image_url")
                        put("image_url", buildJsonObject {
                            put("url", imageDataUri)
                        })
                    }
                )
            )
            return ChatMessage(role = "user", content = parts)
        }
    }
}

@Serializable
data class ChatResponse(
    val id: String? = null,
    val choices: List<Choice> = emptyList()
)

@Serializable
data class Choice(
    val index: Int = 0,
    val message: ChatChoiceMessage,
    @SerialName("finish_reason") val finishReason: String? = null
)

@Serializable
data class ChatChoiceMessage(
    val role: String,
    val content: String
)

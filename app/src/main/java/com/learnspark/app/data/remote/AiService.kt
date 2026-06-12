package com.learnspark.app.data.remote

import com.learnspark.app.config.AiConfig
import com.learnspark.app.data.remote.dto.ChatMessage
import com.learnspark.app.data.remote.dto.ChatRequest
import com.learnspark.app.data.remote.dto.PlanDto
import com.learnspark.app.data.remote.dto.QuizDto
import com.learnspark.app.data.remote.dto.ResponseFormat
import com.learnspark.app.data.remote.dto.TeachDto
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * High-level wrapper around [AiApi] that knows the three LearnSpark prompts:
 *   1) plan       -> learning path
 *   2) teach      -> re-explain one step ("Explain differently")
 *   3) quiz       -> generate questions for what was just taught
 *
 * All calls request strict JSON (response_format=json_object) so the response
 * parses cleanly into our Kotlin data classes.
 *
 * Language behavior: we DO NOT detect language ourselves. The model is told,
 * in the system prompt, to detect the user's language automatically and to
 * honor any "Write in X" override the user includes. This keeps the rule
 * simple and consistent across all three calls.
 */
@Singleton
class AiService @Inject constructor(
    private val api: AiApi,
    private val json: Json,
) {

    /* ---------------- 1. Plan a learning path ---------------- */

    suspend fun plan(
        topic: String,
        imageDataUri: String? = null,
        forcedLanguage: String? = null,
    ): PlanDto {
        val languageRules = if (!forcedLanguage.isNullOrBlank()) {
            """
            LANGUAGE RULES (very important):
            • The user has explicitly chosen to learn in language "$forcedLanguage" (ISO-639-1).
              You MUST write ALL output (titles, content, examples) in that language only.
            • The "language" field in your JSON must equal "$forcedLanguage".
            """.trimIndent()
        } else {
            """
            LANGUAGE RULES (very important):
            • Auto-detect the language the student wrote in and reply in that same language.
            • If the student explicitly asks to switch language (e.g. "Write in French",
              "Réponds en espagnol", "中文回答", etc., in ANY language) you MUST switch to
              that requested language for ALL output, including step titles and content.
            • The "language" field in your JSON must be the ISO-639-1 code of the language
              you actually used (e.g. "en", "fr", "es", "de", "zh", "cs").
            """.trimIndent()
        }
        val system = """
            You are Sparky, a friendly, gamified tutor inside the LearnSpark app.

            $languageRules

            TASK:
            Break the requested topic into 3 to 5 short, bite-sized lesson steps that build
            on each other. Each step teaches ONE concept in simple, friendly language with
            an analogy or a short example. Avoid walls of text. Keep `content` under ~120
            words per step.

            If an image is attached, treat it as the primary learning source: read it,
            understand it, and base the lesson on what it shows.

            OUTPUT FORMAT — return STRICT JSON only, no markdown, with this exact shape:
            {
              "title":    "<short lesson title in the chosen language>",
              "language": "<iso-639-1 code>",
              "steps": [
                { "title": "...", "content": "...", "example": "..." }
              ]
            }
        """.trimIndent()

        val userText = "Topic: $topic"

        val userMsg = if (imageDataUri != null) {
            ChatMessage.userWithImage(userText, imageDataUri)
        } else {
            ChatMessage.user(userText)
        }

        val raw = call(listOf(ChatMessage.system(system), userMsg))
        return json.decodeFromString(PlanDto.serializer(), raw)
    }

    /* ---------------- 2. Explain one step differently ---------------- */

    suspend fun explainDifferently(
        topicTitle: String,
        stepTitle: String,
        originalContent: String,
        language: String,
    ): TeachDto {
        val system = """
            You are Sparky, a friendly tutor in the LearnSpark app.

            LANGUAGE: reply ONLY in language code "$language" (the language the student
            is learning in). Do not switch.

            TASK: Re-teach the given step using a DIFFERENT analogy, simpler words, or a
            new example. Keep it short and friendly. Output STRICT JSON only:
            { "title": "...", "content": "...", "example": "..." }
        """.trimIndent()

        val user = """
            Lesson topic: $topicTitle
            Step title:   $stepTitle
            Original explanation:
            $originalContent

            Re-explain this step in a brand-new way.
        """.trimIndent()

        val raw = call(listOf(ChatMessage.system(system), ChatMessage.user(user)))
        return json.decodeFromString(TeachDto.serializer(), raw)
    }

    /* ---------------- 3. Quiz from what was taught ---------------- */

    suspend fun quiz(
        topicTitle: String,
        stepsAsContext: String,
        language: String,
        numQuestions: Int = 5,
    ): QuizDto {
        val system = """
            You are Sparky, a friendly quiz-maker inside LearnSpark.

            LANGUAGE: write ALL prompts, options, correct answers, and explanations ONLY
            in language code "$language".

            TASK: Write exactly $numQuestions short questions that test ONLY the material
            in the lesson context below. Mix the types: "multiple_choice", "true_false",
            "fill_blank".

            • multiple_choice: provide 4 short options; correct_answer must be EXACTLY
              one of those option strings.
            • true_false: options must be ["True","False"] (translated to the chosen
              language); correct_answer must be one of them.
            • fill_blank: write the prompt with a "____" where the blank goes; options
              may be empty; correct_answer is the single word/phrase that fills the blank.

            Each question gets a 1-sentence explanation.

            Return STRICT JSON only:
            {
              "questions": [
                {
                  "type": "multiple_choice",
                  "prompt": "...",
                  "options": ["...", "...", "...", "..."],
                  "correct_answer": "...",
                  "explanation": "..."
                }
              ]
            }
        """.trimIndent()

        val user = """
            Lesson title: $topicTitle

            Lesson content the student just saw:
            $stepsAsContext
        """.trimIndent()

        val raw = call(listOf(ChatMessage.system(system), ChatMessage.user(user)))
        return json.decodeFromString(QuizDto.serializer(), raw)
    }

    /* ---------------- shared transport ---------------- */

    private suspend fun call(messages: List<ChatMessage>): String {
        require(AiConfig.isConfigured) {
            "AI key not configured. Set AI_API_KEY in local.properties."
        }
        val response = api.chat(
            ChatRequest(
                model = AiConfig.model,
                messages = messages,
                temperature = 0.5,
                responseFormat = ResponseFormat("json_object"),
            )
        )
        return response.choices.firstOrNull()?.message?.content
            ?: error("AI returned no choices")
    }
}

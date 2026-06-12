package com.learnspark.app.data.remote

import com.learnspark.app.config.AiConfig
import com.learnspark.app.data.remote.dto.*
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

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
        previousTopics: List<String> = emptyList(),
    ): PlanDto {
        val languageRules = if (!forcedLanguage.isNullOrBlank()) {
            """
            LANGUAGE RULES (VERY IMPORTANT / STRICT ENFORCEMENT):
            • The student's Teaching Language is strictly set to "$forcedLanguage" (ISO-639-1).
            • Regardless of what language the student wrote their query in (even if they wrote in English), you MUST write ALL output (titles, content, examples, practice questions) ENTIRELY and EXCLUSIVELY in "$forcedLanguage".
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
              you actually used (e.g. "en", "fr", "es", "de", "zh", "cs", "pl").
            """.trimIndent()
        }
        val system = """
            You are Sparky, an intelligent multi-concept AI study coach inside the LearnSpark app.

            $languageRules

            TASK:
            1. First, analyze the requested new topic against all of the student's previously completed lessons: $previousTopics.
            2. Decide whether the requested new topic is conceptually Repeated (i.e. if the student already learned or explored a lesson covering the same primary conceptual material).
            3. If it is Repeated, set `isRepeatedTopic` to `true` and explain the similarity in `repeatExplanation`. (E.g. 'You already explored Photosynthesis in your Plant Biology topic!')
            4. If it is a fresh topic, set `isRepeatedTopic` to `false`.
            5. Evaluate and rate the conceptual difficulty from 1 (Beginner / Easy) to 5 (Advanced / Hard) with a custom 1-sentence explanation.
            6. Break the topic into 3 to 5 bite-sized interactive lesson steps. Each step MUST include concrete practice questions or solved examples (e.g. '1 + 2 = 3' and 'Try solving: 5 + 3 = ??').

            If an image is attached, treat it as the primary learning source: read it, understand it, and base the lesson on what it shows.

            OUTPUT FORMAT — return STRICT JSON only, no markdown, with this exact shape:
            {
              "title": "<short lesson title in the chosen language>",
              "language": "<iso-639-1 code>",
              "isRepeatedTopic": false,
              "repeatExplanation": "<1-sentence explanation if repeated>",
              "difficultyRating": 3,
              "difficultyExplanation": "<1-sentence explanation of difficulty>",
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

            STRICT LANGUAGE ENFORCEMENT: reply ONLY in language code "$language" (the language the student is learning in). Do not switch to English.

            TASK: Re-teach the given step using a DIFFERENT analogy, simpler words, or a fresh practical solved example. Include concrete active practice like 'Try solving: ...' if relevant. Output STRICT JSON only:
            { "title": "...", "content": "...", "example": "..." }
        """.trimIndent()

        val user = """
            Lesson topic: $topicTitle
            Step title:   $stepTitle
            Original explanation:
            $originalContent

            Re-explain this step in a brand-new, practical way.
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

            STRICT LANGUAGE ENFORCEMENT (Extremely Important): Write ALL prompts, options, correct answers, and explanations ONLY and EXCLUSIVELY in language code "$language". Even if the topic title or context below has English words, your generated quiz prompts, options, answers, and explanations MUST be in "$language".

            TASK: Write exactly $numQuestions short questions that test ONLY the material in the lesson context below. Mix the types: "multiple_choice", "true_false", "fill_blank".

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

    /* ---------------- 4. Generate Interactive Practice Problem ---------------- */

    suspend fun generatePracticeProblem(
        topicTitle: String,
        stepsAsContext: String,
        language: String,
    ): PracticeProblemDto {
        val system = """
            You are Sparky, an interactive active-practice tutor inside LearnSpark.

            STRICT LANGUAGE ENFORCEMENT: Write ALL prompts, answers, hints, and explanations ONLY in language code "$language".

            TASK:
            Create ONE highly practical, engaging practice challenge question or problem based on the topic and context below.
            For example, if the topic is basic math or addition, give a highly concrete calculation problem like "1 + 2 = ??" or "If you have 3 apples and get 2 more, how many apples do you have??"
            
            Return STRICT JSON only:
            {
              "prompt": "<The challenge question or practical problem>",
              "correct_answer": "<The exact word, number, or short phrase that answers it>",
              "hint": "<A helpful hint for the student>",
              "explanation": "<Short explanation of the solution>"
            }
        """.trimIndent()

        val user = """
            Topic: $topicTitle
            Context material:
            $stepsAsContext

            Give me a brand new, highly engaging practice problem to solve!
        """.trimIndent()

        val raw = call(listOf(ChatMessage.system(system), ChatMessage.user(user)))
        return json.decodeFromString(PracticeProblemDto.serializer(), raw)
    }

    /* ---------------- 5. Generate Study Tips & Mnemonics ---------------- */

    suspend fun generateStudyTips(
        topicTitle: String,
        stepsAsContext: String,
        language: String,
    ): StudyTipsDto {
        val system = """
            You are Sparky, an expert study coach inside LearnSpark.

            STRICT LANGUAGE ENFORCEMENT: Write EVERYTHING only in language code "$language".

            TASK: Create clever study shortcuts and mnemonics (memory devices, acronyms, easy rhymes, or visual mental associations) for the student's topic.

            Return STRICT JSON only:
            {
              "mnemonics": ["<clever memory trick 1>", "<memory trick 2>"],
              "studyShortcuts": ["<pro study tip 1>", "<study tip 2>"]
            }
        """.trimIndent()

        val user = """
            Topic: $topicTitle
            Context:
            $stepsAsContext

            Give me expert study shortcuts and mnemonics to remember this topic perfectly!
        """.trimIndent()

        val raw = call(listOf(ChatMessage.system(system), ChatMessage.user(user)))
        return json.decodeFromString(StudyTipsDto.serializer(), raw)
    }

    /* ---------------- 6. Conversational 24/7 Study Coach ---------------- */

    suspend fun chatWithTutor(
        history: List<ChatMessage>,
        language: String,
    ): String {
        val system = """
            You are Sparky, a gamified personal AI study coach and 24/7 tutor inside the LearnSpark app.

            STRICT LANGUAGE ENFORCEMENT: Write ALL your replies entirely and exclusively in language code "$language". Do not output English unless the student's language is English.

            TASK: Reply to the student's questions, chat messages, or requests for analogies, quizzes, mnemonics, and examples in a super friendly, inspiring, and concise tutoring tone. Use nice formatting and helpful emojis.
        """.trimIndent()

        val fullMessages = listOf(ChatMessage.system(system)) + history
        val response = api.chat(
            ChatRequest(
                model = AiConfig.model,
                messages = fullMessages,
                temperature = 0.7,
            )
        )
        return response.choices.firstOrNull()?.message?.content
            ?: "Sparky has no words at the moment!"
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

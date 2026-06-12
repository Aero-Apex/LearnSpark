package com.learnspark.app.config

import com.learnspark.app.BuildConfig

/**
 * Single, developer-controlled AI configuration.
 *
 * The user never sets these. Configure them once via local.properties
 * (AI_BASE_URL, AI_API_KEY, AI_MODEL) which feed into BuildConfig.
 *
 * Because this code speaks the OpenAI-compatible Chat Completions API,
 * the same client works against:
 *   - OpenAI         (https://api.openai.com/v1/)
 *   - OpenRouter     (https://openrouter.ai/api/v1/)
 *   - Groq           (https://api.groq.com/openai/v1/)
 *   - Together AI    (https://api.together.xyz/v1/)
 *   - Azure OpenAI   (your azure deployment URL)
 *   - Local servers  (http://10.0.2.2:11434/v1/ for Ollama from emulator, etc.)
 *
 * Hardening note: an API key bundled in an APK can be extracted by
 * determined users. For a public Play release, stand up a thin proxy
 * server that holds the real key, and just point AI_BASE_URL at it.
 * Nothing else in this project needs to change.
 */
object AiConfig {
    val baseUrl: String = BuildConfig.AI_BASE_URL.ensureSlash()
    val apiKey:  String = BuildConfig.AI_API_KEY
    val model:   String = BuildConfig.AI_MODEL

    /** True only when the developer has actually configured a key. */
    val isConfigured: Boolean
        get() = apiKey.isNotBlank() && !apiKey.contains("REPLACE_ME", ignoreCase = true)

    private fun String.ensureSlash(): String =
        if (endsWith("/")) this else "$this/"
}

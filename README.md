# LearnSpark 🦊✨

> Tell it what you want to learn. It teaches you, step by step, then tests you — in your language.

LearnSpark is a Duolingo-styled native Android app that turns *anything* a
student types (or photographs) into a bite-sized, gamified lesson plus an
auto-generated quiz. It's powered by any OpenAI-compatible LLM you point it at.

The mascot is **Sparky**, a curious orange fox. He's an original character (no
Duolingo owl, no Duolingo art — only the playful look-and-feel is inspired).

---

## ✨ Features

- ✅ **Built-in AI** — the developer configures one base URL + API key + model
  ONCE. Users never see a key.
- ✅ **Auto language detection** — the AI replies in whatever language the
  student typed in.
- ✅ **Language override** — `Write in French`, `中文回答`, etc. work in any
  language.
- ✅ **Image understanding** — attach a photo of a page, diagram, or notes;
  the vision model uses it as the learning source.
- ✅ **Step-by-step lesson path** — 3–5 nodes on a winding map.
- ✅ **Got it / Explain differently** on every step.
- ✅ **Auto quiz** — multiple choice, true/false, fill-in-the-blank.
- ✅ **Gamification** — XP, hearts, streaks, mastery %, "Correct!" / "Oops!"
  banners.
- ✅ **Offline storage** with Room — paths, steps, quizzes, XP, streaks persist.
- ✅ **Review weak spots** — re-quiz only the questions you got wrong.
- ✅ **Localized UI** — full translations for US English, UK English,
  Українська, Čeština, 中文, Español. Switch live from **Settings → App
  language**.
- ✅ **Teaching-language picker** — pin Sparky to a specific language (English,
  Ukrainian, Czech, Chinese, Spanish, French, German, Italian, Portuguese,
  Japanese, Korean, Russian, Polish) or leave it on **Auto-detect**.
- ✅ **Duolingo-style sound effects** — correct ding, wrong buzzer, level-up
  fanfare, XP chime, heart-lost, streak ping, tap. Mixkit (free license),
  bundled in `res/raw`. Toggleable in **Settings → Sound effects**.

---

## 🧰 Tech stack

| Layer            | Choice                                               |
|------------------|------------------------------------------------------|
| Language         | Kotlin 100%                                          |
| UI               | Jetpack Compose + Material 3                         |
| Architecture     | MVVM + Clean (UI → ViewModel → Repository → Data)    |
| Async            | Coroutines + Flow                                    |
| DI               | Hilt                                                 |
| Networking       | Retrofit + OkHttp + Kotlinx Serialization            |
| DB               | Room                                                 |
| Preferences      | DataStore                                            |
| Images           | Android Photo Picker + Coil + CameraX deps           |
| Navigation       | Navigation-Compose                                   |
| Build            | Gradle KTS + version catalog                         |
| Min / Target SDK | 24 / 34                                              |

---

## 🚀 Setup

1. **Open the project in Android Studio Koala or newer.**
2. **Create `local.properties`** at the project root (Android Studio creates
   one for `sdk.dir` automatically). Add your AI keys to it — see
   [`local.properties.template`](local.properties.template):

   ```properties
   sdk.dir=/Users/me/Library/Android/sdk

   AI_BASE_URL=https://api.openai.com/v1/
   AI_API_KEY=sk-...your-key...
   AI_MODEL=gpt-4o-mini
   ```

3. **Sync Gradle**, then run on a device or emulator (API 24+).

That's it. The same client works with **OpenAI**, **OpenRouter**, **Groq**,
**Together AI**, **Azure OpenAI**, or a **local server** (Ollama, vLLM, LM
Studio) — just change `AI_BASE_URL` and `AI_MODEL`.

> 🔐 **Security note.** Any key embedded in an APK can be extracted by a
> determined user. For a Play Store release, stand up a small proxy server
> that holds the real key, and point `AI_BASE_URL` at the proxy.
> The codebase is structured so this is a one-line change.

---

## 🧠 How the AI is wired

Three structured-JSON calls, all OpenAI-compatible (`chat/completions`,
`response_format: json_object`):

1. **`plan(topic, image?)`** → `{ title, language, steps[] }`
2. **`explainDifferently(step)`** → re-teaches one step with a new analogy
3. **`quiz(stepsContext)`** → `{ questions[] }`

Vision images are sent as a standard `image_url` part with a base64 data URI
(`data:image/jpeg;base64,...`).

Language rules are enforced in the system prompt of every call — the model
detects the user's language automatically and honors any "Write in X"
override in any language.

---

## 🗂 Project layout

```
app/src/main/java/com/learnspark/app/
├── LearnSparkApp.kt           ← Hilt Application
├── MainActivity.kt            ← single-Activity Compose host
├── config/AiConfig.kt         ← the ONE place the dev sets base URL/key/model
├── di/                        ← Hilt modules (network, database)
├── data/
│   ├── remote/                ← Retrofit AiApi + AiService + DTOs
│   ├── local/                 ← Room DB, DAO, entities
│   ├── prefs/                 ← DataStore for XP, hearts, streak, name
│   └── repository/            ← LearningRepository (single source of truth)
├── domain/model/              ← UI-facing domain models
└── ui/
    ├── theme/                 ← Duolingo-style colors + typography
    ├── components/            ← DuoButton, TopProgressBar, MascotBubble, …
    ├── navigation/            ← Routes + NavHost
    ├── onboarding/  home/  topic/  path/  lesson/  quiz/  results/  profile/
```

---

## 🔊 Sound credits

All bundled SFX (`app/src/main/res/raw/sfx_*.mp3`) come from
[Mixkit](https://mixkit.co/) and are used under the
[Mixkit Sound Effects Free License](https://mixkit.co/license/#sfxFree):
free for commercial and personal use, no attribution required.

| File                       | Source name                  |
|----------------------------|------------------------------|
| `sfx_correct.mp3`          | Correct answer tone          |
| `sfx_wrong.mp3`            | Wrong long buzzer            |
| `sfx_level_complete.mp3`   | Arcade complete / win        |
| `sfx_streak.mp3`           | Positive notification        |
| `sfx_xp.mp3`               | Game-show positive beep      |
| `sfx_heart_lost.mp3`       | Soft negative blip           |
| `sfx_tap.mp3`              | UI click                     |

## 🛣 Roadmap (post-MVP)

- Google Play Billing (premium: unlimited hearts/lessons, offline review)
- AdMob between free lessons
- Text-to-speech for lessons in the target language
- Badges, leagues, friends, spaced-repetition review
- Full offline mode (cached lessons replayable without network)

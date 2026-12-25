&lt;div align=&quot;center&quot;&gt;

&lt;h1&gt;IronPulse&lt;/h1&gt;

&lt;p&gt;&lt;strong&gt;The all-in-one AI workout, nutrition, and progress tracker for Android.&lt;/strong&gt;&lt;/p&gt;

&lt;p&gt;Generate evidence-based training programs, snap meal photos for instant macros, build custom healthy recipes, and track every PR — powered by Google Gemini with full offline fallbacks.&lt;/p&gt;

&lt;p&gt;
  &lt;img src=&quot;https://img.shields.io/badge/Version-2.2-C8FF00?style=for-the-badge&amp;labelColor=0D0F12&quot; alt=&quot;Version 2.2&quot; /&gt;
  &lt;img src=&quot;https://img.shields.io/badge/Kotlin-2.0.20-7F52FF?style=for-the-badge&amp;logo=kotlin&amp;logoColor=white&amp;labelColor=0D0F12&quot; alt=&quot;Kotlin 2.0.20&quot; /&gt;
  &lt;img src=&quot;https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&amp;logo=jetpackcompose&amp;logoColor=white&amp;labelColor=0D0F12&quot; alt=&quot;Jetpack Compose&quot; /&gt;
  &lt;img src=&quot;https://img.shields.io/badge/AI-Gemini%202.5%20Flash-8E75B2?style=for-the-badge&amp;logo=googlegemini&amp;logoColor=white&amp;labelColor=0D0F12&quot; alt=&quot;Gemini 2.5 Flash&quot; /&gt;
  &lt;img src=&quot;https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?style=for-the-badge&amp;logo=android&amp;logoColor=white&amp;labelColor=0D0F12&quot; alt=&quot;Android 8.0+&quot; /&gt;
&lt;/p&gt;

&lt;p&gt;
  &lt;a href=&quot;https://aistudio.google.com/apikey&quot;&gt;Get Gemini API Key&lt;/a&gt; ·
  &lt;a href=&quot;https://ai.google.dev/gemini-api/docs&quot;&gt;Gemini API Docs&lt;/a&gt; ·
  &lt;code&gt;com.ironpulse.workout&lt;/code&gt;
&lt;/p&gt;

&lt;/div&gt;

---

## Why IronPulse?

- **Multi-user by design.** Pick, add, switch, or remove user profiles right on launch—every workout plan, diet target, meal log, body-weight entry, recipe, and PR lives in its own isolated `users/<userId>/` directory.
- **Gemini AI + reliable offline fallbacks.** Pair Google Gemini for tailored workout splits, Snap-a-Meal vision, food search, coach chat, and custom recipes with built-in offline engines so nothing stops working at the gym.
- **Private BYOK, zero backend.** Paste your free Google AI Studio key once inside the app; requests go directly from your device to Google's Gemini REST API with no middleman server.
- **Seamless in-place updates.** Signed with a committed keystore (`app/ironpulse.keystore`) and incrementing `versionCode` (`4` in `v2.2`), so every new APK updates cleanly over your existing install without wiping your data.
- **Minimalist dark gym UI.** Crafted in Jetpack Compose with an `Obsidian (#0D0F12)`, `Graphite (#171A21)`, and `VoltLime (#C8FF00)` palette built for legibility between sets.

---

## Quickstart — API Setup & Build

&lt;details open&gt;
&lt;summary&gt;&lt;strong&gt;1. Setup with Google Gemini API Key (In-App)&lt;/strong&gt; — Default model: &lt;code&gt;gemini-2.5-flash&lt;/code&gt;&lt;/summary&gt;

&lt;br /&gt;

IronPulse connects directly to Google's Gemini REST API (`https://generativelanguage.googleapis.com/v1beta/models/<model>:generateContent`). No backend deployment or code edits required.

1. Open **[Google AI Studio](https://www.google.com/search?q=https%3A%2F%2Faistudio.google.com%2Fapikey)** and sign in with your Google account.
2. Click **Create API Key** (create a new project if prompted) and copy the key (`AIza...`).
3. Open **IronPulse**, choose your user profile, and tap the **Key** icon in the top-right corner of the Home screen to open **API Setup**.
4. Paste your API key into **Gemini API Key** (use the eye icon to verify there are no extra spaces).
5. Keep the default model **`gemini-2.5-flash`** (supports both fast text generation and Snap-a-Meal photo vision), or enter another compatible Gemini model.
6. Tap **Test Connection** to run a live verification check—wait for the green confirmation banner.
7. Tap **Save**. Your key is stored locally via `ApiKeyRepository` and can be updated or cleared anytime.

&lt;/details&gt;

&lt;details&gt;
&lt;summary&gt;&lt;strong&gt;2. Build &amp; Install from Your Phone via GitHub Actions&lt;/strong&gt; — No PC required&lt;/summary&gt;

&lt;br /&gt;

The repository includes `.github/workflows/build-apk.yml` to compile a signed APK automatically on `ubuntu-latest` (`JDK 17` + `Gradle 8.9`).

1. Upload the contents of `IronPulseGeminiApp/` to a GitHub repository so `build.gradle.kts`, `app/`, and `.github/workflows/build-apk.yml` are at the repository root.
2. Push to `main` or `master`—or open the **Actions** tab and trigger **Build Debug APK** manually via **Run workflow**.
3. Wait ~1–2 minutes for the build to complete, open the run, and download the **`IronPulse-Debug-APK`** artifact.
4. Unzip on your Android phone and tap `app-debug.apk` to install.
5. **Updating from an older version?** Do **not** uninstall IronPulse—simply install the new APK directly over the existing app to keep all saved profiles, plans, logs, and your API key.

&lt;/details&gt;

&lt;details&gt;
&lt;summary&gt;&lt;strong&gt;3. Build Locally in Android Studio&lt;/strong&gt; — JDK 17 · Android SDK 35&lt;/summary&gt;

&lt;br /&gt;

```bash
# Open IronPulseGeminiApp in Android Studio (Ladybug or newer) and sync Gradle,
# or build directly from the terminal:
./gradlew assembleDebug
```

The signed APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

&lt;/details&gt;

&lt;details&gt;
&lt;summary&gt;&lt;strong&gt;4. Troubleshooting &amp; Pro Tips&lt;/strong&gt; — API errors, Snap-a-Meal accuracy &amp; APK updates&lt;/summary&gt;

&lt;br /&gt;

- **API Test Fails (400 / 403 / 404):** Check for accidental spaces when pasting the key, confirm the key is active in Google AI Studio, and verify the model name is set to `gemini-2.5-flash`.
- **Sharper Snap-a-Meal Estimates:** After taking or picking a meal photo, add a quick optional note (e.g., *"200g grilled chicken breast and 1 cup cooked rice"*) to anchor portion sizes—or skip the note for instant one-tap analysis.
- **"App Not Installed" Error on Update:** Make sure the new APK is signed with the same `app/ironpulse.keystore` and has a `versionCode` greater than or equal to the version installed on your phone.
- **No Internet at the Gym:** Active Workout Mode, Rest Timer, Plate Calculator, Manual Calorie Logging, Progress Trends, and Offline Workout/Diet/Recipe generators all work without an internet connection.

&lt;/details&gt;

---

## Core Functionalities

### Training & Workout Engine

| Feature | What it does |
| :--- | :--- |
| **AI Workout Generator** | Guided questionnaire (age, gender, height, weight, experience, goal, days/week, session duration, equipment, injuries) auto-saved to your profile; generates structured splits with sets, reps, rest, and RPE/RIR cues via Gemini or offline fallback. |
| **Single Body-Part Toggle** | Switch between full multi-day programs and targeted single-muscle-group workouts on demand. |
| **Active Workout Mode** | Live set-by-set logger pre-filled with your previous session's weights and reps (`getLastLogs`), plus a built-in vibration rest timer. |
| **AI Exercise Swap & Single-Day Regen** | Swap any exercise mid-workout or in a plan for a biomechanically matched alternative, or regenerate a single training day with custom notes. |
| **Ask Your Coach Chat** | Context-aware Gemini chat tied to your active workout plan for form cues, warm-ups, recovery, and substitutions. |
| **Warm-Up & Plate Calculator** | Computes progressive warm-up ramp sets and exact per-side barbell plate loading for your target working weight. |
| **Saved Plans & Export** | Save, rename, duplicate, and delete multiple plans per user, and export any routine as formatted **PDF** or **Markdown** via `FileProvider`. |

### Nutrition, Calorie Counter & Recipes

| Feature | What it does |
| :--- | :--- |
| **3-Step Diet Planner** | Collects body metrics, activity level, goal (fat loss, lean bulk, maintenance, recomposition), diet preference, meal frequency, and allergies; computes Mifflin-St Jeor BMR/TDEE and macro targets with AI or offline meal plans. |
| **Calorie & Macro Dashboard** | Tracks remaining daily calories with clean two-line **Protein**, **Carbs**, and **Fat** progress bars against your daily goals. |
| **Auto-Calculated Manual Entry** | Entering Protein, Carbs, and Fat automatically calculates calories via `kcal = (4 × P) + (4 × C) + (9 × F)` with manual override support. |
| **AI Food Search + Portions** | Search any dish, ingredient, or regional meal via Gemini Food Search and adjust portion size before logging. |
| **Snap-a-Meal Vision** | Capture a plate with your camera or choose from Gallery for an itemized Gemini Vision macro breakdown, with an optional description/portion note you can fill in or skip. |
| **Healthy Recipe Generator** | Questionnaire-driven recipe builder (meal type, goal, diet type, cuisine, cooking time, target kcal/protein, servings, available ingredients, allergies) with saved favorites and one-tap logging to Today's Calories. |

### Progress, History & Multi-User

| Feature | What it does |
| :--- | :--- |
| **Multi-User Profiles** | Launch-time user switcher with add/remove support and isolated per-user local storage (`users/<userId>/`). |
| **Date-Navigable Calorie History** | Step backward and forward across past dates right inside the Calorie Counter to inspect or edit historical meal logs. |
| **Body Weight & Sparkline Chart** | Log body weight over time and visualize your trend on a native Compose Canvas sparkline chart. |
| **7-Day Nutrition Averages** | Automatically aggregates your rolling 7-day average calories, protein, carbs, and fat. |
| **Workout History & Strength PRs** | Chronological history of completed workouts plus automatic personal records and estimated 1-rep max (`e1RM`) tracking across exercises. |

---

## Gemini AI vs. Offline Mode

| Capability | Offline (No API Key) | With Gemini API Key |
| :--- | :--- | :--- |
| Multi-User Profiles & Isolated Storage | Full support | Full support |
| Workout Plan Generation | Built-in `WorkoutGenerator` | Custom AI programming |
| Active Workout, Rest Timer & Plate Calc | Full support | Full support |
| Exercise Swap & Single-Day Regeneration | Catalog swap | Context-aware AI swaps & edits |
| Ask Your Coach Chat | Unavailable | Full plan-aware coaching chat |
| Diet Planner & Mifflin-St Jeor Targets | BMR/TDEE + offline templates | Tailored AI meal plans |
| Calorie Counter (Manual Entry & History) | Full support | Full support |
| AI Food Search & Snap-a-Meal Vision | Unavailable | Live food search & photo macros |
| Healthy Recipe Generator | Offline recipe templates | Custom goal-matched AI recipes |
| Progress Trends, Weight Chart & PRs | Full support | Full support |
| PDF & Markdown Export | Full support | Full support |

---

## Architecture & Tech Stack

### Tech Stack

| Layer | Specification |
| :--- | :--- |
| **Language** | Kotlin `2.0.20` |
| **UI Framework** | Jetpack Compose (`BOM 2024.09.03`) · Material 3 · Material Icons Extended |
| **Navigation** | Navigation Compose `2.8.2` |
| **Build System** | Gradle `8.9` · Android Gradle Plugin `8.5.2` |
| **Android SDK** | `compileSdk = 35` · `targetSdk = 35` · `minSdk = 26` |
| **AI Engine** | Google Gemini REST API (`gemini-2.5-flash` default) |
| **CI/CD & Signing** | GitHub Actions (`ubuntu-latest`, Temurin JDK 17) · Committed `app/ironpulse.keystore` |

### Package Layout (`com.ironpulse.workout`)

| Package | Responsibility | Key Files |
| :--- | :--- | :--- |
| `model` | Data models for workouts, nutrition, recipes & progress | `WorkoutModels.kt`, `NutritionModels.kt`, `ProgressAndRecipeModels.kt` |
| `data` | Per-user local JSON persistence & API key storage | `UserAccountRepository.kt`, `UserProfileRepository.kt`, `WorkoutRepository.kt`, `WorkoutLogRepository.kt`, `NutritionRepository.kt`, `ProgressRepository.kt`, `ApiKeyRepository.kt` |
| `engine` | Gemini REST clients, offline generators & macro math | `GeminiWorkoutService.kt`, `GeminiNutritionService.kt`, `WorkoutGenerator.kt`, `ExerciseCatalog.kt`, `DietCalculator.kt` |
| `export` | PDF & Markdown plan export via `FileProvider` | `PlanExporter.kt` |
| `ui` | Shared `AndroidViewModel` state & dark gym theme | `WorkoutViewModel.kt`, `theme/Theme.kt` |
| `ui.screens` | 14 Jetpack Compose screens | `UserSelectionScreen`, `HomeScreen`, `QuestionnaireScreen`, `PlanDetailScreen`, `ActiveWorkoutScreen`, `SavedWorkoutsScreen`, `CoachChatScreen`, `CalculatorScreen`, `DietQuestionnaireScreen`, `DietPlanScreen`, `CalorieCounterScreen`, `ProgressScreen`, `RecipeGeneratorScreen`, `ApiSetupScreen` |

---

## Resources

- **API Keys:** [Google AI Studio — Get a Gemini API Key](https://www.google.com/search?q=https%3A%2F%2Faistudio.google.com%2Fapikey)
- **Gemini Docs:** [Google AI for Developers — Gemini API Documentation](https://www.google.com/search?q=https%3A%2F%2Fai.google.dev%2Fgemini-api%2Fdocs)
- **CI Workflow:** `.github/workflows/build-apk.yml`
- **Application ID:** `com.ironpulse.workout` (`versionCode = 4`, `versionName = "2.2"`)

---

&lt;p align=&quot;center&quot;&gt;Built with ❤️ for serious training and effortless nutrition tracking.&lt;/p&gt;
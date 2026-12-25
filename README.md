# IronPulse — AI Workout, Nutrition & Progress Tracker (v2.2)

**IronPulse** is a native Android fitness, nutrition, and progress-tracking app built with **Kotlin** and **Jetpack Compose**, designed with a minimalist dark gym aesthetic (`Obsidian #0D0F12`, `Graphite #171A21`, `VoltLime #C8FF00`). It pairs an evidence-based **Google Gemini AI** coaching and nutrition engine with reliable offline fallbacks, multi-user profile isolation, and seamless in-place APK updates.

---

## Core Functionalities

### 1. Multi-User Profiles & Isolated Storage
- **Profile Picker on Launch**: Choose who is using the app right when IronPulse opens so every workout plan, diet target, meal log, body-weight entry, recipe, and personal record stays strictly separated per person.
- **Add, Switch & Remove Users**: Create new profiles anytime, switch active users from the top bar on the Home screen, or delete unused profiles cleanly.
- **Scoped Local Storage**: Each user's data is stored under an isolated directory (`users/<userId>/`), preventing cross-contamination across family members or training partners sharing a device.

### 2. AI Workout Generator & Plan Customization
- **Guided Training Questionnaire**: Captures age, gender, height, weight, experience level, primary goal, training frequency, session duration, available equipment, and injury or movement constraints—auto-saved to your profile for faster future edits.
- **Single Body-Part Focus Toggle**: Generate either a full multi-day split or a targeted routine focused on one specific muscle group.
- **Gemini-Powered Programming + Offline Engine**: Uses structured strength-and-hypertrophy coaching prompts via the Gemini REST API to build balanced routines with sets, reps, rest intervals, RPE/RIR cues, and progression guidance, falling back automatically to the built-in `WorkoutGenerator` and `ExerciseCatalog` when offline or without an API key.
- **Edit & Regenerate Single Days**: Refresh or customize an individual training day with custom notes without losing the rest of your program.
- **AI Exercise Swap**: Replace any movement inside a plan or mid-workout with an biomechanically appropriate alternative based on your equipment and goals.
- **Ask Your Coach Chat**: Context-aware AI chat linked to your active workout plan so you can ask form, substitution, warm-up, or recovery questions directly inside the app.
- **Saved Plans Library**: Save, rename, duplicate, and delete multiple workout plans per user.

### 3. Active Workout Mode, Logging & Plate Calculator
- **Live Session Runner**: Track every set in real time during your workout with pre-filled reference weights and reps from your last completed session (`getLastLogs`).
- **Built-In Vibration Rest Timer**: Stay on schedule between sets with integrated rest countdowns and haptic/vibration alerts.
- **Warm-Up & Barbell Plate Calculator**: Dedicated calculator tool (`CalculatorScreen`) to compute progressive warm-up ramp sets and exact barbell plate loading per side for your working weight.
- **Export & Share Plans**: Export any workout plan as a formatted **PDF** or **Markdown** file via `PlanExporter` and Android `FileProvider` to print, back up, or share.

### 4. AI Diet Planner & Calorie/Macro Calculator
- **3-Step Diet Questionnaire**: Collects body metrics, activity level, fitness goal (fat loss, lean bulk, maintenance, recomposition), dietary preference (Vegetarian, Non-Vegetarian, Eggetarian, Vegan, etc.), meal frequency, budget/cuisine preferences, and food allergies before generating your plan.
- **Mifflin-St Jeor TDEE & Macro Engine**: Computes BMR, TDEE, daily calorie target, and protein/carb/fat gram targets automatically (`DietCalculator`), paired with Gemini-generated daily meal plans and offline fallback templates.

### 5. Calorie Counter, Food Search & Snap-a-Meal Vision
- **Daily Calorie & Macro Dashboard**: Displays remaining calories and clean two-line progress bars for **Protein**, **Carbs**, and **Fat** against your daily goal.
- **Auto-Calculated Manual Entry**: Typing Protein, Carbs, and Fat grams automatically calculates total calories using `kcal = (4 × Protein) + (4 × Carbs) + (9 × Fat)` while still allowing manual overrides.
- **AI Food Search with Editable Portions**: Search for any dish, ingredient, or regional meal via Gemini Food Search, then adjust the portion/serving size before logging.
- **Snap-a-Meal (Camera & Gallery Vision)**: Take a photo of your plate or pick one from your gallery to get an itemized calorie and macro breakdown powered by Gemini Vision. Includes an optional short description/portion note field (e.g., *"2 rotis with 1 bowl paneer bhurji"*) that you can fill in for higher accuracy or skip entirely.
- **Date-Navigable Calorie History**: Step backward or forward across past dates right from the Calorie Counter to review, add, or edit historical meal logs.

### 6. Healthy Recipe Generator
- **Tailored Recipe Questionnaire**: Specify meal type (Breakfast, Lunch, Dinner, Snack, Post-Workout), diet goal, diet type, preferred cuisine, max cooking time, target calories and protein, number of servings, ingredients you already have on hand, and allergies/foods to avoid.
- **AI + Offline Generation**: Generates structured recipes with exact per-serving macros, ingredient quantities, and step-by-step cooking instructions.
- **Saved Recipes & One-Tap Calorie Logging**: Bookmark favorite recipes per user and log any generated or saved recipe directly into Today's Calories with a single tap.

### 7. History, Body Weight & Progress Trends
- **Body Weight Logger & Sparkline Chart**: Log weigh-ins over time and visualize your trend with an in-app Canvas sparkline chart.
- **7-Day Nutrition Averages**: Automatically summarizes your rolling 7-day average calories, protein, carbs, and fat alongside your logged days.
- **Completed Workout History**: Browse a chronological log of finished workouts, sets, reps, and total volume.
- **Automatic Strength PR & Estimated 1RM Tracking**: Scans your logged working sets to surface personal records and estimated 1-rep maxes (`e1RM`) across exercises automatically.

---

## Feature Availability: Gemini AI vs. Offline Mode

| Feature | Works Offline (No API Key) | Enhanced with Gemini API Key |
| :--- | :--- | :--- |
| Multi-User Profiles & Local Storage | Full support | Full support |
| Workout Plan Generation | Built-in `WorkoutGenerator` | Personalized AI programming |
| Active Workout, Rest Timer & Plate Calc | Full support | Full support |
| AI Exercise Swap & Single-Day Regen | Basic catalog swap | Context-aware AI swaps & edits |
| Ask Your Coach Chat | Unavailable | Full plan-aware coaching chat |
| Diet Planner & Calorie/Macro Targets | Mifflin-St Jeor + offline templates | Custom AI meal plans |
| Calorie Counter (Manual Entry & History) | Full support | Full support |
| AI Food Search & Snap-a-Meal Photo | Unavailable | Full Vision & food search |
| Healthy Recipe Generator | Built-in offline recipes | Custom goal-matched AI recipes |
| Progress Trends, Weight Chart & PRs | Full support | Full support |
| PDF & Markdown Plan Export | Full support | Full support |

---

## Setting Up the App with a Gemini API Key

IronPulse connects directly from your Android device to Google's Gemini REST API (`generativelanguage.googleapis.com`). You do not need to deploy a backend server or hardcode keys into source files.

### Step 1: Get Your Free Gemini API Key
1. Open **[Google AI Studio](https://www.google.com/search?q=https%3A%2F%2Faistudio.google.com%2Fapikey)** in your browser and sign in with your Google account.
2. Click **Create API Key** (create a new project if prompted).
3. Copy the generated key string (it typically starts with `AIza...`).

### Step 2: Configure the Key Inside IronPulse
1. Launch **IronPulse** and select (or create) your user profile.
2. Open **API Setup** by tapping the **Key** icon in the top-right corner of the Home screen (or from the bottom/navigation shortcut).
3. Paste your key into the **Gemini API Key** field. You can tap the eye icon to toggle visibility while checking for stray spaces.
4. Set the **Model Name** (default is `gemini-2.5-flash`, which supports both fast text generation and Snap-a-Meal image vision).
5. Tap **Test Connection** to run a live verification call against the Gemini API. A green confirmation banner verifies that your key and selected model are active.
6. Tap **Save** to store your configuration locally on the device.

### Step 3: Managing or Clearing Your Key
- Your API key is stored locally via `ApiKeyRepository` on your device and is only sent directly to Google's Gemini API endpoint (`https://generativelanguage.googleapis.com/v1beta/models/<model>:generateContent`).
- You can update the model name, switch keys, or tap **Clear Key** at any time from the API Setup screen.

---

## Building & Installing the APK

### Option A: Build Directly from Your Phone via GitHub Actions (No PC Required)
IronPulse includes a pre-configured workflow at `.github/workflows/build-apk.yml` that builds a signed APK automatically on GitHub's cloud runners.

1. Create a new repository on GitHub (public or private) and upload the contents of `IronPulseGeminiApp/` so that `build.gradle.kts`, `app/`, and `.github/workflows/build-apk.yml` sit at the repository root.
2. Push to the `main` or `master` branch—or open the **Actions** tab and run **Build Debug APK** manually via **Run workflow**.
3. Wait about 1–2 minutes for the job to finish (`JDK 17` + `Gradle 8.9` on `ubuntu-latest`).
4. Open the completed workflow run, scroll to **Artifacts**, and download **IronPulse-Debug-APK**.
5. Unzip the downloaded artifact on your phone and tap `app-debug.apk` to install (enable *Install unknown apps* if Android prompts you).

### Option B: Build Locally in Android Studio
1. Open the `IronPulseGeminiApp` folder in **Android Studio** (Ladybug or newer recommended).
2. Let Gradle sync using **JDK 17** and **Android SDK 35**.
3. Connect an Android device (Android 8.0 / API 26+) or start an emulator, then click **Run** or execute:

```bash
./gradlew assembleDebug
```

The APK is output to `app/build/outputs/apk/debug/app-debug.apk`.

### Seamless In-Place Updates (Keep All Your Data)
- IronPulse uses a consistent package ID (`com.ironpulse.workout`) and a committed signing keystore (`app/ironpulse.keystore`, alias `ironpulse`) configured for both `debug` and `release` builds in `app/build.gradle.kts`.
- Each release increments `versionCode` (currently `versionCode = 4`, `versionName = "2.2"`).
- **Do not uninstall the previous version** before installing a newer APK—simply install the new APK over the existing app and Android will preserve all your user profiles, workout plans, meal logs, body-weight history, saved recipes, and API key.

---

## Tech Stack & Project Structure

| Layer | Technology / Version |
| :--- | :--- |
| Language | Kotlin `2.0.20` |
| UI Framework | Jetpack Compose (`BOM 2024.09.03`) + Material 3 + Extended Icons |
| Navigation | Navigation Compose `2.8.2` |
| Build System | Gradle `8.9`, Android Gradle Plugin `8.5.2` |
| Android SDK | `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26` |
| AI Integration | Google Gemini REST API (`gemini-2.5-flash` default) |
| CI/CD | GitHub Actions (`ubuntu-latest`, Temurin JDK 17) |

### Key Package Layout (`com.ironpulse.workout`)

| Package | Responsibility | Key Files |
| :--- | :--- | :--- |
| `model` | Data classes for workouts, nutrition, recipes, and progress | `WorkoutModels.kt`, `NutritionModels.kt`, `ProgressAndRecipeModels.kt` |
| `data` | User-scoped local JSON persistence & API key storage | `UserAccountRepository.kt`, `UserProfileRepository.kt`, `WorkoutRepository.kt`, `WorkoutLogRepository.kt`, `NutritionRepository.kt`, `ProgressRepository.kt`, `ApiKeyRepository.kt` |
| `engine` | AI REST clients, offline generators, and macro math | `GeminiWorkoutService.kt`, `GeminiNutritionService.kt`, `WorkoutGenerator.kt`, `ExerciseCatalog.kt`, `DietCalculator.kt` |
| `export` | PDF and Markdown workout plan export via `FileProvider` | `PlanExporter.kt` |
| `ui` | Shared `AndroidViewModel` state and dark gym theme | `WorkoutViewModel.kt`, `theme/Theme.kt` |
| `ui.screens` | 14 Jetpack Compose screens | `UserSelectionScreen`, `HomeScreen`, `QuestionnaireScreen`, `PlanDetailScreen`, `ActiveWorkoutScreen`, `SavedWorkoutsScreen`, `CoachChatScreen`, `CalculatorScreen`, `DietQuestionnaireScreen`, `DietPlanScreen`, `CalorieCounterScreen`, `ProgressScreen`, `RecipeGeneratorScreen`, `ApiSetupScreen` |

---

## Troubleshooting

- **API Test Fails (400 / 403 / 404)**: Confirm there are no leading or trailing spaces in your API key, verify the key is active in Google AI Studio, and make sure the model name is set to a valid Gemini model such as `gemini-2.5-flash`.
- **Snap-a-Meal Estimate Seems Off**: Add a brief 5–10 word hint in the optional description dialog after selecting your photo (for example, *"200g grilled chicken breast and 1 cup cooked rice"*) to anchor portion sizes.
- **"App Not Installed" When Updating**: Ensure you are installing an APK built with the same `app/ironpulse.keystore` and a `versionCode` greater than or equal to the version currently on your phone.
- **Offline Usage**: If you have no internet connection at the gym, Active Workout Mode, Rest Timer, Plate Calculator, Manual Calorie Logging, Progress Trends, and Offline Workout/Diet/Recipe generators all continue to work without an API call.

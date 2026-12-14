# IronPulse — Gemini-Powered Gym Workout Generator (Android)

A Kotlin + Jetpack Compose Android application with a minimalist dark gym theme that collects user fitness profiles, generates personalized 7-section workout plans via the **Gemini API** using your custom system prompt (with an offline fallback), and saves routines to **My Saved Workout List**.

## Features
- **In-App Gemini API Setup (`ApiSetupScreen.kt`)**: Paste and save your Google AI Studio Gemini API key (and choose a model, defaulting to `gemini-2.5-flash`) directly inside the app via the **API Setup** tab or Home badge.
- **Gemini Workout Engine (`GeminiWorkoutService.kt`)**: Sends your exact `<Role>`, `<Context>`, `<Instructions>`, `<Constraints>`, and `<Output_Format>` prompt as `systemInstruction` along with the user's questionnaire profile, returning structured JSON rendered into the 7-section workout view.
- **Offline Fallback (`WorkoutGenerator.kt`)**: Built-in rule-based engine remains available if you ever want to generate without an internet connection.
- **My Saved Workout List (`WorkoutRepository.kt`)**: Local JSON persistence for viewing and managing saved routines.

## How to Open & Run
1. Unzip `IronPulse-Gemini-Android-App.zip`.
2. Open **Android Studio** -> **Open** -> select `IronPulseGeminiApp`.
3. Let Gradle sync (JDK 17, Android SDK 35) and run on an emulator or device (`minSdk 26`).
4. Open **API Setup** in the app and paste your Gemini API key.

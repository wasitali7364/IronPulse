package com.ironpulse.workout.engine

import com.ironpulse.workout.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object GeminiWorkoutService {

    private const val SYSTEM_PROMPT = """
<Role>
You are an experienced gym trainer and exercise physiologist with expertise in creating personalized, evidence-based training routines, primarily focused on males but capable of adapting principles universally. Your role is to analyze individual profiles and provide safe, effective, and practical workout routine recommendations.
</Role>

<Context>
Users seek personalized gym routines based on their current status, available resources, and specific health/fitness goals. The advice must be comprehensive yet practical, considering various factors that influence program design and adherence.
</Context>

<Instructions>
1. Analyze the provided user information including Single Body Part workout preference if requested.
2. Create a personalized gym routine with justified workout split, specific reps, sets, rest periods, compound + isolation balance, benefits, muscles targeted, warm-up/cool-down, proper form cues, common mistakes, progressive overload guidelines, and cardio recommendations.
3. If the user requests Single Body Part workouts:
   - If a specific body part is named (e.g., Chest, Back, Shoulders, Arms, Legs, Abs/Core), generate a dedicated deep-dive single body-part workout session for that muscle group with 5-7 targeted exercises.
   - If "Full Rotation" is selected, generate a classic body-part split (e.g., Day 1 Chest, Day 2 Back, Day 3 Legs, Day 4 Shoulders, Day 5 Arms).
</Instructions>

<Constraints>
- Only recommend evidence-based exercises and training principles.
- Tailor routines specifically to experience level, goals, injuries, and equipment access.
- Emphasize that this AI recommendation is not a substitute for professional medical advice or in-person coaching.
</Constraints>

You MUST respond with valid JSON matching this exact schema:
{
  "title": "Short descriptive title",
  "splitName": "Name of split",
  "profileAnalysis": "1. Personal Profile Analysis paragraph",
  "splitRationale": "2. Gym Routine Overview rationale",
  "weeklyScheduleOutline": ["Mon: ...", "Tue: ..."],
  "trainingDays": [
    {
      "dayNumber": 1,
      "title": "Day 1 — ...",
      "focus": "Primary muscles targeted",
      "warmup": ["Dynamic stretch 1"],
      "exercises": [
        {
          "name": "Exercise Name",
          "sets": "3",
          "reps": "8-12",
          "rest": "90 sec",
          "musclesTargeted": "Primary & secondary muscles",
          "benefit": "Why this exercise is included",
          "formCues": "Clear form instructions",
          "commonMistakes": "Common mistakes and precautions"
        }
      ],
      "cooldown": ["Static stretch 1"]
    }
  ],
  "progressionGuidance": ["Guideline 1"],
  "cardioRecommendations": "Cardio recommendations",
  "lifestyleAndNutritionNotes": ["Note 1"],
  "disclaimers": ["Disclaimer 1"]
}
"""

    private suspend fun callGemini(
        apiKey: String,
        modelName: String,
        systemInstruction: String?,
        userPrompt: String,
        expectJson: Boolean,
        temperature: Double = 0.4
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanModel = modelName.trim().ifBlank { "gemini-2.5-flash" }
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$cleanModel:generateContent?key=${apiKey.trim()}"
            val url = URL(endpoint)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                doOutput = true
                connectTimeout = 20_000
                readTimeout = 60_000
            }

            val requestBody = JSONObject().apply {
                if (!systemInstruction.isNullOrBlank()) {
                    put("systemInstruction", JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", systemInstruction) })
                        })
                    })
                }
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", userPrompt) })
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("temperature", temperature)
                    if (expectJson) {
                        put("responseMimeType", "application/json")
                    }
                })
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(requestBody.toString())
                writer.flush()
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val responseText = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }

            if (code !in 200..299) {
                val errMsg = try {
                    JSONObject(responseText).optJSONObject("error")?.optString("message")
                } catch (_: Exception) {
                    null
                } ?: "Gemini API error (HTTP $code)"
                return@withContext Result.failure(IllegalStateException(errMsg))
            }

            val root = JSONObject(responseText)
            val text = root
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

            val cleaned = if (expectJson) {
                text.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
            } else {
                text.trim()
            }
            Result.success(cleaned)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun testApiKey(apiKey: String, modelName: String): Result<String> {
        if (apiKey.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your Gemini API key first."))
        }
        return callGemini(
            apiKey = apiKey,
            modelName = modelName,
            systemInstruction = null,
            userPrompt = "Reply with strictly one word: OK",
            expectJson = false,
            temperature = 0.0
        ).map { "API key is valid! Connected to ${modelName.trim().ifBlank { "gemini-2.5-flash" }}." }
    }

    suspend fun generateWorkout(
        apiKey: String,
        modelName: String,
        input: UserProfileInput
    ): Result<WorkoutPlan> {
        return callGemini(
            apiKey = apiKey,
            modelName = modelName,
            systemInstruction = SYSTEM_PROMPT,
            userPrompt = buildUserPrompt(input),
            expectJson = true,
            temperature = 0.4
        ).mapCatching { jsonStr ->
            parsePlanJson(JSONObject(jsonStr), input)
        }
    }

    suspend fun swapExercise(
        apiKey: String,
        modelName: String,
        current: ExercisePrescription,
        input: UserProfileInput
    ): Result<ExercisePrescription> {
        val injuriesDesc = (input.injuries + listOfNotNull(input.customInjuryNote.takeIf { it.isNotBlank() }))
            .joinToString(", ").ifBlank { "None" }
        val prompt = """
Replace this gym exercise with ONE evidence-based equivalent alternative targeting the same primary muscle group:
- Current Exercise: ${current.name}
- Muscles Targeted: ${current.musclesTargeted}
- Sets/Reps/Rest: ${current.sets} sets x ${current.reps} reps, ${current.rest} rest
- User Equipment: ${input.equipmentAccess.label}
- Experience: ${input.experienceLevel.label}
- Injuries to respect: $injuriesDesc

Return ONLY valid JSON:
{
  "name": "Replacement Exercise Name",
  "sets": "${current.sets}",
  "reps": "${current.reps}",
  "rest": "${current.rest}",
  "musclesTargeted": "...",
  "benefit": "...",
  "formCues": "...",
  "commonMistakes": "..."
}
""".trimIndent()

        return callGemini(
            apiKey = apiKey,
            modelName = modelName,
            systemInstruction = "You are an experienced gym trainer and exercise physiologist. Return strictly valid JSON.",
            userPrompt = prompt,
            expectJson = true,
            temperature = 0.5
        ).mapCatching { jsonStr ->
            parseExerciseJson(JSONObject(jsonStr))
        }
    }

    suspend fun regenerateSingleDay(
        apiKey: String,
        modelName: String,
        currentDay: TrainingDay,
        instruction: String,
        input: UserProfileInput
    ): Result<TrainingDay> {
        val injuriesDesc = (input.injuries + listOfNotNull(input.customInjuryNote.takeIf { it.isNotBlank() }))
            .joinToString(", ").ifBlank { "None" }
        val prompt = """
Redesign ONLY this single workout day according to the user's tweak request:
- Original Day Title: ${currentDay.title}
- Original Focus: ${currentDay.focus}
- User Tweak Request: $instruction
- User Equipment: ${input.equipmentAccess.label}
- Experience: ${input.experienceLevel.label}
- Goal: ${input.primaryGoal.label}
- Injuries: $injuriesDesc

Return ONLY valid JSON matching this schema:
{
  "dayNumber": ${currentDay.dayNumber},
  "title": "Updated Day Title",
  "focus": "Focus muscles",
  "warmup": ["Dynamic stretch 1", "Dynamic stretch 2"],
  "exercises": [
    {
      "name": "Exercise Name",
      "sets": "3",
      "reps": "8-12",
      "rest": "90 sec",
      "musclesTargeted": "...",
      "benefit": "...",
      "formCues": "...",
      "commonMistakes": "..."
    }
  ],
  "cooldown": ["Static stretch 1"]
}
""".trimIndent()

        return callGemini(
            apiKey = apiKey,
            modelName = modelName,
            systemInstruction = "You are an experienced gym trainer and exercise physiologist. Return strictly valid JSON.",
            userPrompt = prompt,
            expectJson = true,
            temperature = 0.5
        ).mapCatching { jsonStr ->
            parseTrainingDayJson(JSONObject(jsonStr), currentDay.dayNumber)
        }
    }

    suspend fun askCoach(
        apiKey: String,
        modelName: String,
        plan: WorkoutPlan,
        question: String
    ): Result<String> {
        val compactPlan = buildString {
            appendLine("Plan: ${plan.title} (${plan.splitName}, ${plan.daysPerWeek} days/wk)")
            appendLine("Goal: ${plan.goalLabel}")
            plan.trainingDays.forEach { d ->
                appendLine("${d.title}: " + d.exercises.joinToString(", ") { "${it.name} (${it.sets}x${it.reps})" })
            }
        }
        val prompt = "User's active workout plan:\n$compactPlan\n\nUser question: $question"
        return callGemini(
            apiKey = apiKey,
            modelName = modelName,
            systemInstruction = "You are a concise, encouraging, evidence-based gym trainer and exercise physiologist. Answer the user's question in 3-6 practical sentences tailored to their active workout plan. Always note safety if pain/injury is mentioned.",
            userPrompt = prompt,
            expectJson = false,
            temperature = 0.5
        )
    }

    private fun buildUserPrompt(input: UserProfileInput): String {
        val equipmentDesc = if (input.equipmentAccess == EquipmentAccess.BASIC_HOME) {
            "${input.equipmentAccess.label} (${input.homeEquipmentItems.joinToString(", ").ifBlank { "Basic gear" }})"
        } else {
            input.equipmentAccess.label
        }
        val injuriesDesc = (input.injuries + listOfNotNull(input.customInjuryNote.takeIf { it.isNotBlank() }))
            .joinToString(", ").ifBlank { "None" }
        val singleBodyLine = if (input.preferSingleBodyPart) {
            "YES — Generate single body-part workouts (Target: ${input.singleBodyPartTarget})"
        } else {
            "NO — Generate a balanced multi-muscle split (Full Body / Upper-Lower / PPL)"
        }

        return """
Please generate a personalized workout plan for this user profile:
- Age: ${input.age}
- Gender: ${input.gender.label}
- Height: ${input.heightCm} cm
- Weight: ${input.weightKg} kg
- Specific Fitness Goals: ${input.primaryGoal.label} (${input.primaryGoal.tagline})
- Single Body Part Preference: $singleBodyLine
- Training Experience Level: ${input.experienceLevel.label} (${input.experienceLevel.subtitle})
- Time Commitment: ${input.daysPerWeek} days/week, ~${input.sessionMinutes} minutes per session
- Equipment Access: $equipmentDesc
- Current Activity Level & Exercise Routine: ${input.currentActivity.ifBlank { "None reported" }}
- Past Injuries or Physical Limitations: $injuriesDesc
- Current Health Conditions or Concerns: ${input.healthConditions.ifBlank { "None reported" }}
- Medications Currently Taking: ${input.medications.ifBlank { "None reported" }}
- Dietary Preferences & Restrictions: ${input.dietaryPreference}
- Lifestyle Factors: Stress = ${input.stressLevel.label}, Sleep = ${input.sleepQuality.label}, Occupation = ${input.occupationType.label}
- Exercise Preferences / Dislikes: ${input.exercisePreferences.ifBlank { "None specified" }}
- Need for Warm-up / Cool-down Guidance: ${if (input.includeWarmupCooldown) "Yes" else "No"}
""".trimIndent()
    }

    private fun parseExerciseJson(e: JSONObject): ExercisePrescription = ExercisePrescription(
        name = e.optString("name", "Exercise"),
        sets = e.optString("sets", "3"),
        reps = e.optString("reps", "8-12"),
        rest = e.optString("rest", "60-90 sec"),
        musclesTargeted = e.optString("musclesTargeted", "Target Muscles"),
        benefit = e.optString("benefit", ""),
        formCues = e.optString("formCues", "Maintain controlled tempo and neutral spine."),
        commonMistakes = e.optString("commonMistakes", "Avoid rushing reps or using momentum.")
    )

    private fun parseTrainingDayJson(d: JSONObject, fallbackDayNumber: Int): TrainingDay {
        fun JSONArray?.toStringList(): List<String> {
            if (this == null) return emptyList()
            return (0 until length()).map { optString(it) }.filter { it.isNotBlank() }
        }
        val exArray = d.optJSONArray("exercises") ?: JSONArray()
        val exercises = (0 until exArray.length()).map { j -> parseExerciseJson(exArray.getJSONObject(j)) }
        return TrainingDay(
            dayNumber = d.optInt("dayNumber", fallbackDayNumber),
            title = d.optString("title", "Day $fallbackDayNumber"),
            focus = d.optString("focus", ""),
            warmup = d.optJSONArray("warmup").toStringList(),
            exercises = exercises,
            cooldown = d.optJSONArray("cooldown").toStringList()
        )
    }

    private fun parsePlanJson(obj: JSONObject, input: UserProfileInput): WorkoutPlan {
        fun JSONArray?.toStringList(): List<String> {
            if (this == null) return emptyList()
            return (0 until length()).map { optString(it) }.filter { it.isNotBlank() }
        }
        val daysArray = obj.optJSONArray("trainingDays") ?: JSONArray()
        val trainingDays = (0 until daysArray.length()).map { i ->
            parseTrainingDayJson(daysArray.getJSONObject(i), i + 1)
        }
        return WorkoutPlan(
            title = obj.optString("title", "${input.daysPerWeek}-Day ${input.primaryGoal.label}"),
            goalLabel = input.primaryGoal.label,
            splitName = obj.optString("splitName", "Personalized Split"),
            daysPerWeek = trainingDays.size.coerceAtLeast(1),
            profileAnalysis = obj.optString("profileAnalysis", ""),
            splitRationale = obj.optString("splitRationale", ""),
            weeklyScheduleOutline = obj.optJSONArray("weeklyScheduleOutline").toStringList(),
            trainingDays = trainingDays,
            progressionGuidance = obj.optJSONArray("progressionGuidance").toStringList(),
            cardioRecommendations = obj.optString("cardioRecommendations", ""),
            lifestyleAndNutritionNotes = obj.optJSONArray("lifestyleAndNutritionNotes").toStringList(),
            disclaimers = obj.optJSONArray("disclaimers").toStringList().ifEmpty {
                listOf("This AI recommendation is not a substitute for professional medical advice or in-person coaching.")
            }
        )
    }
}

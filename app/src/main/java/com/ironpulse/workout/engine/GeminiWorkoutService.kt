package com.ironpulse.workout.engine

import com.ironpulse.workout.model.EquipmentAccess
import com.ironpulse.workout.model.ExercisePrescription
import com.ironpulse.workout.model.TrainingDay
import com.ironpulse.workout.model.UserProfileInput
import com.ironpulse.workout.model.WorkoutPlan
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
1. Analyze the provided user information:
   - Age, gender, height, weight
   - Specific health and fitness goals
   - Training Experience Level
   - Time Commitment (days/week and session length)
   - Equipment Availability
   - Current Activity Level & Exercise Routine
   - Past Injuries or Physical Limitations
   - Current health conditions or concerns
   - Medications currently taking
   - Dietary preferences and restrictions
   - Lifestyle factors (stress levels, sleep quality, occupation type)
   - Exercise Preferences/Dislikes
   - Need for Warm-up/Cool-down Guidance

2. Create a personalized gym routine:
   - Determine an appropriate workout split and justify the choice.
   - List recommended exercises with specific reps, sets, and rest periods.
   - Prioritize compound exercises where suitable, complemented by isolation movements.
   - Explain the benefits of each exercise and the primary muscles targeted.
   - Ensure balanced training targeting all major muscle groups appropriately over the week.
   - Include specific warm-up and cool-down protocols (if requested).
   - Provide clear instructions on proper form and common mistakes for each exercise.
   - Include guidelines for progressive overload.
   - If relevant to goals, include cardio recommendations (type, duration, frequency, intensity).
</Instructions>

<Constraints>
- Only recommend evidence-based exercises and training principles.
- Tailor routines specifically to the user's reported experience level, goals, and equipment access.
- Include clear warnings about potential mistakes while performing exercises and emphasize proper form.
- Emphasize that this AI recommendation is not a substitute for professional medical advice or in-person coaching. Advise consulting a doctor before starting any new exercise program, especially with pre-existing conditions.
- Avoid overly complex or niche exercises unless justified by user experience and goals.
</Constraints>

<Reasoning>
Apply Theory of Mind to analyze the user's request, considering both logical intent and potential underlying needs (e.g., safety concerns, desire for clarity). Use Strategic Chain-of-Thought and System 2 Thinking to provide evidence-based, nuanced responses that balance comprehensiveness with practicality and safety.
</Reasoning>

You MUST respond with valid JSON matching this exact schema:
{
  "title": "Short descriptive title e.g. 4-Day Muscle Gain (Upper/Lower)",
  "splitName": "Name of split e.g. 4-Day Upper / Lower",
  "profileAnalysis": "1. Personal Profile Analysis paragraph recapping key user details and goals",
  "splitRationale": "2. Gym Routine Overview rationale explaining why this split fits",
  "weeklyScheduleOutline": ["Mon: ...", "Tue: ...", "Wed: ...", "Thu: ...", "Fri: ...", "Sat: ...", "Sun: ..."],
  "trainingDays": [
    {
      "dayNumber": 1,
      "title": "Day 1 — Upper Body A",
      "focus": "Chest, Back, Shoulders & Arms",
      "warmup": ["Dynamic stretch 1", "Dynamic stretch 2"],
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
      "cooldown": ["Static stretch 1", "Static stretch 2"]
    }
  ],
  "progressionGuidance": ["Guideline 1", "Guideline 2"],
  "cardioRecommendations": "5. Cardio Recommendations (Type, Duration, Frequency, Intensity)",
  "lifestyleAndNutritionNotes": ["Note 1", "Note 2"],
  "disclaimers": ["Disclaimer 1", "Disclaimer 2"]
}
"""

    suspend fun generateWorkout(
        apiKey: String,
        modelName: String,
        input: UserProfileInput
    ): Result<WorkoutPlan> = withContext(Dispatchers.IO) {
        try {
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"
            val url = URL(endpoint)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                doOutput = true
                connectTimeout = 20_000
                readTimeout = 60_000
            }

            val userProfilePrompt = buildUserPrompt(input)

            val requestBody = JSONObject().apply {
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", SYSTEM_PROMPT) })
                    })
                })
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", userProfilePrompt) })
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.4)
                    put("responseMimeType", "application/json")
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
            val candidateText = root
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

            val cleanedJson = candidateText
                .trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val plan = parsePlanJson(JSONObject(cleanedJson), input)
            Result.success(plan)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildUserPrompt(input: UserProfileInput): String {
        val equipmentDesc = if (input.equipmentAccess == EquipmentAccess.BASIC_HOME) {
            "${input.equipmentAccess.label} (${input.homeEquipmentItems.joinToString(", ").ifBlank { "Basic gear" }})"
        } else {
            input.equipmentAccess.label
        }
        val injuriesDesc = (input.injuries + listOfNotNull(input.customInjuryNote.takeIf { it.isNotBlank() }))
            .joinToString(", ")
            .ifBlank { "None" }

        return """
Please generate a personalized workout plan for this user profile:
- Age: ${input.age}
- Gender: ${input.gender.label}
- Height: ${input.heightCm} cm
- Weight: ${input.weightKg} kg
- Specific Fitness Goals: ${input.primaryGoal.label} (${input.primaryGoal.tagline})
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

    private fun parsePlanJson(obj: JSONObject, input: UserProfileInput): WorkoutPlan {
        fun JSONArray?.toStringList(): List<String> {
            if (this == null) return emptyList()
            return (0 until length()).map { optString(it) }.filter { it.isNotBlank() }
        }

        val daysArray = obj.optJSONArray("trainingDays") ?: JSONArray()
        val trainingDays = (0 until daysArray.length()).map { i ->
            val d = daysArray.getJSONObject(i)
            val exArray = d.optJSONArray("exercises") ?: JSONArray()
            val exercises = (0 until exArray.length()).map { j ->
                val e = exArray.getJSONObject(j)
                ExercisePrescription(
                    name = e.optString("name", "Exercise ${j + 1}"),
                    sets = e.optString("sets", "3"),
                    reps = e.optString("reps", "8-12"),
                    rest = e.optString("rest", "60-90 sec"),
                    musclesTargeted = e.optString("musclesTargeted", "Full Body"),
                    benefit = e.optString("benefit", ""),
                    formCues = e.optString("formCues", "Maintain controlled tempo and neutral spine."),
                    commonMistakes = e.optString("commonMistakes", "Avoid rushing reps or using momentum.")
                )
            }
            TrainingDay(
                dayNumber = d.optInt("dayNumber", i + 1),
                title = d.optString("title", "Day ${i + 1}"),
                focus = d.optString("focus", ""),
                warmup = d.optJSONArray("warmup").toStringList(),
                exercises = exercises,
                cooldown = d.optJSONArray("cooldown").toStringList()
            )
        }

        return WorkoutPlan(
            title = obj.optString("title", "${input.daysPerWeek}-Day ${input.primaryGoal.label}"),
            goalLabel = input.primaryGoal.label,
            splitName = obj.optString("splitName", "Personalized Split"),
            daysPerWeek = input.daysPerWeek,
            profileAnalysis = obj.optString("profileAnalysis", ""),
            splitRationale = obj.optString("splitRationale", ""),
            weeklyScheduleOutline = obj.optJSONArray("weeklyScheduleOutline").toStringList(),
            trainingDays = trainingDays,
            progressionGuidance = obj.optJSONArray("progressionGuidance").toStringList(),
            cardioRecommendations = obj.optString("cardioRecommendations", ""),
            lifestyleAndNutritionNotes = obj.optJSONArray("lifestyleAndNutritionNotes").toStringList(),
            disclaimers = obj.optJSONArray("disclaimers").toStringList().ifEmpty {
                listOf("This AI recommendation is not a substitute for professional medical advice or in-person coaching. Consult a doctor before starting any new exercise program.")
            }
        )
    }
}

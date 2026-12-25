package com.ironpulse.workout.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.ironpulse.workout.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object GeminiNutritionService {

    suspend fun generateDietPlan(
        apiKey: String,
        modelName: String,
        input: DietQuestionnaireInput
    ): Result<DietPlan> = withContext(Dispatchers.IO) {
        try {
            val targets = DietCalculator.calculateTargets(input)
            val prompt = """
You are a certified sports nutritionist. Build a practical, appetizing daily diet plan tailored to this user:
- Age: ${input.age}, Gender: ${input.gender.label}, Height: ${input.heightCm} cm, Weight: ${input.weightKg} kg
- Activity Level: ${input.activityLevel.label} (${input.activityLevel.subtitle})
- Goal: ${input.dietGoal.label} (${input.dietGoal.tagline})
- Calculated Targets (MUST match these closely):
  * BMR: ${targets.bmr} kcal, TDEE: ${targets.tdee} kcal
  * Target Calories: ${targets.targetCalories} kcal/day
  * Protein: ${targets.proteinGrams}g, Carbs: ${targets.carbsGrams}g, Fat: ${targets.fatGrams}g, Fiber: ${targets.fiberGrams}g, Water: ${targets.waterLiters}L
- Diet Type: ${input.dietType}
- Cuisine Style: ${input.cuisineStyle}
- Meals Per Day: ${input.mealsPerDay}
- Budget Level: ${input.budgetLevel}
- Allergies / Dislikes: ${input.allergiesOrDislikes.ifBlank { "None" }}
- Health Conditions: ${input.healthConditions.ifBlank { "None" }}
- Supplements Preference: ${input.supplements.ifBlank { "None" }}

Return ONLY valid JSON matching this exact schema:
{
  "summary": "2-3 sentence summary explaining the calorie target and macro strategy",
  "meals": [
    {
      "mealName": "Breakfast",
      "timing": "8:00 AM",
      "foods": "Exact foods with practical household portions (grams/cups/pieces)",
      "calories": 500,
      "proteinGrams": 35,
      "carbsGrams": 50,
      "fatGrams": 15
    }
  ],
  "groceryTips": ["Tip 1", "Tip 2", "Tip 3"],
  "hydrationAndSupplements": ["Hydration tip", "Supplement note"],
  "disclaimer": "Clear medical/nutrition disclaimer"
}
""".trimIndent()

            val jsonText = postGemini(apiKey, modelName, prompt, null).getOrThrow()
            val obj = JSONObject(jsonText)
            val mealsArr = obj.optJSONArray("meals") ?: JSONArray()
            val meals = (0 until mealsArr.length()).map { i ->
                val m = mealsArr.getJSONObject(i)
                DietMealItem(
                    mealName = m.optString("mealName", "Meal ${i + 1}"),
                    timing = m.optString("timing", ""),
                    foods = m.optString("foods", ""),
                    calories = m.optInt("calories", 0),
                    proteinGrams = m.optInt("proteinGrams", 0),
                    carbsGrams = m.optInt("carbsGrams", 0),
                    fatGrams = m.optInt("fatGrams", 0)
                )
            }
            fun JSONArray?.toList(): List<String> = if (this == null) emptyList() else (0 until length()).map { optString(it) }.filter { it.isNotBlank() }

            Result.success(
                DietPlan(
                    goalLabel = input.dietGoal.label,
                    dietType = input.dietType,
                    targets = targets,
                    summary = obj.optString("summary", "Personalized ${targets.targetCalories} kcal diet plan."),
                    meals = meals,
                    groceryTips = obj.optJSONArray("groceryTips").toList(),
                    hydrationAndSupplements = obj.optJSONArray("hydrationAndSupplements").toList(),
                    disclaimer = obj.optString("disclaimer", "For educational fitness planning only; consult a doctor or dietitian for medical advice.")
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun searchFoods(
        apiKey: String,
        modelName: String,
        query: String
    ): Result<List<FoodSearchResult>> = withContext(Dispatchers.IO) {
        try {
            val prompt = """
You are a nutrition database assistant. The user searched for: "$query".
Return 5 common, relatable food matches (including Indian and standard preparations if applicable) with accurate nutritional values for a clear base serving (prefer 100g or 1 standard piece/bowl with its gram weight).

Return ONLY valid JSON:
{
  "results": [
    {
      "name": "Paneer Bhurji (Home-style)",
      "baseServingLabel": "100g",
      "baseGrams": 100,
      "calories": 215,
      "proteinGrams": 14,
      "carbsGrams": 5,
      "fatGrams": 15,
      "fiberGrams": 1
    }
  ]
}
""".trimIndent()

            val jsonText = postGemini(apiKey, modelName, prompt, null).getOrThrow()
            val obj = JSONObject(jsonText)
            val arr = obj.optJSONArray("results") ?: JSONArray()
            val list = (0 until arr.length()).map { i ->
                val it = arr.getJSONObject(i)
                FoodSearchResult(
                    name = it.optString("name", query),
                    baseServingLabel = it.optString("baseServingLabel", "100g"),
                    baseGrams = it.optInt("baseGrams", 100).coerceAtLeast(1),
                    calories = it.optInt("calories", 0),
                    proteinGrams = it.optInt("proteinGrams", 0),
                    carbsGrams = it.optInt("carbsGrams", 0),
                    fatGrams = it.optInt("fatGrams", 0),
                    fiberGrams = it.optInt("fiberGrams", 0)
                )
            }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun analyzeMealPhoto(
        context: Context,
        apiKey: String,
        modelName: String,
        imageUri: Uri,
        userGoalLabel: String,
        userDescription: String = ""
    ): Result<MealLogEntry> = withContext(Dispatchers.IO) {
        try {
            val base64Jpeg = compressUriToBase64(context, imageUri)
                ?: return@withContext Result.failure(IllegalArgumentException("Could not read selected image."))

            val extraContext = if (userDescription.isNotBlank()) {
                "User's description & portion note (trust these portion/ingredient clues carefully): "$userDescription"."
            } else {
                "No extra text note provided; estimate portions visually from the photo."
            }

            val prompt = """
You are a sports nutritionist analyzing a meal photo. Identify every visible food item, estimate realistic portion sizes, and provide a detailed nutrient breakdown.
User's fitness goal: $userGoalLabel.
$extraContext

Return ONLY valid JSON matching this exact schema:
{
  "mealTitle": "Short descriptive meal name",
  "calories": 520,
  "proteinGrams": 32,
  "carbsGrams": 54,
  "fatGrams": 18,
  "fiberGrams": 7,
  "sugarGrams": 6,
  "sodiumMg": 640,
  "micronutrients": "Key vitamins & minerals present (e.g., Iron, Potassium, Vitamin B12, Vitamin C)",
  "coachNote": "1-2 sentence practical nutrition note tailored to their $userGoalLabel goal",
  "items": [
    {
      "name": "Grilled Chicken Breast",
      "portion": "~150g",
      "calories": 248,
      "proteinGrams": 46,
      "carbsGrams": 0,
      "fatGrams": 5
    }
  ]
}
""".trimIndent()

            val jsonText = postGemini(apiKey, modelName, prompt, base64Jpeg).getOrThrow()
            val obj = JSONObject(jsonText)
            val itemsArr = obj.optJSONArray("items") ?: JSONArray()
            val items = (0 until itemsArr.length()).map { i ->
                val it = itemsArr.getJSONObject(i)
                FoodBreakdownItem(
                    name = it.optString("name", "Food item"),
                    portion = it.optString("portion", "1 serving"),
                    calories = it.optInt("calories", 0),
                    proteinGrams = it.optInt("proteinGrams", 0),
                    carbsGrams = it.optInt("carbsGrams", 0),
                    fatGrams = it.optInt("fatGrams", 0)
                )
            }
            val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            Result.success(
                MealLogEntry(
                    dateKey = todayKey,
                    mealTitle = obj.optString("mealTitle", "Analyzed Meal"),
                    calories = obj.optInt("calories", 0),
                    proteinGrams = obj.optInt("proteinGrams", 0),
                    carbsGrams = obj.optInt("carbsGrams", 0),
                    fatGrams = obj.optInt("fatGrams", 0),
                    fiberGrams = obj.optInt("fiberGrams", 0),
                    sugarGrams = obj.optInt("sugarGrams", 0),
                    sodiumMg = obj.optInt("sodiumMg", 0),
                    micronutrients = obj.optString("micronutrients", ""),
                    coachNote = obj.optString("coachNote", ""),
                    items = items
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun compressUriToBase64(context: Context, uri: Uri): String? {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val original = inputStream.use { BitmapFactory.decodeStream(it) } ?: return null
        val maxDim = 1024
        val scale = minOf(maxDim.toFloat() / original.width, maxDim.toFloat() / original.height, 1f)
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(original, (original.width * scale).toInt(), (original.height * scale).toInt(), true)
        } else {
            original
        }
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }

    private fun postGemini(
        apiKey: String,
        modelName: String,
        prompt: String,
        base64Image: String?
    ): Result<String> {
        val cleanModel = modelName.trim().ifBlank { "gemini-2.5-flash" }
        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$cleanModel:generateContent?key=${apiKey.trim()}"
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            doOutput = true
            connectTimeout = 25_000
            readTimeout = 60_000
        }

        val parts = JSONArray().apply {
            put(JSONObject().apply { put("text", prompt) })
            if (base64Image != null) {
                put(JSONObject().apply {
                    put("inlineData", JSONObject().apply {
                        put("mimeType", "image/jpeg")
                        put("data", base64Image)
                    })
                })
            }
        }

        val requestBody = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("parts", parts)
                })
            })
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.3)
                put("responseMimeType", "application/json")
            })
        }

        OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
            it.write(requestBody.toString())
            it.flush()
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
            return Result.failure(IllegalStateException(errMsg))
        }

        val text = JSONObject(responseText)
            .getJSONArray("candidates")
            .getJSONObject(0)
            .getJSONObject("content")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        return Result.success(text)
    }
}

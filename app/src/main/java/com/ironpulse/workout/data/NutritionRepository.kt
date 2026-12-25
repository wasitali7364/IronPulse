package com.ironpulse.workout.data

import android.content.Context
import com.ironpulse.workout.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class NutritionRepository(private val context: Context) {

    private var currentUserId: String = "default_user"

    private val _dietPlan = MutableStateFlow<DietPlan?>(null)
    val dietPlan: StateFlow<DietPlan?> = _dietPlan.asStateFlow()

    private val _mealLogs = MutableStateFlow<List<MealLogEntry>>(emptyList())
    val mealLogs: StateFlow<List<MealLogEntry>> = _mealLogs.asStateFlow()

    private val _savedRecipes = MutableStateFlow<List<GeneratedRecipe>>(emptyList())
    val savedRecipes: StateFlow<List<GeneratedRecipe>> = _savedRecipes.asStateFlow()

    fun setActiveUser(userId: String) {
        currentUserId = userId
        _dietPlan.value = loadDietPlan()
        _mealLogs.value = loadMealLogs()
        _savedRecipes.value = loadSavedRecipes()
    }

    private fun userDir(): File = File(context.filesDir, "users/$currentUserId").apply { mkdirs() }
    private fun dietFile(): File = File(userDir(), "diet_plan.json")
    private fun mealsFile(): File = File(userDir(), "meal_logs.json")
    private fun recipesFile(): File = File(userDir(), "saved_recipes.json")

    fun saveDietPlan(plan: DietPlan) {
        _dietPlan.value = plan
        val obj = JSONObject().apply {
            put("id", plan.id)
            put("createdAtEpochMs", plan.createdAtEpochMs)
            put("goalLabel", plan.goalLabel)
            put("dietType", plan.dietType)
            put("targets", JSONObject().apply {
                put("bmr", plan.targets.bmr)
                put("tdee", plan.targets.tdee)
                put("targetCalories", plan.targets.targetCalories)
                put("proteinGrams", plan.targets.proteinGrams)
                put("carbsGrams", plan.targets.carbsGrams)
                put("fatGrams", plan.targets.fatGrams)
                put("fiberGrams", plan.targets.fiberGrams)
                put("waterLiters", plan.targets.waterLiters)
            })
            put("summary", plan.summary)
            put("meals", JSONArray().apply {
                plan.meals.forEach { m ->
                    put(JSONObject().apply {
                        put("mealName", m.mealName)
                        put("timing", m.timing)
                        put("foods", m.foods)
                        put("calories", m.calories)
                        put("proteinGrams", m.proteinGrams)
                        put("carbsGrams", m.carbsGrams)
                        put("fatGrams", m.fatGrams)
                    })
                }
            })
            put("groceryTips", JSONArray(plan.groceryTips))
            put("hydrationAndSupplements", JSONArray(plan.hydrationAndSupplements))
            put("disclaimer", plan.disclaimer)
        }
        dietFile().writeText(obj.toString(), Charsets.UTF_8)
    }

    fun addMealLog(entry: MealLogEntry) {
        val updated = listOf(entry) + _mealLogs.value
        _mealLogs.value = updated
        persistMeals(updated)
    }

    fun deleteMealLog(id: String) {
        val updated = _mealLogs.value.filterNot { it.id == id }
        _mealLogs.value = updated
        persistMeals(updated)
    }

    private fun loadDietPlan(): DietPlan? {
        val file = dietFile()
        if (!file.exists()) return null
        return try {
            val obj = JSONObject(file.readText(Charsets.UTF_8))
            val t = obj.getJSONObject("targets")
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
            fun JSONArray?.toList(): List<String> = if (this == null) emptyList() else (0 until length()).map { optString(it) }
            DietPlan(
                id = obj.optString("id"),
                createdAtEpochMs = obj.optLong("createdAtEpochMs", System.currentTimeMillis()),
                goalLabel = obj.optString("goalLabel"),
                dietType = obj.optString("dietType"),
                targets = MacroTargets(
                    bmr = t.optInt("bmr", 1700),
                    tdee = t.optInt("tdee", 2300),
                    targetCalories = t.optInt("targetCalories", 2000),
                    proteinGrams = t.optInt("proteinGrams", 150),
                    carbsGrams = t.optInt("carbsGrams", 200),
                    fatGrams = t.optInt("fatGrams", 65),
                    fiberGrams = t.optInt("fiberGrams", 30),
                    waterLiters = t.optDouble("waterLiters", 3.0)
                ),
                summary = obj.optString("summary"),
                meals = meals,
                groceryTips = obj.optJSONArray("groceryTips").toList(),
                hydrationAndSupplements = obj.optJSONArray("hydrationAndSupplements").toList(),
                disclaimer = obj.optString("disclaimer")
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun persistMeals(list: List<MealLogEntry>) {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(JSONObject().apply {
                put("id", m.id)
                put("dateKey", m.dateKey)
                put("timestampMs", m.timestampMs)
                put("mealTitle", m.mealTitle)
                put("calories", m.calories)
                put("proteinGrams", m.proteinGrams)
                put("carbsGrams", m.carbsGrams)
                put("fatGrams", m.fatGrams)
                put("fiberGrams", m.fiberGrams)
                put("sugarGrams", m.sugarGrams)
                put("sodiumMg", m.sodiumMg)
                put("micronutrients", m.micronutrients)
                put("coachNote", m.coachNote)
                put("items", JSONArray().apply {
                    m.items.forEach { it ->
                        put(JSONObject().apply {
                            put("name", it.name)
                            put("portion", it.portion)
                            put("calories", it.calories)
                            put("proteinGrams", it.proteinGrams)
                            put("carbsGrams", it.carbsGrams)
                            put("fatGrams", it.fatGrams)
                        })
                    }
                })
            })
        }
        mealsFile().writeText(arr.toString(), Charsets.UTF_8)
    }

    private fun loadMealLogs(): List<MealLogEntry> {
        val file = mealsFile()
        if (!file.exists()) return emptyList()
        return try {
            val arr = JSONArray(file.readText(Charsets.UTF_8))
            (0 until arr.length()).map { i ->
                val m = arr.getJSONObject(i)
                val itemsArr = m.optJSONArray("items") ?: JSONArray()
                val items = (0 until itemsArr.length()).map { j ->
                    val it = itemsArr.getJSONObject(j)
                    FoodBreakdownItem(
                        name = it.optString("name"),
                        portion = it.optString("portion"),
                        calories = it.optInt("calories"),
                        proteinGrams = it.optInt("proteinGrams"),
                        carbsGrams = it.optInt("carbsGrams"),
                        fatGrams = it.optInt("fatGrams")
                    )
                }
                MealLogEntry(
                    id = m.optString("id"),
                    dateKey = m.optString("dateKey"),
                    timestampMs = m.optLong("timestampMs"),
                    mealTitle = m.optString("mealTitle"),
                    calories = m.optInt("calories"),
                    proteinGrams = m.optInt("proteinGrams"),
                    carbsGrams = m.optInt("carbsGrams"),
                    fatGrams = m.optInt("fatGrams"),
                    fiberGrams = m.optInt("fiberGrams"),
                    sugarGrams = m.optInt("sugarGrams"),
                    sodiumMg = m.optInt("sodiumMg"),
                    micronutrients = m.optString("micronutrients"),
                    coachNote = m.optString("coachNote"),
                    items = items
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveRecipe(recipe: GeneratedRecipe) {
        val current = _savedRecipes.value.filterNot { it.id == recipe.id }
        val updated = listOf(recipe) + current
        _savedRecipes.value = updated
        persistRecipes(updated)
    }

    fun deleteRecipe(id: String) {
        val updated = _savedRecipes.value.filterNot { it.id == id }
        _savedRecipes.value = updated
        persistRecipes(updated)
    }

    private fun persistRecipes(list: List<GeneratedRecipe>) {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(JSONObject().apply {
                put("id", r.id)
                put("createdAtEpochMs", r.createdAtEpochMs)
                put("title", r.title)
                put("prepTime", r.prepTime)
                put("servings", r.servings)
                put("caloriesPerServing", r.caloriesPerServing)
                put("proteinGrams", r.proteinGrams)
                put("carbsGrams", r.carbsGrams)
                put("fatGrams", r.fatGrams)
                put("fiberGrams", r.fiberGrams)
                put("whyItFitsGoal", r.whyItFitsGoal)
                put("ingredients", JSONArray(r.ingredients))
                put("steps", JSONArray(r.steps))
                put("chefTips", JSONArray(r.chefTips))
            })
        }
        recipesFile().writeText(arr.toString(), Charsets.UTF_8)
    }

    private fun loadSavedRecipes(): List<GeneratedRecipe> {
        val file = recipesFile()
        if (!file.exists()) return emptyList()
        return try {
            fun JSONArray?.toList(): List<String> = if (this == null) emptyList() else (0 until length()).map { optString(it) }
            val arr = JSONArray(file.readText(Charsets.UTF_8))
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                GeneratedRecipe(
                    id = o.optString("id"),
                    createdAtEpochMs = o.optLong("createdAtEpochMs"),
                    title = o.optString("title"),
                    prepTime = o.optString("prepTime"),
                    servings = o.optInt("servings", 1),
                    caloriesPerServing = o.optInt("caloriesPerServing", 0),
                    proteinGrams = o.optInt("proteinGrams", 0),
                    carbsGrams = o.optInt("carbsGrams", 0),
                    fatGrams = o.optInt("fatGrams", 0),
                    fiberGrams = o.optInt("fiberGrams", 0),
                    whyItFitsGoal = o.optString("whyItFitsGoal", ""),
                    ingredients = o.optJSONArray("ingredients").toList(),
                    steps = o.optJSONArray("steps").toList(),
                    chefTips = o.optJSONArray("chefTips").toList()
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

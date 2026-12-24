package com.ironpulse.workout.data

import android.content.Context
import com.ironpulse.workout.model.ExercisePrescription
import com.ironpulse.workout.model.TrainingDay
import com.ironpulse.workout.model.WorkoutPlan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class WorkoutRepository(private val context: Context) {

    private var currentUserId: String = "default_user"
    private val _savedWorkouts = MutableStateFlow<List<WorkoutPlan>>(emptyList())
    val savedWorkouts: StateFlow<List<WorkoutPlan>> = _savedWorkouts.asStateFlow()

    fun setActiveUser(userId: String) {
        currentUserId = userId
        _savedWorkouts.value = loadFromDisk()
    }

    private fun storageFile(): File {
        val dir = File(context.filesDir, "users/$currentUserId").apply { mkdirs() }
        return File(dir, "saved_workouts.json")
    }

    fun saveWorkout(plan: WorkoutPlan) {
        val current = _savedWorkouts.value.toMutableList()
        current.removeAll { it.id == plan.id }
        current.add(0, plan)
        _savedWorkouts.value = current
        persistToDisk(current)
    }

    fun updateIfSaved(plan: WorkoutPlan) {
        if (isSaved(plan.id)) {
            saveWorkout(plan)
        }
    }

    fun renameWorkout(planId: String, newTitle: String) {
        val trimmed = newTitle.trim()
        if (trimmed.isBlank()) return
        val current = _savedWorkouts.value.map {
            if (it.id == planId) it.copy(title = trimmed) else it
        }
        _savedWorkouts.value = current
        persistToDisk(current)
    }

    fun duplicateWorkout(planId: String): WorkoutPlan? {
        val original = _savedWorkouts.value.firstOrNull { it.id == planId } ?: return null
        val copy = original.copy(
            id = UUID.randomUUID().toString(),
            title = "${original.title} (Copy)",
            createdAtEpochMs = System.currentTimeMillis()
        )
        saveWorkout(copy)
        return copy
    }

    fun deleteWorkout(planId: String) {
        val current = _savedWorkouts.value.filterNot { it.id == planId }
        _savedWorkouts.value = current
        persistToDisk(current)
    }

    fun isSaved(planId: String): Boolean = _savedWorkouts.value.any { it.id == planId }

    private fun persistToDisk(plans: List<WorkoutPlan>) {
        val array = JSONArray()
        plans.forEach { array.put(planToJson(it)) }
        storageFile().writeText(array.toString(), Charsets.UTF_8)
    }

    private fun loadFromDisk(): List<WorkoutPlan> {
        val file = storageFile()
        if (!file.exists()) return emptyList()
        return try {
            val array = JSONArray(file.readText(Charsets.UTF_8))
            (0 until array.length()).map { idx -> jsonToPlan(array.getJSONObject(idx)) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun planToJson(plan: WorkoutPlan): JSONObject = JSONObject().apply {
        put("id", plan.id)
        put("title", plan.title)
        put("createdAtEpochMs", plan.createdAtEpochMs)
        put("goalLabel", plan.goalLabel)
        put("splitName", plan.splitName)
        put("daysPerWeek", plan.daysPerWeek)
        put("profileAnalysis", plan.profileAnalysis)
        put("splitRationale", plan.splitRationale)
        put("weeklyScheduleOutline", JSONArray(plan.weeklyScheduleOutline))
        put("trainingDays", JSONArray().apply {
            plan.trainingDays.forEach { day ->
                put(JSONObject().apply {
                    put("dayNumber", day.dayNumber)
                    put("title", day.title)
                    put("focus", day.focus)
                    put("warmup", JSONArray(day.warmup))
                    put("cooldown", JSONArray(day.cooldown))
                    put("exercises", JSONArray().apply {
                        day.exercises.forEach { ex ->
                            put(JSONObject().apply {
                                put("name", ex.name)
                                put("sets", ex.sets)
                                put("reps", ex.reps)
                                put("rest", ex.rest)
                                put("musclesTargeted", ex.musclesTargeted)
                                put("benefit", ex.benefit)
                                put("formCues", ex.formCues)
                                put("commonMistakes", ex.commonMistakes)
                            })
                        }
                    })
                })
            }
        })
        put("progressionGuidance", JSONArray(plan.progressionGuidance))
        put("cardioRecommendations", plan.cardioRecommendations)
        put("lifestyleAndNutritionNotes", JSONArray(plan.lifestyleAndNutritionNotes))
        put("disclaimers", JSONArray(plan.disclaimers))
    }

    private fun jsonToPlan(obj: JSONObject): WorkoutPlan {
        fun JSONArray.toStringList(): List<String> = (0 until length()).map { getString(it) }
        val daysArray = obj.getJSONArray("trainingDays")
        val days = (0 until daysArray.length()).map { i ->
            val d = daysArray.getJSONObject(i)
            val exArray = d.getJSONArray("exercises")
            val exercises = (0 until exArray.length()).map { j ->
                val e = exArray.getJSONObject(j)
                ExercisePrescription(
                    name = e.getString("name"),
                    sets = e.getString("sets"),
                    reps = e.getString("reps"),
                    rest = e.getString("rest"),
                    musclesTargeted = e.getString("musclesTargeted"),
                    benefit = e.getString("benefit"),
                    formCues = e.getString("formCues"),
                    commonMistakes = e.getString("commonMistakes")
                )
            }
            TrainingDay(
                dayNumber = d.getInt("dayNumber"),
                title = d.getString("title"),
                focus = d.getString("focus"),
                warmup = d.getJSONArray("warmup").toStringList(),
                exercises = exercises,
                cooldown = d.getJSONArray("cooldown").toStringList()
            )
        }
        return WorkoutPlan(
            id = obj.getString("id"),
            title = obj.getString("title"),
            createdAtEpochMs = obj.getLong("createdAtEpochMs"),
            goalLabel = obj.getString("goalLabel"),
            splitName = obj.getString("splitName"),
            daysPerWeek = obj.getInt("daysPerWeek"),
            profileAnalysis = obj.getString("profileAnalysis"),
            splitRationale = obj.getString("splitRationale"),
            weeklyScheduleOutline = obj.getJSONArray("weeklyScheduleOutline").toStringList(),
            trainingDays = days,
            progressionGuidance = obj.getJSONArray("progressionGuidance").toStringList(),
            cardioRecommendations = obj.getString("cardioRecommendations"),
            lifestyleAndNutritionNotes = obj.getJSONArray("lifestyleAndNutritionNotes").toStringList(),
            disclaimers = obj.getJSONArray("disclaimers").toStringList()
        )
    }
}

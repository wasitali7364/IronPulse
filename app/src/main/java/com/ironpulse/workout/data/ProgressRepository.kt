package com.ironpulse.workout.data

import android.content.Context
import com.ironpulse.workout.model.BodyWeightEntry
import com.ironpulse.workout.model.ExercisePR
import com.ironpulse.workout.model.SetLogEntry
import com.ironpulse.workout.model.WorkoutSessionRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class ProgressRepository(private val context: Context) {

    private var currentUserId: String = "default_user"

    private val _weightEntries = MutableStateFlow<List<BodyWeightEntry>>(emptyList())
    val weightEntries: StateFlow<List<BodyWeightEntry>> = _weightEntries.asStateFlow()

    private val _workoutSessions = MutableStateFlow<List<WorkoutSessionRecord>>(emptyList())
    val workoutSessions: StateFlow<List<WorkoutSessionRecord>> = _workoutSessions.asStateFlow()

    private val _exercisePRs = MutableStateFlow<List<ExercisePR>>(emptyList())
    val exercisePRs: StateFlow<List<ExercisePR>> = _exercisePRs.asStateFlow()

    fun setActiveUser(userId: String) {
        currentUserId = userId
        loadAll()
    }

    private fun progressFile(): File {
        val dir = File(context.filesDir, "users/$currentUserId").apply { mkdirs() }
        return File(dir, "progress_data.json")
    }

    fun addBodyWeight(weightKg: Double, note: String = "") {
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val entry = BodyWeightEntry(
            dateKey = todayKey,
            weightKg = (weightKg * 10.0).roundToInt() / 10.0,
            note = note.trim()
        )
        val updated = listOf(entry) + _weightEntries.value
        _weightEntries.value = updated
        persistAll()
    }

    fun deleteBodyWeight(id: String) {
        _weightEntries.value = _weightEntries.value.filterNot { it.id == id }
        persistAll()
    }

    fun recordWorkoutSession(dayTitle: String, logsByExercise: Map<String, List<SetLogEntry>>) {
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        var totalSets = 0
        var totalVolume = 0.0

        val prMap = _exercisePRs.value.associateBy { it.exerciseName.lowercase() }.toMutableMap()

        logsByExercise.forEach { (exName, sets) ->
            sets.forEach { s ->
                val w = s.weightKg.toDoubleOrNull() ?: 0.0
                val r = s.reps.toIntOrNull() ?: 0
                if (s.completed || (w > 0 && r > 0)) {
                    totalSets++
                    totalVolume += (w * r)
                }
                if (w > 0 && r > 0) {
                    val est1Rm = (w * (1.0 + r / 30.0) * 10.0).roundToInt() / 10.0
                    val key = exName.lowercase()
                    val existing = prMap[key]
                    if (existing == null || est1Rm > existing.estimated1RmKg) {
                        prMap[key] = ExercisePR(
                            exerciseName = exName,
                            bestWeightKg = w,
                            bestReps = r,
                            estimated1RmKg = est1Rm,
                            dateKey = todayKey
                        )
                    }
                }
            }
        }

        val session = WorkoutSessionRecord(
            dateKey = todayKey,
            dayTitle = dayTitle,
            totalSets = totalSets.coerceAtLeast(1),
            totalVolumeKg = (totalVolume * 10.0).roundToInt() / 10.0
        )
        _workoutSessions.value = listOf(session) + _workoutSessions.value
        _exercisePRs.value = prMap.values.sortedByDescending { it.estimated1RmKg }
        persistAll()
    }

    private fun persistAll() {
        val root = JSONObject().apply {
            put("weights", JSONArray().apply {
                _weightEntries.value.forEach { w ->
                    put(JSONObject().apply {
                        put("id", w.id)
                        put("dateKey", w.dateKey)
                        put("timestampMs", w.timestampMs)
                        put("weightKg", w.weightKg)
                        put("note", w.note)
                    })
                }
            })
            put("sessions", JSONArray().apply {
                _workoutSessions.value.forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id)
                        put("dateKey", s.dateKey)
                        put("timestampMs", s.timestampMs)
                        put("dayTitle", s.dayTitle)
                        put("totalSets", s.totalSets)
                        put("totalVolumeKg", s.totalVolumeKg)
                    })
                }
            })
            put("prs", JSONArray().apply {
                _exercisePRs.value.forEach { pr ->
                    put(JSONObject().apply {
                        put("exerciseName", pr.exerciseName)
                        put("bestWeightKg", pr.bestWeightKg)
                        put("bestReps", pr.bestReps)
                        put("estimated1RmKg", pr.estimated1RmKg)
                        put("dateKey", pr.dateKey)
                    })
                }
            })
        }
        progressFile().writeText(root.toString(), Charsets.UTF_8)
    }

    private fun loadAll() {
        val file = progressFile()
        if (!file.exists()) {
            _weightEntries.value = emptyList()
            _workoutSessions.value = emptyList()
            _exercisePRs.value = emptyList()
            return
        }
        try {
            val root = JSONObject(file.readText(Charsets.UTF_8))
            val wArr = root.optJSONArray("weights") ?: JSONArray()
            _weightEntries.value = (0 until wArr.length()).map { i ->
                val o = wArr.getJSONObject(i)
                BodyWeightEntry(
                    id = o.optString("id"),
                    dateKey = o.optString("dateKey"),
                    timestampMs = o.optLong("timestampMs"),
                    weightKg = o.optDouble("weightKg", 0.0),
                    note = o.optString("note", "")
                )
            }
            val sArr = root.optJSONArray("sessions") ?: JSONArray()
            _workoutSessions.value = (0 until sArr.length()).map { i ->
                val o = sArr.getJSONObject(i)
                WorkoutSessionRecord(
                    id = o.optString("id"),
                    dateKey = o.optString("dateKey"),
                    timestampMs = o.optLong("timestampMs"),
                    dayTitle = o.optString("dayTitle"),
                    totalSets = o.optInt("totalSets", 0),
                    totalVolumeKg = o.optDouble("totalVolumeKg", 0.0)
                )
            }
            val pArr = root.optJSONArray("prs") ?: JSONArray()
            _exercisePRs.value = (0 until pArr.length()).map { i ->
                val o = pArr.getJSONObject(i)
                ExercisePR(
                    exerciseName = o.optString("exerciseName"),
                    bestWeightKg = o.optDouble("bestWeightKg", 0.0),
                    bestReps = o.optInt("bestReps", 0),
                    estimated1RmKg = o.optDouble("estimated1RmKg", 0.0),
                    dateKey = o.optString("dateKey")
                )
            }
        } catch (_: Exception) {
            _weightEntries.value = emptyList()
            _workoutSessions.value = emptyList()
            _exercisePRs.value = emptyList()
        }
    }
}

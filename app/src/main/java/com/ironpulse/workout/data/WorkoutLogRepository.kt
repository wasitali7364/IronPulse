package com.ironpulse.workout.data

import android.content.Context
import com.ironpulse.workout.model.SetLogEntry
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class WorkoutLogRepository(private val context: Context) {

    private var currentUserId: String = "default_user"

    fun setActiveUser(userId: String) {
        currentUserId = userId
    }

    private fun storageFile(): File {
        val dir = File(context.filesDir, "users/$currentUserId").apply { mkdirs() }
        return File(dir, "exercise_logs.json")
    }

    fun getLastLogs(exerciseName: String): List<SetLogEntry> {
        val root = loadRoot()
        val arr = root.optJSONArray(exerciseName.lowercase().trim()) ?: return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            SetLogEntry(weightKg = o.optString("w", ""), reps = o.optString("r", ""), completed = false)
        }
    }

    fun saveSessionLogs(logsByExercise: Map<String, List<SetLogEntry>>) {
        val root = loadRoot()
        logsByExercise.forEach { (exerciseName, entries) ->
            val meaningful = entries.filter { it.weightKg.isNotBlank() || it.reps.isNotBlank() || it.completed }
            if (meaningful.isNotEmpty()) {
                val arr = JSONArray()
                entries.forEach { e ->
                    arr.put(JSONObject().apply {
                        put("w", e.weightKg)
                        put("r", e.reps)
                    })
                }
                root.put(exerciseName.lowercase().trim(), arr)
            }
        }
        storageFile().writeText(root.toString(), Charsets.UTF_8)
    }

    private fun loadRoot(): JSONObject {
        val file = storageFile()
        if (!file.exists()) return JSONObject()
        return try {
            JSONObject(file.readText(Charsets.UTF_8))
        } catch (_: Exception) {
            JSONObject()
        }
    }
}

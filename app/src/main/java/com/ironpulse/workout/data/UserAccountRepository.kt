package com.ironpulse.workout.data

import android.content.Context
import com.ironpulse.workout.model.AppUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class UserAccountRepository(private val context: Context) {

    private val usersFile = File(context.filesDir, "ironpulse_users.json")
    private val _users = MutableStateFlow<List<AppUser>>(emptyList())
    val users: StateFlow<List<AppUser>> = _users.asStateFlow()

    init {
        val loaded = loadUsers()
        if (loaded.isEmpty()) {
            val defaultUser = AppUser(id = "default_user", name = "Default Athlete")
            migrateLegacyDataIfPresent(defaultUser.id)
            _users.value = listOf(defaultUser)
            saveUsers(_users.value)
        } else {
            _users.value = loaded
        }
    }

    fun addUser(name: String): AppUser {
        val clean = name.trim().ifBlank { "Athlete ${_users.value.size + 1}" }
        val user = AppUser(name = clean)
        val updated = _users.value + user
        _users.value = updated
        saveUsers(updated)
        return user
    }

    fun removeUser(userId: String) {
        val updated = _users.value.filterNot { it.id == userId }
        _users.value = updated
        saveUsers(updated)
        // Clean up user-scoped directory & prefs
        val userDir = File(context.filesDir, "users/$userId")
        if (userDir.exists()) userDir.deleteRecursively()
        context.getSharedPreferences("ironpulse_profile_$userId", Context.MODE_PRIVATE).edit().clear().apply()
    }

    private fun migrateLegacyDataIfPresent(targetUserId: String) {
        val userDir = File(context.filesDir, "users/$targetUserId").apply { mkdirs() }
        val legacyWorkouts = File(context.filesDir, "saved_workouts.json")
        if (legacyWorkouts.exists()) {
            legacyWorkouts.copyTo(File(userDir, "saved_workouts.json"), overwrite = true)
            legacyWorkouts.delete()
        }
        val legacyLogs = File(context.filesDir, "exercise_logs.json")
        if (legacyLogs.exists()) {
            legacyLogs.copyTo(File(userDir, "exercise_logs.json"), overwrite = true)
            legacyLogs.delete()
        }
        val legacyPrefs = context.getSharedPreferences("ironpulse_profile", Context.MODE_PRIVATE)
        val legacyProfileJson = legacyPrefs.getString("saved_user_profile_json", null)
        if (legacyProfileJson != null) {
            context.getSharedPreferences("ironpulse_profile_$targetUserId", Context.MODE_PRIVATE)
                .edit()
                .putString("saved_user_profile_json", legacyProfileJson)
                .apply()
        }
    }

    private fun loadUsers(): List<AppUser> {
        if (!usersFile.exists()) return emptyList()
        return try {
            val arr = JSONArray(usersFile.readText(Charsets.UTF_8))
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                AppUser(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    createdAtEpochMs = o.optLong("createdAtEpochMs", System.currentTimeMillis())
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveUsers(list: List<AppUser>) {
        val arr = JSONArray()
        list.forEach { u ->
            arr.put(JSONObject().apply {
                put("id", u.id)
                put("name", u.name)
                put("createdAtEpochMs", u.createdAtEpochMs)
            })
        }
        usersFile.writeText(arr.toString(), Charsets.UTF_8)
    }
}

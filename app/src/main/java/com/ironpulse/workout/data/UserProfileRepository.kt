package com.ironpulse.workout.data

import android.content.Context
import com.ironpulse.workout.model.*
import org.json.JSONArray
import org.json.JSONObject

class UserProfileRepository(private val context: Context) {

    private var currentUserId: String = "default_user"

    fun setActiveUser(userId: String) {
        currentUserId = userId
    }

    private fun prefs() = context.getSharedPreferences("ironpulse_profile_$currentUserId", Context.MODE_PRIVATE)

    fun saveProfile(input: UserProfileInput) {
        val obj = JSONObject().apply {
            put("age", input.age)
            put("gender", input.gender.name)
            put("heightCm", input.heightCm)
            put("weightKg", input.weightKg)
            put("primaryGoal", input.primaryGoal.name)
            put("experienceLevel", input.experienceLevel.name)
            put("preferSingleBodyPart", input.preferSingleBodyPart)
            put("singleBodyPartTarget", input.singleBodyPartTarget)
            put("daysPerWeek", input.daysPerWeek)
            put("sessionMinutes", input.sessionMinutes)
            put("equipmentAccess", input.equipmentAccess.name)
            put("homeEquipmentItems", JSONArray(input.homeEquipmentItems.toList()))
            put("currentActivity", input.currentActivity)
            put("injuries", JSONArray(input.injuries.toList()))
            put("customInjuryNote", input.customInjuryNote)
            put("healthConditions", input.healthConditions)
            put("medications", input.medications)
            put("dietaryPreference", input.dietaryPreference)
            put("stressLevel", input.stressLevel.name)
            put("sleepQuality", input.sleepQuality.name)
            put("occupationType", input.occupationType.name)
            put("exercisePreferences", input.exercisePreferences)
            put("includeWarmupCooldown", input.includeWarmupCooldown)
        }
        prefs().edit().putString(KEY_PROFILE, obj.toString()).apply()
    }

    fun loadProfile(): UserProfileInput {
        val raw = prefs().getString(KEY_PROFILE, null) ?: return UserProfileInput()
        return try {
            val obj = JSONObject(raw)
            fun JSONArray?.toStringSet(): Set<String> {
                if (this == null) return emptySet()
                return (0 until length()).map { optString(it) }.toSet()
            }
            UserProfileInput(
                age = obj.optInt("age", 26),
                gender = enumOrDefault(obj.optString("gender"), Gender.MALE),
                heightCm = obj.optInt("heightCm", 175),
                weightKg = obj.optInt("weightKg", 74),
                primaryGoal = enumOrDefault(obj.optString("primaryGoal"), FitnessGoal.MUSCLE_GAIN),
                experienceLevel = enumOrDefault(obj.optString("experienceLevel"), ExperienceLevel.BEGINNER),
                preferSingleBodyPart = obj.optBoolean("preferSingleBodyPart", false),
                singleBodyPartTarget = obj.optString("singleBodyPartTarget", "Full Rotation"),
                daysPerWeek = obj.optInt("daysPerWeek", 4),
                sessionMinutes = obj.optInt("sessionMinutes", 60),
                equipmentAccess = enumOrDefault(obj.optString("equipmentAccess"), EquipmentAccess.FULL_GYM),
                homeEquipmentItems = obj.optJSONArray("homeEquipmentItems").toStringSet().ifEmpty { setOf("Dumbbells", "Bench") },
                currentActivity = obj.optString("currentActivity", "Occasional walking or light cardio"),
                injuries = obj.optJSONArray("injuries").toStringSet(),
                customInjuryNote = obj.optString("customInjuryNote", ""),
                healthConditions = obj.optString("healthConditions", ""),
                medications = obj.optString("medications", ""),
                dietaryPreference = obj.optString("dietaryPreference", "High-Protein / Balanced"),
                stressLevel = enumOrDefault(obj.optString("stressLevel"), StressLevel.MODERATE),
                sleepQuality = enumOrDefault(obj.optString("sleepQuality"), SleepQuality.FAIR),
                occupationType = enumOrDefault(obj.optString("occupationType"), OccupationType.SEDENTARY),
                exercisePreferences = obj.optString("exercisePreferences", ""),
                includeWarmupCooldown = obj.optBoolean("includeWarmupCooldown", true)
            )
        } catch (_: Exception) {
            UserProfileInput()
        }
    }

    fun clearProfile() {
        prefs().edit().remove(KEY_PROFILE).apply()
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String, default: T): T {
        return try {
            enumValueOf<T>(name)
        } catch (_: Exception) {
            default
        }
    }

    companion object {
        private const val KEY_PROFILE = "saved_user_profile_json"
    }
}

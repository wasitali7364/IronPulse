package com.ironpulse.workout.model

import java.util.UUID

enum class Gender(val label: String) {
    MALE("Male"),
    FEMALE("Female"),
    OTHER("Other / Prefer not to say")
}

enum class FitnessGoal(val label: String, val tagline: String) {
    MUSCLE_GAIN("Muscle Gain", "Hypertrophy & lean mass"),
    FAT_LOSS("Fat Loss", "Caloric burn & muscle retention"),
    STRENGTH("Strength Increase", "Maximal force & compound lifts"),
    ENDURANCE("Improved Endurance", "Stamina & work capacity"),
    GENERAL_FITNESS("General Fitness", "Balanced health & vitality"),
    EVENT_PREP("Event Preparation", "Athletic conditioning & peak")
}

enum class ExperienceLevel(val label: String, val subtitle: String) {
    BEGINNER("Beginner", "< 6 months consistent training"),
    INTERMEDIATE("Intermediate", "6 – 24 months consistent training"),
    ADVANCED("Advanced", "> 2 years structured training")
}

enum class EquipmentAccess(val label: String, val subtitle: String) {
    FULL_GYM("Full Commercial Gym", "Barbells, cables, machines, dumbbells"),
    BASIC_HOME("Basic Home Gym", "Dumbbells, bands, pull-up bar, bench"),
    BODYWEIGHT("Bodyweight Only", "Zero equipment required")
}

enum class StressLevel(val label: String) {
    LOW("Low"),
    MODERATE("Moderate"),
    HIGH("High")
}

enum class SleepQuality(val label: String) {
    POOR("Poor (< 6 hrs)"),
    FAIR("Fair (6–7 hrs)"),
    GOOD("Good (7–9 hrs)")
}

enum class OccupationType(val label: String) {
    SEDENTARY("Desk / Sedentary"),
    LIGHT_ACTIVE("Standing / Lightly Active"),
    PHYSICAL("Physical / Manual Labor")
}

data class UserProfileInput(
    val age: Int = 26,
    val gender: Gender = Gender.MALE,
    val heightCm: Int = 175,
    val weightKg: Int = 74,
    val primaryGoal: FitnessGoal = FitnessGoal.MUSCLE_GAIN,
    val experienceLevel: ExperienceLevel = ExperienceLevel.BEGINNER,
    val preferSingleBodyPart: Boolean = false,
    val singleBodyPartTarget: String = "Full Rotation",
    val daysPerWeek: Int = 4,
    val sessionMinutes: Int = 60,
    val equipmentAccess: EquipmentAccess = EquipmentAccess.FULL_GYM,
    val homeEquipmentItems: Set<String> = setOf("Dumbbells", "Bench"),
    val currentActivity: String = "Occasional walking or light cardio",
    val injuries: Set<String> = emptySet(),
    val customInjuryNote: String = "",
    val healthConditions: String = "",
    val medications: String = "",
    val dietaryPreference: String = "High-Protein / Balanced",
    val stressLevel: StressLevel = StressLevel.MODERATE,
    val sleepQuality: SleepQuality = SleepQuality.FAIR,
    val occupationType: OccupationType = OccupationType.SEDENTARY,
    val exercisePreferences: String = "",
    val includeWarmupCooldown: Boolean = true
)

data class ExercisePrescription(
    val name: String,
    val sets: String,
    val reps: String,
    val rest: String,
    val musclesTargeted: String,
    val benefit: String,
    val formCues: String,
    val commonMistakes: String
)

data class TrainingDay(
    val dayNumber: Int,
    val title: String,
    val focus: String,
    val warmup: List<String>,
    val exercises: List<ExercisePrescription>,
    val cooldown: List<String>
)

data class WorkoutPlan(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val goalLabel: String,
    val splitName: String,
    val daysPerWeek: Int,
    val profileAnalysis: String,
    val splitRationale: String,
    val weeklyScheduleOutline: List<String>,
    val trainingDays: List<TrainingDay>,
    val progressionGuidance: List<String>,
    val cardioRecommendations: String,
    val lifestyleAndNutritionNotes: List<String>,
    val disclaimers: List<String>
)

data class SetLogEntry(
    val weightKg: String = "",
    val reps: String = "",
    val completed: Boolean = false
)

data class CoachMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String
)

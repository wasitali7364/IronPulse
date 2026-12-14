package com.ironpulse.workout.engine

import com.ironpulse.workout.model.*
import kotlin.math.pow
import kotlin.math.roundToInt

object WorkoutGenerator {

    fun generate(input: UserProfileInput): WorkoutPlan {
        val bmi = input.weightKg / (input.heightCm / 100.0).pow(2)
        val bmiRounded = (bmi * 10).roundToInt() / 10.0

        val expRank = when (input.experienceLevel) {
            ExperienceLevel.BEGINNER -> 0
            ExperienceLevel.INTERMEDIATE -> 1
            ExperienceLevel.ADVANCED -> 2
        }

        val (splitName, splitRationale, dayTemplates) = selectSplit(input)

        val trainingDays = dayTemplates.mapIndexed { index, (dayTitle, focus, patterns) ->
            val usedNames = mutableSetOf<String>()
            val exerciseList = patterns.mapNotNull { pattern ->
                ExerciseCatalog.pickExercise(
                    pattern = pattern,
                    equipmentAccess = input.equipmentAccess,
                    homeItems = input.homeEquipmentItems,
                    injuries = input.injuries,
                    experienceRank = expRank,
                    usedNames = usedNames
                )?.toPrescription(input)
            }

            val warmup = if (input.includeWarmupCooldown) {
                buildWarmup(focus)
            } else {
                listOf("Warm-up guidance skipped per preference (perform 1–2 light ramp-up sets on your first compound lift).")
            }

            val cooldown = if (input.includeWarmupCooldown) {
                buildCooldown(focus)
            } else {
                listOf("Cool-down guidance skipped per preference (walk 2–3 minutes to bring heart rate down).")
            }

            TrainingDay(
                dayNumber = index + 1,
                title = dayTitle,
                focus = focus,
                warmup = warmup,
                exercises = exerciseList,
                cooldown = cooldown
            )
        }

        val weeklySchedule = buildWeeklySchedule(input.daysPerWeek, dayTemplates)
        val profileAnalysis = buildProfileAnalysis(input, bmiRounded)
        val progression = buildProgressionGuidance(input)
        val cardio = buildCardioRecommendations(input)
        val lifestyleNotes = buildLifestyleNotes(input)
        val disclaimers = buildDisclaimers(input)

        val planTitle = "${input.daysPerWeek}-Day ${input.primaryGoal.label} ($splitName)"

        return WorkoutPlan(
            title = planTitle,
            goalLabel = input.primaryGoal.label,
            splitName = splitName,
            daysPerWeek = input.daysPerWeek,
            profileAnalysis = profileAnalysis,
            splitRationale = splitRationale,
            weeklyScheduleOutline = weeklySchedule,
            trainingDays = trainingDays,
            progressionGuidance = progression,
            cardioRecommendations = cardio,
            lifestyleAndNutritionNotes = lifestyleNotes,
            disclaimers = disclaimers
        )
    }

    private fun ExerciseTemplate.toPrescription(input: UserProfileInput): ExercisePrescription {
        val (sets, reps, rest) = when (input.primaryGoal) {
            FitnessGoal.STRENGTH -> {
                if (isCompound) Triple(if (input.experienceLevel == ExperienceLevel.BEGINNER) "3" else "4", "4–6", "120–180 sec")
                else Triple("3", "8–10", "75–90 sec")
            }
            FitnessGoal.MUSCLE_GAIN -> {
                if (isCompound) Triple(if (input.experienceLevel == ExperienceLevel.BEGINNER) "3" else "4", "8–12", "90 sec")
                else Triple("3", "10–15", "60 sec")
            }
            FitnessGoal.FAT_LOSS, FitnessGoal.ENDURANCE -> {
                if (isCompound) Triple("3", "12–15", "45–60 sec")
                else Triple("3", "15–20", "30–45 sec")
            }
            FitnessGoal.GENERAL_FITNESS, FitnessGoal.EVENT_PREP -> {
                if (isCompound) Triple("3", "8–12", "75 sec")
                else Triple("3", "12–15", "45–60 sec")
            }
        }

        return ExercisePrescription(
            name = name,
            sets = sets,
            reps = reps,
            rest = rest,
            musclesTargeted = musclesTargeted,
            benefit = benefit,
            formCues = formCues,
            commonMistakes = commonMistakes
        )
    }

    private fun selectSplit(
        input: UserProfileInput
    ): Triple<String, String, List<Triple<String, String, List<MovementPattern>>>> {
        val fullBodyA = Triple(
            "Day 1 — Full Body A",
            "Quad-dominant lower + Horizontal push & pull",
            listOf(
                MovementPattern.QUAD_DOMINANT,
                MovementPattern.HORIZONTAL_PUSH,
                MovementPattern.HORIZONTAL_PULL,
                MovementPattern.VERTICAL_PUSH,
                MovementPattern.CORE
            )
        )
        val fullBodyB = Triple(
            "Day 2 — Full Body B",
            "Posterior chain hinge + Vertical pull & upper push",
            listOf(
                MovementPattern.HINGE,
                MovementPattern.VERTICAL_PULL,
                MovementPattern.HORIZONTAL_PUSH,
                MovementPattern.ISOLATION_ARMS,
                MovementPattern.CORE
            )
        )
        val fullBodyC = Triple(
            "Day 3 — Full Body C",
            "Unilateral legs + Back thickness & shoulders",
            listOf(
                MovementPattern.QUAD_DOMINANT,
                MovementPattern.HORIZONTAL_PULL,
                MovementPattern.VERTICAL_PUSH,
                MovementPattern.ISOLATION_LEGS,
                MovementPattern.ISOLATION_ARMS
            )
        )

        val upperA = Triple(
            "Upper Body A (Strength Focus)",
            "Chest, Upper Back, Shoulders & Arms",
            listOf(
                MovementPattern.HORIZONTAL_PUSH,
                MovementPattern.HORIZONTAL_PULL,
                MovementPattern.VERTICAL_PUSH,
                MovementPattern.VERTICAL_PULL,
                MovementPattern.ISOLATION_ARMS
            )
        )
        val lowerA = Triple(
            "Lower Body A (Quad & Core)",
            "Quads, Hamstrings, Calves & Bracing",
            listOf(
                MovementPattern.QUAD_DOMINANT,
                MovementPattern.HINGE,
                MovementPattern.ISOLATION_LEGS,
                MovementPattern.CORE
            )
        )
        val upperB = Triple(
            "Upper Body B (Hypertrophy & Posture)",
            "Back Width, Incline/Overhead Push & Rear Delts",
            listOf(
                MovementPattern.VERTICAL_PULL,
                MovementPattern.HORIZONTAL_PUSH,
                MovementPattern.HORIZONTAL_PULL,
                MovementPattern.VERTICAL_PUSH,
                MovementPattern.ISOLATION_ARMS
            )
        )
        val lowerB = Triple(
            "Lower Body B (Posterior Chain)",
            "Glutes, Hamstrings, Unilateral Legs & Core",
            listOf(
                MovementPattern.HINGE,
                MovementPattern.QUAD_DOMINANT,
                MovementPattern.ISOLATION_LEGS,
                MovementPattern.CORE
            )
        )

        val pushDay = Triple(
            "Push Day",
            "Chest, Shoulders & Triceps",
            listOf(
                MovementPattern.HORIZONTAL_PUSH,
                MovementPattern.VERTICAL_PUSH,
                MovementPattern.HORIZONTAL_PUSH,
                MovementPattern.ISOLATION_ARMS
            )
        )
        val pullDay = Triple(
            "Pull Day",
            "Lats, Mid-Back, Rear Delts & Biceps",
            listOf(
                MovementPattern.VERTICAL_PULL,
                MovementPattern.HORIZONTAL_PULL,
                MovementPattern.VERTICAL_PULL,
                MovementPattern.ISOLATION_ARMS
            )
        )
        val legsDay = Triple(
            "Legs & Core Day",
            "Quads, Hamstrings, Glutes, Calves & Core",
            listOf(
                MovementPattern.QUAD_DOMINANT,
                MovementPattern.HINGE,
                MovementPattern.ISOLATION_LEGS,
                MovementPattern.CORE
            )
        )

        return when (input.daysPerWeek) {
            2 -> Triple(
                "2-Day Full Body",
                "With 2 training days per week, Full Body maximizes weekly frequency (hitting every major muscle group twice) while allowing 48–72 hours of recovery between sessions.",
                listOf(fullBodyA, fullBodyB)
            )
            3 -> Triple(
                "3-Day Full Body",
                "A 3-day Full Body split is the evidence-based gold standard for ${input.experienceLevel.label.lowercase()} lifters training 3x/week—delivering 3x weekly protein-synthesis stimulation per muscle without excessive single-session soreness.",
                listOf(fullBodyA, fullBodyB, fullBodyC)
            )
            4 -> Triple(
                "4-Day Upper / Lower Split",
                "At 4 days per week, an Upper/Lower split balances high mechanical tension with 2x weekly frequency per muscle group and built-in recovery days.",
                listOf(upperA, lowerA, upperB, lowerB)
            )
            5 -> Triple(
                "5-Day Upper/Lower + PPL Hybrid",
                "Combining Upper/Lower with Push/Pull/Legs gives you 2x weekly frequency across all muscle groups while keeping each ${input.sessionMinutes}-minute session focused and high quality.",
                listOf(upperA, lowerA, pushDay, pullDay, legsDay)
            )
            else -> Triple(
                "6-Day Push / Pull / Legs (PPL)",
                "A 6-day Push/Pull/Legs rotation hits every movement pattern twice per week with dedicated volume for your ${input.primaryGoal.label.lowercase()} goal.",
                listOf(pushDay, pullDay, legsDay, pushDay.copy(first = "Push Day B"), pullDay.copy(first = "Pull Day B"), legsDay.copy(first = "Legs Day B"))
            )
        }
    }

    private fun buildWeeklySchedule(
        daysPerWeek: Int,
        dayTemplates: List<Triple<String, String, List<MovementPattern>>>
    ): List<String> {
        val weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val activeIndices = when (daysPerWeek) {
            2 -> listOf(0, 3)
            3 -> listOf(0, 2, 4)
            4 -> listOf(0, 1, 3, 4)
            5 -> listOf(0, 1, 2, 4, 5)
            else -> listOf(0, 1, 2, 3, 4, 5)
        }
        var templateIdx = 0
        return weekDays.mapIndexed { idx, dayName ->
            if (idx in activeIndices && templateIdx < dayTemplates.size) {
                val label = dayTemplates[templateIdx].first
                templateIdx++
                "$dayName: $label"
            } else {
                "$dayName: Active Recovery / Rest (Light walk & mobility)"
            }
        }
    }

    private fun buildProfileAnalysis(input: UserProfileInput, bmi: Double): String {
        val injurySummary = if (input.injuries.isEmpty() && input.customInjuryNote.isBlank()) {
            "None reported"
        } else {
            (input.injuries + listOfNotNull(input.customInjuryNote.takeIf { it.isNotBlank() })).joinToString(", ")
        }

        val medSummary = input.medications.ifBlank { "None reported" }
        val prefSummary = input.exercisePreferences.ifBlank { "No specific restrictions" }

        return buildString {
            append("Profile: ${input.age}-year-old ${input.gender.label}, ${input.heightCm} cm, ${input.weightKg} kg (BMI $bmi). ")
            append("Experience: ${input.experienceLevel.label} (${input.experienceLevel.subtitle}). ")
            append("Primary Goal: ${input.primaryGoal.label} — ${input.primaryGoal.tagline}. ")
            append("Commitment: ${input.daysPerWeek} days/week, ~${input.sessionMinutes} min/session with ${input.equipmentAccess.label}. ")
            append("Current Baseline: ${input.currentActivity.ifBlank { "Minimal structured exercise" }}. ")
            append("Limitations/Injuries: $injurySummary (exercises automatically adapted for joint safety). ")
            append("Medications: $medSummary. Preferences: $prefSummary.")
        }
    }

    private fun buildWarmup(focus: String): List<String> {
        return listOf(
            "3–5 min brisk incline walk, rowing, or jumping jacks to raise core temperature.",
            "Dynamic mobility (10 reps each): Arm circles, Thoracic rotations, World's Greatest Stretch, Leg swings.",
            "2 ramp-up sets on your first compound lift at 50% and 75% of working weight before starting working sets."
        )
    }

    private fun buildCooldown(focus: String): List<String> {
        return listOf(
            "2–3 min slow walking with nasal breathing (4-sec inhale, 6-sec exhale) to down-regulate heart rate.",
            "Static stretches (hold 30 sec per side): Doorway chest stretch, Lat overhead stretch, Hip flexor lunge stretch, Standing hamstring stretch."
        )
    }

    private fun buildProgressionGuidance(input: UserProfileInput): List<String> {
        return listOf(
            "Double Progression Rule: Stay at the same weight until you can complete all prescribed sets at the top of the rep range with clean form and 1–2 reps in reserve (RIR).",
            "Micro-Loading: Once you hit the top of the rep range, increase load by 2.5 kg (upper body) or 2.5–5 kg (lower body) on your next session.",
            "Form Over Ego: Never sacrifice range of motion or spinal alignment just to add weight.",
            if (input.experienceLevel == ExperienceLevel.BEGINNER) {
                "Beginner Advantage: Focus on mastering movement patterns for the first 4–6 weeks; neural adaptations will drive rapid strength gains."
            } else {
                "Deload Protocol: Every 6–8 weeks, reduce working sets by 40% or drop load by 10–15% for one week to clear accumulated fatigue."
            }
        )
    }

    private fun buildCardioRecommendations(input: UserProfileInput): String {
        return when (input.primaryGoal) {
            FitnessGoal.FAT_LOSS ->
                "Type: Low-Impact Steady State (brisk incline walk, cycling, or elliptical) + 1 optional HIIT session. Duration: 25–35 min. Frequency: 3–4x/week (post-lifting or on rest days). Intensity: Zone 2 (65–75% max HR, conversational pace) plus 8,000–10,000 daily steps."
            FitnessGoal.ENDURANCE, FitnessGoal.EVENT_PREP ->
                "Type: Aerobic Zone 2 base runs/cycling + 1 tempo or interval session. Duration: 30–45 min. Frequency: 3x/week on non-leg days. Intensity: 70–80% max HR."
            FitnessGoal.MUSCLE_GAIN, FitnessGoal.STRENGTH ->
                "Type: Low-impact Zone 2 cardio (incline walking or stationary bike). Duration: 15–20 min. Frequency: 2–3x/week (ideally on rest days or after lifting) to support cardiovascular health and work capacity without interfering with hypertrophy."
            FitnessGoal.GENERAL_FITNESS ->
                "Type: Mixed brisk walking, cycling, or swimming. Duration: 20–30 min. Frequency: 2–3x/week. Intensity: Moderate (65–75% max HR)."
        }
    }

    private fun buildLifestyleNotes(input: UserProfileInput): List<String> {
        val sleepNote = when (input.sleepQuality) {
            SleepQuality.POOR -> "Sleep Priority: You reported <6 hrs of sleep. Muscle repair and testosterone/growth hormone release peak during deep sleep—aim to add 45–60 min of sleep before increasing training volume."
            SleepQuality.FAIR -> "Sleep: Aim to push your 6–7 hrs closer to 7.5–8 hrs on heavy training nights for optimal recovery."
            SleepQuality.GOOD -> "Sleep: Your 7–9 hr sleep habit is a major advantage—keep a consistent wake/sleep window."
        }
        val stressNote = when (input.stressLevel) {
            StressLevel.HIGH -> "Stress Management: High life stress elevates cortisol and slows recovery. Keep 2 reps in reserve on compound lifts and avoid training to absolute failure."
            StressLevel.MODERATE -> "Stress Balance: Use short post-workout walks and box breathing to transition out of training stress."
            StressLevel.LOW -> "Stress: Low baseline stress allows you to push progressive overload consistently."
        }
        val occupationNote = when (input.occupationType) {
            OccupationType.SEDENTARY -> "Desk Occupation: Counteract prolonged sitting with 5-minute movement breaks every hour and prioritize the Face Pulls / Hip Flexor stretches in your plan."
            OccupationType.LIGHT_ACTIVE -> "Active Job: Stay mindful of hydration and supportive footwear throughout the day."
            OccupationType.PHYSICAL -> "Physical Occupation: Your job already taxes your joints and energy—treat your gym volume conservatively and prioritize total calories and electrolytes."
        }
        val nutritionNote = "Nutrition & Hydration (${input.dietaryPreference}): Target ~1.6–2.2 g of protein per kg of body weight (~${(input.weightKg * 1.8).roundToInt()} g/day) and 2.5–3.5 L of water daily."

        return listOf(sleepNote, stressNote, occupationNote, nutritionNote)
    }

    private fun buildDisclaimers(input: UserProfileInput): List<String> {
        val list = mutableListOf(
            "Medical & Coaching Disclaimer: This generated routine is for informational and educational purposes only and is NOT a substitute for professional medical advice, diagnosis, or in-person coaching.",
            "Consult a Physician: Always consult a qualified doctor before starting any new exercise program—especially if you have pre-existing musculoskeletal injuries, cardiovascular concerns, or take prescription medications.",
            "Listen to Your Body: Sharp joint pain, dizziness, chest discomfort, or unusual shortness of breath are signals to stop immediately and seek medical evaluation."
        )
        if (input.healthConditions.isNotBlank() || input.medications.isNotBlank()) {
            list.add(
                0,
                "Personal Health Note: You noted health conditions/medications (${listOf(input.healthConditions, input.medications).filter { it.isNotBlank() }.joinToString("; ")}). Please clear this training intensity and heart-rate zone with your healthcare provider first."
            )
        }
        return list
    }
}

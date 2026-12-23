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

        val planTitle = if (input.preferSingleBodyPart && input.singleBodyPartTarget != "Full Rotation") {
            "${input.singleBodyPartTarget} Focus (${input.primaryGoal.label})"
        } else {
            "${input.daysPerWeek}-Day ${input.primaryGoal.label} ($splitName)"
        }

        return WorkoutPlan(
            title = planTitle,
            goalLabel = input.primaryGoal.label,
            splitName = splitName,
            daysPerWeek = if (input.preferSingleBodyPart && input.singleBodyPartTarget != "Full Rotation") 1 else input.daysPerWeek,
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

    fun swapExerciseOffline(
        current: ExercisePrescription,
        input: UserProfileInput
    ): ExercisePrescription {
        val currentTemplate = ExerciseCatalog.allExercises.firstOrNull {
            it.name.equals(current.name, ignoreCase = true)
        }
        val candidates = ExerciseCatalog.allExercises.filter { ex ->
            !ex.name.equals(current.name, ignoreCase = true) &&
                ex.equipment.contains(input.equipmentAccess) &&
                ex.avoidForInjuries.none { it in input.injuries } &&
                (currentTemplate == null || ex.pattern == currentTemplate.pattern)
        }
        val replacement = candidates.firstOrNull()
            ?: ExerciseCatalog.allExercises.firstOrNull { !it.name.equals(current.name, ignoreCase = true) }
            ?: return current

        return replacement.toPrescription(input).copy(
            sets = current.sets,
            reps = current.reps,
            rest = current.rest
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
        if (input.preferSingleBodyPart) {
            val chestDay = Triple(
                "Chest Day",
                "Pectorals (Upper, Mid, Lower) & Triceps Assist",
                listOf(
                    MovementPattern.HORIZONTAL_PUSH,
                    MovementPattern.HORIZONTAL_PUSH,
                    MovementPattern.HORIZONTAL_PUSH,
                    MovementPattern.ISOLATION_ARMS
                )
            )
            val backDay = Triple(
                "Back Day",
                "Latissimus Dorsi, Mid-Back & Rear Delts",
                listOf(
                    MovementPattern.VERTICAL_PULL,
                    MovementPattern.HORIZONTAL_PULL,
                    MovementPattern.HORIZONTAL_PULL,
                    MovementPattern.VERTICAL_PULL
                )
            )
            val shouldersDay = Triple(
                "Shoulders Day",
                "Anterior, Lateral & Rear Deltoids",
                listOf(
                    MovementPattern.VERTICAL_PUSH,
                    MovementPattern.VERTICAL_PUSH,
                    MovementPattern.VERTICAL_PULL,
                    MovementPattern.CORE
                )
            )
            val armsDay = Triple(
                "Arms Day",
                "Biceps, Triceps & Forearms",
                listOf(
                    MovementPattern.ISOLATION_ARMS,
                    MovementPattern.ISOLATION_ARMS,
                    MovementPattern.ISOLATION_ARMS,
                    MovementPattern.CORE
                )
            )
            val legsDay = Triple(
                "Legs Day",
                "Quads, Hamstrings, Glutes & Calves",
                listOf(
                    MovementPattern.QUAD_DOMINANT,
                    MovementPattern.HINGE,
                    MovementPattern.QUAD_DOMINANT,
                    MovementPattern.ISOLATION_LEGS,
                    MovementPattern.ISOLATION_LEGS
                )
            )
            val coreDay = Triple(
                "Abs & Core Day",
                "Rectus Abdominis, Obliques & Deep Core",
                listOf(
                    MovementPattern.CORE,
                    MovementPattern.CORE,
                    MovementPattern.HINGE
                )
            )

            return when (input.singleBodyPartTarget) {
                "Chest" -> Triple("Single Body Part — Chest", "Dedicated single muscle-group session focused on chest hypertrophy and pressing mechanics.", listOf(chestDay))
                "Back" -> Triple("Single Body Part — Back", "Dedicated single muscle-group session targeting back width, thickness, and posture.", listOf(backDay))
                "Shoulders" -> Triple("Single Body Part — Shoulders", "Dedicated single muscle-group session targeting all three deltoid heads.", listOf(shouldersDay))
                "Arms" -> Triple("Single Body Part — Arms", "Dedicated single muscle-group session focused on biceps and triceps isolation.", listOf(armsDay))
                "Legs" -> Triple("Single Body Part — Legs", "Dedicated lower-body session covering quads, hamstrings, glutes, and calves.", listOf(legsDay))
                "Abs/Core" -> Triple("Single Body Part — Core", "Dedicated core-stability and abdominal conditioning session.", listOf(coreDay))
                else -> {
                    val rotation = listOf(chestDay, backDay, legsDay, shouldersDay, armsDay)
                    val chosen = rotation.take(input.daysPerWeek.coerceIn(3, 5))
                    Triple(
                        "${chosen.size}-Day Body Part Split",
                        "Single body-part split dedicates each session to one major muscle group for maximum volume, pump, and focused recovery.",
                        chosen
                    )
                }
            }
        }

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
        if (dayTemplates.size == 1) {
            return listOf("Single Focus Session: ${dayTemplates[0].first}")
        }
        val activeIndices = when (dayTemplates.size) {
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
        val styleNote = if (input.preferSingleBodyPart) "Single Body Part (${input.singleBodyPartTarget})" else "Balanced Multi-Muscle Split"

        return buildString {
            append("Profile: ${input.age}-year-old ${input.gender.label}, ${input.heightCm} cm, ${input.weightKg} kg (BMI $bmi). ")
            append("Experience: ${input.experienceLevel.label}. Primary Goal: ${input.primaryGoal.label}. ")
            append("Split Style: $styleNote. ")
            append("Commitment: ${input.daysPerWeek} days/week, ~${input.sessionMinutes} min/session with ${input.equipmentAccess.label}. ")
            append("Limitations/Injuries: $injurySummary.")
        }
    }

    private fun buildWarmup(focus: String): List<String> = listOf(
        "3–5 min brisk incline walk, rowing, or jumping jacks to raise core temperature.",
        "Dynamic mobility (10 reps each): Arm circles, Thoracic rotations, World's Greatest Stretch, Leg swings.",
        "2 ramp-up sets on your first compound lift at 50% and 75% of working weight before starting working sets."
    )

    private fun buildCooldown(focus: String): List<String> = listOf(
        "2–3 min slow walking with nasal breathing (4-sec inhale, 6-sec exhale) to down-regulate heart rate.",
        "Static stretches (hold 30 sec per side): Doorway chest stretch, Lat overhead stretch, Hip flexor lunge stretch, Standing hamstring stretch."
    )

    private fun buildProgressionGuidance(input: UserProfileInput): List<String> = listOf(
        "Double Progression Rule: Stay at the same weight until you complete all prescribed sets at the top of the rep range with clean form and 1–2 reps in reserve (RIR).",
        "Micro-Loading: Increase load by 2.5 kg (upper body) or 2.5–5 kg (lower body) once you hit the top of the rep range.",
        if (input.experienceLevel == ExperienceLevel.BEGINNER) {
            "Beginner Advantage: Focus on mastering movement patterns for the first 4–6 weeks."
        } else {
            "Deload Protocol: Every 6–8 weeks, reduce working sets by 40% or drop load by 10–15% for one week."
        }
    )

    private fun buildCardioRecommendations(input: UserProfileInput): String = when (input.primaryGoal) {
        FitnessGoal.FAT_LOSS -> "Type: Incline walk / cycling + 1 optional HIIT. Duration: 25–35 min. Frequency: 3–4x/week. Intensity: Zone 2 (65–75% max HR) + 8,000–10,000 daily steps."
        FitnessGoal.ENDURANCE, FitnessGoal.EVENT_PREP -> "Type: Aerobic Zone 2 runs/cycling + 1 tempo session. Duration: 30–45 min. Frequency: 3x/week. Intensity: 70–80% max HR."
        FitnessGoal.MUSCLE_GAIN, FitnessGoal.STRENGTH -> "Type: Low-impact Zone 2 cardio. Duration: 15–20 min. Frequency: 2–3x/week (post-lifting or rest days)."
        FitnessGoal.GENERAL_FITNESS -> "Type: Brisk walking, cycling, or swimming. Duration: 20–30 min. Frequency: 2–3x/week. Intensity: Moderate."
    }

    private fun buildLifestyleNotes(input: UserProfileInput): List<String> {
        val proteinTarget = (input.weightKg * 1.8).roundToInt()
        return listOf(
            "Sleep (${input.sleepQuality.label}): Aim for 7.5–8 hrs on heavy training nights for peak recovery.",
            "Stress (${input.stressLevel.label}): Manage recovery by keeping 1–2 RIR when life stress is elevated.",
            "Occupation (${input.occupationType.label}): Hydrate well and take brief mobility breaks if seated long hours.",
            "Nutrition (${input.dietaryPreference}): Target ~$proteinTarget g protein/day and 2.5–3.5 L water."
        )
    }

    private fun buildDisclaimers(input: UserProfileInput): List<String> = listOf(
        "Medical & Coaching Disclaimer: This routine is for educational purposes only and is NOT a substitute for professional medical advice or in-person coaching.",
        "Consult a Physician before starting any new exercise program, especially with pre-existing injuries, conditions, or medications.",
        "Stop immediately if you feel sharp joint pain, dizziness, or chest discomfort."
    )
}

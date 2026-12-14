package com.ironpulse.workout.engine

import com.ironpulse.workout.model.EquipmentAccess

enum class MovementPattern {
    QUAD_DOMINANT,
    HINGE,
    HORIZONTAL_PUSH,
    VERTICAL_PUSH,
    HORIZONTAL_PULL,
    VERTICAL_PULL,
    CORE,
    ISOLATION_ARMS,
    ISOLATION_LEGS,
    CONDITIONING
}

data class ExerciseTemplate(
    val name: String,
    val pattern: MovementPattern,
    val isCompound: Boolean,
    val equipment: Set<EquipmentAccess>,
    val homeTag: String? = null,
    val musclesTargeted: String,
    val benefit: String,
    val formCues: String,
    val commonMistakes: String,
    val avoidForInjuries: Set<String> = emptySet(),
    val minExperienceRank: Int = 0 // 0=Beginner, 1=Intermediate, 2=Advanced
)

object ExerciseCatalog {

    val allExercises: List<ExerciseTemplate> = listOf(
        // QUAD DOMINANT
        ExerciseTemplate(
            name = "Barbell Back Squat",
            pattern = MovementPattern.QUAD_DOMINANT,
            isCompound = true,
            equipment = setOf(EquipmentAccess.FULL_GYM),
            musclesTargeted = "Quadriceps, Glutes, Core, Adductors",
            benefit = "King of lower-body compound lifts for maximal leg strength and hypertrophy.",
            formCues = "Brace core 360 degrees, keep chest proud, track knees over toes, descend until thighs are at least parallel.",
            commonMistakes = "Knees caving inward (valgus), rounding lower back at bottom, heels lifting off floor.",
            avoidForInjuries = setOf("Knee", "Lower Back"),
            minExperienceRank = 1
        ),
        ExerciseTemplate(
            name = "Goblet Squat",
            pattern = MovementPattern.QUAD_DOMINANT,
            isCompound = true,
            equipment = setOf(EquipmentAccess.FULL_GYM, EquipmentAccess.BASIC_HOME),
            homeTag = "Dumbbells",
            musclesTargeted = "Quadriceps, Glutes, Upper Back, Core",
            benefit = "Teaches upright squat mechanics with low spinal shear.",
            formCues = "Hold dumbbell vertically against sternum, elbows tucked, sit between hips and drive through mid-foot.",
            commonMistakes = "Letting weight pull torso forward, cutting depth short.",
            avoidForInjuries = setOf("Knee")
        ),
        ExerciseTemplate(
            name = "Leg Press",
            pattern = MovementPattern.QUAD_DOMINANT,
            isCompound = true,
            equipment = setOf(EquipmentAccess.FULL_GYM),
            musclesTargeted = "Quadriceps, Glutes",
            benefit = "Allows high-output quad loading without lower-back fatigue.",
            formCues = "Place feet shoulder-width, lower sled with control until 90-degree knee bend, press without locking knees.",
            commonMistakes = "Hips lifting off the pad at the bottom, locking knees aggressively at lockout.",
            avoidForInjuries = setOf("Knee")
        ),
        ExerciseTemplate(
            name = "Bulgarian Split Squat",
            pattern = MovementPattern.QUAD_DOMINANT,
            isCompound = true,
            equipment = setOf(EquipmentAccess.FULL_GYM, EquipmentAccess.BASIC_HOME, EquipmentAccess.BODYWEIGHT),
            homeTag = "Bench",
            musclesTargeted = "Quadriceps, Glutes, Hip Stabilizers",
            benefit = "Corrects left-to-right strength imbalances with minimal spinal load.",
            formCues = "Rear foot elevated behind you, slight forward torso lean, lower back knee toward floor under control.",
            commonMistakes = "Standing too close to bench, front knee collapsing inward.",
            avoidForInjuries = setOf("Knee")
        ),
        ExerciseTemplate(
            name = "Bodyweight Tempo Squat",
            pattern = MovementPattern.QUAD_DOMINANT,
            isCompound = true,
            equipment = setOf(EquipmentAccess.BODYWEIGHT, EquipmentAccess.BASIC_HOME),
            musclesTargeted = "Quadriceps, Glutes, Core",
            benefit = "Builds lower-body control and joint resilience using a 3-second eccentric.",
            formCues = "3 seconds down, 1 second pause at parallel, drive up smoothly.",
            commonMistakes = "Rushing the descent or shifting weight onto toes.",
            avoidForInjuries = emptySet()
        ),

        // HINGE / POSTERIOR CHAIN
        ExerciseTemplate(
            name = "Romanian Deadlift (RDL)",
            pattern = MovementPattern.HINGE,
            isCompound = true,
            equipment = setOf(EquipmentAccess.FULL_GYM, EquipmentAccess.BASIC_HOME),
            homeTag = "Dumbbells",
            musclesTargeted = "Hamstrings, Glutes, Erector Spinae",
            benefit = "Develops posterior chain strength and hamstring hypertrophy safely.",
            formCues = "Soft knee bend, push hips straight back, keep bar/dumbbells shaving thighs, stop when hips stop moving back.",
            commonMistakes = "Rounding the spine to reach lower, turning the hinge into a squat.",
            avoidForInjuries = setOf("Lower Back")
        ),
        ExerciseTemplate(
            name = "Barbell Hip Thrust / Glute Bridge",
            pattern = MovementPattern.HINGE,
            isCompound = true,
            equipment = setOf(EquipmentAccess.FULL_GYM, EquipmentAccess.BASIC_HOME, EquipmentAccess.BODYWEIGHT),
            musclesTargeted = "Glutes, Hamstrings, Core",
            benefit = "Peak glute activation with minimal knee or lumbar compression.",
            formCues = "Shins vertical at top, ribs tucked down, squeeze glutes for 1 full second at lockout.",
            commonMistakes = "Hyperextending lower back at the top instead of tilting pelvis.",
            avoidForInjuries = emptySet()
        ),
        ExerciseTemplate(
            name = "Seated Leg Curl",
            pattern = MovementPattern.ISOLATION_LEGS,
            isCompound = false,
            equipment = setOf(EquipmentAccess.FULL_GYM),
            musclesTargeted = "Hamstrings",
            benefit = "Direct knee-flexion stimulus for balanced hamstring development.",
            formCues = "Lock thigh pad snugly, curl heels smoothly toward glutes, 2-second negative.",
            commonMistakes = "Using momentum or lifting hips off the seat.",
            avoidForInjuries = emptySet()
        ),
        ExerciseTemplate(
            name = "Standing Calf Raises",
            pattern = MovementPattern.ISOLATION_LEGS,
            isCompound = false,
            equipment = setOf(EquipmentAccess.FULL_GYM, EquipmentAccess.BASIC_HOME, EquipmentAccess.BODYWEIGHT),
            musclesTargeted = "Gastrocnemius, Soleus",
            benefit = "Strengthens calves and ankle stability.",
            formCues = "Full stretch at the bottom for 2 seconds, drive up onto big toe, pause at top.",
            commonMistakes = "Bouncing through reps without pausing at the bottom.",
            avoidForInjuries = emptySet()
        ),

        // HORIZONTAL PUSH
        ExerciseTemplate(
            name = "Barbell Bench Press",
            pattern = MovementPattern.HORIZONTAL_PUSH,
            isCompound = true,
            equipment = setOf(EquipmentAccess.FULL_GYM),
            musclesTargeted = "Pectorals, Anterior Deltoids, Triceps",
            benefit = "Primary upper-body pressing strength builder.",
            formCues = "Retract shoulder blades, slight natural arch, lower bar to mid-chest with elbows at ~45 degrees, press explosively.",
            commonMistakes = "Flaring elbows to 90 degrees, bouncing bar off chest, lifting glutes off bench.",
            avoidForInjuries = setOf("Shoulder", "Wrist/Elbow"),
            minExperienceRank = 0
        ),
        ExerciseTemplate(
            name = "Dumbbell Chest Press (Neutral or Flat)",
            pattern = MovementPattern.HORIZONTAL_PUSH,
            isCompound = true,
            equipment = setOf(EquipmentAccess.FULL_GYM, EquipmentAccess.BASIC_HOME),
            homeTag = "Dumbbells",
            musclesTargeted = "Pectorals, Triceps, Anterior Deltoids",
            benefit = "Shoulder-friendly pressing with greater range of motion and unilateral stability.",
            formCues = "Plant feet firmly, keep wrists stacked over elbows, lower dumbbells to chest level, press up without clanking.",
            commonMistakes = "Dropping elbows too low past torso, uneven press speed.",
            avoidForInjuries = emptySet()
        ),
        ExerciseTemplate(
            name = "Incline Dumbbell Press",
            pattern = MovementPattern.HORIZONTAL_PUSH,
            isCompound = true,
            equipment = setOf(EquipmentAccess.FULL_GYM, EquipmentAccess.BASIC_HOME),
            homeTag = "Bench",
            musclesTargeted = "Upper Pectorals, Anterior Deltoids, Triceps",
            benefit = "Targets clavicular (upper) chest for balanced upper-torso aesthetics.",
            formCues = "Set bench to 30 degrees, tuck elbows 45 degrees, control descent for 2 seconds.",
            commonMistakes = "Setting bench too steep (45-60 deg) which shifts load to front delts.",
            avoidForInjuries = setOf("Shoulder")
        ),
        ExerciseTemplate(
            name = "Push-Ups (Standard or Incline)",
            pattern = MovementPattern.HORIZONTAL_PUSH,
            isCompound = true,
            equipment = setOf(EquipmentAccess.BODYWEIGHT, EquipmentAccess.BASIC_HOME, EquipmentAccess.FULL_GYM),
            musclesTargeted = "Pectorals, Triceps, Anterior Deltoids, Core",
            benefit = "Scalable bodyweight push that reinforces scapular and core stability.",
            formCues = "Hands slightly wider than shoulders, body in rigid plank, lower chest to 1 inch above floor.",
            commonMistakes = "Sagging hips or flaring elbows outward.",
            avoidForInjuries = setOf("Wrist/Elbow")
        ),

        // VERTICAL PUSH
        ExerciseTemplate(
            name = "Seated Dumbbell Overhead Press",
            pattern = MovementPattern.VERTICAL_PUSH,
            isCompound = true,
            equipment = setOf(EquipmentAccess.FULL_GYM, EquipmentAccess.BASIC_HOME),
            homeTag = "Dumbbells",
            musclesTargeted = "Anterior & Lateral Deltoids, Triceps, Upper Chest",
            benefit = "Builds shoulder mass and overhead stability safely.",
            formCues = "Keep elbows slightly in front of torso (scapular plane), brace abs so ribs don't flare, press overhead.",
            commonMistakes = "Excessive lower-back arching, shrugging traps at top.",
            avoidForInjuries = setOf("Shoulder")
        ),
        ExerciseTemplate(
            name = "Dumbbell Lateral Raises",
            pattern = MovementPattern.VERTICAL_PUSH,
            isCompound = false,
            equipment = setOf(EquipmentAccess.FULL_GYM, EquipmentAccess.BASIC_HOME),
            homeTag = "Dumbbells",
            musclesTargeted = "Lateral Deltoids",
            benefit = "Creates shoulder width with minimal joint stress.",
            formCues = "Slight forward torso lean, raise arms out to sides slightly in front of body until parallel, control down.",
            commonMistakes = "Swinging torso to heave heavy weights, shrugging shoulders up.",
            avoidForInjuries = emptySet()
        ),
        ExerciseTemplate(
            name = "Pike Push-Ups",
            pattern = MovementPattern.VERTICAL_PUSH,
            isCompound = true,
            equipment = setOf(EquipmentAccess.BODYWEIGHT, EquipmentAccess.BASIC_HOME),
            musclesTargeted = "Deltoids, Triceps, Upper Chest",
            benefit = "Effective bodyweight vertical pressing movement.",
            formCues = "Form inverted V with hips high, lower head forward between hands, press back up.",
            commonMistakes = "Flaring elbows wide or bending at knees.",
            avoidForInjuries = setOf("Shoulder", "Wrist/Elbow")
        ),

        // HORIZONTAL PULL
        ExerciseTemplate(
            name = "Chest-Supported Dumbbell Row",
            pattern = MovementPattern.HORIZONTAL_PULL,
            isCompound = true,
            equipment = setOf(EquipmentAccess.FULL_GYM, EquipmentAccess.BASIC_HOME),
            homeTag = "Bench",
            musclesTargeted = "Rhomboids, Mid-Traps, Lats, Rear Delts",
            benefit = "Isolates upper-back pulling without lower-back strain.",
            formCues = "Lie face down on 30-degree bench, drive elbows back toward hips, squeeze shoulder blades together.",
            commonMistakes = "Pulling with biceps only or jerking chest off the bench.",
            avoidForInjuries = emptySet()
        ),
        ExerciseTemplate(
            name = "Seated Cable Row",
            pattern = MovementPattern.HORIZONTAL_PULL,
            isCompound = true,
            equipment = setOf(EquipmentAccess.FULL_GYM),
            musclesTargeted = "Mid-Back, Lats, Biceps, Rear Delts",
            benefit = "Constant cable tension for thick, posture-supporting back muscles.",
            formCues = "Tall torso, pull handle toward lower ribs, pause 1 second, control stretch forward.",
            commonMistakes = "Swinging torso backward to move heavier weight.",
            avoidForInjuries = setOf("Lower Back")
        ),
        ExerciseTemplate(
            name = "One-Arm Dumbbell Row",
            pattern = MovementPattern.HORIZONTAL_PULL,
            isCompound = true,
            equipment = setOf(EquipmentAccess.FULL_GYM, EquipmentAccess.BASIC_HOME),
            homeTag = "Dumbbells",
            musclesTargeted = "Latissimus Dorsi, Rhomboids, Core",
            benefit = "High range of motion unilateral lat builder.",
            formCues = "Brace hand on bench, flat back, pull dumbbell toward hip pocket.",
            commonMistakes = "Twisting torso excessively at the top.",
            avoidForInjuries = emptySet()
        ),
        ExerciseTemplate(
            name = "Inverted Row / Towel Row",
            pattern = MovementPattern.HORIZONTAL_PULL,
            isCompound = true,
            equipment = setOf(EquipmentAccess.BODYWEIGHT, EquipmentAccess.BASIC_HOME),
            musclesTargeted = "Upper Back, Lats, Biceps, Core",
            benefit = "Essential bodyweight horizontal pull for posture and back balance.",
            formCues = "Keep body straight from heels to head, pull chest to bar/edge, squeeze shoulder blades.",
            commonMistakes = "Hips sagging or craning neck forward.",
            avoidForInjuries = emptySet()
        ),

        // VERTICAL PULL
        ExerciseTemplate(
            name = "Lat Pulldown",
            pattern = MovementPattern.VERTICAL_PULL,
            isCompound = true,
            equipment = setOf(EquipmentAccess.FULL_GYM),
            musclesTargeted = "Latissimus Dorsi, Teres Major, Biceps",
            benefit = "Scalable vertical pull for back width.",
            formCues = "Grip just outside shoulders, pull elbows down toward ribs, touch bar to upper chest.",
            commonMistakes = "Leaning back too far or pulling bar behind neck.",
            avoidForInjuries = emptySet()
        ),
        ExerciseTemplate(
            name = "Pull-Ups / Band-Assisted Pull-Ups",
            pattern = MovementPattern.VERTICAL_PULL,
            isCompound = true,
            equipment = setOf(EquipmentAccess.FULL_GYM, EquipmentAccess.BASIC_HOME, EquipmentAccess.BODYWEIGHT),
            homeTag = "Pull-up Bar",
            musclesTargeted = "Lats, Upper Back, Biceps, Core",
            benefit = "Gold-standard relative-strength vertical pull.",
            formCues = "Start from dead hang, depress shoulder blades first, pull chin cleanly over bar.",
            commonMistakes = "Kipping/swinging legs or half-repping at top.",
            avoidForInjuries = setOf("Shoulder")
        ),
        ExerciseTemplate(
            name = "Face Pulls",
            pattern = MovementPattern.VERTICAL_PULL,
            isCompound = false,
            equipment = setOf(EquipmentAccess.FULL_GYM, EquipmentAccess.BASIC_HOME),
            homeTag = "Resistance Bands",
            musclesTargeted = "Rear Deltoids, External Rotators, Mid-Traps",
            benefit = "Protects shoulder health and counteracts desk posture.",
            formCues = "Pull rope/band toward forehead while rotating thumbs backward into a double-biceps pose.",
            commonMistakes = "Using too much weight and letting shoulders roll forward.",
            avoidForInjuries = emptySet()
        ),

        // ISOLATION ARMS
        ExerciseTemplate(
            name = "Dumbbell Bicep Curls",
            pattern = MovementPattern.ISOLATION_ARMS,
            isCompound = false,
            equipment = setOf(EquipmentAccess.FULL_GYM, EquipmentAccess.BASIC_HOME),
            homeTag = "Dumbbells",
            musclesTargeted = "Biceps Brachii, Brachialis",
            benefit = "Direct elbow flexor hypertrophy.",
            formCues = "Pin elbows at sides, curl with palms up, lower for 2–3 seconds.",
            commonMistakes = "Swinging hips or letting elbows drift forward.",
            avoidForInjuries = setOf("Wrist/Elbow")
        ),
        ExerciseTemplate(
            name = "Cable Rope Triceps Pushdown",
            pattern = MovementPattern.ISOLATION_ARMS,
            isCompound = false,
            equipment = setOf(EquipmentAccess.FULL_GYM),
            musclesTargeted = "Triceps Brachii",
            benefit = "Joint-friendly triceps isolation.",
            formCues = "Lock elbows by ribs, extend fully and spread rope at bottom.",
            commonMistakes = "Leaning body weight over the rope or flaring elbows.",
            avoidForInjuries = setOf("Wrist/Elbow")
        ),
        ExerciseTemplate(
            name = "Overhead Dumbbell Triceps Extension",
            pattern = MovementPattern.ISOLATION_ARMS,
            isCompound = false,
            equipment = setOf(EquipmentAccess.FULL_GYM, EquipmentAccess.BASIC_HOME),
            homeTag = "Dumbbells",
            musclesTargeted = "Triceps (Long Head)",
            benefit = "Stretches the long head of the triceps for complete arm development.",
            formCues = "Keep elbows pointing up, lower dumbbell behind head under control, extend smoothly.",
            commonMistakes = "Flaring elbows wide or arching lower back.",
            avoidForInjuries = setOf("Shoulder", "Wrist/Elbow")
        ),

        // CORE
        ExerciseTemplate(
            name = "Dead Bug",
            pattern = MovementPattern.CORE,
            isCompound = false,
            equipment = setOf(EquipmentAccess.FULL_GYM, EquipmentAccess.BASIC_HOME, EquipmentAccess.BODYWEIGHT),
            musclesTargeted = "Transverse Abdominis, Rectus Abdominis, Deep Core",
            benefit = "Teaches spinal bracing without lumbar flexion.",
            formCues = "Press lower back flat into floor, extend opposite arm and leg slowly, exhale as you extend.",
            commonMistakes = "Allowing lower back to arch off the floor.",
            avoidForInjuries = emptySet()
        ),
        ExerciseTemplate(
            name = "Forearm Plank",
            pattern = MovementPattern.CORE,
            isCompound = false,
            equipment = setOf(EquipmentAccess.FULL_GYM, EquipmentAccess.BASIC_HOME, EquipmentAccess.BODYWEIGHT),
            musclesTargeted = "Core, Glutes, Shoulder Stabilizers",
            benefit = "Builds anti-extension core endurance for heavy compound lifts.",
            formCues = "Squeeze glutes and quads, tuck pelvis slightly, push floor away with forearms.",
            commonMistakes = "Hips sagging toward floor or piking too high.",
            avoidForInjuries = emptySet()
        )
    )

    fun pickExercise(
        pattern: MovementPattern,
        equipmentAccess: EquipmentAccess,
        homeItems: Set<String>,
        injuries: Set<String>,
        experienceRank: Int,
        usedNames: MutableSet<String>
    ): ExerciseTemplate? {
        val candidates = allExercises.filter { ex ->
            ex.pattern == pattern &&
                ex.equipment.contains(equipmentAccess) &&
                (equipmentAccess != EquipmentAccess.BASIC_HOME || ex.homeTag == null || homeItems.contains(ex.homeTag)) &&
                ex.avoidForInjuries.none { it in injuries } &&
                ex.minExperienceRank <= experienceRank &&
                ex.name !in usedNames
        }

        val chosen = candidates.sortedByDescending { it.isCompound }.firstOrNull()
            ?: allExercises.firstOrNull { ex ->
                ex.pattern == pattern &&
                    ex.equipment.contains(equipmentAccess) &&
                    ex.avoidForInjuries.none { it in injuries } &&
                    ex.name !in usedNames
            }
            ?: allExercises.firstOrNull { ex ->
                ex.pattern == pattern && ex.name !in usedNames
            }

        if (chosen != null) {
            usedNames.add(chosen.name)
        }
        return chosen
    }
}

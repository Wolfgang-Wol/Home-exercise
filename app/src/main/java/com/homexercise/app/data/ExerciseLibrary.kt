package com.homexercise.app.data

/**
 * Every move needs no equipment. A chair, couch, bed edge or wall is the most
 * any of them uses. Each pattern is a 5-rung ladder from easiest (0) to hardest (4).
 */
object ExerciseLibrary {

    private fun e(
        id: String, name: String, p: Pattern, rung: Int, cue: String,
        timed: Boolean = false, perSide: Boolean = false, loud: Exercise? = null,
    ) = Exercise(id, name, p, rung, cue, timed, perSide, true, loud)

    private fun jump(id: String, name: String, p: Pattern, rung: Int, cue: String) =
        Exercise(id, name, p, rung, cue, timed = true, quiet = false)

    val ladders: Map<Pattern, List<Exercise>> = mapOf(
        Pattern.PUSH to listOf(
            e("wall_pushup", "Wall push-up", Pattern.PUSH, 0, "Hands on the wall at shoulder height. Keep your body straight and bring your chest to the wall."),
            e("incline_pushup", "Incline push-up", Pattern.PUSH, 1, "Hands on a sturdy table or bed edge. Lower your chest to the edge with your body in a straight line."),
            e("knee_pushup", "Knee push-up", Pattern.PUSH, 2, "Keep your hips in line with your shoulders. Lower until your chest is a fist's height off the floor."),
            e("pushup", "Full push-up", Pattern.PUSH, 3, "Hold your body like a plank. Keep your elbows about 45° from your sides."),
            e("diamond_pushup", "Diamond push-up", Pattern.PUSH, 4, "Hands together under your chest, thumbs and index fingers touching. Lower slowly."),
        ),
        Pattern.SQUAT to listOf(
            e("sit_to_stand", "Sit-to-stand", Pattern.SQUAT, 0, "Stand up from a chair without using your hands, then sit back down slowly."),
            e("squat", "Bodyweight squat", Pattern.SQUAT, 1, "Feet shoulder-width apart. Sit back with your chest up and your knees tracking over your toes."),
            e("pause_squat", "Pause squat", Pattern.SQUAT, 2, "Squat down and hold for 2 seconds at the bottom of every rep."),
            e("split_squat", "Split squat", Pattern.SQUAT, 3, "Take a long stance and drop your back knee straight down toward the floor.", perSide = true),
            e("couch_split_squat", "Couch split squat", Pattern.SQUAT, 4, "Back foot on a couch or bed. Lower until your front thigh is level with the floor.", perSide = true),
        ),
        Pattern.LUNGE to listOf(
            e("supported_lunge", "Supported reverse lunge", Pattern.LUNGE, 0, "Hold a wall or chair for balance. Step back and lower gently.", perSide = true),
            e("reverse_lunge", "Reverse lunge", Pattern.LUNGE, 1, "Step back and lower your back knee. Keep your front knee over your ankle.", perSide = true),
            e("lateral_lunge", "Side lunge", Pattern.LUNGE, 2, "Step wide to the side and sit into that hip, keeping the other leg straight.", perSide = true),
            e("curtsy_lunge", "Curtsy lunge", Pattern.LUNGE, 3, "Step one leg diagonally behind the other and lower with your hips square.", perSide = true),
            e("pulse_lunge", "Pulse lunge", Pattern.LUNGE, 4, "Lower into a lunge and pulse twice before standing up.", perSide = true),
        ),
        Pattern.GLUTE to listOf(
            e("glute_bridge", "Glute bridge", Pattern.GLUTE, 0, "Lie on your back with your feet flat. Drive your hips up and squeeze for 1 second at the top."),
            e("marching_bridge", "Marching bridge", Pattern.GLUTE, 1, "Hold the bridge and lift one knee at a time without letting your hips drop."),
            e("single_leg_bridge", "Single-leg bridge", Pattern.GLUTE, 2, "One foot on the floor, the other leg straight. Drive up through your heel.", perSide = true),
            e("couch_hip_thrust", "Couch hip thrust", Pattern.GLUTE, 3, "Upper back on a couch edge. Drive your hips up until your body is flat like a table."),
            e("single_leg_thrust", "Single-leg hip thrust", Pattern.GLUTE, 4, "Hip thrust off the couch on one leg. Keep your hips level.", perSide = true),
        ),
        Pattern.CORE to listOf(
            e("dead_bug", "Dead bug", Pattern.CORE, 0, "Lie on your back with your lower back pressed down. Extend the opposite arm and leg, alternating sides."),
            e("forearm_plank", "Forearm plank", Pattern.CORE, 1, "Elbows under your shoulders. Squeeze your glutes and don't let your hips sag.", timed = true),
            e("shoulder_taps", "Plank shoulder taps", Pattern.CORE, 2, "High plank with your feet wide. Tap each shoulder without rocking your hips."),
            e("side_plank", "Side plank", Pattern.CORE, 3, "Elbow under your shoulder. Lift your hips into a straight line.", timed = true, perSide = true),
            e("hollow_hold", "Hollow hold", Pattern.CORE, 4, "Lower back glued to the floor. Hold your arms and legs low off the floor.", timed = true),
        ),
        Pattern.BACK to listOf(
            e("bird_dog", "Bird dog", Pattern.BACK, 0, "On all fours, reach out the opposite arm and leg. Keep your back flat like a table.", perSide = true),
            e("superman", "Superman", Pattern.BACK, 1, "Lie face down. Lift your arms, chest and legs, then lower with control."),
            e("prone_y_raise", "Prone Y-raise", Pattern.BACK, 2, "Lie face down with your arms in a Y. Lift them by squeezing your shoulder blades."),
            e("snow_angel", "Reverse snow angel", Pattern.BACK, 3, "Lie face down with your arms just off the floor. Sweep them from your hips to overhead."),
            e("superman_hold", "Superman hold", Pattern.BACK, 4, "Lift your arms, chest and legs, then hold. Breathe steadily.", timed = true),
        ),
        Pattern.CARDIO to listOf(
            e("march", "March in place", Pattern.CARDIO, 0, "Bring your knees up to hip height and pump your arms.", timed = true,
                loud = jump("jumping_jacks", "Jumping jacks", Pattern.CARDIO, 0, "Land softly on the balls of your feet.")),
            e("skater_steps", "Skater steps", Pattern.CARDIO, 1, "Step wide side to side, sweeping the trailing leg behind you.", timed = true,
                loud = jump("skater_hops", "Skater hops", Pattern.CARDIO, 1, "Bound side to side and stick each landing.")),
            e("speed_squats", "Speed squats", Pattern.CARDIO, 2, "Squat at a quick, steady pace. Keep your heels down.", timed = true,
                loud = jump("jump_squats", "Jump squats", Pattern.CARDIO, 2, "Explode up from the squat and land softly.")),
            e("mountain_climbers", "Mountain climbers", Pattern.CARDIO, 3, "High plank. Drive your knees to your chest one at a time.", timed = true,
                loud = jump("high_knees", "High knees", Pattern.CARDIO, 3, "Run in place with your knees above hip height.")),
            e("step_burpee", "Step-back burpee", Pattern.CARDIO, 4, "Hands down, step back to a plank, step in and stand tall. No jumping.", timed = true,
                loud = jump("burpee", "Burpee", Pattern.CARDIO, 4, "Jump back to a plank, jump in, then jump up.")),
        ),
    )

    const val MAX_RUNG = 4

    fun at(pattern: Pattern, rung: Int, quiet: Boolean): Exercise {
        val base = ladders.getValue(pattern)[rung.coerceIn(0, MAX_RUNG)]
        return if (!quiet && base.loud != null) base.loud else base
    }

    /** Flat list for the library screen, including the jumping variants. */
    val all: List<Exercise> = ladders.values.flatMap { ladder ->
        ladder.flatMap { listOfNotNull(it, it.loud) }
    }
}

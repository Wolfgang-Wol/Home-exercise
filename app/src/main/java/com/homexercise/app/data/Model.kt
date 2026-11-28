package com.homexercise.app.data

enum class Sex(val label: String) { WOMEN("Women"), MEN("Men") }

enum class Goal(val label: String) {
    LOSE_FAT("Lose fat"),
    STRENGTH("Get stronger"),
    TONE("Tone & shape"),
    MOVE("Move more"),
}

/** Movement patterns. Each one has a 5-rung skill ladder in [ExerciseLibrary]. */
enum class Pattern(val label: String) {
    PUSH("Push-up"),
    SQUAT("Squat"),
    LUNGE("Lunge"),
    GLUTE("Glute bridge"),
    CORE("Core"),
    BACK("Back"),
    CARDIO("Cardio"),
}

enum class Focus(val label: String) {
    LOWER("Legs & glutes"),
    UPPER("Upper body + core"),
    FULL("Full body"),
    CORE_CARDIO("Core & cardio"),
    REST("Rest & mobility"),
}

enum class Readiness(val label: String) {
    FRESH("Fresh"),
    OK("OK"),
    TIRED("Tired"),
    SORE_LEGS("Sore legs"),
    SORE_UPPER("Sore upper"),
}

data class Exercise(
    val id: String,
    val name: String,
    val pattern: Pattern,
    val rung: Int,
    val cue: String,
    /** true = hold/work for seconds, false = count reps. */
    val timed: Boolean = false,
    val perSide: Boolean = false,
    /** false = involves jumping (hidden in Quiet mode). */
    val quiet: Boolean = true,
    /** Higher-impact version of the same rung, used when Quiet mode is off. */
    val loud: Exercise? = null,
)

data class Profile(
    val name: String,
    val sex: Sex,
    val goal: Goal,
    /** Push-up test answer: 0 = none, 1 = 1–5, 2 = 6–15, 3 = 16+. */
    val pushTest: Int,
    val minutes: Int,
    val quiet: Boolean,
)

data class SessionRecord(
    val date: String, // ISO yyyy-MM-dd
    val focus: Focus,
    val seconds: Int,
    val reps: Int,
    val rpe: Int,
)

data class Progress(
    val rungs: Map<Pattern, Int>,
    val hits: Map<Pattern, Int>,
    /** Rep/time modifier from -3 (much easier) to +3 (much harder), learned from feedback. */
    val difficulty: Int,
    val history: List<SessionRecord>,
)

data class PlannedMove(
    val exercise: Exercise,
    val sets: Int,
    /** Reps per set, or seconds per set when exercise.timed. */
    val target: Int,
    val restSec: Int,
)

data class Plan(
    val focus: Focus,
    val baseFocus: Focus,
    val moves: List<PlannedMove>,
    val note: String?,
    val estMinutes: Int,
)

data class MoveResult(
    val pattern: Pattern,
    /** Rung actually performed (after any Easier/Harder swap). */
    val rung: Int,
    /** Rung the plan prescribed. */
    val plannedRung: Int,
    val setsDone: Int,
    val setsPlanned: Int,
    val allHit: Boolean,
)

data class SessionSummary(
    val focus: Focus,
    val seconds: Int,
    val moves: Int,
    val reps: Int,
    val results: List<MoveResult>,
)

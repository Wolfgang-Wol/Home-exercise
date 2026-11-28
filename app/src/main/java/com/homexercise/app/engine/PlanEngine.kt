package com.homexercise.app.engine

import com.homexercise.app.data.Exercise
import com.homexercise.app.data.ExerciseLibrary
import com.homexercise.app.data.Focus
import com.homexercise.app.data.Goal
import com.homexercise.app.data.Pattern
import com.homexercise.app.data.Plan
import com.homexercise.app.data.PlannedMove
import com.homexercise.app.data.Profile
import com.homexercise.app.data.Progress
import com.homexercise.app.data.Readiness
import com.homexercise.app.data.SessionRecord
import com.homexercise.app.data.SessionSummary
import com.homexercise.app.data.Sex
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * The adaptive coach. Rules:
 *  - Weekly split depends on the program (women's leans lower body, men's leans upper body).
 *  - Today's check-in can swap the focus (sore legs -> upper body) or lighten the session (tired).
 *  - A break of 4+ days eases the next session.
 *  - Post-workout feedback (1..5) moves a difficulty modifier that scales reps and hold times.
 *  - Hitting every target set at a rung in 3 sessions ("easy" counts double; "hard" resets) moves you up a rung.
 */
object PlanEngine {

    const val HITS_TO_LEVEL_UP = 3

    fun weekSplit(sex: Sex): List<Focus> = when (sex) {
        Sex.WOMEN -> listOf(Focus.LOWER, Focus.UPPER, Focus.REST, Focus.LOWER, Focus.FULL, Focus.CORE_CARDIO, Focus.REST)
        Sex.MEN -> listOf(Focus.UPPER, Focus.LOWER, Focus.REST, Focus.UPPER, Focus.FULL, Focus.CORE_CARDIO, Focus.REST)
    }

    fun focusFor(date: LocalDate, sex: Sex): Focus = weekSplit(sex)[date.dayOfWeek.value - 1]

    fun initialProgress(p: Profile): Progress {
        val push = p.pushTest.coerceIn(0, 3)
        val others = if (p.pushTest >= 2) 1 else 0
        val rungs = Pattern.entries.associateWith { if (it == Pattern.PUSH) push else others }
        return Progress(rungs, Pattern.entries.associateWith { 0 }, 0, emptyList())
    }

    private fun patternsFor(focus: Focus, sex: Sex): List<Pattern> = when (focus) {
        Focus.LOWER -> if (sex == Sex.WOMEN)
            listOf(Pattern.GLUTE, Pattern.SQUAT, Pattern.LUNGE, Pattern.CORE, Pattern.GLUTE, Pattern.SQUAT, Pattern.CARDIO, Pattern.CORE)
        else
            listOf(Pattern.SQUAT, Pattern.LUNGE, Pattern.GLUTE, Pattern.CORE, Pattern.SQUAT, Pattern.CARDIO, Pattern.LUNGE, Pattern.CORE)
        Focus.UPPER -> if (sex == Sex.MEN)
            listOf(Pattern.PUSH, Pattern.BACK, Pattern.CORE, Pattern.PUSH, Pattern.BACK, Pattern.CORE, Pattern.PUSH, Pattern.CARDIO)
        else
            listOf(Pattern.PUSH, Pattern.BACK, Pattern.CORE, Pattern.GLUTE, Pattern.PUSH, Pattern.CORE, Pattern.BACK, Pattern.CARDIO)
        Focus.FULL -> listOf(Pattern.SQUAT, Pattern.PUSH, Pattern.GLUTE, Pattern.BACK, Pattern.CORE, Pattern.LUNGE, Pattern.CARDIO, Pattern.CORE)
        Focus.CORE_CARDIO -> listOf(Pattern.CARDIO, Pattern.CORE, Pattern.CARDIO, Pattern.GLUTE, Pattern.CARDIO, Pattern.CORE, Pattern.CARDIO, Pattern.BACK)
        Focus.REST -> listOf(Pattern.GLUTE, Pattern.BACK, Pattern.CORE, Pattern.LUNGE)
    }

    /** k-th occurrence of a pattern in one session picks a neighbouring rung, for variety. */
    private fun variantRung(current: Int, k: Int): Int {
        // order: current, current-1, current+1, current-2, ...
        val preferred = (0..ExerciseLibrary.MAX_RUNG).sortedWith(
            compareBy<Int>({ abs(it - current) }, { if (it <= current) 0 else 1 })
        )
        return preferred[k % preferred.size]
    }

    private fun baseReps(goal: Goal) = when (goal) {
        Goal.STRENGTH -> 8
        Goal.TONE -> 12
        Goal.LOSE_FAT -> 12
        Goal.MOVE -> 10
    }

    private fun restFor(goal: Goal) = when (goal) {
        Goal.LOSE_FAT -> 30
        Goal.MOVE -> 40
        Goal.TONE -> 45
        Goal.STRENGTH -> 60
    }

    fun target(ex: Exercise, goal: Goal, difficulty: Int, relRung: Int): Int =
        if (ex.timed) (30 + difficulty * 5 - relRung * 5).coerceIn(15, 60)
        else (baseReps(goal) + difficulty * 2 - relRung * 2).coerceIn(4, 25)

    fun build(
        profile: Profile,
        progress: Progress,
        readiness: Readiness?,
        date: LocalDate,
        forceTrain: Boolean,
    ): Plan {
        val baseFocus = focusFor(date, profile.sex)
        var focus = baseFocus
        val notes = mutableListOf<String>()

        if (focus == Focus.REST && forceTrain) {
            focus = Focus.FULL
            notes += "It's a rest day, but you're up for it, so here's a full-body session."
        }
        when (readiness) {
            Readiness.SORE_LEGS -> if (focus == Focus.LOWER || focus == Focus.FULL) {
                focus = Focus.UPPER; notes += "Swapped to upper body because your legs need a break."
            }
            Readiness.SORE_UPPER -> if (focus == Focus.UPPER || focus == Focus.FULL) {
                focus = Focus.LOWER; notes += "Swapped to legs to give your upper body a rest."
            }
            else -> Unit
        }

        var diff = progress.difficulty
        var setsAdj = 0
        if (readiness == Readiness.TIRED) {
            diff -= 1; setsAdj -= 1; notes += "Lighter today because you're tired."
        }
        if (readiness == Readiness.FRESH && focus != Focus.REST) {
            diff += 1; notes += "You're feeling fresh, so there's a little extra today."
        }
        val last = progress.history.maxOfOrNull { LocalDate.parse(it.date) }
        if (last != null && ChronoUnit.DAYS.between(last, date) >= 4) {
            diff -= 1; notes += "Welcome back. Eased in after a few days off."
        }

        var (moveCount, sets) = when {
            profile.minutes <= 10 -> 4 to 2
            profile.minutes <= 20 -> 6 to 3
            else -> 8 to 3
        }
        if (focus == Focus.REST) { moveCount = 4; sets = 1; diff -= 1 }
        diff = diff.coerceIn(-3, 3)

        val rest = restFor(profile.goal)
        var patterns = patternsFor(focus, profile.sex).take(moveCount)
        if (profile.goal == Goal.LOSE_FAT && focus != Focus.REST && focus != Focus.CORE_CARDIO && Pattern.CARDIO !in patterns) {
            patterns = patterns.dropLast(1) + Pattern.CARDIO
        }

        val seen = mutableMapOf<Pattern, Int>()
        val moves = patterns.map { p ->
            val k = seen.getOrDefault(p, 0)
            seen[p] = k + 1
            val current = progress.rungs[p] ?: 0
            val rung = if (focus == Focus.REST) (current - 1).coerceAtLeast(0) else variantRung(current, k)
            val ex = ExerciseLibrary.at(p, rung, profile.quiet)
            PlannedMove(ex, (sets + setsAdj).coerceAtLeast(1), target(ex, profile.goal, diff, rung - current), rest)
        }

        val seconds = moves.sumOf { m ->
            val work = if (m.exercise.timed) m.target else m.target * 3
            val sides = if (m.exercise.perSide) 2 else 1
            m.sets * (work * sides + m.restSec)
        }
        return Plan(
            focus = focus,
            baseFocus = baseFocus,
            moves = moves,
            note = notes.takeIf { it.isNotEmpty() }?.joinToString(" "),
            estMinutes = (seconds / 60.0).roundToInt().coerceAtLeast(1),
        )
    }

    /** Applies post-workout feedback. Returns the new progress plus "rung unlocked" messages. */
    fun applyResult(progress: Progress, s: SessionSummary, rpe: Int, date: LocalDate): Pair<Progress, List<String>> {
        val rungs = progress.rungs.toMutableMap()
        val hits = progress.hits.toMutableMap()
        val messages = mutableListOf<String>()

        val diffDelta = when (rpe) { 1 -> 1; 5 -> -1; else -> 0 }
        var difficulty = (progress.difficulty + diffDelta).coerceIn(-3, 3)

        s.results.filter { it.setsDone > 0 }.groupBy { it.pattern }.forEach { (pattern, results) ->
            val current = rungs[pattern] ?: 0
            // The user chose "Harder" and nailed it: move straight to that rung.
            val beatHarder = results
                .filter { it.rung > it.plannedRung && it.rung > current && it.allHit }
                .maxOfOrNull { it.rung }
            val choseEasier = results.any { it.rung < it.plannedRung }
            val atLevel = results.filter { it.rung >= current }
            when {
                beatHarder != null && rpe <= 4 -> {
                    messages += "${pattern.label}: ${name(pattern, current)} → ${name(pattern, beatHarder)}"
                    rungs[pattern] = beatHarder; hits[pattern] = 0
                }
                choseEasier || rpe >= 4 -> hits[pattern] = 0
                atLevel.isNotEmpty() && atLevel.all { it.allHit } -> {
                    // "Too easy"/"Easy" counts double; "Just right" counts once.
                    val h = (hits[pattern] ?: 0) + if (rpe <= 2) 2 else 1
                    if (h >= HITS_TO_LEVEL_UP && current < ExerciseLibrary.MAX_RUNG) {
                        messages += "${pattern.label}: ${name(pattern, current)} → ${name(pattern, current + 1)}"
                        rungs[pattern] = current + 1; hits[pattern] = 0
                        difficulty = difficulty.coerceAtMost(0) // new rung starts at moderate volume
                    } else {
                        hits[pattern] = h.coerceAtMost(HITS_TO_LEVEL_UP)
                    }
                }
            }
        }

        val record = SessionRecord(date.toString(), s.focus, s.seconds, s.reps, rpe)
        return Progress(rungs, hits, difficulty, progress.history + record) to messages
    }

    private fun name(p: Pattern, rung: Int) = ExerciseLibrary.ladders.getValue(p)[rung].name

    /** Consecutive days with a session, counting back from today (or yesterday if not trained yet today). */
    fun streak(history: List<SessionRecord>, today: LocalDate): Int {
        val days = history.map { LocalDate.parse(it.date) }.toSet()
        var d = if (today in days) today else today.minusDays(1)
        var n = 0
        while (d in days) { n++; d = d.minusDays(1) }
        return n
    }
}

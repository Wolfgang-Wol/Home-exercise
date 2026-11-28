package com.homexercise.app.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homexercise.app.data.Exercise
import com.homexercise.app.data.ExerciseLibrary
import com.homexercise.app.data.MoveResult
import com.homexercise.app.data.Plan
import com.homexercise.app.data.SessionSummary
import com.homexercise.app.ui.formatTime
import com.homexercise.app.ui.theme.C
import kotlinx.coroutines.delay

@Composable
fun PlayerScreen(plan: Plan, onExit: () -> Unit, onFinish: (SessionSummary) -> Unit) {
    var moveIdx by remember { mutableIntStateOf(0) }
    var setIdx by remember { mutableIntStateOf(0) }
    var resting by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }
    var confirmExit by remember { mutableStateOf(false) }
    var elapsed by remember { mutableIntStateOf(0) }
    var totalReps by remember { mutableIntStateOf(0) }
    val exercises = remember { mutableStateListOf<Exercise>().apply { addAll(plan.moves.map { it.exercise }) } }
    val setsDone = remember { mutableStateListOf<Int>().apply { repeat(plan.moves.size) { add(0) } } }
    val setsHit = remember { mutableStateListOf<Int>().apply { repeat(plan.moves.size) { add(0) } } }

    val move = plan.moves[moveIdx]
    val ex = exercises[moveIdx]
    val quiet = plan.moves.none { !it.exercise.quiet } // swaps keep the same impact level as the plan
    fun targetFor(e: Exercise): Int = when {
        e.timed == move.exercise.timed -> move.target
        e.timed -> 30
        else -> 10
    }
    val target = targetFor(ex)

    var count by remember(moveIdx, setIdx, ex.id) { mutableIntStateOf(target) }
    var timeLeft by remember(moveIdx, setIdx, resting, ex.id) {
        mutableIntStateOf(if (resting) move.restSec else target)
    }

    // Sound + keep screen on
    val tone = remember { runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 80) }.getOrNull() }
    val view = LocalView.current
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false; tone?.release() }
    }
    fun beep(long: Boolean = false) {
        tone?.startTone(if (long) ToneGenerator.TONE_PROP_BEEP2 else ToneGenerator.TONE_PROP_BEEP, if (long) 400 else 120)
    }

    fun finish() {
        val results = plan.moves.mapIndexed { i, m ->
            MoveResult(
                pattern = m.exercise.pattern,
                rung = exercises[i].rung,
                plannedRung = m.exercise.rung,
                setsDone = setsDone[i],
                setsPlanned = m.sets,
                allHit = setsHit[i] >= m.sets,
            )
        }
        onFinish(SessionSummary(plan.focus, elapsed, plan.moves.size, totalReps, results))
    }

    fun advance() {
        when {
            setIdx + 1 < move.sets -> { setIdx += 1; resting = true }
            moveIdx + 1 < plan.moves.size -> { moveIdx += 1; setIdx = 0; resting = true }
            else -> finish()
        }
    }

    fun completeSet(reps: Int, hit: Boolean) {
        setsDone[moveIdx] = setsDone[moveIdx] + 1
        if (hit) setsHit[moveIdx] = setsHit[moveIdx] + 1
        totalReps += reps
        advance()
    }

    fun skipMove() {
        if (moveIdx + 1 < plan.moves.size) { moveIdx += 1; setIdx = 0; resting = true } else finish()
    }

    fun swap(delta: Int) {
        val r = (ex.rung + delta).coerceIn(0, ExerciseLibrary.MAX_RUNG)
        exercises[moveIdx] = ExerciseLibrary.at(ex.pattern, r, quiet)
    }

    // Whole-session clock
    LaunchedEffect(paused) {
        while (!paused) { delay(1000); elapsed += 1 }
    }

    // Countdown for rest and timed exercises
    LaunchedEffect(moveIdx, setIdx, resting, paused, ex.id) {
        if (paused || !(resting || ex.timed)) return@LaunchedEffect
        while (timeLeft > 0) {
            delay(1000)
            timeLeft -= 1
            if (timeLeft in 1..3) beep()
        }
        beep(long = true)
        if (resting) resting = false else completeSet(reps = 0, hit = true)
    }

    BackHandler { confirmExit = true }

    Column(
        Modifier.fillMaxSize().background(C.Ink).padding(horizontal = 22.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Top bar
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { confirmExit = true },
                modifier = Modifier.size(44.dp).background(C.Dark2, RoundedCornerShape(12.dp)),
            ) { Icon(Icons.Filled.Close, contentDescription = "End workout", tint = C.Card) }
            Text(
                "Move ${moveIdx + 1} of ${plan.moves.size} · ${formatTime(elapsed)}",
                modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 14.sp, color = C.OnDarkMuted,
            )
            TextButton(onClick = { paused = !paused }) {
                Text(if (paused) "Resume" else "Pause", color = C.Lime, fontWeight = FontWeight.SemiBold)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            plan.moves.indices.forEach { i ->
                val color = when {
                    i < moveIdx -> C.Lime
                    i == moveIdx -> C.Lime.copy(alpha = 0.45f)
                    else -> C.Dark3
                }
                Box(Modifier.weight(1f).height(4.dp).background(color, RoundedCornerShape(2.dp)))
            }
        }

        if (resting) {
            RestView(
                timeLeft = timeLeft,
                total = move.restSec,
                next = ex,
                nextLabel = "Set ${setIdx + 1} of ${move.sets} · " + amountLabel(ex, target),
                onSkip = { timeLeft = 0; resting = false },
                onAdd = { timeLeft += 15 },
                paused = paused,
            )
        } else {
            // Demo area (placeholder: real app would show a looping video per exercise)
            Box(
                Modifier.fillMaxWidth().height(170.dp).background(C.Dark2, RoundedCornerShape(20.dp))
                    .border(1.dp, C.DarkLine, RoundedCornerShape(20.dp)).padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(ex.cue, color = C.OnDarkMuted, fontSize = 15.sp, textAlign = TextAlign.Center, lineHeight = 21.sp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(ex.name, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = C.Card)
                Text(
                    "Set ${setIdx + 1} of ${move.sets}" + (if (ex.perSide) " · each side" else "") +
                        (if (!ex.quiet) " · jumping" else ""),
                    fontSize = 14.sp, color = C.OnDarkMuted,
                )
            }

            if (ex.timed) {
                TimerRing(timeLeft = timeLeft, total = target, paused = paused)
            } else {
                Row(
                    Modifier.fillMaxWidth().background(C.Dark1, RoundedCornerShape(20.dp)).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CounterButton("−", "One fewer rep") { if (count > 0) count -= 1 }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$count", fontSize = 64.sp, fontWeight = FontWeight.Bold, color = C.Card, lineHeight = 64.sp)
                        Text("reps done · target $target", fontSize = 13.sp, color = C.OnDarkMuted)
                    }
                    CounterButton("+", "One more rep") { count += 1 }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val easier = if (ex.rung > 0) ExerciseLibrary.at(ex.pattern, ex.rung - 1, quiet) else null
                val harder = if (ex.rung < ExerciseLibrary.MAX_RUNG) ExerciseLibrary.at(ex.pattern, ex.rung + 1, quiet) else null
                OutlineDarkButton("Easier: ${easier?.name ?: "–"}", Modifier.weight(1f), enabled = easier != null) { swap(-1) }
                OutlineDarkButton("Harder: ${harder?.name ?: "–"}", Modifier.weight(1f), enabled = harder != null) { swap(1) }
            }

            Spacer(Modifier.weight(1f))
            val nextText = when {
                setIdx + 1 < move.sets -> "Next: rest ${move.restSec}s, then set ${setIdx + 2}"
                moveIdx + 1 < plan.moves.size -> "Next: ${exercises[moveIdx + 1].name}"
                else -> "Last set. Finish strong!"
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(nextText, fontSize = 14.sp, color = C.OnDarkMuted, modifier = Modifier.weight(1f))
                TextButton(onClick = { skipMove() }) { Text("Skip move", color = C.OnDarkMuted) }
            }
            if (ex.timed) {
                LimeButton("Done early") { completeSet(reps = 0, hit = false) }
            } else {
                LimeButton("Set done") { completeSet(reps = count, hit = count >= target) }
            }
        }
    }

    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = { Text("End workout?") },
            text = { Text("You can save what you've done so far, or quit without saving.") },
            confirmButton = {
                TextButton(onClick = { confirmExit = false; finish() }) { Text("Save & finish", color = C.Ink) }
            },
            dismissButton = {
                TextButton(onClick = { confirmExit = false; onExit() }) { Text("Quit", color = C.Muted) }
            },
        )
    }
}

private fun amountLabel(e: Exercise, target: Int) =
    (if (e.timed) "${target}s" else "$target reps") + if (e.perSide) " each side" else ""

@Composable
private fun RestView(timeLeft: Int, total: Int, next: Exercise, nextLabel: String, onSkip: () -> Unit, onAdd: () -> Unit, paused: Boolean) {
    Column(
        Modifier.fillMaxWidth().padding(top = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text("REST", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = C.Lime, letterSpacing = 1.sp)
        TimerRing(timeLeft = timeLeft, total = total, paused = paused)
        Text("Up next", fontSize = 13.sp, color = C.OnDarkMuted)
        Text(next.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = C.Card, textAlign = TextAlign.Center)
        Text(nextLabel, fontSize = 14.sp, color = C.OnDarkMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlineDarkButton("+15 s", Modifier.weight(1f), onClick = onAdd)
            OutlineDarkButton("Skip rest", Modifier.weight(1f), onClick = onSkip)
        }
    }
}

@Composable
private fun TimerRing(timeLeft: Int, total: Int, paused: Boolean) {
    val fraction by animateFloatAsState(
        targetValue = if (total > 0) timeLeft.toFloat() / total else 0f,
        label = "ring",
    )
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(Modifier.size(190.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 14.dp.toPx()
                val inset = stroke / 2
                val arcSize = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke)
                drawArc(C.Dark3, 0f, 360f, false, topLeft = Offset(inset, inset), size = arcSize, style = Stroke(stroke))
                drawArc(
                    C.Lime, -90f, 360f * fraction.coerceIn(0f, 1f), false,
                    topLeft = Offset(inset, inset), size = arcSize, style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$timeLeft", fontSize = 60.sp, fontWeight = FontWeight.Bold, color = C.Card)
                Text(if (paused) "paused" else "seconds", fontSize = 13.sp, color = C.OnDarkMuted)
            }
        }
    }
}

@Composable
private fun CounterButton(label: String, description: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(56.dp).semantics { contentDescription = description },
        shape = RoundedCornerShape(16.dp),
        color = C.Dark3,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, color = C.Card)
        }
    }
}

@Composable
private fun OutlineDarkButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(14.dp),
        color = C.Ink,
        border = BorderStroke(1.dp, C.DarkLine),
    ) {
        Box(Modifier.padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
            Text(
                text, fontSize = 13.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center,
                color = if (enabled) C.Card else C.DarkLine, maxLines = 2, lineHeight = 16.sp,
            )
        }
    }
}

@Composable
private fun LimeButton(text: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(16.dp),
        color = C.Lime,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = C.Ink)
        }
    }
}

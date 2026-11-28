package com.homexercise.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homexercise.app.data.Focus
import com.homexercise.app.data.Plan
import com.homexercise.app.data.Profile
import com.homexercise.app.data.Progress
import com.homexercise.app.data.Readiness
import com.homexercise.app.engine.PlanEngine
import com.homexercise.app.ui.CardBox
import com.homexercise.app.ui.SectionLabel
import com.homexercise.app.ui.SelectButton
import com.homexercise.app.ui.theme.C
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun TodayScreen(
    profile: Profile,
    progress: Progress,
    readiness: Readiness?,
    plan: Plan?,
    onReadiness: (Readiness) -> Unit,
    onTrainAnyway: () -> Unit,
    onStart: (Plan) -> Unit,
) {
    val today = LocalDate.now()
    val doneDates = progress.history.map { LocalDate.parse(it.date) }.toSet()
    val doneToday = today in doneDates
    val streak = PlanEngine.streak(progress.history, today)
    val split = PlanEngine.weekSplit(profile.sex)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(today.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()), fontSize = 14.sp, color = C.Muted)
                Text(
                    if (profile.name.isBlank()) "Ready?" else "Hi, ${profile.name}",
                    fontSize = 28.sp, fontWeight = FontWeight.Bold,
                )
            }
            Surface(shape = RoundedCornerShape(999.dp), color = C.Card, border = BorderStroke(1.dp, C.Line)) {
                Text(
                    if (streak == 1) "1 day streak" else "$streak day streak",
                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                )
            }
        }

        // Week strip
        val monday = today.with(DayOfWeek.MONDAY)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (0..6).forEach { i ->
                val d = monday.plusDays(i.toLong())
                val isToday = d == today
                val done = d in doneDates
                val rest = split[i] == Focus.REST
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        d.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                        fontSize = 12.sp,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        color = if (isToday) C.Ink else C.Muted,
                    )
                    val shape = RoundedCornerShape(10.dp)
                    val m = Modifier.size(34.dp)
                    when {
                        done -> Box(m.background(C.Ink, shape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Check, contentDescription = "Done", tint = C.Lime, modifier = Modifier.size(16.dp))
                        }
                        isToday -> Box(m.background(C.Lime, shape).border(2.dp, C.Ink, shape))
                        rest -> Box(m.background(C.Chip, shape), contentAlignment = Alignment.Center) {
                            Text("rest", fontSize = 10.sp, color = C.Label)
                        }
                        else -> Box(m.border(1.dp, C.Line, shape))
                    }
                }
            }
        }

        // Readiness check-in
        if (!doneToday) {
            CardBox {
                Text("How's your body today?", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(Readiness.FRESH, Readiness.OK, Readiness.TIRED).forEach { r ->
                        SelectButton(r.label, readiness == r, Modifier.weight(1f), fontSize = 14) { onReadiness(r) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(Readiness.SORE_LEGS, Readiness.SORE_UPPER).forEach { r ->
                        SelectButton(r.label, readiness == r, Modifier.weight(1f), fontSize = 14) { onReadiness(r) }
                    }
                }
            }
        }

        // Today's workout
        if (plan != null) {
            CardBox(dark = true) {
                when {
                    doneToday -> {
                        Text("DONE FOR TODAY", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = C.Lime, letterSpacing = 0.8.sp)
                        Text("Nice work. Recovery is where you get stronger.", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = C.Card)
                        TextButton(onClick = { onStart(plan) }) { Text("Do another session anyway", color = C.OnDarkMuted) }
                    }
                    plan.baseFocus == Focus.REST && plan.focus == Focus.REST -> {
                        Text("REST DAY", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = C.Lime, letterSpacing = 0.8.sp)
                        Text("Rest & mobility", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = C.Card)
                        Text("Optional: a gentle ${plan.estMinutes}-minute session to loosen up.", fontSize = 14.sp, color = C.OnDarkMuted)
                        StartButton("Start mobility") { onStart(plan) }
                        TextButton(onClick = onTrainAnyway) { Text("I feel great, so give me a full workout", color = C.OnDarkMuted) }
                    }
                    else -> {
                        if (plan.note != null) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, tint = C.Lime, modifier = Modifier.size(14.dp))
                                Text("ADJUSTED FOR YOU", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = C.Lime, letterSpacing = 0.8.sp)
                            }
                        }
                        Text(plan.focus.label, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = C.Card)
                        if (plan.note != null) Text(plan.note, fontSize = 14.sp, color = C.OnDarkMuted)
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("~${plan.estMinutes} min", fontSize = 14.sp, color = C.OnDarkMuted)
                            Text("${plan.moves.size} moves", fontSize = 14.sp, color = C.OnDarkMuted)
                            if (profile.quiet) Text("Quiet", fontSize = 14.sp, color = C.OnDarkMuted)
                        }
                        StartButton("Start workout") { onStart(plan) }
                    }
                }
            }

            if (!doneToday) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionLabel("Today's moves")
                    plan.moves.forEach { m ->
                        val amount = if (m.exercise.timed) "${m.target}s" else "${m.target}"
                        val side = if (m.exercise.perSide) " / side" else ""
                        Row(
                            Modifier.fillMaxWidth().background(C.Card, RoundedCornerShape(14.dp))
                                .border(1.dp, C.Line, RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Text(m.exercise.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text("${m.sets} × $amount$side", fontSize = 14.sp, color = C.Muted)
                        }
                    }
                }
            }
        }

        // Coming up
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel("Coming up")
            (1..2).forEach { i ->
                val d = today.plusDays(i.toLong())
                val f = PlanEngine.focusFor(d, profile.sex)
                Row(
                    Modifier.fillMaxWidth().background(C.Card, RoundedCornerShape(14.dp))
                        .border(1.dp, C.Line, RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Text(
                        "${d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())} · ${f.label}",
                        fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f),
                    )
                    Text(if (f == Focus.REST) "optional" else "${profile.minutes} min", fontSize = 14.sp, color = C.Muted)
                }
            }
        }
    }
}

@Composable
private fun StartButton(text: String, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(14.dp), color = C.Lime, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(vertical = 15.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = C.Ink)
            Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = C.Ink)
        }
    }
}

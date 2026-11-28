package com.homexercise.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homexercise.app.data.ExerciseLibrary
import com.homexercise.app.data.Focus
import com.homexercise.app.data.Pattern
import com.homexercise.app.data.Profile
import com.homexercise.app.data.Progress
import com.homexercise.app.engine.PlanEngine
import com.homexercise.app.ui.CardBox
import com.homexercise.app.ui.SectionLabel
import com.homexercise.app.ui.theme.C
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun ProgressScreen(profile: Profile, progress: Progress) {
    val today = LocalDate.now()
    val monday = today.with(DayOfWeek.MONDAY)
    val minutesByDay = (0..6).map { i ->
        val d = monday.plusDays(i.toLong()).toString()
        progress.history.filter { it.date == d }.sumOf { it.seconds } / 60
    }
    val weekTotal = minutesByDay.sum()
    val trainingDays = PlanEngine.weekSplit(profile.sex).count { it != Focus.REST }
    val weekTarget = trainingDays * profile.minutes
    val maxBar = maxOf(minutesByDay.maxOrNull() ?: 0, profile.minutes, 1)
    val last30 = progress.history.count { !LocalDate.parse(it.date).isBefore(today.minusDays(29)) }
    val streak = PlanEngine.streak(progress.history, today)
    val totalReps = progress.history.sumOf { it.reps }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Progress", fontSize = 28.sp, fontWeight = FontWeight.Bold)

        CardBox {
            Row(verticalAlignment = Alignment.Bottom) {
                Text("This week", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text("$weekTotal", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(" / $weekTarget min", fontSize = 14.sp, color = C.Muted)
            }
            Row(Modifier.fillMaxWidth().height(130.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                minutesByDay.forEachIndexed { i, m ->
                    val d = monday.plusDays(i.toLong())
                    Column(
                        Modifier.weight(1f).fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.Bottom),
                    ) {
                        if (m > 0) Text("$m", fontSize = 11.sp, color = C.Muted)
                        val h = if (m == 0) 4.dp else (96f * m / maxBar).coerceAtLeast(6f).dp
                        Box(
                            Modifier.fillMaxWidth().height(h).background(
                                when {
                                    m == 0 -> C.Chip
                                    d == today -> C.Lime
                                    else -> C.Ink
                                },
                                RoundedCornerShape(6.dp),
                            ),
                        )
                        Text(
                            d.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                            fontSize = 12.sp, color = C.Muted,
                        )
                    }
                }
            }
        }

        SectionLabel("Skill ladders")
        Pattern.entries.forEach { p ->
            val rung = progress.rungs[p] ?: 0
            val hits = progress.hits[p] ?: 0
            CardBox {
                Row {
                    Text(p.label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(ExerciseLibrary.ladders.getValue(p)[rung].name, fontSize = 14.sp, color = C.Muted)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (0..ExerciseLibrary.MAX_RUNG).forEach { k ->
                        Box(
                            Modifier.weight(1f).height(8.dp).background(
                                when {
                                    k < rung -> C.Ink
                                    k == rung -> C.Lime
                                    else -> C.Chip
                                },
                                RoundedCornerShape(4.dp),
                            ),
                        )
                    }
                }
                if (rung < ExerciseLibrary.MAX_RUNG) {
                    Text(
                        when (val left = PlanEngine.HITS_TO_LEVEL_UP - hits) {
                            PlanEngine.HITS_TO_LEVEL_UP -> "Hit all target sets in ${PlanEngine.HITS_TO_LEVEL_UP} sessions to level up"
                            1 -> "1 more strong session to level up"
                            else -> "$left more strong sessions to level up"
                        },
                        fontSize = 12.sp, color = C.Muted,
                    )
                } else {
                    Text("Top rung reached", fontSize = 12.sp, color = C.Muted)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CardBox(Modifier.weight(1f), dark = true) {
                Text("$last30", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = C.Lime)
                Text("sessions in 30 days", fontSize = 13.sp, color = C.OnDarkMuted)
            }
            CardBox(Modifier.weight(1f)) {
                Text("$streak", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("day streak", fontSize = 13.sp, color = C.Muted)
            }
        }
        CardBox {
            Text("$totalReps", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("total reps since you started", fontSize = 13.sp, color = C.Muted)
        }

        if (progress.history.isNotEmpty()) {
            SectionLabel("Recent sessions")
            val fmt = DateTimeFormatter.ofPattern("EEE d MMM", Locale.getDefault())
            val rpeLabels = listOf("Too easy", "Easy", "Just right", "Hard", "Too hard")
            progress.history.takeLast(6).reversed().forEach { h ->
                Row(
                    Modifier.fillMaxWidth().background(C.Card, RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(h.focus.label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(LocalDate.parse(h.date).format(fmt), fontSize = 12.sp, color = C.Muted)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${h.seconds / 60} min", fontSize = 14.sp)
                        Text(rpeLabels.getOrElse(h.rpe - 1) { "" }, fontSize = 12.sp, color = C.Muted)
                    }
                }
            }
        }
    }
}

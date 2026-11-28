package com.homexercise.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homexercise.app.data.SessionSummary
import com.homexercise.app.ui.BigButton
import com.homexercise.app.ui.CardBox
import com.homexercise.app.ui.SelectButton
import com.homexercise.app.ui.formatTime
import com.homexercise.app.ui.theme.C

@Composable
fun CompleteScreen(
    summary: SessionSummary,
    streak: Int,
    unlocks: List<String>?,
    onFeedback: (Int) -> Unit,
    onDone: () -> Unit,
) {
    var rpe by remember { mutableIntStateOf(0) }
    val saved = unlocks != null
    BackHandler { if (saved) onDone() }

    Column(
        Modifier.fillMaxSize().background(C.Ground).verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 36.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Box(Modifier.size(64.dp).background(C.Lime, RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = C.Ink, modifier = Modifier.size(32.dp))
        }
        Text(
            if (streak > 1) "Done. That's $streak days in a row." else "Done. Great start!",
            fontSize = 32.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Stat(formatTime(summary.seconds), "time", Modifier.weight(1f))
            Stat("${summary.moves}", "moves", Modifier.weight(1f))
            Stat("${summary.reps}", "reps", Modifier.weight(1f))
        }

        if (unlocks == null) {
            CardBox {
                Text("How hard was that?", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text("Your next session adapts to your answer.", fontSize = 13.sp, color = C.Muted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Too easy", "Easy", "Just right", "Hard", "Too hard").forEachIndexed { i, label ->
                        SelectButton(label, rpe == i + 1, Modifier.weight(1f), height = 56, fontSize = 12) { rpe = i + 1 }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            BigButton("Save & finish", enabled = rpe > 0) { onFeedback(rpe) }
        } else {
            if (unlocks.isNotEmpty()) {
                CardBox(dark = true) {
                    Text("NEXT RUNG UNLOCKED", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = C.Lime, letterSpacing = 0.8.sp)
                    unlocks.forEach { Text(it, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = C.Card) }
                    Text("Your next sessions use the new level.", fontSize = 14.sp, color = C.OnDarkMuted)
                }
            } else {
                CardBox {
                    Text("Saved", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Hit every target set in 3 sessions to move up a rung on a skill ladder. Rating it Easy speeds that up.",
                        fontSize = 14.sp, color = C.Muted,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            BigButton("Back to Today", onClick = onDone)
        }
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    CardBox(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(label, fontSize = 13.sp, color = C.Muted)
        }
    }
}

package com.homexercise.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homexercise.app.data.Goal
import com.homexercise.app.data.Profile
import com.homexercise.app.data.Sex
import com.homexercise.app.ui.BigButton
import com.homexercise.app.ui.CardBox
import com.homexercise.app.ui.SectionLabel
import com.homexercise.app.ui.SelectButton
import com.homexercise.app.ui.theme.C

@Composable
fun OnboardingScreen(
    existing: Profile?,
    onSave: (Profile) -> Unit,
    onBack: (() -> Unit)?,
    onResetProgress: () -> Unit,
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var sex by remember { mutableStateOf(existing?.sex ?: Sex.WOMEN) }
    var goal by remember { mutableStateOf(existing?.goal ?: Goal.LOSE_FAT) }
    var pushTest by remember { mutableIntStateOf(existing?.pushTest ?: 1) }
    var minutes by remember { mutableIntStateOf(existing?.minutes ?: 20) }
    var quiet by remember { mutableStateOf(existing?.quiet ?: true) }
    var confirmReset by remember { mutableStateOf(false) }

    if (onBack != null) BackHandler(onBack = onBack)

    Column(
        Modifier
            .fillMaxSize()
            .background(C.Ground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("homexercise", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (onBack != null) TextButton(onClick = onBack) { Text("Cancel", color = C.Ink) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                if (existing == null) "Let's build your plan" else "Your profile",
                fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp,
            )
            Text("No equipment. Just you and a 2×2 m patch of floor.", fontSize = 15.sp, color = C.Muted)
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(24) },
            label = { Text("Your first name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = C.Ink, unfocusedBorderColor = C.Line,
                focusedLabelColor = C.Ink, focusedContainerColor = C.Card, unfocusedContainerColor = C.Card,
            ),
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionLabel("Program for")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Sex.entries.forEach { s ->
                    SelectButton(s.label, sex == s, Modifier.weight(1f)) { sex = s }
                }
            }
            Text("Tunes the weekly split and exercise mix. Change anytime.", fontSize = 13.sp, color = C.Muted)
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionLabel("Main goal")
            Goal.entries.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { g -> SelectButton(g.label, goal == g, Modifier.weight(1f), height = 52) { goal = g } }
                }
            }
        }

        CardBox {
            Text("How many push-ups can you do?", fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("0", "1–5", "6–15", "16+").forEachIndexed { i, label ->
                    SelectButton(label, pushTest == i, Modifier.weight(1f), height = 44, fontSize = 14) { pushTest = i }
                }
            }
            Text("Knee push-ups count. We'll start you on the right rung.", fontSize = 13.sp, color = C.Muted)
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionLabel("Time per workout")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 20, 30).forEach { m ->
                    SelectButton("$m min", minutes == m, Modifier.weight(1f)) { minutes = m }
                }
            }
        }

        CardBox {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Quiet mode", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text("No jumping, so it won't disturb the neighbours.", fontSize = 13.sp, color = C.Muted)
                }
                Switch(
                    checked = quiet,
                    onCheckedChange = { quiet = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = C.Ink, checkedThumbColor = C.Lime),
                )
            }
        }

        Spacer(Modifier.height(4.dp))
        BigButton(if (existing == null) "Build my plan" else "Save changes") {
            onSave(Profile(name.trim(), sex, goal, pushTest, minutes, quiet))
        }
        if (existing != null) {
            TextButton(onClick = { confirmReset = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Reset progress from fitness check", color = C.Muted)
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset progress?") },
            text = { Text("Your skill-ladder levels go back to where your fitness check puts you. Your workout history stays.") },
            confirmButton = {
                TextButton(onClick = {
                    onSave(Profile(name.trim(), sex, goal, pushTest, minutes, quiet))
                    onResetProgress()
                    confirmReset = false
                }) { Text("Reset", color = C.Ink) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel", color = C.Muted) } },
        )
    }
}

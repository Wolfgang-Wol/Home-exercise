package com.homexercise.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homexercise.app.data.ExerciseLibrary
import com.homexercise.app.data.Pattern
import com.homexercise.app.data.Profile
import com.homexercise.app.data.Progress
import com.homexercise.app.ui.theme.C

@Composable
fun LibraryScreen(profile: Profile, progress: Progress) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf<Pattern?>(null) }
    var quietOnly by remember { mutableStateOf(profile.quiet) }
    var expanded by remember { mutableStateOf<String?>(null) }

    val list = ExerciseLibrary.all.filter { e ->
        (filter == null || e.pattern == filter) &&
            (!quietOnly || e.quiet) &&
            (query.isBlank() || e.name.contains(query.trim(), ignoreCase = true))
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                Text("Library", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search ${ExerciseLibrary.all.size} moves") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = C.Muted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = C.Ink, unfocusedBorderColor = C.Line,
                        focusedContainerColor = C.Card, unfocusedContainerColor = C.Card,
                    ),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { Pill("All", filter == null) { filter = null } }
                    items(Pattern.entries) { p -> Pill(p.label, filter == p) { filter = if (filter == p) null else p } }
                    item { Pill("Quiet only", quietOnly, accent = true) { quietOnly = !quietOnly } }
                }
            }
        }
        items(list, key = { it.id }) { e ->
            val myRung = progress.rungs[e.pattern] ?: 0
            val isMine = e.rung == myRung
            val open = expanded == e.id
            Surface(
                onClick = { expanded = if (open) null else e.id },
                shape = RoundedCornerShape(16.dp),
                color = C.Card,
                border = BorderStroke(if (isMine) 2.dp else 1.dp, if (isMine) C.Ink else C.Line),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(e.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            val tags = buildList {
                                add(e.pattern.label)
                                add(if (e.timed) "timed" else "reps")
                                if (e.perSide) add("each side")
                                if (!e.quiet) add("jumping")
                            }
                            Text(tags.joinToString(" · "), fontSize = 13.sp, color = C.Muted)
                        }
                        Text(
                            if (isMine) "Your level" else "Rung ${e.rung + 1}/5",
                            fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .background(if (isMine) C.Lime else C.Ground, RoundedCornerShape(999.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    if (open) Text(e.cue, fontSize = 14.sp, color = C.Label, lineHeight = 20.sp)
                }
            }
        }
        if (list.isEmpty()) item { Text("No moves match.", color = C.Muted, modifier = Modifier.padding(top = 16.dp)) }
    }
}

@Composable
private fun Pill(text: String, selected: Boolean, accent: Boolean = false, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = when {
            selected && accent -> C.Lime
            selected -> C.Ink
            else -> C.Card
        },
        border = when {
            selected && accent -> BorderStroke(2.dp, C.Ink)
            selected -> null
            else -> BorderStroke(1.dp, C.Line)
        },
    ) {
        Text(
            text,
            Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected && !accent) C.Card else C.Ink,
        )
    }
}

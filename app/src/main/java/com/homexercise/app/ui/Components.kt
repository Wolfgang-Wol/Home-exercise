package com.homexercise.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homexercise.app.ui.theme.C

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        modifier = modifier,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = C.Label,
        letterSpacing = 0.8.sp,
    )
}

/** Selectable chip/button: lime + ink border when selected. */
@Composable
fun SelectButton(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    height: Int = 48,
    fontSize: Int = 15,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(height.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) C.Lime else C.Card,
        border = if (selected) BorderStroke(2.dp, C.Ink) else BorderStroke(1.dp, C.Line),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text,
                fontSize = fontSize.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = C.Ink,
            )
        }
    }
}

@Composable
fun BigButton(
    text: String,
    modifier: Modifier = Modifier,
    container: Color = C.Ink,
    content: Color = Color.White,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(16.dp),
        color = if (enabled) container else C.Chip,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (enabled) content else C.Muted)
        }
    }
}

@Composable
fun CardBox(
    modifier: Modifier = Modifier,
    dark: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = if (dark) C.Ink else C.Card,
        border = if (dark) null else BorderStroke(1.dp, C.Line),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

enum class Tab { TODAY, LIBRARY, PROGRESS, PROFILE }

@Composable
fun BottomBar(current: Tab, onSelect: (Tab) -> Unit) {
    NavigationBar(containerColor = C.Card, tonalElevation = 0.dp) {
        val colors = NavigationBarItemDefaults.colors(
            selectedIconColor = C.Ink,
            selectedTextColor = C.Ink,
            indicatorColor = C.Lime,
            unselectedIconColor = C.Muted,
            unselectedTextColor = C.Muted,
        )
        listOf(
            Triple(Tab.TODAY, "Today", Icons.Filled.Home),
            Triple(Tab.LIBRARY, "Library", Icons.Filled.List),
            Triple(Tab.PROGRESS, "Progress", Icons.Filled.Star),
            Triple(Tab.PROFILE, "Profile", Icons.Filled.Person),
        ).forEach { (tab, label, icon) ->
            NavigationBarItem(
                selected = tab == current,
                onClick = { onSelect(tab) },
                icon = { Icon(icon, contentDescription = null) },
                label = { Text(label, fontSize = 12.sp) },
                colors = colors,
            )
        }
    }
}

fun formatTime(totalSec: Int): String = "%d:%02d".format(totalSec / 60, totalSec % 60)

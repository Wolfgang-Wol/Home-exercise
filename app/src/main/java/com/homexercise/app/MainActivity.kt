package com.homexercise.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.homexercise.app.engine.PlanEngine
import com.homexercise.app.ui.AppViewModel
import com.homexercise.app.ui.BottomBar
import com.homexercise.app.ui.Screen
import com.homexercise.app.ui.Tab
import com.homexercise.app.ui.screens.CompleteScreen
import com.homexercise.app.ui.screens.LibraryScreen
import com.homexercise.app.ui.screens.OnboardingScreen
import com.homexercise.app.ui.screens.PlayerScreen
import com.homexercise.app.ui.screens.ProgressScreen
import com.homexercise.app.ui.screens.TodayScreen
import com.homexercise.app.ui.theme.C
import com.homexercise.app.ui.theme.HomexerciseTheme
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HomexerciseTheme { HomexerciseApp() } }
    }
}

@Composable
fun HomexerciseApp(vm: AppViewModel = viewModel()) {
    val screen = vm.screen
    val tab = when (screen) {
        Screen.LIBRARY -> Tab.LIBRARY
        Screen.PROGRESS -> Tab.PROGRESS
        else -> Tab.TODAY
    }

    when (screen) {
        Screen.ONBOARDING -> OnboardingScreen(
            existing = vm.profile,
            onSave = vm::saveProfile,
            onBack = if (vm.profile != null) ({ vm.go(Screen.TODAY) }) else null,
            onResetProgress = vm::resetProgress,
        )

        Screen.PLAYER -> {
            val plan = vm.activePlan
            if (plan == null) LaunchedEffect(Unit) { vm.go(Screen.TODAY) }
            else PlayerScreen(plan = plan, onExit = vm::exitWorkout, onFinish = vm::finishWorkout)
        }

        Screen.COMPLETE -> {
            val s = vm.summary
            if (s == null) LaunchedEffect(Unit) { vm.go(Screen.TODAY) }
            else CompleteScreen(
                summary = s,
                streak = run {
                    // Streak including today's session, whether or not it has been saved yet
                    val today = LocalDate.now()
                    val hist = vm.progress.history
                    val base = PlanEngine.streak(hist, today)
                    if (hist.any { it.date == today.toString() }) base else base + 1
                },
                unlocks = vm.unlocks,
                onFeedback = vm::submitFeedback,
                onDone = { vm.go(Screen.TODAY) },
            )
        }

        else -> {
            if (screen != Screen.TODAY) BackHandler { vm.go(Screen.TODAY) }
            Scaffold(
                containerColor = C.Ground,
                bottomBar = {
                    BottomBar(tab) { t ->
                        when (t) {
                            Tab.TODAY -> vm.go(Screen.TODAY)
                            Tab.LIBRARY -> vm.go(Screen.LIBRARY)
                            Tab.PROGRESS -> vm.go(Screen.PROGRESS)
                            Tab.PROFILE -> vm.editProfile()
                        }
                    }
                },
            ) { pad ->
                Box(Modifier.fillMaxSize().background(C.Ground).padding(pad)) {
                    val profile = vm.profile
                    when {
                        profile == null -> Unit
                        screen == Screen.LIBRARY -> LibraryScreen(profile = profile, progress = vm.progress)
                        screen == Screen.PROGRESS -> ProgressScreen(profile = profile, progress = vm.progress)
                        else -> TodayScreen(
                            profile = profile,
                            progress = vm.progress,
                            readiness = vm.readiness,
                            plan = vm.todayPlan(),
                            onReadiness = vm::updateReadiness,
                            onTrainAnyway = vm::trainAnyway,
                            onStart = vm::start,
                        )
                    }
                }
            }
        }
    }
}

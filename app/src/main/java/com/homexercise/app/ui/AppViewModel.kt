package com.homexercise.app.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.homexercise.app.data.Plan
import com.homexercise.app.data.Profile
import com.homexercise.app.data.Progress
import com.homexercise.app.data.Readiness
import com.homexercise.app.data.SessionSummary
import com.homexercise.app.data.Store
import com.homexercise.app.engine.PlanEngine
import java.time.LocalDate

enum class Screen { ONBOARDING, TODAY, PLAYER, COMPLETE, LIBRARY, PROGRESS }

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = Store(app)

    var profile by mutableStateOf(store.loadProfile()); private set
    var progress by mutableStateOf(store.loadProgress()); private set
    var readiness by mutableStateOf(store.loadReadiness(LocalDate.now())); private set
    var forceTrain by mutableStateOf(false); private set
    var screen by mutableStateOf(if (profile == null) Screen.ONBOARDING else Screen.TODAY); private set
    var activePlan by mutableStateOf<Plan?>(null); private set
    var summary by mutableStateOf<SessionSummary?>(null); private set
    /** null until feedback is submitted; then the list of rungs unlocked (may be empty). */
    var unlocks by mutableStateOf<List<String>?>(null); private set

    fun todayPlan(): Plan? = profile?.let {
        PlanEngine.build(it, progress, readiness, LocalDate.now(), forceTrain)
    }

    fun saveProfile(p: Profile) {
        val firstTime = profile == null
        profile = p
        store.saveProfile(p)
        if (firstTime) {
            progress = PlanEngine.initialProgress(p)
            store.saveProgress(progress)
        }
        screen = Screen.TODAY
    }

    fun resetProgress() {
        val p = profile ?: return
        progress = PlanEngine.initialProgress(p).copy(history = progress.history)
        store.saveProgress(progress)
    }

        fun updateReadiness(r: Readiness) {
        readiness = r
        store.saveReadiness(LocalDate.now(), r)
    }

    fun trainAnyway() { forceTrain = true }

    fun start(plan: Plan) {
        activePlan = plan
        screen = Screen.PLAYER
    }

    fun exitWorkout() {
        activePlan = null
        screen = Screen.TODAY
    }

    fun finishWorkout(s: SessionSummary) {
        summary = s
        unlocks = null
        screen = Screen.COMPLETE
    }

    fun submitFeedback(rpe: Int) {
        val s = summary ?: return
        val (next, messages) = PlanEngine.applyResult(progress, s, rpe, LocalDate.now())
        progress = next
        store.saveProgress(next)
        unlocks = messages
        activePlan = null
        forceTrain = false
    }

    fun go(s: Screen) { screen = s }

    fun editProfile() { screen = Screen.ONBOARDING }
}

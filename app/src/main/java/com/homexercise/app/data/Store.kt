package com.homexercise.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/** All data stays on the device (SharedPreferences + org.json, no extra libraries). */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("homexercise", Context.MODE_PRIVATE)

    fun loadProfile(): Profile? {
        val s = prefs.getString("profile", null) ?: return null
        return runCatching {
            val o = JSONObject(s)
            Profile(
                name = o.optString("name"),
                sex = Sex.valueOf(o.getString("sex")),
                goal = Goal.valueOf(o.getString("goal")),
                pushTest = o.getInt("pushTest"),
                minutes = o.getInt("minutes"),
                quiet = o.getBoolean("quiet"),
            )
        }.getOrNull()
    }

    fun saveProfile(p: Profile) {
        val o = JSONObject()
            .put("name", p.name)
            .put("sex", p.sex.name)
            .put("goal", p.goal.name)
            .put("pushTest", p.pushTest)
            .put("minutes", p.minutes)
            .put("quiet", p.quiet)
        prefs.edit().putString("profile", o.toString()).apply()
    }

    fun loadProgress(): Progress {
        val s = prefs.getString("progress", null) ?: return emptyProgress()
        return runCatching {
            val o = JSONObject(s)
            val rungsO = o.getJSONObject("rungs")
            val hitsO = o.getJSONObject("hits")
            val hist = o.getJSONArray("history")
            Progress(
                rungs = Pattern.entries.associateWith { rungsO.optInt(it.name, 0) },
                hits = Pattern.entries.associateWith { hitsO.optInt(it.name, 0) },
                difficulty = o.optInt("difficulty", 0),
                history = (0 until hist.length()).map { i ->
                    val h = hist.getJSONObject(i)
                    SessionRecord(
                        date = h.getString("date"),
                        focus = Focus.valueOf(h.getString("focus")),
                        seconds = h.getInt("seconds"),
                        reps = h.getInt("reps"),
                        rpe = h.getInt("rpe"),
                    )
                },
            )
        }.getOrElse { emptyProgress() }
    }

    fun saveProgress(p: Progress) {
        val rungs = JSONObject()
        p.rungs.forEach { (k, v) -> rungs.put(k.name, v) }
        val hits = JSONObject()
        p.hits.forEach { (k, v) -> hits.put(k.name, v) }
        val hist = JSONArray()
        p.history.forEach { h ->
            hist.put(
                JSONObject()
                    .put("date", h.date)
                    .put("focus", h.focus.name)
                    .put("seconds", h.seconds)
                    .put("reps", h.reps)
                    .put("rpe", h.rpe)
            )
        }
        val o = JSONObject()
            .put("rungs", rungs)
            .put("hits", hits)
            .put("difficulty", p.difficulty)
            .put("history", hist)
        prefs.edit().putString("progress", o.toString()).apply()
    }

    /** Readiness is only valid for the day it was given. */
    fun loadReadiness(today: LocalDate): Readiness? {
        if (prefs.getString("readinessDate", null) != today.toString()) return null
        return prefs.getString("readiness", null)?.let { runCatching { Readiness.valueOf(it) }.getOrNull() }
    }

    fun saveReadiness(today: LocalDate, r: Readiness) {
        prefs.edit().putString("readinessDate", today.toString()).putString("readiness", r.name).apply()
    }

    private fun emptyProgress() = Progress(
        rungs = Pattern.entries.associateWith { 0 },
        hits = Pattern.entries.associateWith { 0 },
        difficulty = 0,
        history = emptyList(),
    )
}

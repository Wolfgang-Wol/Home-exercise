# Homexercise: no-equipment home workouts (Android prototype)

Kotlin + Jetpack Compose. Works offline, needs no account, and keeps all data on the phone.

## Run it
1. Install **Android Studio** (Koala 2024.1 or newer).
2. Use **File → Open** to open this `homexercise` folder, and let Gradle sync (it downloads dependencies the first time).
3. Plug in an Android phone (Android 8.0 or newer, with USB debugging on) or start an emulator, then press **Run ▶**.

To build from the command line instead, run `./gradlew assembleDebug`. The APK is written to `app/build/outputs/apk/debug/`.

## Get an installable APK
**Option A: Android Studio (on your computer)**
Choose **Build → Build App Bundle(s) / APK(s) → Build APK(s)**, then click **locate** in the pop-up. The file is `app/build/outputs/apk/debug/app-debug.apk`.

**Option B: GitHub (no Android setup needed)**
1. Create a new GitHub repository and upload this whole folder, including the hidden `.github` folder.
2. Open the repository's **Actions** tab. The **Build APK** workflow runs on its own, which takes about 5 minutes.
3. Open the finished run and download **Homexercise-apk** under *Artifacts*. Unzip it to get `Homexercise.apk`.

**Installing on a phone:** copy the APK to the phone and open it. Android will ask you to allow "Install unknown apps" for your file manager or browser. This is a debug build, which is fine for testing. Publishing to Google Play needs a signed release build (Build → Generate Signed App Bundle).

## What's in the prototype
| Screen | What works |
|---|---|
| Onboarding | Name, **Women / Men** program, goal, push-up fitness check, 10/20/30 min, Quiet mode |
| Today | Week strip, streak, daily body check-in (fresh / OK / tired / sore legs / sore upper), adapted plan with a reason shown, today's moves, coming-up days, rest-day mobility or "train anyway" |
| Workout player | Rep counter or timer ring, rest timer (+15 s / skip), beeps, Easier/Harder swap on the spot, skip move, pause, keeps the screen on, save or quit on exit |
| Session complete | Time, moves and reps, "How hard was that?" feedback, rung-unlock announcements |
| Library | 40 moves (35 quiet plus 5 jumping cardio variants), search, filter by pattern, "Quiet only", your current level highlighted, tap to show form cues |
| Progress | Minutes this week against target, 7 skill ladders with progress to the next level, 30-day sessions, streak, total reps, recent sessions |

## How the adaptive coach works (`engine/PlanEngine.kt`)
- **Program**: the women's split leans toward legs and glutes, and the men's split leans toward upper body. Both include full-body and core/cardio days plus 2 rest days.
- **Skill ladders**: each movement pattern (push-up, squat, lunge, glute, core, back, cardio) has 5 rungs, for example wall → incline → knee → full → diamond push-up. The fitness check sets the starting rungs.
- **Daily check-in**: sore legs swaps the session to upper body and sore upper swaps it to legs. Tired takes away one set and lowers the reps. Fresh adds a little.
- **Missed days**: after 4 or more days off, the next session is eased in.
- **Feedback**: "Too easy" raises reps and hold times, and "Too hard" lowers them.
- **Level up**: hitting every target set in 3 sessions moves you up a rung ("Easy" counts double, while "Hard" or choosing Easier resets the count). Beating the Harder swap moves you up immediately.
- **Quiet mode** swaps every jumping move for a quiet one of the same level.

## Code map
```
app/src/main/java/com/homexercise/app/
  MainActivity.kt          navigation + bottom bar
  data/Model.kt            data types
  data/ExerciseLibrary.kt  all exercises, ladders, cues
  data/Store.kt            on-device storage (SharedPreferences + JSON)
  engine/PlanEngine.kt     adaptive plan + progression rules
  ui/AppViewModel.kt       app state
  ui/screens/*.kt          one file per screen
```

## Next steps toward a real product
- Looping demo videos or animations for each exercise. The player currently shows a text cue in the demo area.
- Reminders (WorkManager notification), Health Connect sync, and a home-screen widget.
- Camera rep counting and form checks with ML Kit Pose Detection, running on the device.
- Room database instead of SharedPreferences once history grows.
- Swahili and other languages (move strings into `strings.xml`).

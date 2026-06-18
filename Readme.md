# Endless Car — HW2

An endless lane‑runner for Android. You drive a car down a five‑lane road, dodge
obstacles, grab coins, and rack up distance. The game can be played with on‑screen
buttons (slow or fast) or by **tilting the phone**, and every high score is stored
locally together with the **map location** where it was achieved.

This is the HW2 evolution of the HW1 project. The original no‑Canvas, view‑matrix
approach was kept and extended; all new code follows the same conventions.

---

## Table of contents
1. [Feature overview](#feature-overview)
2. [Architecture](#architecture)
3. [How the Canvas was replaced (view‑matrix rendering)](#how-the-canvas-was-replaced)
4. [Game loop & scoring](#game-loop--scoring)
5. [Input modes — buttons & sensors](#input-modes)
6. [Screen flow & fragments](#screen-flow--fragments)
7. [Maps integration](#maps-integration)
8. [Local persistence & location capture](#local-persistence--location-capture)
9. [Code‑quality rules followed](#code-quality-rules)
10. [Project structure](#project-structure)
11. [Build & run](#build--run)

---

## Feature overview

| Area | HW1 | HW2 |
|------|-----|-----|
| Road | 3 lanes, 5 rows | **5 lanes, 8 rows** (wider + longer) |
| Collectibles | obstacles only | obstacles **+ coins** |
| Score | lives only | **odometer (distance) + coins + final high score** |
| Audio | vibration | vibration **+ crash & coin sounds (SoundPool)** |
| Input | buttons | **buttons (slow/fast) + accelerometer tilt** |
| Speed control | fixed | **pitch‑controlled speed (bonus)** |
| Screens | 1 activity | **Menu, Game, High Scores (2 fragments + Map)** |
| Storage | none | **SharedPreferences top‑10 with GPS location** |
| Icon | default | **custom car‑on‑road launcher icon** |

---

## Architecture

The project is split into focused layers so that UI, orchestration, and game rules
never bleed into each other (clean‑architecture requirement):

```
com.example.hw1
├── MenuActivity          entry point / mode selection
├── MainActivity          game orchestration + rendering only
├── HighScoreActivity     hosts the two fragments, routes the callback
├── model
│   ├── GameMode          BUTTONS_SLOW / BUTTONS_FAST / SENSORS
│   ├── CellType          EMPTY / OBSTACLE / COIN
│   └── ScoreRecord       name, score, timestamp, lat, lng
├── game
│   ├── GameEngine        headless game state & rules (no Android Views)
│   ├── TickResult        outcome of one tick (NONE/COIN/CRASH/GAME_OVER)
│   ├── SoundManager      SoundPool wrapper for crash & coin SFX
│   └── TiltController    accelerometer → steering + pitch signal
├── data
│   └── ScoreRepository   SharedPreferences (JSON) top‑10 persistence
├── adapters
│   └── ScoresAdapter     RecyclerView adapter for the score list
└── fragments
    ├── ScoresListFragment  Fragment A — top‑10 RecyclerView
    └── MapFragment         Fragment B — Google Map
```

The key separation is **`GameEngine`**: it owns the lane/row grid, lives, distance,
coins, and all scoring rules, and it has **no dependency on Android Views**. `MainActivity`
only reads engine state and paints it onto the view matrix — it never decides game
outcomes itself. This keeps the rules unit‑testable and the Activity thin.

---

## How the Canvas was replaced

There is **no `Canvas` and no pixel/X‑Y drawing anywhere**. The road is a grid of
ordinary `ImageView`s whose **visibility** is toggled — exactly the HW1 technique,
generalised for five lanes and two element types.

* `activity_main.xml` is a horizontal `LinearLayout` of **5 weighted lane columns**.
* Each lane is a vertical `LinearLayout` with **8 cell `ImageView`s** (`main_IMG_cell_<lane>_<row>`)
  plus a car `ImageView` at the bottom (`main_IMG_car<lane>`). Weights make every cell
  an equal slice of the lane, so the grid scales to any screen with no coordinates.
* The logical world lives in `GameEngine.grid[lane][row]` as `CellType` values.
  Each tick the engine **shifts every cell down one row** (`grid[row] = grid[row-1]`),
  clears the top row, and spawns a new item at the top of a random lane.
* `MainActivity.renderGrid()` mirrors that grid onto the views: `EMPTY → INVISIBLE`,
  `OBSTACLE → stone drawable + VISIBLE`, `COIN → coin drawable + VISIBLE`.
* Lateral movement just flips which lane's car `ImageView` is visible.

So obstacle/coin "motion" is a downward visibility shift across a fixed matrix, and
steering is a visibility swap between adjacent car views — never a Canvas redraw.

---

## Game loop & scoring

* A single `Handler(Looper.getMainLooper())` drives the loop via `postDelayed`. The
  delay (`gameSpeed`) is the tick interval and differs per mode.
* Each tick: `engine.tick()` resolves the car's cell, shifts the grid, spawns, and
  advances the odometer. It returns a `TickResult` the Activity reacts to:
  * `COIN_COLLECTED` → coin sound, coin counter +1.
  * `CRASH` → crash sound, vibration, one heart removed.
  * `GAME_OVER` → loop stops, end‑game flow begins.
* **Odometer / distance** increments by `distance_per_tick` every tick and is shown
  live in the HUD (`main_LBL_distance`).
* **Coins** are shown in the HUD (`main_LBL_coins`) and each coin is worth
  `coin_score_value` points.
* **Final score** = `distance + coins × coin_score_value`. This single value is what
  the high‑score table stores and ranks.

---

## Input modes

Selected from the menu and passed to `MainActivity` via an `Intent` extra (`GameMode`):

* **Buttons — Slow / Fast.** Two FABs steer left/right. The only difference between
  the sub‑modes is the loop interval (`game_speed_slow_ms` vs `game_speed_fast_ms`).
* **Sensors.** The FABs are hidden and `TiltController` registers a
  `SensorEventListener` on `TYPE_ACCELEROMETER`:
  * **Roll (X axis)** steers: a right‑side‑down tilt past `TILT_MOVE_THRESHOLD` moves
    the car right, a left tilt moves it left. A debounce flag (reset near centre via
    `TILT_RESET_THRESHOLD`) guarantees one lane per tilt instead of a rapid slide.
  * **Pitch (Y axis) — BONUS speed control.** The raw pitch is mapped linearly to the
    tick interval between `sensor_min_speed_ms` (tilt forward → faster) and
    `sensor_max_speed_ms` (tilt back → slower), so the player throttles the game in
    real time by leaning the phone.

All thresholds are named constants; all intervals are `integers.xml` resources.

---

## Screen flow & fragments

```
MenuActivity ──(GameMode extra)──▶ MainActivity ──(finish)──▶ MenuActivity
     │
     └──────────────────────────▶ HighScoreActivity
                                        ├── ScoresListFragment (Fragment A)
                                        └── MapFragment        (Fragment B)
```

`HighScoreActivity` hosts **two separate fragments** declared in
`activity_high_score.xml` via `FragmentContainerView`.

**Inter‑fragment communication (callback):**
1. `ScoresListFragment` defines `OnScoreSelectedListener`. In `onAttach` it captures
   the host activity as the listener.
2. Tapping a row fires `listener.onScoreSelected(record)`.
3. `HighScoreActivity` implements the interface and forwards the record to
   `MapFragment.focusLocation(record)`, which **centres the camera and drops a marker**
   on that score's coordinates. If the map is not ready yet, the request is queued and
   applied in `onMapReady`.

---

## Maps integration

Fragment B embeds a Google `SupportMapFragment` (`fragment_map.xml`). When a score is
selected, the map clears, adds a titled `Marker` at the saved `LatLng`, and animates
the camera with `CameraUpdateFactory.newLatLngZoom`.

> **API key required for the map tiles.** The list works without one; the map needs a
> *Maps SDK for Android* key. Open
> [`app/src/main/res/values/google_maps_api.xml`](app/src/main/res/values/google_maps_api.xml)
> and replace `YOUR_MAPS_API_KEY_HERE` with your key (from the
> [Google Cloud Console](https://console.cloud.google.com/) → APIs & Services →
> Credentials). The key is wired into the manifest as
> `com.google.android.geo.API_KEY`.

---

## Local persistence & location capture

* **`ScoreRepository`** stores the **top 10** scores in `SharedPreferences` as a JSON
  array (via `org.json`). Each `ScoreRecord` holds **name, score, timestamp, latitude
  and longitude**. The list is always kept sorted (desc) and trimmed to ten.
* When a game ends with a qualifying score, the player is prompted for a name, then
  **`FusedLocationProviderClient.lastLocation`** fetches the current position.
* **Runtime location permission** is requested cleanly with the AndroidX
  `ActivityResultContracts.RequestMultiplePermissions` API. If permission is denied or
  no fix is available, the score is still saved (without coordinates) and flagged as
  *location unavailable* in the list.

---

## Code‑quality rules

* **No Canvas** — only standard Views and view hierarchies (see above).
* **Zero magic numbers** — every meaningful literal is a named constant:
  game‑design values live in `res/values/integers.xml`
  (lanes, rows, lives, speeds, spawn percentages, scoring, max scores); code‑level
  values are `companion object` / `const val` constants (sensor thresholds, pitch
  limits, zoom level, vibration length, JSON keys, etc.).
* **Minimal, English‑only comments** — comments appear only where logic is non‑obvious
  (e.g. the tilt sign convention, the headless engine's purpose).
* **Clean architecture** — layout XML, activity orchestration, and game logic are in
  separate classes/packages, with the headless `GameEngine` at the core.

---

## Project structure

```
app/src/main/
├── java/com/example/hw1/         Kotlin sources (see Architecture)
├── res/
│   ├── layout/                   activity_menu, activity_main, activity_high_score,
│   │                             fragment_scores_list, fragment_map, item_score
│   ├── drawable/                 car, stone, coin, heart, launcher vectors
│   ├── raw/                      crash.wav, coin.wav (SoundPool assets)
│   ├── values/                   integers, dimens, strings, colors, themes,
│   │                             google_maps_api
│   └── mipmap-*/                 launcher icon (custom adaptive car‑on‑road)
└── AndroidManifest.xml
```

---

## Build & run

1. Open the project in Android Studio (AGP 9.x / Gradle 9.x, min SDK 26).
2. (Optional, for the map) add your Maps API key in `values/google_maps_api.xml`.
3. Run on a device or emulator. Sensor mode and GPS are best tested on a **physical
   device**; the emulator can simulate both via Extended Controls.

From the menu choose a mode, drive, and your best runs appear under **High Scores** —
tap any row to see where it happened on the map.

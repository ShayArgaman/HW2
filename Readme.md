# Endless Car 🚗

An endless lane-runner game for Android. Drive down a five-lane road, dodge obstacles,
grab coins, and chase the highest score — using either on-screen buttons or by **tilting
your phone**. Every high score is saved with the location where you earned it and shown
on a map.

Built in Kotlin as the HW2 evolution of the HW1 car game.

## What the app does

- **Five-lane road** with obstacles and collectible **coins** falling toward you.
- Hit an **obstacle** → lose a life (crash sound + vibration). Grab a **coin** → earn points (coin sound).
- A live **odometer** and **coin counter** track your run; your final score is distance + coins.
- **Three ways to play**, chosen from the main menu:
  - **Buttons – Slow** and **Buttons – Fast** (two speeds, on-screen arrows)
  - **Sensors** – tilt left/right to steer, and tilt **forward/back to control the speed** (bonus)
- **High Scores screen** showing your **top 10** runs, each with a name, date, and location.
- Tap any score to see **exactly where on the map** it was achieved.

## Screens

1. **Menu** – the entry point; pick a game mode or open the high scores.
2. **Game** – the road, your car, lives, and the live distance/coin counters.
3. **High Scores** – two parts on one screen: a scrollable **top-10 list** and a **Google Map**.
   Selecting a score recenters the map and drops a marker on its location.

## How we built it

- **No Canvas / no pixel drawing.** The road is a grid of regular `ImageView`s; cars,
  obstacles, and coins "move" purely by switching view visibility — exactly the HW1 approach,
  expanded to 5 lanes and a longer road.
- **Sensors:** an accelerometer listener turns left/right tilt into steering and forward/back
  tilt into game speed.
- **Sound:** crash and coin effects play through `SoundPool`.
- **High scores:** the screen is built from **two fragments** (a `RecyclerView` list and a Google
  Map) that talk to each other through a callback.
- **Saving scores:** the top 10 are stored locally with `SharedPreferences`, and each score's GPS
  location is captured with `FusedLocationProviderClient` (with runtime permission handling).

## Running it

1. Open the project in Android Studio and let Gradle sync.
2. *(For the map only)* paste a **Maps SDK for Android** API key into
   `app/src/main/res/values/google_maps_api.xml`. The high-score list works without one.
3. Run on a device or emulator. Sensor mode and GPS work best on a **real device**.

# Endless Car 🚗

An endless lane-runner game for Android featuring a dynamic 5-lane road, interactive obstacle dodging, and advanced score tracking based on real-world location logging. This application represents the complete implementation of Homework 2.

## Features

- **5-Lane Road Layout:** Expanded driving environment featuring an asphalt design with explicit lane dividers.
- **Dynamic Entities:** Randomly spawning obstacles (reduce player lives) and collectible coins (increase overall score).
- **Real-Time HUD Elements:** Integrated indicators tracking distance traveled (odometer), collected coins, and a visual hearts display for tracking remaining lives.
- **Audio & Haptic Feedback:** Distinct sound effects playing instantly upon coin collection or crashes, paired with immediate device vibration during collisions.
- **Three Selectable Game Modes:**
  - **Buttons – Slow Mode:** Manual steering via on-screen arrows with a relaxed game loop speed.
  - **Buttons – Fast Mode:** Manual steering with an accelerated, high-speed game loop.
  - **Sensor Mode:** Hands-free steering using the device's accelerometer (tilt left/right to steer), including dynamic acceleration/deceleration by tilting the device forward and backward.

## Application Screens

### 1. Main Menu
The entry point of the application. It allows players to seamlessly choose between the three available control modes (Buttons Slow, Buttons Fast, or Sensors) or navigate directly to the global leaderboard.

### 2. Game Screen
The primary gameplay arena containing the 5-lane highway, active scrolling elements (obstacles/coins), the controllable vehicle, and the live heads-up display (HUD).

### 3. High Scores Dashboard
A unified, split-screen layout presenting high-score achievements through two interconnected views:
- **Top 10 Leaderboard:** A scrollable list tracking the top 10 highest scores recorded since the app was installed, showing the player's name, score, and timestamp.
- **Geographic Location Map:** An interactive embedded map. Selecting any high score from the leaderboard instantly focuses the map view onto the exact geographic coordinates where that specific run was completed.

## Setup & Execution

1. Open the project in Android Studio and perform a standard Gradle sync.
2. Provide a valid Google Maps API key in the `Maps_api.xml` file to enable full map rendering.
3. Run the application on an Android device or emulator. *Note: Sensor mode and GPS tracking features are best experienced on a physical device.*

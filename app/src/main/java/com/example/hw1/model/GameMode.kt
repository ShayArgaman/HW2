package com.example.hw1.model

enum class GameMode {
    BUTTONS_SLOW,
    BUTTONS_FAST,
    SENSORS;

    val usesSensors: Boolean
        get() = this == SENSORS

    companion object {
        const val EXTRA_GAME_MODE = "com.example.hw1.EXTRA_GAME_MODE"

        fun fromName(name: String?): GameMode =
            values().firstOrNull { it.name == name } ?: BUTTONS_SLOW
    }
}

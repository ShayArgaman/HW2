package com.example.hw1

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.hw1.model.GameMode

class MenuActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        findViewById<Button>(R.id.menu_BTN_slow).setOnClickListener {
            launchGame(GameMode.BUTTONS_SLOW)
        }
        findViewById<Button>(R.id.menu_BTN_fast).setOnClickListener {
            launchGame(GameMode.BUTTONS_FAST)
        }
        findViewById<Button>(R.id.menu_BTN_sensors).setOnClickListener {
            launchGame(GameMode.SENSORS)
        }
        findViewById<Button>(R.id.menu_BTN_high_scores).setOnClickListener {
            startActivity(Intent(this, HighScoreActivity::class.java))
        }
    }

    private fun launchGame(mode: GameMode) {
        val intent = Intent(this, MainActivity::class.java)
            .putExtra(GameMode.EXTRA_GAME_MODE, mode.name)
        startActivity(intent)
    }
}

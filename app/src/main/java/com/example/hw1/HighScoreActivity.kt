package com.example.hw1

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.hw1.fragments.MapFragment
import com.example.hw1.fragments.ScoresListFragment
import com.example.hw1.model.ScoreRecord

/**
 * Hosts the two high-score fragments. It implements the list fragment's callback and
 * forwards the selected record to the map fragment (inter-fragment communication).
 */
class HighScoreActivity : AppCompatActivity(), ScoresListFragment.OnScoreSelectedListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_high_score)
    }

    override fun onScoreSelected(record: ScoreRecord) {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.highScore_FRAG_map) as? MapFragment
        mapFragment?.focusLocation(record)
    }
}

package com.example.hw1.game

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.hw1.R

/** Thin wrapper around [SoundPool] for the short, latency-sensitive game effects. */
class SoundManager(context: Context) {

    private val soundPool: SoundPool
    private val crashSoundId: Int
    private val coinSoundId: Int
    private val loadedSounds = HashSet<Int>()

    init {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(MAX_STREAMS)
            .setAudioAttributes(attributes)
            .build()
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == LOAD_SUCCESS) {
                loadedSounds.add(sampleId)
            }
        }
        crashSoundId = soundPool.load(context, R.raw.crash, LOAD_PRIORITY)
        coinSoundId = soundPool.load(context, R.raw.coin, LOAD_PRIORITY)
    }

    fun playCrash() = play(crashSoundId)

    fun playCoin() = play(coinSoundId)

    fun release() = soundPool.release()

    private fun play(soundId: Int) {
        if (soundId in loadedSounds) {
            soundPool.play(soundId, FULL_VOLUME, FULL_VOLUME, PLAY_PRIORITY, NO_LOOP, NORMAL_RATE)
        }
    }

    companion object {
        private const val MAX_STREAMS = 4
        private const val LOAD_SUCCESS = 0
        private const val LOAD_PRIORITY = 1
        private const val PLAY_PRIORITY = 1
        private const val NO_LOOP = 0
        private const val FULL_VOLUME = 1.0f
        private const val NORMAL_RATE = 1.0f
    }
}

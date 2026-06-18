package com.example.hw1.game

import com.example.hw1.model.CellType
import kotlin.random.Random

/**
 * Headless game state for the endless car game. It owns the lane/row grid and all
 * scoring rules; it knows nothing about Android Views, so it can be unit tested and
 * leaves all rendering to the host Activity.
 */
class GameEngine(
    private val laneCount: Int,
    private val rowCount: Int,
    private val startLane: Int,
    private val initialLives: Int,
    private val distancePerTick: Int,
    private val coinScoreValue: Int,
    private val obstaclePercent: Int,
    private val coinPercent: Int,
    private val random: Random = Random.Default
) {

    private val grid: Array<Array<CellType>> =
        Array(laneCount) { Array(rowCount) { CellType.EMPTY } }

    var currentLane = startLane
        private set
    var lives = initialLives
        private set
    var distance = 0
        private set
    var coins = 0
        private set

    val score: Int
        get() = distance + coins * coinScoreValue

    fun cellAt(lane: Int, row: Int): CellType = grid[lane][row]

    fun moveLeft(): Boolean = moveTo(currentLane - SINGLE_STEP)

    fun moveRight(): Boolean = moveTo(currentLane + SINGLE_STEP)

    /** Advances the world one step and reports what happened in the car's lane. */
    fun tick(): TickResult {
        val result = resolveCarCell()
        shiftDown()
        spawnItem()
        distance += distancePerTick
        return result
    }

    fun reset() {
        currentLane = startLane
        lives = initialLives
        distance = 0
        coins = 0
        for (lane in 0 until laneCount) {
            for (row in 0 until rowCount) {
                grid[lane][row] = CellType.EMPTY
            }
        }
    }

    private fun moveTo(lane: Int): Boolean {
        if (lane !in 0 until laneCount) return false
        currentLane = lane
        return true
    }

    private fun resolveCarCell(): TickResult {
        val carRow = rowCount - SINGLE_STEP
        return when (grid[currentLane][carRow]) {
            CellType.OBSTACLE -> {
                grid[currentLane][carRow] = CellType.EMPTY
                lives -= SINGLE_LIFE
                if (lives <= NO_LIVES) TickResult.GAME_OVER else TickResult.CRASH
            }
            CellType.COIN -> {
                grid[currentLane][carRow] = CellType.EMPTY
                coins += SINGLE_COIN
                TickResult.COIN_COLLECTED
            }
            CellType.EMPTY -> TickResult.NONE
        }
    }

    private fun shiftDown() {
        for (lane in 0 until laneCount) {
            for (row in rowCount - SINGLE_STEP downTo FIRST_MOVABLE_ROW) {
                grid[lane][row] = grid[lane][row - SINGLE_STEP]
            }
            grid[lane][TOP_ROW] = CellType.EMPTY
        }
    }

    private fun spawnItem() {
        val roll = random.nextInt(PERCENT_TOTAL)
        val spawned = when {
            roll < obstaclePercent -> CellType.OBSTACLE
            roll < obstaclePercent + coinPercent -> CellType.COIN
            else -> return
        }
        val lane = random.nextInt(laneCount)
        grid[lane][TOP_ROW] = spawned
    }

    companion object {
        private const val TOP_ROW = 0
        private const val FIRST_MOVABLE_ROW = 1
        private const val SINGLE_STEP = 1
        private const val SINGLE_LIFE = 1
        private const val SINGLE_COIN = 1
        private const val NO_LIVES = 0
        private const val PERCENT_TOTAL = 100
    }
}

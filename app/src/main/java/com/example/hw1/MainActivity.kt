package com.example.hw1

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.hw1.data.ScoreRepository
import com.example.hw1.game.GameEngine
import com.example.hw1.game.SoundManager
import com.example.hw1.game.TickResult
import com.example.hw1.game.TiltController
import com.example.hw1.model.CellType
import com.example.hw1.model.GameMode
import com.example.hw1.model.ScoreRecord
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity(), TiltController.Listener {

    private lateinit var engine: GameEngine
    private lateinit var repository: ScoreRepository
    private lateinit var soundManager: SoundManager
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private lateinit var cells: Array<Array<ImageView>>
    private lateinit var cars: Array<ImageView>
    private lateinit var hearts: Array<ImageView>
    private lateinit var distanceLabel: TextView
    private lateinit var coinsLabel: TextView
    private lateinit var btnLeft: FloatingActionButton
    private lateinit var btnRight: FloatingActionButton

    private lateinit var mode: GameMode
    private var tiltController: TiltController? = null

    private var gameSpeed: Long = 0
    private var sensorBaseSpeed: Long = 0
    private var sensorMinSpeed: Long = 0
    private var sensorMaxSpeed: Long = 0

    private val handler = Handler(Looper.getMainLooper())
    private var isGameRunning = false
    private var isGameOver = false
    private var pendingName = ""

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) fetchLocationAndSave() else saveWithoutLocation()
    }

    private val tickRunnable = object : Runnable {
        override fun run() {
            val result = engine.tick()
            renderGrid()
            renderHud()
            handleResult(result)
            if (isGameRunning) {
                handler.postDelayed(this, gameSpeed)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        mode = GameMode.fromName(intent.getStringExtra(GameMode.EXTRA_GAME_MODE))
        repository = ScoreRepository(this)
        soundManager = SoundManager(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        loadConfiguration()
        initViews()
        setupInput()
        renderGrid()
        renderCar()
        renderHud()
    }

    private fun loadConfiguration() {
        val laneCount = resources.getInteger(R.integer.lane_count)
        val rowCount = resources.getInteger(R.integer.row_count)
        val startLane = resources.getInteger(R.integer.center_lane_index)
        val initialLives = resources.getInteger(R.integer.initial_lives)
        val distancePerTick = resources.getInteger(R.integer.distance_per_tick)
        val coinScoreValue = resources.getInteger(R.integer.coin_score_value)
        val obstaclePercent = resources.getInteger(R.integer.spawn_obstacle_percent)
        val coinPercent = resources.getInteger(R.integer.spawn_coin_percent)

        engine = GameEngine(
            laneCount = laneCount,
            rowCount = rowCount,
            startLane = startLane,
            initialLives = initialLives,
            distancePerTick = distancePerTick,
            coinScoreValue = coinScoreValue,
            obstaclePercent = obstaclePercent,
            coinPercent = coinPercent
        )

        sensorBaseSpeed = resources.getInteger(R.integer.sensor_base_speed_ms).toLong()
        sensorMinSpeed = resources.getInteger(R.integer.sensor_min_speed_ms).toLong()
        sensorMaxSpeed = resources.getInteger(R.integer.sensor_max_speed_ms).toLong()
        gameSpeed = when (mode) {
            GameMode.BUTTONS_SLOW -> resources.getInteger(R.integer.game_speed_slow_ms).toLong()
            GameMode.BUTTONS_FAST -> resources.getInteger(R.integer.game_speed_fast_ms).toLong()
            GameMode.SENSORS -> sensorBaseSpeed
        }
    }

    private fun initViews() {
        val laneCount = resources.getInteger(R.integer.lane_count)
        val rowCount = resources.getInteger(R.integer.row_count)
        val initialLives = resources.getInteger(R.integer.initial_lives)

        cells = Array(laneCount) { lane ->
            Array(rowCount) { row ->
                findViewById(viewId("main_IMG_cell_${lane}_${row}"))
            }
        }
        cars = Array(laneCount) { lane ->
            findViewById(viewId("main_IMG_car$lane"))
        }
        hearts = Array(initialLives) { index ->
            findViewById(viewId("main_IMG_heart$index"))
        }

        distanceLabel = findViewById(R.id.main_LBL_distance)
        coinsLabel = findViewById(R.id.main_LBL_coins)
        btnLeft = findViewById(R.id.main_FAB_left)
        btnRight = findViewById(R.id.main_FAB_right)
    }

    private fun setupInput() {
        val controller = if (mode.usesSensors) TiltController(this, this) else null
        if (controller != null && controller.isSupported) {
            tiltController = controller
            btnLeft.visibility = View.GONE
            btnRight.visibility = View.GONE
        } else {
            if (mode.usesSensors) toast(getString(R.string.sensor_unavailable))
            btnLeft.setOnClickListener { steerLeft() }
            btnRight.setOnClickListener { steerRight() }
        }
    }

    private fun steerLeft() {
        if (engine.moveLeft()) renderCar()
    }

    private fun steerRight() {
        if (engine.moveRight()) renderCar()
    }

    override fun onTiltLeft() = steerLeft()

    override fun onTiltRight() = steerRight()

    override fun onPitch(pitch: Float) {
        val clamped = pitch.coerceIn(PITCH_FORWARD_LIMIT, PITCH_BACKWARD_LIMIT)
        val progress = (clamped - PITCH_FORWARD_LIMIT) / (PITCH_BACKWARD_LIMIT - PITCH_FORWARD_LIMIT)
        val span = sensorMaxSpeed - sensorMinSpeed
        gameSpeed = sensorMinSpeed + (progress * span).toLong()
    }

    private fun startGameLoop() {
        isGameRunning = true
        handler.removeCallbacks(tickRunnable)
        handler.postDelayed(tickRunnable, gameSpeed)
    }

    private fun stopGameLoop() {
        isGameRunning = false
        handler.removeCallbacks(tickRunnable)
    }

    private fun handleResult(result: TickResult) {
        when (result) {
            TickResult.NONE -> Unit
            TickResult.COIN_COLLECTED -> soundManager.playCoin()
            TickResult.CRASH -> onCrash()
            TickResult.GAME_OVER -> {
                onCrash()
                stopGameLoop()
                isGameOver = true
                endGame()
            }
        }
    }

    private fun onCrash() {
        soundManager.playCrash()
        vibrate()
        toast(getString(R.string.crash))
    }

    private fun endGame() {
        val finalScore = engine.score
        if (repository.isHighScore(finalScore)) {
            promptNameThenSave()
        } else {
            showGameOverDialog(finalScore)
        }
    }

    private fun promptNameThenSave() {
        val input = EditText(this).apply {
            hint = getString(R.string.enter_name_hint)
            setText(R.string.default_player_name)
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.new_high_score_title)
            .setMessage(getString(R.string.final_score, engine.score))
            .setView(input)
            .setCancelable(false)
            .setPositiveButton(R.string.action_save) { _, _ ->
                pendingName = input.text.toString().ifBlank { getString(R.string.default_player_name) }
                captureLocationAndSave()
            }
            .show()
    }

    private fun captureLocationAndSave() {
        if (hasLocationPermission()) {
            fetchLocationAndSave()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun fetchLocationAndSave() {
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    saveScore(location.latitude, location.longitude, hasLocation = true)
                } else {
                    saveWithoutLocation()
                }
            }
            .addOnFailureListener { saveWithoutLocation() }
    }

    private fun saveWithoutLocation() {
        toast(getString(R.string.location_unavailable))
        saveScore(ScoreRecord.NO_COORDINATE, ScoreRecord.NO_COORDINATE, hasLocation = false)
    }

    private fun saveScore(latitude: Double, longitude: Double, hasLocation: Boolean) {
        repository.addScore(
            ScoreRecord(
                playerName = pendingName,
                score = engine.score,
                timestamp = System.currentTimeMillis(),
                latitude = latitude,
                longitude = longitude,
                hasLocation = hasLocation
            )
        )
        showGameOverDialog(engine.score)
    }

    private fun showGameOverDialog(finalScore: Int) {
        val message = getString(
            R.string.game_over_message, engine.distance, engine.coins, finalScore
        )
        AlertDialog.Builder(this)
            .setTitle(R.string.game_over)
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton(R.string.action_play_again) { _, _ -> restartGame() }
            .setNegativeButton(R.string.action_main_menu) { _, _ -> finish() }
            .show()
    }

    private fun restartGame() {
        engine.reset()
        isGameOver = false
        renderGrid()
        renderCar()
        renderHud()
        resumeActiveGame()
    }

    private fun resumeActiveGame() {
        startGameLoop()
        tiltController?.start()
    }

    private fun renderGrid() {
        for (lane in cells.indices) {
            for (row in cells[lane].indices) {
                renderCell(cells[lane][row], engine.cellAt(lane, row))
            }
        }
    }

    private fun renderCell(view: ImageView, type: CellType) {
        when (type) {
            CellType.EMPTY -> view.visibility = View.INVISIBLE
            CellType.OBSTACLE -> {
                view.setImageResource(R.drawable.stone)
                view.visibility = View.VISIBLE
            }
            CellType.COIN -> {
                view.setImageResource(R.drawable.coin)
                view.visibility = View.VISIBLE
            }
        }
    }

    private fun renderCar() {
        for (lane in cars.indices) {
            cars[lane].visibility =
                if (lane == engine.currentLane) View.VISIBLE else View.INVISIBLE
        }
    }

    private fun renderHud() {
        distanceLabel.text = getString(R.string.hud_distance, engine.distance)
        coinsLabel.text = getString(R.string.hud_coins, engine.coins)
        for (index in hearts.indices) {
            hearts[index].visibility =
                if (index < engine.lives) View.VISIBLE else View.INVISIBLE
        }
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }

    private fun vibrate() {
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(VIBRATION_MS, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(VIBRATION_MS)
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun viewId(name: String): Int =
        resources.getIdentifier(name, RES_TYPE_ID, packageName)

    override fun onResume() {
        super.onResume()
        if (!isGameOver) resumeActiveGame()
    }

    override fun onPause() {
        super.onPause()
        stopGameLoop()
        tiltController?.stop()
    }

    override fun onDestroy() {
        super.onDestroy()
        soundManager.release()
    }

    companion object {
        private const val RES_TYPE_ID = "id"
        private const val VIBRATION_MS = 500L
        private const val PITCH_FORWARD_LIMIT = -6.0f
        private const val PITCH_BACKWARD_LIMIT = 6.0f
    }
}

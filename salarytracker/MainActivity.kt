package com.example.salarytracker

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.color.DynamicColors
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.floor

class MainActivity : AppCompatActivity() {

    private lateinit var earningsText: TextView
    private lateinit var timeText: TextView
    private lateinit var rateLayout: TextInputLayout
    private lateinit var rateInput: TextInputEditText
    private lateinit var startBtn: Button
    private lateinit var pauseBtn: Button
    private lateinit var resetBtn: Button

    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = false
    private var startTimeMs = 0L
    private var accumulatedMs = 0L
    private var hourlyRate = 0.0

    private val formatter = NumberFormat.getCurrencyInstance(Locale("no", "NO"))

    private val ticker = object : Runnable {
        override fun run() {
            val elapsed = currentElapsedMs()
            updateUi(elapsed)
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Aktiver Material You dynamiske farger (Android 12+)
        DynamicColors.applyToActivitiesIfAvailable(application)

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Finn views
        earningsText = findViewById(R.id.earningsText)
        timeText = findViewById(R.id.timeText)
        rateLayout = findViewById(R.id.rateLayout)
        rateInput = findViewById(R.id.hourlyRateInput)
        startBtn = findViewById(R.id.startButton)
        pauseBtn = findViewById(R.id.pauseButton)
        resetBtn = findViewById(R.id.resetButton)

        // Knapper
        startBtn.setOnClickListener { start() }
        pauseBtn.setOnClickListener { pause() }
        resetBtn.setOnClickListener { reset() }

        // Start UI-ticker
        handler.post(ticker)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(ticker)
    }

    private fun start() {
        val rateText = rateInput.text?.toString()?.trim().orEmpty()
        val parsed = rateText.toDoubleOrNull()
        if (parsed == null || parsed <= 0.0) {
            rateLayout.error = "Skriv inn gyldig timesats"
            return
        }
        rateLayout.error = null
        hourlyRate = parsed

        if (!isRunning) {
            startTimeMs = System.currentTimeMillis()
            isRunning = true
            toggleInputs(false)
            pauseBtn.text = "Pause"
        }
    }

    private fun pause() {
        if (!isRunning) {
            // Fortsett
            isRunning = true
            startTimeMs = System.currentTimeMillis()
            pauseBtn.text = "Pause"
            toggleInputs(false)
        } else {
            // Sett på pause
            accumulatedMs += System.currentTimeMillis() - startTimeMs
            isRunning = false
            pauseBtn.text = "Fortsett"
            toggleInputs(false)
        }
    }

    private fun reset() {
        isRunning = false
        startTimeMs = 0L
        accumulatedMs = 0L
        updateUi(0L)
        pauseBtn.text = "Pause"
        toggleInputs(true)
    }

    private fun currentElapsedMs(): Long =
        if (isRunning) accumulatedMs + (System.currentTimeMillis() - startTimeMs) else accumulatedMs

    private fun updateUi(elapsedMs: Long) {
        val totalSeconds = elapsedMs / 1000
        val hours = floor(totalSeconds / 3600.0).toInt()
        val minutes = ((totalSeconds % 3600) / 60).toInt()
        val seconds = (totalSeconds % 60).toInt()
        timeText.text = "${hours}t ${minutes.toString().padStart(2, '0')}m ${seconds.toString().padStart(2, '0')}s"

        val hoursFraction = elapsedMs / 3_600_000.0
        val earned = hoursFraction * hourlyRate
        earningsText.text = if (hourlyRate > 0) formatter.format(earned) else "0 kr"
    }

    private fun toggleInputs(enabled: Boolean) {
        rateInput.isEnabled = enabled
        startBtn.isEnabled = enabled || !isRunning
    }
}




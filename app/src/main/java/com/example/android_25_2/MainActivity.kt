package com.example.android_25_2

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.Timer


class MainActivity : AppCompatActivity() {

    var time = 0
    var isRunning = false
    var lapList = mutableListOf<String>()
    var timerJob: Job? = null
    var timerTask: Timer? = null
    var lapAdapter = LapAdapter(lapList)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val textViewTime = findViewById<TextView>(R.id.textView_time)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val buttonStartOrPause = findViewById<Button>(R.id.button_start_or_pause)
        val buttonStop = findViewById<Button>(R.id.button_stop)
        val buttonLap = findViewById<Button>(R.id.button_lap)

        lapAdapter = LapAdapter(lapList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = lapAdapter
        textViewTime.text = "00:00:00"

        fun formatTime(millis: Int): String {
            val minutes = ((millis % 3600000) / 60000)
            val seconds = ((millis % 60000) / 1000)
            val ms = ((millis % 1000) / 10)
            return String.format(Locale.US, "%02d:%02d:%02d", minutes, seconds, ms)
        }

        fun start() {
            isRunning = true
            timerJob = lifecycleScope.launch {
                while (isRunning) {
                    delay(10)
                    time += 10
                    textViewTime.text = formatTime(time)
                }
            }
        }

        fun pause() {
            isRunning = false
            timerJob?.cancel()
        }

        fun stopTimer() {
            isRunning = false
            timerJob?.cancel()
            time = 0
            textViewTime.text = "00:00:00"
        }

        buttonStartOrPause.setOnClickListener {
            if (isRunning) pause()
            else start()
        }

        buttonStop.setOnClickListener {
            stopTimer()
            lapList.clear()
            lapAdapter.notifyDataSetChanged()
            isRunning = false
        }

        buttonLap.setOnClickListener{
            val currentTime = textViewTime.text.toString()
            lapList.add(0, currentTime)
            lapAdapter.notifyItemInserted(0)
            recyclerView.scrollToPosition(0)
        }
    }
}
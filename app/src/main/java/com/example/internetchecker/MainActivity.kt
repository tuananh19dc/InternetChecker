package com.example.internetchecker

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.internetchecker.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var isRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnStart.setOnClickListener {
            if (!isRunning) {
                val intent = Intent(this, InternetCheckService::class.java)
                startForegroundService(intent)
                isRunning = true
            }
        }

        binding.btnPause.setOnClickListener {
            if (isRunning) {
                val intent = Intent(this, InternetCheckService::class.java)
                stopService(intent)
                isRunning = false
            }
        }
    }
}

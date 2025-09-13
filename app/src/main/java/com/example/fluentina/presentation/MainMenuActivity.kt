package com.example.fluentina.presentation

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.example.fluentina.R
import com.example.fluentina.databinding.ActivityMainMenuBinding

class MainMenuActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainMenuBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val layoutLectura = findViewById<LinearLayout>(R.id.layoutLectura)
        val layoutTest = findViewById<LinearLayout>(R.id.layoutTest)
        layoutLectura.setOnClickListener {
            val intent = Intent(this, StoryReadingActivity::class.java)
            startActivity(intent)
        }

        layoutTest.setOnClickListener {
            val intent = Intent(this, SpeechTestActivity::class.java)
            startActivity(intent)
        }
    }
}


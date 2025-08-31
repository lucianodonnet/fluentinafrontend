package com.example.fluentina

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.example.fluentina.databinding.ActivityMainBinding
import com.example.fluentina.databinding.LoginBinding

class ActivityMain : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val layoutLectura = findViewById<LinearLayout>(R.id.layoutLectura)
        layoutLectura.setOnClickListener {
            val intent = Intent(this, Lectura::class.java)
            startActivity(intent)
        }
    }
}


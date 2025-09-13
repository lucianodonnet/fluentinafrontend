package com.example.fluentina.presentation

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.ui.AppBarConfiguration
import android.widget.Button
import com.example.fluentina.R
import com.example.fluentina.databinding.ActivitySignInBinding


class SignInActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivitySignInBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySignInBinding.inflate(layoutInflater)
        setContentView(binding.root)
        findViewById<Button>(R.id.btnFindUser).setOnClickListener {
            val intent = Intent(this, MainMenuActivity::class.java) // si la clase todavía se llama así
            startActivity(intent)
        }

    }
}


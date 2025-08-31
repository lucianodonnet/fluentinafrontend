package com.example.fluentina

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.ui.AppBarConfiguration
import android.widget.Button
import com.example.fluentina.databinding.LoginBinding


class LoginActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: LoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = LoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        findViewById<Button>(R.id.btnFindUser).setOnClickListener {
            val intent = Intent(this, ActivityMain::class.java) // si la clase todavía se llama así
            startActivity(intent)
        }

    }
}


package com.carita.feliz.labs_ut7

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnLab1: Button = findViewById(R.id.btnLab1)
        val btnLab2: Button = findViewById(R.id.btnLab2)
        val btnLab3: Button = findViewById(R.id.btnLab3)

        // Lab1: Registro de Guardias
        btnLab1.setOnClickListener {
            startActivity(Intent(this, Lab1Activity::class.java))
        }

        // Lab2: Pergaminos de la cuidadela blanca
        btnLab2.setOnClickListener {
            startActivity(Intent(this, Lab2Activity::class.java))
        }

        // Lab3 todavía sin configurar
        btnLab3.setOnClickListener {
            Toast.makeText(this, R.string.msg_pendiente, Toast.LENGTH_SHORT).show()
        }
    }
}

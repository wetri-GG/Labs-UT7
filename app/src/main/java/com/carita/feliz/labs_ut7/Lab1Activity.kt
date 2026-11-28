package com.carita.feliz.labs_ut7

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat

class Lab1Activity : AppCompatActivity() {

    companion object {
        // Nombre del fichero físico: se genera RegistroGuardia.xml
        private const val FICHERO = "Lab1_datos"

        // Claves obligatorias del enunciado
        private const val KEY_SOLDADO = "KEY_SOLDADO"
        private const val KEY_RANGO = "KEY_RANGO"
        private const val KEY_ESTADO = "KEY_ESTADO"
    }

    private lateinit var etSoldado: EditText
    private lateinit var spRango: Spinner
    private lateinit var swEstado: SwitchCompat
    private lateinit var btnGuardar: Button
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lab1)

        // Enlace de vistas por ID
        etSoldado = findViewById(R.id.etSoldado)
        spRango = findViewById(R.id.spRango)
        swEstado = findViewById(R.id.swEstado)
        btnGuardar = findViewById(R.id.btnGuardar)

        // MODE_PRIVATE: solo esta app puede leer el fichero
        prefs = getSharedPreferences(FICHERO, MODE_PRIVATE)

        btnGuardar.setOnClickListener { guardar() }
    }

    // La carga se hace SOLO aquí, como exige el enunciado
    override fun onResume() {
        super.onResume()

        // Valores por defecto por si aún no hay datos (primera ejecución)
        val soldado = prefs.getString(KEY_SOLDADO, "") ?: ""
        var rango = prefs.getInt(KEY_RANGO, 0)
        val enGuardia = prefs.getBoolean(KEY_ESTADO, false)

        // Defensa: si el valor guardado se saliera de rango, no rompemos el Spinner
        if (rango < 0 || rango >= spRango.count) {
            rango = 0
        }

        etSoldado.setText(soldado)
        spRango.setSelection(rango)
        swEstado.isChecked = enGuardia
    }

    private fun guardar() {
        val soldado = etSoldado.text.toString().trim()

        // Texto libre pero no vacío
        if (soldado.isEmpty()) {
            etSoldado.error = getString(R.string.msg_nombre_vacio)
            return
        }

        val editor = prefs.edit()
        editor.putString(KEY_SOLDADO, soldado)
        editor.putInt(KEY_RANGO, spRango.selectedItemPosition)
        editor.putBoolean(KEY_ESTADO, swEstado.isChecked)
        editor.apply() // asíncrono: no bloquea el hilo de la interfaz (a diferencia de commit)

        // Solo después de lanzar apply() se limpia el formulario
        etSoldado.setText("")
        etSoldado.error = null

        Toast.makeText(this, R.string.msg_guardado, Toast.LENGTH_SHORT).show()
    }
}

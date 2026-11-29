package com.carita.feliz.labs_ut7

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class Lab3Activity : AppCompatActivity() {

    private lateinit var etNombre: EditText
    private lateinit var etSoldados: EditText
    private lateinit var btnGuardar: Button
    private lateinit var btnBaja: Button
    private lateinit var btnConsultar: Button
    private lateinit var lvBatallones: ListView

    private lateinit var helper: SQliteAyudante
    private lateinit var adapter: ArrayAdapter<String>
    private val listaCenso = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lab3)

        etNombre = findViewById(R.id.etNombre)
        etSoldados = findViewById(R.id.etSoldados)
        btnGuardar = findViewById(R.id.btnGuardar)
        btnBaja = findViewById(R.id.btnBaja)
        btnConsultar = findViewById(R.id.btnConsultar)
        lvBatallones = findViewById(R.id.lvBatallones)

        helper = SQliteAyudante(this)
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, listaCenso)
        lvBatallones.adapter = adapter

        btnGuardar.setOnClickListener {
            guardarOActualizarBatallon()
        }

        btnBaja.setOnClickListener {
            darDeBajaBatallon()
        }

        btnConsultar.setOnClickListener {
            consultarCenso()
        }
    }

    private fun guardarOActualizarBatallon() {
        val nombre = etNombre.text.toString().trim()
        val soldadosTexto = etSoldados.text.toString().trim()

        if (nombre.isEmpty() || soldadosTexto.isEmpty()) {
            Toast.makeText(this, "Introduce nombre y número de soldados", Toast.LENGTH_SHORT).show()
            return
        }

        val soldados = soldadosTexto.toIntOrNull()
        if (soldados == null) {
            Toast.makeText(this, "Número de soldados no válido", Toast.LENGTH_SHORT).show()
            return
        }

        val db = helper.writableDatabase
        try {
            val values = ContentValues().apply {
                put(SQliteAyudante.COL_NOMBRE, nombre)
                put(SQliteAyudante.COL_SOLDADOS, soldados)
            }

            db.insertWithOnConflict(
                SQliteAyudante.TABLE_BATALLONES,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
            )

            Toast.makeText(this, "Batallón guardado/actualizado", Toast.LENGTH_SHORT).show()
            limpiarCampos()
            consultarCenso()
        } finally {
            db.close()
        }
    }

    private fun darDeBajaBatallon() {
        val nombre = etNombre.text.toString().trim()
        if (nombre.isEmpty()) {
            Toast.makeText(this, "Introduce el nombre del batallón a dar de baja", Toast.LENGTH_SHORT).show()
            return
        }

        val db = helper.writableDatabase
        try {
            val filasBorradas = db.delete(
                SQliteAyudante.TABLE_BATALLONES,
                "${SQliteAyudante.COL_NOMBRE} = ?",
                arrayOf(nombre)
            )

            if (filasBorradas > 0) {
                Toast.makeText(this, "Batallón dado de baja", Toast.LENGTH_SHORT).show()
                limpiarCampos()
                consultarCenso()
            } else {
                Toast.makeText(this, "No se encontró el batallón", Toast.LENGTH_SHORT).show()
            }
        } finally {
            db.close()
        }
    }

    private fun consultarCenso() {
        val db = helper.readableDatabase
        var cursor: Cursor? = null
        try {
            val sql = """
                SELECT ${SQliteAyudante.COL_NOMBRE}, ${SQliteAyudante.COL_SOLDADOS}
                FROM ${SQliteAyudante.TABLE_BATALLONES}
                ORDER BY ${SQliteAyudante.COL_SOLDADOS} DESC
            """.trimIndent()

            cursor = db.rawQuery(sql, null)
            listaCenso.clear()

            if (cursor.moveToFirst()) {
                val idxNombre = cursor.getColumnIndexOrThrow(SQliteAyudante.COL_NOMBRE)
                val idxSoldados = cursor.getColumnIndexOrThrow(SQliteAyudante.COL_SOLDADOS)

                do {
                    val nombre = cursor.getString(idxNombre)
                    val soldados = cursor.getInt(idxSoldados)
                    listaCenso.add("$nombre — $soldados efectivos")
                } while (cursor.moveToNext())
            }

            adapter.notifyDataSetChanged()
        } finally {
            cursor?.close()
            db.close()
        }
    }

    private fun limpiarCampos() {
        etNombre.text.clear()
        etSoldados.text.clear()
    }
}
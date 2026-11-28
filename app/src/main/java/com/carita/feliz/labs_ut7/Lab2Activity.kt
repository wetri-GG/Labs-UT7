package com.carita.feliz.labs_ut7

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import java.lang.Exception
import android.content.Context
import android.widget.Toast
import java.io.FileNotFoundException
import android.os.Environment
import java.io.File

class Lab2Activity : AppCompatActivity() {

    //Datos de enlace con el xml comprobados con IA para que no fallen
    // por algun error pequeño
    private lateinit var cajaNombre: EditText
    private lateinit var cajaContenidos: EditText
    private lateinit var btnGuardarInterno: Button
    private lateinit var btnLeerInterno: Button
    private lateinit var btnGuardarExterno: Button
    private lateinit var btnLeerExterno: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lab2)

        cajaNombre = findViewById(R.id.CajaNombre)
        cajaContenidos = findViewById(R.id.CajaContenidos)
        btnGuardarInterno = findViewById(R.id.btnGuardarInterno)
        btnLeerInterno = findViewById(R.id.btnLeerInterno)
        btnGuardarExterno = findViewById(R.id.btnGuardarExterno)
        btnLeerExterno = findViewById(R.id.btnLeerExterno)

        //Operacion de escritura interna
        btnGuardarInterno.setOnClickListener {
            val nombre = cajaNombre.text.toString().trim()
            val texto = cajaContenidos.text.toString().trim()

            if (nombre.isNotEmpty()){
                try {
                    openFileOutput(nombre, Context.MODE_PRIVATE).use {
                        flujoSalida -> flujoSalida.write(texto.toByteArray())}
                    Toast.makeText(this, "Pergamino sellado con éxito en files/", Toast.LENGTH_SHORT).show()
                    cajaContenidos.text.clear() // Limpiamos la consola tras guardar

                } catch (e: Exception){
                    Toast.makeText(this, "Error al escribir en el disco: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }else {
                cajaNombre.error="Especifica un nombre para el pergamino (archivo)"
            }
        }

        //Operacion de lectura interna
        btnLeerInterno.setOnClickListener {
            val nombre = cajaNombre.text.toString().trim()

            if (nombre.isNotEmpty()){
                try {
                    val textoLeido = openFileInput(nombre).bufferedReader().use{
                        lector -> lector.readText()
                    }
                    cajaContenidos.setText(textoLeido)
                    Toast.makeText(this, "Pergamino leído correctamente", Toast.LENGTH_SHORT).show()
                }catch (e: FileNotFoundException) {
                    cajaNombre.error = "El archivo especificado no existe en la ciudadela"
                    Toast.makeText(this, "Fichero no encontrado", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "Error de E/S: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } else {
                cajaNombre.error = "Introduce el nombre del pergamino(archivo) a leer"
            }
        }

        //Operacion de escritura externa
        btnGuardarExterno.setOnClickListener {
            val nombre = cajaNombre.text.toString().trim()
            val texto = cajaContenidos.text.toString().trim()

            if(!esAlmacenamientoExternoEscribible()){
                Toast.makeText(this, "Error: El almacenamiento externo no está montado", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (nombre.isNotEmpty()){
                try{
                    val rutaDirectorio = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                    val archivoTarget = File(rutaDirectorio, nombre)

                    archivoTarget.writeText(texto)
                    Toast.makeText(this, "Pergamino guardado en: Android/data/.../Documents/", Toast.LENGTH_SHORT).show()
                    cajaContenidos.text.clear()
                }catch (e: Exception) {
                    Toast.makeText(this, "Error de hardware al escribir: ${e.message}", Toast.LENGTH_SHORT).show()
                }

            }else{
                cajaNombre.error="Especifica un nombre para el pergamino (archivo)"
            }
        }

        //Operacion de lectura externa
        btnLeerExterno.setOnClickListener {
            val nombre = cajaNombre.text.toString().trim()

            if(!esAlmacenamientoExternoLeible()){
                Toast.makeText(this, "Error: Soporte no disponible para lectura", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            if (nombre.isNotEmpty()) {
                try {
                    val rutaDirectorio = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                    val archivoTarget = File(rutaDirectorio, nombre)

                    if (archivoTarget.exists()) {
                        val textoLeido = archivoTarget.readText()
                        cajaContenidos.setText(textoLeido)
                        Toast.makeText(this, "Pergamino leído correctamente", Toast.LENGTH_SHORT).show()
                    } else {
                        cajaNombre.error = "El pergamino especificado no existe en la ciudadela"
                    }
                }catch (e: Exception) {
                    Toast.makeText(this, "Error al acceder al flujo de lectura: ${e.message}", Toast.LENGTH_SHORT).show()
                }

            } else {
                cajaNombre.error = "Especifica qué plano deseas consultar"
            }
        }


    }

    private fun esAlmacenamientoExternoEscribible(): Boolean {
        val estado = Environment.getExternalStorageState()
        return Environment.MEDIA_MOUNTED == estado
    }

    private fun esAlmacenamientoExternoLeible(): Boolean {
        val estado = Environment.getExternalStorageState()
        return Environment.MEDIA_MOUNTED == estado || Environment.MEDIA_MOUNTED_READ_ONLY == estado
    }
}

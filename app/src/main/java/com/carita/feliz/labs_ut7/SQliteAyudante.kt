package com.carita.feliz.labs_ut7

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class SQliteAyudante(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        val sqlCreate = """
            CREATE TABLE $TABLE_BATALLONES (
                $COL_NOMBRE TEXT PRIMARY KEY,
                $COL_SOLDADOS INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(sqlCreate)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BATALLONES")
        onCreate(db)
    }

    companion object {
        const val DB_NAME = "ejercito.db"
        const val DB_VERSION = 1
        const val TABLE_BATALLONES = "batallones"
        const val COL_NOMBRE = "nombre"
        const val COL_SOLDADOS = "soldados"
    }
}
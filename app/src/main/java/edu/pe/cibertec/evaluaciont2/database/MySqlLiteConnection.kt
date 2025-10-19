package edu.pe.cibertec.evaluaciont2.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class MySqlLiteConnection(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "EvaluacionT2.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_CATEGORIA = "categoria"
        const val TABLE_GASTO = "gasto"

        const val COL_ID_CATEGORIA = "idCategoria"
        const val COL_NOMBRE = "nombre"
        const val COL_LIMITE_MENSUAL = "limiteMensual"
        const val COL_COLOR = "color"
        const val COL_ICONO = "icono"

        const val COL_ID_GASTO = "idGasto"
        const val COL_MONTO = "monto"
        const val COL_DESCRIPCION = "descripcion"
        const val COL_FECHA = "fecha"
        const val COL_ID_CATEGORIA_FK = "idCategoria"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createCategoriaTable = """
            CREATE TABLE $TABLE_CATEGORIA (
                $COL_ID_CATEGORIA INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NOMBRE TEXT NOT NULL,
                $COL_ICONO TEXT,
                $COL_COLOR TEXT,
                $COL_LIMITE_MENSUAL REAL
            );
        """.trimIndent()

        val createGastoTable = """
            CREATE TABLE $TABLE_GASTO (
                $COL_ID_GASTO INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_MONTO REAL NOT NULL,
                $COL_DESCRIPCION TEXT,
                $COL_FECHA TEXT,
                $COL_ID_CATEGORIA_FK INTEGER,
                FOREIGN KEY($COL_ID_CATEGORIA_FK) REFERENCES $TABLE_CATEGORIA($COL_ID_CATEGORIA)
            );
        """.trimIndent()

        db.execSQL(createCategoriaTable)
        db.execSQL(createGastoTable)

        insertarCategoriasIniciales(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_GASTO")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CATEGORIA")
        onCreate(db)
    }

    private fun insertarCategoriasIniciales(db: SQLiteDatabase) {
        val categorias = listOf(
            Triple("Alimentación", "🍽️", "#00FF00") to 800.0,
            Triple("Transporte", "🚌", "#0000FF") to 300.0,
            Triple("Entretenimiento", "🎬", "#800080") to 200.0,
            Triple("Vivienda", "🏠", "#FF0000") to 1500.0,
            Triple("Salud", "💊", "#FF0000") to 400.0,
            Triple("Café/Bebidas", "☕", "#6F4E37") to 150.0,
            Triple("Compras", "🛒", "#FFA500") to 500.0,
            Triple("Otros", "📦", "#808080") to 300.0
        )

        categorias.forEach { (info, limite) ->
            val values = ContentValues().apply {
                put(COL_NOMBRE, info.first)
                put(COL_ICONO, info.second)
                put(COL_COLOR, info.third)
                put(COL_LIMITE_MENSUAL, limite)
            }
            db.insert(TABLE_CATEGORIA, null, values)
        }
    }
}

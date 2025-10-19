package edu.pe.cibertec.evaluaciont2.repository

import android.content.ContentValues
import android.content.Context
import edu.pe.cibertec.evaluaciont2.database.MySqlLiteConnection
import edu.pe.cibertec.evaluaciont2.entity.Categoria
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

class CategoriaRepository(private val context: Context) {

    private val dbHelper = MySqlLiteConnection(context)

    private fun getIconByName(nombre: String): ImageVector {
        return when (nombre.lowercase()) {
            "alimentación", "comida" -> Icons.Filled.Lock
            "entretenimiento" -> Icons.Filled.FavoriteBorder
            "transporte" -> Icons.Filled.ShoppingCart
            "compras" -> Icons.Filled.ShoppingCart
            "vivienda", "hogar" -> Icons.Filled.Home
            "salud" -> Icons.Filled.Favorite
            "otros" -> Icons.Filled.AccountCircle
            else -> Icons.Filled.Call
        }
    }

    private fun getColorByName(nombre: String): Color {
        return when (nombre.lowercase()) {
            "comida" -> Color(0xFFFF9800)
            "entretenimiento" -> Color(0xFF03A9F4)
            "transporte" -> Color(0xFF4CAF50)
            "compras" -> Color(0xFF9C27B0)
            "hogar", "hogar" -> Color(0xFFFF5722)
            "salud" -> Color(0xFFE91E63)
            "otros" -> Color.Gray
            else -> Color.Gray
        }
    }

    fun registrarCategoria(categoria: Categoria): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(MySqlLiteConnection.COL_NOMBRE, categoria.nombre)
            put(MySqlLiteConnection.COL_ICONO, categoria.nombre.lowercase())
            put(MySqlLiteConnection.COL_COLOR, categoria.color.value.toString())
            put(MySqlLiteConnection.COL_LIMITE_MENSUAL, categoria.limiteMensual)
        }
        val result = db.insert(MySqlLiteConnection.TABLE_CATEGORIA, null, values)
        db.close()
        return result
    }

    fun listarCategoria(): List<Categoria> {
        val lista = mutableListOf<Categoria>()
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM ${MySqlLiteConnection.TABLE_CATEGORIA}", null)

        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(MySqlLiteConnection.COL_ID_CATEGORIA))
            val nombre = cursor.getString(cursor.getColumnIndexOrThrow(MySqlLiteConnection.COL_NOMBRE))
            val limite = cursor.getDouble(cursor.getColumnIndexOrThrow(MySqlLiteConnection.COL_LIMITE_MENSUAL))

            lista.add(
                Categoria(
                    idCategoria = id,
                    nombre = nombre,
                    icono = getIconByName(nombre),
                    color = getColorByName(nombre),
                    limiteMensual = limite
                )
            )
        }

        cursor.close()
        db.close()
        return lista
    }

    fun obtenerCategoria(idCategoria: Long): Categoria? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            MySqlLiteConnection.TABLE_CATEGORIA,
            null,
            "${MySqlLiteConnection.COL_ID_CATEGORIA} = ?",
            arrayOf(idCategoria.toString()),
            null,
            null,
            null
        )

        var categoria: Categoria? = null

        if (cursor.moveToFirst()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(MySqlLiteConnection.COL_ID_CATEGORIA))
            val nombre = cursor.getString(cursor.getColumnIndexOrThrow(MySqlLiteConnection.COL_NOMBRE))
            val limite = cursor.getDouble(cursor.getColumnIndexOrThrow(MySqlLiteConnection.COL_LIMITE_MENSUAL))

            categoria = Categoria(
                idCategoria = id,
                nombre = nombre,
                icono = getIconByName(nombre),
                color = getColorByName(nombre),
                limiteMensual = limite
            )
        }

        cursor.close()
        db.close()
        return categoria
    }

    fun eliminarCategoria(idCategoria: Int): Int {
        val db = dbHelper.writableDatabase
        val rows = db.delete(
            MySqlLiteConnection.TABLE_CATEGORIA,
            "${MySqlLiteConnection.COL_ID_CATEGORIA} = ?",
            arrayOf(idCategoria.toString())
        )
        db.close()
        return rows
    }

    fun actualizarCategoria(categoria: Categoria): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(MySqlLiteConnection.COL_NOMBRE, categoria.nombre)
            put(MySqlLiteConnection.COL_COLOR, categoria.color.value.toString())
            put(MySqlLiteConnection.COL_LIMITE_MENSUAL, categoria.limiteMensual)
        }
        val rows = db.update(
            MySqlLiteConnection.TABLE_CATEGORIA,
            values,
            "${MySqlLiteConnection.COL_ID_CATEGORIA} = ?",
            arrayOf(categoria.idCategoria.toString())
        )
        db.close()
        return rows
    }
}

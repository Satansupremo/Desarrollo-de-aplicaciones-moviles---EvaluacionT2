package edu.pe.cibertec.evaluaciont2.repository

import android.content.ContentValues
import android.content.Context
import edu.pe.cibertec.evaluaciont2.database.MySqlLiteConnection
import edu.pe.cibertec.evaluaciont2.entity.Categoria
import edu.pe.cibertec.evaluaciont2.entity.Gasto

class GastoRepository(
    private val context: Context,
    private val categoriaRepo: CategoriaRepository
) {

    private val dbHelper = MySqlLiteConnection(context)

    fun listarGasto(): List<Gasto> {
        val listaGastos = mutableListOf<Gasto>()
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT idGasto, monto, descripcion, fecha, idCategoria FROM gasto", null)

        if (cursor.moveToFirst()) {
            do {
                val idGasto = cursor.getInt(0)
                val monto = cursor.getDouble(1)
                val descripcion = cursor.getString(2)
                val fecha = cursor.getString(3)
                val idCategoria = cursor.getLong(4)

                val categoria = categoriaRepo.obtenerCategoria(idCategoria)

                val gasto = Gasto(
                    idGasto = idGasto,
                    monto = monto,
                    descripcion = descripcion,
                    fecha = fecha,
                    categoria = categoria
                )
                listaGastos.add(gasto)
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return listaGastos
    }

    fun registrarGasto(gasto: Gasto): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("monto", gasto.monto)
            put("descripcion", gasto.descripcion)
            put("fecha", gasto.fecha)
            put("idCategoria", gasto.categoria?.idCategoria)
        }
        val id = db.insert("gasto", null, values)
        db.close()
        return id
    }

    fun obtenerGasto(idGasto: Long): Gasto? {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT idGasto, monto, descripcion, fecha, idCategoria FROM gasto WHERE idGasto = ?",
            arrayOf(idGasto.toString())
        )

        var gasto: Gasto? = null
        if (cursor.moveToFirst()) {
            val id = cursor.getInt(0)
            val monto = cursor.getDouble(1)
            val descripcion = cursor.getString(2)
            val fecha = cursor.getString(3)
            val idCategoria = cursor.getLong(4)

            val categoria = categoriaRepo.obtenerCategoria(idCategoria)

            gasto = Gasto(
                idGasto = id,
                monto = monto,
                descripcion = descripcion,
                fecha = fecha,
                categoria = categoria
            )
        }

        cursor.close()
        db.close()
        return gasto
    }

    fun listarGastoByCategoria(categoria: Categoria): List<Gasto> {
        val listaGastos = mutableListOf<Gasto>()
        val db = dbHelper.readableDatabase

        val cursor = db.rawQuery(
            "SELECT idGasto, monto, descripcion, fecha, idCategoria FROM gasto WHERE idCategoria = ?",
            arrayOf(categoria.idCategoria.toString())
        )

        if (cursor.moveToFirst()) {
            do {
                val idGasto = cursor.getInt(0)
                val monto = cursor.getDouble(1)
                val descripcion = cursor.getString(2)
                val fecha = cursor.getString(3)
                val idCat = cursor.getLong(4)

                val cat = categoriaRepo.obtenerCategoria(idCat)

                val gasto = Gasto(
                    idGasto = idGasto,
                    monto = monto,
                    descripcion = descripcion,
                    fecha = fecha,
                    categoria = cat
                )
                listaGastos.add(gasto)
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return listaGastos
    }

    fun eliminarGasto(idGasto: Int): Int {
        val db = dbHelper.writableDatabase
        val filasAfectadas = db.delete(
            MySqlLiteConnection.TABLE_GASTO,
            "${MySqlLiteConnection.COL_ID_GASTO} = ?",
            arrayOf(idGasto.toString())
        )
        db.close()
        return filasAfectadas
    }
}

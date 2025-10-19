package edu.pe.cibertec.evaluaciont2.entity

data class Gasto(

    val idGasto: Int,
    val monto: Double,
    val descripcion: String,
    val fecha: String,
    val categoria: Categoria?
)
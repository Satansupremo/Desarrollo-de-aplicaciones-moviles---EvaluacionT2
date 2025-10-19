package edu.pe.cibertec.evaluaciont2.usecase

import edu.pe.cibertec.evaluaciont2.entity.Categoria
import edu.pe.cibertec.evaluaciont2.entity.Gasto

interface GastoUseCase {

    fun listarGasto(): List<Gasto>
    fun listarGastoByCategoria(idCategoria: Categoria): List<Gasto>
    fun registrarGasto(gasto: Gasto): Long
    fun obtenerGasto(idGasto: Long): Gasto
    fun eliminarGasto(idGasto: Int): Int
}
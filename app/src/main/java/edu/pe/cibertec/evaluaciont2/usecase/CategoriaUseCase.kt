package edu.pe.cibertec.evaluaciont2.usecase

import edu.pe.cibertec.evaluaciont2.entity.Categoria

interface CategoriaUseCase {
    fun listarCategoria(): List<Categoria>
    fun registrarCategoria(categoria: Categoria): Long
    fun obtenerCategoria(idCategoria: Long): Categoria
}
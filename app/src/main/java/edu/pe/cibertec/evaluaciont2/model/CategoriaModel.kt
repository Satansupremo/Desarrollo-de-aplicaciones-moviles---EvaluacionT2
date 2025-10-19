package edu.pe.cibertec.evaluaciont2.model

import android.content.Context
import edu.pe.cibertec.evaluaciont2.entity.Categoria
import edu.pe.cibertec.evaluaciont2.repository.CategoriaRepository
import edu.pe.cibertec.evaluaciont2.usecase.CategoriaUseCase

class CategoriaModel(context: Context) : CategoriaUseCase {

    private val categoriaRepository = CategoriaRepository(context)

    override fun listarCategoria(): List<Categoria> {
        return categoriaRepository.listarCategoria()
    }

    override fun registrarCategoria(categoria: Categoria): Long {
        return categoriaRepository.registrarCategoria(categoria)
    }

    override fun obtenerCategoria(idCategoria: Long): Categoria {
        return categoriaRepository.obtenerCategoria(idCategoria)
            ?: throw Exception("Sin categoría")
    }
}

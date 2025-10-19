package edu.pe.cibertec.evaluaciont2.model

import android.content.Context
import edu.pe.cibertec.evaluaciont2.entity.Categoria
import edu.pe.cibertec.evaluaciont2.entity.Gasto
import edu.pe.cibertec.evaluaciont2.repository.CategoriaRepository
import edu.pe.cibertec.evaluaciont2.repository.GastoRepository
import edu.pe.cibertec.evaluaciont2.usecase.GastoUseCase

class GastoModel(context: Context) : GastoUseCase {

    private val categoriaRepository = CategoriaRepository(context)

    private val gastoRepository = GastoRepository(context, categoriaRepository)

    override fun listarGasto(): List<Gasto> {
        return gastoRepository.listarGasto()
    }

    override fun listarGastoByCategoria(idCategoria: Categoria): List<Gasto> {
        return gastoRepository.listarGastoByCategoria(idCategoria)
    }

    override fun registrarGasto(gasto: Gasto): Long {
        return gastoRepository.registrarGasto(gasto)
    }

    override fun obtenerGasto(idGasto: Long): Gasto {
        return gastoRepository.obtenerGasto(idGasto)
            ?: throw Exception("Sin gasto")
    }

    override fun eliminarGasto(idGasto: Int): Int {
        return gastoRepository.eliminarGasto(idGasto)
    }

}

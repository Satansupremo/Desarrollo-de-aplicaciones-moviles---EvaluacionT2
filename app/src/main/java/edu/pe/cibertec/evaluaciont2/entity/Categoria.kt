package edu.pe.cibertec.evaluaciont2.entity

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class Categoria (
    val idCategoria: Int,
    val nombre: String,
    val icono: ImageVector,
    val color: Color,
    val limiteMensual: Double
)
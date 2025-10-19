package edu.pe.cibertec.evaluaciont2.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import edu.pe.cibertec.evaluaciont2.entity.Gasto
import edu.pe.cibertec.evaluaciont2.model.GastoModel
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisGastosScreen(context: Context, onAgregarGasto: () -> Unit) {
    val gastoModel = GastoModel(context)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var listaGastos by remember { mutableStateOf(gastoModel.listarGasto().sortedByDescending { it.fecha }) }
    var gastoSeleccionado by remember { mutableStateOf<Gasto?>(null) }
    var mostrarDialogoEliminar by remember { mutableStateOf(false) }

    val totalGeneral = listaGastos.sumOf { it.monto }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis gastos", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFD32F2F),
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = onAgregarGasto) {
                        Icon(Icons.Default.Add, contentDescription = "Agregar Gasto", tint = Color.White)
                    }
                }
            )

        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color(0xFFFDECEA)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(listaGastos) { gasto ->
                    GastoItem(gasto) {
                        gastoSeleccionado = gasto
                        mostrarDialogoEliminar = true
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFFFFCDD2), Color(0xFFEF9A9A))
                        ),
                        shape = MaterialTheme.shapes.medium
                    )
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Total", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(
                    text = "-$${String.format(Locale.getDefault(), "%.2f", totalGeneral)}",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }

    if (mostrarDialogoEliminar && gastoSeleccionado != null) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoEliminar = false },
            title = { Text("Eliminar gasto") },
            text = { Text("¿Eliminar este gasto de $${String.format(Locale.getDefault(), "%.2f", gastoSeleccionado!!.monto)}?") },
            confirmButton = {
                TextButton(onClick = {
                    gastoModel.eliminarGasto(gastoSeleccionado!!.idGasto)
                    listaGastos = gastoModel.listarGasto().sortedByDescending { it.fecha }
                    mostrarDialogoEliminar = false
                    gastoSeleccionado = null
                    scope.launch { snackbarHostState.showSnackbar("🗑️ Gasto eliminado") }
                }) { Text("Eliminar", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = {
                    mostrarDialogoEliminar = false
                    gastoSeleccionado = null
                }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun GastoItem(gasto: Gasto, onClickEliminar: () -> Unit) {
    val categoria = gasto.categoria
    val icono = when (categoria?.nombre?.lowercase()) {
        "alimentación", "comida" -> Icons.Default.ShoppingCart
        "entretenimiento", "ocio" -> Icons.Default.Lock
        "transporte" -> Icons.Default.ShoppingCart
        "hogar", "vivienda" -> Icons.Default.Home
        "salud" -> Icons.Default.Favorite
        else -> Icons.Default.Lock
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClickEliminar() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icono,
                    contentDescription = categoria?.nombre ?: "Sin categoría",
                    tint = categoria?.color ?: Color(0xFFD32F2F),
                    modifier = Modifier.size(28.dp).padding(end = 10.dp)
                )
                Column {
                    Text(
                        text = gasto.descripcion.ifBlank { categoria?.nombre ?: "Sin categoría" },
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB71C1C)
                    )
                    Text(
                        text = gasto.fecha,
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Text(
                text = "-$${String.format(Locale.getDefault(), "%.2f", gasto.monto)}",
                color = Color(0xFFD32F2F),
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

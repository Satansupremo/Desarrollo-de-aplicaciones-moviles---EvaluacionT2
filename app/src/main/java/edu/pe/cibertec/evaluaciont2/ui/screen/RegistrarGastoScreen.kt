package edu.pe.cibertec.evaluaciont2.ui

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import edu.pe.cibertec.evaluaciont2.entity.Gasto
import edu.pe.cibertec.evaluaciont2.model.CategoriaModel
import edu.pe.cibertec.evaluaciont2.model.GastoModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarGastoScreen(
    onGastoGuardado: () -> Unit,
    gastoModel: GastoModel = GastoModel(LocalContext.current),
    categoriaModel: CategoriaModel = CategoriaModel(LocalContext.current)
) {


    var montoText by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var categoriaSeleccionadaIndex by remember { mutableStateOf<Int?>(null) }
    var expanded by remember { mutableStateOf(false) }
    val categorias = remember { categoriaModel.listarCategoria() }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var mostrarValidacionDialog by remember { mutableStateOf(false) }
    var mensajeValidacion by remember { mutableStateOf("") }
    val context = LocalContext.current
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    var fecha by remember { mutableStateOf(sdf.format(Date())) }

    val calendar = Calendar.getInstance()
    val datePicker = DatePickerDialog(
        context,
        { _, y, m, d ->
            fecha = String.format(Locale.getDefault(), "%02d/%02d/%04d", d, m + 1, y)

        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Registrar gasto", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Red)
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = montoText,
                onValueChange = { montoText = it },
                label = { Text("Monto") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                textStyle = LocalTextStyle.current.copy(color = Color.Black)
            )

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                textStyle = LocalTextStyle.current.copy(color = Color.Black)
            )

            OutlinedTextField(
                value = fecha,
                onValueChange = {},
                label = { Text("Fecha") },
                readOnly = true,
                enabled = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { datePicker.show() },
                textStyle = LocalTextStyle.current.copy(color = Color.Black)
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                val selectedText = categoriaSeleccionadaIndex?.let { categorias.getOrNull(it)?.nombre }
                    ?: "- Seleccione una categoría -"
                OutlinedTextField(
                    value = selectedText,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(color = Color.Black)
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    categorias.forEachIndexed { index, cat ->
                        DropdownMenuItem(
                            text = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(cat.nombre, color = Color.Black)
                                    Text("S/${cat.limiteMensual}", color = Color.Red)
                                }
                            },
                            onClick = {
                                categoriaSeleccionadaIndex = index
                                expanded = false
                            }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val monto = montoText.toDoubleOrNull()
                    val categoriaIndex = categoriaSeleccionadaIndex
                    when {
                        monto == null || monto <= 0.0 -> {
                            mensajeValidacion = "El monto debe ser mayor a 0."
                            mostrarValidacionDialog = true
                        }
                        categoriaIndex == null -> {
                            mensajeValidacion = "Debe seleccionar una categoría."
                            mostrarValidacionDialog = true
                        }
                        else -> {
                            val cat = categorias[categoriaIndex]
                            gastoModel.registrarGasto(
                                Gasto(0, monto, descripcion, fecha, cat)
                            )
                            montoText = ""
                            descripcion = ""
                            categoriaSeleccionadaIndex = null
                            scope.launch { snackbarHostState.showSnackbar("✓ Gasto guardado correctamente") }
                            onGastoGuardado()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text("Guardar gasto", color = Color.White)
            }
        }
    }

    if (mostrarValidacionDialog) {
        AlertDialog(
            onDismissRequest = { mostrarValidacionDialog = false },
            title = { Text("Validación", color = Color.Red) },
            text = { Text(mensajeValidacion, color = Color.Black) },
            confirmButton = {
                TextButton(onClick = { mostrarValidacionDialog = false }) {
                    Text("Aceptar", color = Color.Red)
                }
            }
        )
    }
}

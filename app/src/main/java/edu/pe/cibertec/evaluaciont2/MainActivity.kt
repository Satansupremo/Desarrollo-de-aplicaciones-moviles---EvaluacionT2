package edu.pe.cibertec.evaluaciont2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import edu.pe.cibertec.evaluaciont2.ui.MisGastosScreen
import edu.pe.cibertec.evaluaciont2.ui.RegistrarGastoScreen
import edu.pe.cibertec.evaluaciont2.ui.theme.EvaluacionT2Theme
import androidx.compose.foundation.layout.padding

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            EvaluacionT2Theme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val context = LocalContext.current

    Scaffold { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "misGastos",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("registrarGasto") {
                RegistrarGastoScreen(
                    onGastoGuardado = {
                        navController.navigate("misGastos") {
                            popUpTo("misGastos") { inclusive = true }
                        }
                    }
                )
            }

            composable("misGastos") {
                MisGastosScreen(
                    context = context,
                    onAgregarGasto = {
                        navController.navigate("registrarGasto")
                    }
                )
            }
        }
    }
}

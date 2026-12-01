
package com.example.sistemacafeteria.interfaz

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sistemacafeteria.modelovista.MachineLearningViewModel

@Composable
fun PantallaMachineLearning(
    viewModel: MachineLearningViewModel,
    alVolver: () -> Unit
) {

    val respuesta = viewModel.respuesta
    val cargando = viewModel.cargando
    val mensajeError = viewModel.mensajeError

    LaunchedEffect(Unit) {
        viewModel.consultarPredicciones()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Machine Learning",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Predicción de ventas de productos")

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
            onClick = alVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver al panel principal")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                viewModel.consultarPredicciones()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando
        ) {
            Text("Actualizar predicciones")
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ESTADO DE CARGA

        if (cargando) {

            CircularProgressIndicator()

            Spacer(modifier = Modifier.height(8.dp))

            Text("Consultando información del modelo...")
        }

        // ERRORES DE CONEXIÓN O SOLICITUD

        if (mensajeError != null) {

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Error al consultar",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(mensajeError)

                    if (respuesta != null) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            "Se conservan los resultados de la consulta anterior."
                        )
                    }
                }
            }
        }

        if (respuesta != null) {

            // ESTADO GENERAL

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Estado de las predicciones",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = if (respuesta.prediccionesExitosas) {
                            "Predicciones generadas correctamente"
                        } else {
                            "Predicciones no disponibles"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(respuesta.mensaje)
                }
            }

            // HISTORIAL

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Historial de ventas",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        "Días disponibles: ${respuesta.diasHistorial ?: 0}"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "Días faltantes: ${respuesta.diasFaltantes ?: 0}"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "Predicciones guardadas: ${
                            respuesta.prediccionesGuardadas ?: "No disponible"
                        }"
                    )
                }
            }

            // EVALUACIÓN DEL MODELO

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Evaluación del modelo",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    val evaluacion = respuesta.evaluacion

                    if (evaluacion != null && evaluacion.evaluacionExitosa) {

                        Text(
                            "Estado: Evaluación completada",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            "MAE: ${evaluacion.mae ?: "No disponible"}"
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            "RMSE: ${evaluacion.rmse ?: "No disponible"}"
                        )

                    } else {

                        Text(
                            "Estado: Evaluación no completada",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            evaluacion?.mensaje
                                ?: "No se pudo obtener la evaluación del modelo."
                        )
                    }
                }
            }

            // PREDICCIONES POR PRODUCTO

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Predicciones por producto",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (respuesta.predicciones.isEmpty()) {

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Todavía no hay predicciones disponibles.",
                        modifier = Modifier.padding(16.dp)
                    )
                }

            } else {

                respuesta.predicciones.forEach { prediccion ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = prediccion.nombreProducto
                                    ?: "Producto sin nombre",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                "Estado: ${
                                    if (prediccion.prediccionExitosa) {
                                        "Predicción exitosa"
                                    } else {
                                        "Predicción fallida"
                                    }
                                }"
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                "ID: ${prediccion.idProducto ?: "No disponible"}"
                            )

                            Text(
                                "Fecha: ${
                                    prediccion.fechaPrediccion ?: "No disponible"
                                }"
                            )

                            Text(
                                "Unidades estimadas: ${
                                    prediccion.unidadesPredichas ?: "No disponible"
                                }"
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(prediccion.mensaje)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

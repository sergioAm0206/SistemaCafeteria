
package com.example.sistemacafeteria.interfaz

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sistemacafeteria.modelovista.NotificacionesViewModel

@Composable
fun PantallaNotificaciones(
    viewModel: NotificacionesViewModel,
    alVolver: () -> Unit
) {

    LaunchedEffect(Unit) {
        viewModel.consultarNotificaciones()
    }

    val notificaciones = viewModel.notificaciones

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(onClick = alVolver) {
                Text("Volver")
            }

            Text(
                text = "Notificaciones",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (viewModel.cargando) {

            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

        } else if (!viewModel.mensajeError.isNullOrBlank()) {

            Text(
                text = viewModel.mensajeError.orEmpty(),
                color = MaterialTheme.colorScheme.error
            )

        } else if (notificaciones.isEmpty()) {

            Text("No tienes notificaciones.")

        } else {

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = notificaciones,
                    key = { it.id_notificacion }
                ) { notificacion ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                if (notificacion.leida)
                                    MaterialTheme.colorScheme.surfaceVariant
                                else
                                    MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = notificacion.titulo,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(notificacion.mensaje)

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Fecha: ${notificacion.fecha_creacion}",
                                style = MaterialTheme.typography.bodySmall
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            if (notificacion.leida) {

                                Text("Leída")

                            } else {

                                Button(
                                    onClick = {
                                        viewModel.marcarNotificacionLeida(
                                            notificacion.id_notificacion
                                        )
                                    }
                                ) {
                                    Text("Marcar como leída")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

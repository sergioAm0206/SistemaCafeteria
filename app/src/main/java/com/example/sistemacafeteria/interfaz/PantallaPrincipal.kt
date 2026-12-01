
package com.example.sistemacafeteria.interfaz

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sistemacafeteria.modelo.Usuario

@Composable
fun PantallaPrincipal(
    usuario: Usuario,
    alCerrarSesion: () -> Unit,
    alGestionarPedidos: () -> Unit,
    alConsultarProductos: () -> Unit,
    alGestionarProductos: () -> Unit,
    alGestionarUsuarios: () -> Unit,
    alConsultarEstadisticas: () -> Unit,
    alConsultarMachineLearning: () -> Unit,
    alConsultarNotificaciones: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Sistema Cafetería",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "¡Bienvenido, ${usuario.nombre}!",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "Correo: ${usuario.correo}")
        Text(text = "Rol: ${usuario.rol}")

        Spacer(modifier = Modifier.height(32.dp))

        when (usuario.rol) {

            "Cliente" -> {

                Text(
                    text = "Panel de Cliente",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Aquí podrás consultar productos y realizar pedidos."
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = alConsultarProductos,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ver catálogo de productos")
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = alConsultarNotificaciones,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mis notificaciones")
                }
            }

            "Administrador" -> {

                Text(
                    text = if (usuario.id_usuario == 1)
                        "Panel de Administrador Principal"
                    else
                        "Panel de Administrador",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Aquí podrás gestionar los pedidos y productos."
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = alGestionarPedidos,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Gestionar pedidos")
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = alGestionarProductos,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Gestionar productos")
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = alConsultarNotificaciones,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mis notificaciones")
                }

                // Acceso exclusivo para el administrador principal.
                if (usuario.id_usuario == 1) {

                    Spacer(modifier = Modifier.height(20.dp))

                    HorizontalDivider()

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Administración principal",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = alGestionarUsuarios,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Gestionar usuarios")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = alConsultarEstadisticas,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Consultar estadísticas")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "También tienes acceso a Machine Learning.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = alConsultarMachineLearning,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Consultar Machine Learning")
                    }
                }
            }

            else -> {
                Text("Rol de usuario no reconocido.")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = alCerrarSesion,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar sesión")
        }
    }
}

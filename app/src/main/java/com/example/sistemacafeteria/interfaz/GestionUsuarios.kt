
package com.example.sistemacafeteria.interfaz

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import com.example.sistemacafeteria.modelo.DatosCrearUsuario
import com.example.sistemacafeteria.modelo.Usuario
import com.example.sistemacafeteria.modelovista.UsuariosViewModel

@Composable
fun PantallaGestionUsuarios(
    alVolver: () -> Unit,
    usuariosViewModel: UsuariosViewModel
) {

    val usuarios = usuariosViewModel.usuarios
    val cargando = usuariosViewModel.cargando
    val mensajeError = usuariosViewModel.mensajeError
    val mensajeExito = usuariosViewModel.mensajeExito

    var mostrarFormulario by remember { mutableStateOf(false) }
    var usuarioSeleccionado by remember { mutableStateOf<Usuario?>(null) }

    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        usuariosViewModel.limpiarMensajes()
        usuariosViewModel.consultarUsuarios()
    }

    LaunchedEffect(mensajeExito) {
        if (mensajeExito != null) {
            mostrarFormulario = false
            nombre = ""
            apellido = ""
            correo = ""
            password = ""
            telefono = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = alVolver) {
                Text("Volver")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Gestión de usuarios",
                style = MaterialTheme.typography.titleLarge
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Administrador principal",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                usuariosViewModel.limpiarMensajes()
                mostrarFormulario = !mostrarFormulario
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando
        ) {
            Text(
                if (mostrarFormulario) "Cancelar registro"
                else "Registrar nuevo usuario"
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        mensajeError?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        mensajeExito?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (mostrarFormulario) {

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Registrar usuario",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = apellido,
                        onValueChange = { apellido = it },
                        label = { Text("Apellido") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = correo,
                        onValueChange = { correo = it },
                        label = { Text("Correo electrónico") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Contraseña") },
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = telefono,
                        onValueChange = { telefono = it },
                        label = { Text("Teléfono (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            usuariosViewModel.crearUsuario(
                                DatosCrearUsuario(
                                    nombre = nombre.trim(),
                                    apellido = apellido.trim(),
                                    correo = correo.trim(),
                                    password = password,
                                    telefono = telefono.trim()
                                        .takeIf { it.isNotEmpty() }
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !cargando &&
                                nombre.isNotBlank() &&
                                apellido.isNotBlank() &&
                                correo.isNotBlank() &&
                                password.isNotBlank()
                    ) {
                        Text("Guardar usuario")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        if (cargando) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        Text(
            text = "Usuarios registrados (${usuarios.size})",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                usuariosViewModel.consultarUsuarios()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando
        ) {
            Text("Actualizar lista")
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            items(
                items = usuarios,
                key = { it.id_usuario }
            ) { usuario ->

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = "${usuario.nombre} ${usuario.apellido}",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text("ID: ${usuario.id_usuario}")
                        Text("Correo: ${usuario.correo}")
                        Text("Teléfono: ${usuario.telefono ?: "No registrado"}")
                        Text("Rol: ${usuario.rol}")

                        Text(
                            "Estado: ${
                                if (usuario.activo) "Activo" else "Inactivo"
                            }"
                        )

                        Text("Fecha de registro: ${usuario.fecha_registro}")

                        if (
                            usuario.rol == "Cliente" &&
                            usuario.activo
                        ) {

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = {
                                    usuarioSeleccionado = usuario
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !cargando
                            ) {
                                Text("Promover a administrador")
                            }
                        }
                    }
                }
            }
        }
    }

    usuarioSeleccionado?.let { usuario ->

        AlertDialog(
            onDismissRequest = {
                usuarioSeleccionado = null
            },
            title = {
                Text("Confirmar promoción")
            },
            text = {
                Text(
                    "¿Deseas convertir a ${usuario.nombre} ${usuario.apellido} " +
                            "en administrador?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        usuariosViewModel.promoverCliente(
                            usuario.id_usuario
                        )
                        usuarioSeleccionado = null
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        usuarioSeleccionado = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

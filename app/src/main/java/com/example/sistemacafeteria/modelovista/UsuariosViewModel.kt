
package com.example.sistemacafeteria.modelovista

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.sistemacafeteria.datos.UsuariosRepository
import com.example.sistemacafeteria.modelo.DatosCrearUsuario
import com.example.sistemacafeteria.modelo.Usuario
import kotlinx.coroutines.launch

class UsuariosViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = UsuariosRepository(application)

    var usuarios by mutableStateOf<List<Usuario>>(emptyList())
        private set

    var cargando by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var mensajeExito by mutableStateOf<String?>(null)
        private set

    // Consultar usuarios registrados.
    fun consultarUsuarios() {
        if (cargando) return

        viewModelScope.launch {
            cargando = true
            mensajeError = null
            mensajeExito = null

            try {
                cargarUsuarios()
            } catch (e: Exception) {
                mensajeError = e.message
                    ?: "Error al conectar con el servidor."
            } finally {
                cargando = false
            }
        }
    }

    // Obtener la lista actualizada.
    private suspend fun cargarUsuarios() {
        val respuesta = repository.consultarUsuarios()

        if (respuesta.isSuccessful) {
            usuarios = respuesta.body() ?: emptyList()
        } else {
            mensajeError = when (respuesta.code()) {
                401 -> "La sesión ha expirado. Inicia sesión nuevamente."
                403 -> "No tienes permiso para consultar los usuarios."
                else -> "No se pudieron consultar los usuarios."
            }
        }
    }

    // Registrar un nuevo usuario.
    fun crearUsuario(datos: DatosCrearUsuario) {
        if (cargando) return

        viewModelScope.launch {
            cargando = true
            mensajeError = null
            mensajeExito = null

            try {
                val respuesta = repository.crearUsuario(datos)

                if (respuesta.isSuccessful) {
                    cargarUsuarios()

                    if (mensajeError == null) {
                        mensajeExito = "Usuario registrado correctamente."
                    }
                } else {
                    mensajeError = when (respuesta.code()) {
                        400 -> "Los datos del usuario no son válidos."
                        401 -> "La sesión ha expirado. Inicia sesión nuevamente."
                        403 -> "No tienes permiso para registrar usuarios."
                        409 -> "Ya existe un usuario con ese correo."
                        else -> "No se pudo registrar el usuario."
                    }
                }
            } catch (e: Exception) {
                mensajeError = e.message
                    ?: "Error al conectar con el servidor."
            } finally {
                cargando = false
            }
        }
    }

    // Promover un cliente a administrador.
    fun promoverCliente(idUsuario: Int) {
        if (cargando) return

        viewModelScope.launch {
            cargando = true
            mensajeError = null
            mensajeExito = null

            try {
                val respuesta = repository.promoverCliente(idUsuario)

                if (respuesta.isSuccessful) {
                    cargarUsuarios()

                    if (mensajeError == null) {
                        mensajeExito = respuesta.body()?.mensaje
                            ?: "Usuario promovido correctamente."
                    }
                } else {
                    mensajeError = when (respuesta.code()) {
                        401 -> "La sesión ha expirado. Inicia sesión nuevamente."
                        403 -> "Solo el administrador principal puede promover usuarios."
                        404 -> "No se encontró el usuario seleccionado."
                        else -> "No se pudo promover al usuario."
                    }
                }
            } catch (e: Exception) {
                mensajeError = e.message
                    ?: "Error al conectar con el servidor."
            } finally {
                cargando = false
            }
        }
    }

    // Limpiar mensajes.
    fun limpiarMensajes() {
        mensajeError = null
        mensajeExito = null
    }
}

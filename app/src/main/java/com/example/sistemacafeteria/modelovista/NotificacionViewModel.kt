
package com.example.sistemacafeteria.modelovista

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sistemacafeteria.datos.NotificacionRepository
import com.example.sistemacafeteria.modelo.Notificacion
import kotlinx.coroutines.launch
import java.io.IOException

class NotificacionViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = NotificacionRepository(
        application.applicationContext
    )

    // Lista de todas las notificaciones.
    var notificaciones by mutableStateOf<List<Notificacion>>(emptyList())
        private set

    // Lista de notificaciones no leídas.
    var notificacionesNoLeidas by mutableStateOf<List<Notificacion>>(emptyList())
        private set

    // Estados de la pantalla.
    var cargando by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var mensajeExito by mutableStateOf<String?>(null)
        private set

    // Consultar todas las notificaciones.
    fun consultarNotificaciones() {

        if (cargando) return

        viewModelScope.launch {

            cargando = true
            mensajeError = null

            try {

                val respuesta = repository.consultarNotificaciones()

                if (!respuesta.isSuccessful) {
                    mensajeError = obtenerMensajeError(respuesta.code())
                    return@launch
                }

                notificaciones = respuesta.body() ?: emptyList()

            } catch (e: IOException) {

                mensajeError = "No se pudo conectar con el servidor."

            } catch (e: Exception) {

                mensajeError = e.message
                    ?: "Ocurrió un error inesperado."

            } finally {

                cargando = false
            }
        }
    }

    // Consultar las notificaciones no leídas.
    fun consultarNotificacionesNoLeidas() {

        viewModelScope.launch {

            mensajeError = null

            try {

                val respuesta =
                    repository.consultarNotificacionesNoLeidas()

                if (!respuesta.isSuccessful) {
                    mensajeError = obtenerMensajeError(respuesta.code())
                    return@launch
                }

                notificacionesNoLeidas =
                    respuesta.body() ?: emptyList()

            } catch (e: IOException) {

                mensajeError = "No se pudo conectar con el servidor."

            } catch (e: Exception) {

                mensajeError = e.message
                    ?: "Ocurrió un error inesperado."
            }
        }
    }

    // Marcar una notificación como leída.
    fun marcarComoLeida(idNotificacion: Int) {

        viewModelScope.launch {

            mensajeError = null
            mensajeExito = null

            try {

                val respuesta =
                    repository.marcarComoLeida(idNotificacion)

                if (!respuesta.isSuccessful) {
                    mensajeError = obtenerMensajeError(respuesta.code())
                    return@launch
                }

                // Actualizar la notificación en la lista general.
                notificaciones = notificaciones.map { notificacion ->
                    if (notificacion.id_notificacion == idNotificacion) {
                        notificacion.copy(leida = true)
                    } else {
                        notificacion
                    }
                }

                // Actualizar la lista de no leídas.
                notificacionesNoLeidas =
                    notificacionesNoLeidas.filter {
                        it.id_notificacion != idNotificacion
                    }

                mensajeExito = "Notificación marcada como leída."

            } catch (e: IOException) {

                mensajeError = "No se pudo conectar con el servidor."

            } catch (e: Exception) {

                mensajeError = e.message
                    ?: "Ocurrió un error inesperado."
            }
        }
    }

    // Obtener mensajes según el código HTTP.
    private fun obtenerMensajeError(codigo: Int): String {

        return when (codigo) {

            401 -> "La sesión ha expirado. Inicia sesión nuevamente."

            403 -> "No tienes permiso para consultar las notificaciones."

            404 -> "No se encontró la notificación solicitada."

            else -> "Error al consultar las notificaciones: $codigo"
        }
    }
}

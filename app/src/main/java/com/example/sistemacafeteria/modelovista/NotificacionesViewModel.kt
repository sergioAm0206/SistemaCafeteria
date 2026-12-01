
package com.example.sistemacafeteria.modelovista

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sistemacafeteria.datos.PedidosRepository
import com.example.sistemacafeteria.modelo.Notificacion
import kotlinx.coroutines.launch

class NotificacionesViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = PedidosRepository(application)

    // Todas las notificaciones del usuario.
    var notificaciones by mutableStateOf<List<Notificacion>>(emptyList())
        private set

    // Notificaciones pendientes de lectura.
    var notificacionesNoLeidas by mutableStateOf<List<Notificacion>>(emptyList())
        private set

    // Estado de carga.
    var cargando by mutableStateOf(false)
        private set

    // Mensajes de error.
    var mensajeError by mutableStateOf<String?>(null)
        private set

    // Mensajes de éxito.
    var mensajeExito by mutableStateOf<String?>(null)
        private set

    // Consultar todas las notificaciones.
    fun consultarNotificaciones() {

        viewModelScope.launch {

            cargando = true
            mensajeError = null

            try {

                val respuesta = repository.consultarNotificaciones()

                if (respuesta.isSuccessful) {

                    notificaciones = respuesta.body() ?: emptyList()

                    notificacionesNoLeidas =
                        notificaciones.filter { !it.leida }

                } else {

                    mensajeError =
                        "Error al consultar notificaciones: ${respuesta.code()}"
                }

            } catch (e: Exception) {

                mensajeError =
                    "No se pudieron consultar las notificaciones."

            } finally {

                cargando = false
            }
        }
    }

    // Consultar solamente las notificaciones no leídas.
    fun consultarNotificacionesNoLeidas() {

        viewModelScope.launch {

            cargando = true
            mensajeError = null

            try {

                val respuesta =
                    repository.consultarNotificacionesNoLeidas()

                if (respuesta.isSuccessful) {

                    notificacionesNoLeidas =
                        respuesta.body() ?: emptyList()

                } else {

                    mensajeError =
                        "Error al consultar notificaciones no leídas: ${respuesta.code()}"
                }

            } catch (e: Exception) {

                mensajeError =
                    "No se pudieron consultar las notificaciones no leídas."

            } finally {

                cargando = false
            }
        }
    }

    // Marcar una notificación como leída.
    fun marcarNotificacionLeida(idNotificacion: Int) {

        viewModelScope.launch {

            mensajeError = null
            mensajeExito = null

            try {

                val respuesta =
                    repository.marcarNotificacionLeida(idNotificacion)

                if (respuesta.isSuccessful) {

                    // Actualizar la lista local.
                    notificaciones = notificaciones.map { notificacion ->

                        if (notificacion.id_notificacion == idNotificacion) {
                            notificacion.copy(leida = true)
                        } else {
                            notificacion
                        }
                    }

                    // Quitarla de la lista de no leídas.
                    notificacionesNoLeidas =
                        notificacionesNoLeidas.filter {
                            it.id_notificacion != idNotificacion
                        }

                    mensajeExito =
                        "Notificación marcada como leída."

                } else {

                    mensajeError =
                        "No se pudo marcar la notificación: ${respuesta.code()}"
                }

            } catch (e: Exception) {

                mensajeError =
                    "Ocurrió un error al actualizar la notificación."
            }
        }
    }
}

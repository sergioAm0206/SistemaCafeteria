
package com.example.sistemacafeteria.datos

import android.content.Context
import com.example.sistemacafeteria.modelo.Notificacion
import com.example.sistemacafeteria.red.ClienteRetrofit
import com.example.sistemacafeteria.red.RespuestaMensaje
import com.example.sistemacafeteria.seguridad.AlmacenamientoSeguro
import retrofit2.Response

class NotificacionRepository(
    private val context: Context
) {

    private val api = ClienteRetrofit.instancia

    // Obtener el token de autenticación.
    private fun obtenerToken(): String {

        val token = AlmacenamientoSeguro.obtenerToken(context)

        if (token.isNullOrBlank()) {
            throw IllegalStateException(
                "No hay una sesión activa"
            )
        }

        return "Bearer $token"
    }

    // Consultar todas las notificaciones.
    suspend fun consultarNotificaciones(): Response<List<Notificacion>> {
        return api.consultarNotificaciones(
            obtenerToken()
        )
    }

    // Consultar las notificaciones no leídas.
    suspend fun consultarNotificacionesNoLeidas(): Response<List<Notificacion>> {
        return api.consultarNotificacionesNoLeidas(
            obtenerToken()
        )
    }

    // Marcar una notificación como leída.
    suspend fun marcarComoLeida(
        idNotificacion: Int
    ): Response<RespuestaMensaje> {
        return api.marcarNotificacionLeida(
            obtenerToken(),
            idNotificacion
        )
    }
}

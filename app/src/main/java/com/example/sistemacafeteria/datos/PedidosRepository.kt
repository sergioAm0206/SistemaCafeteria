
package com.example.sistemacafeteria.datos

import android.content.Context
import com.example.sistemacafeteria.modelo.Pedido
import com.example.sistemacafeteria.modelo.Notificacion
import com.example.sistemacafeteria.modelo.DatosCrearPedido
import com.example.sistemacafeteria.red.ClienteRetrofit
import com.example.sistemacafeteria.red.DatosActualizarEstado
import com.example.sistemacafeteria.red.RespuestaMensaje
import com.example.sistemacafeteria.seguridad.AlmacenamientoSeguro
import retrofit2.Response

class PedidosRepository(
    private val context: Context
) {

    private val api = ClienteRetrofit.instancia

    // Obtener el token de autorización.
    private fun obtenerTokenAutorizacion(): String? {
        val token = AlmacenamientoSeguro.obtenerToken(context)
        return token?.let { "Bearer $it" }
    }

    // Crear un pedido como cliente.
    suspend fun crearPedido(
        datos: DatosCrearPedido
    ): Response<Pedido> {

        val token = obtenerTokenAutorizacion()
            ?: throw IllegalStateException("No hay una sesión activa")

        return api.crearPedido(
            token,
            datos
        )
    }

    // Consultar todos los pedidos.
    suspend fun consultarPedidos(): Response<List<Pedido>> {

        val token = obtenerTokenAutorizacion()
            ?: throw IllegalStateException("No hay una sesión activa")

        return api.consultarPedidos(token)
    }

    // Consultar pedidos pendientes.
    suspend fun consultarPedidosPendientes(): Response<List<Pedido>> {

        val token = obtenerTokenAutorizacion()
            ?: throw IllegalStateException("No hay una sesión activa")

        return api.consultarPedidosPendientes(token)
    }

    // Actualizar el estado de un pedido.
    suspend fun actualizarEstadoPedido(
        idPedido: Int,
        estado: String
    ): Response<Pedido> {

        val token = obtenerTokenAutorizacion()
            ?: throw IllegalStateException("No hay una sesión activa")

        val datos = DatosActualizarEstado(estado)

        return api.actualizarEstadoPedido(
            token,
            idPedido,
            datos
        )
    }

    // Consultar todas las notificaciones.
    suspend fun consultarNotificaciones(): Response<List<Notificacion>> {

        val token = obtenerTokenAutorizacion()
            ?: throw IllegalStateException("No hay una sesión activa")

        return api.consultarNotificaciones(token)
    }

    // Consultar notificaciones no leídas.
    suspend fun consultarNotificacionesNoLeidas(): Response<List<Notificacion>> {

        val token = obtenerTokenAutorizacion()
            ?: throw IllegalStateException("No hay una sesión activa")

        return api.consultarNotificacionesNoLeidas(token)
    }

    // Marcar una notificación como leída.
    suspend fun marcarNotificacionLeida(
        idNotificacion: Int
    ): Response<RespuestaMensaje> {

        val token = obtenerTokenAutorizacion()
            ?: throw IllegalStateException("No hay una sesión activa")

        return api.marcarNotificacionLeida(
            token,
            idNotificacion
        )
    }
}


package com.example.sistemacafeteria.datos

import android.content.Context
import com.example.sistemacafeteria.modelo.DatosCrearUsuario
import com.example.sistemacafeteria.red.ClienteRetrofit
import com.example.sistemacafeteria.seguridad.AlmacenamientoSeguro

class UsuariosRepository(context: Context) {

    private val api = ClienteRetrofit.instancia

    private val contexto = context.applicationContext

    // Obtener el token de autorización.
    private fun obtenerTokenAutorizacion(): String {

        val token = AlmacenamientoSeguro.obtenerToken(contexto)

        if (token.isNullOrBlank()) {
            throw IllegalStateException(
                "No hay una sesión activa. Inicia sesión nuevamente."
            )
        }

        return "Bearer $token"
    }

    // Consultar todos los usuarios.
    suspend fun consultarUsuarios() =
        api.consultarUsuarios(
            obtenerTokenAutorizacion()
        )

    // Registrar un nuevo usuario.
    suspend fun crearUsuario(
        datos: DatosCrearUsuario
    ) = api.crearUsuario(
        obtenerTokenAutorizacion(),
        datos
    )

    // Promover un cliente a administrador.
    suspend fun promoverCliente(
        idUsuario: Int
    ) = api.promoverCliente(
        obtenerTokenAutorizacion(),
        idUsuario
    )
}

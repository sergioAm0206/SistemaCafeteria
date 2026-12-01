
package com.example.sistemacafeteria.datos

import android.content.Context
import com.example.sistemacafeteria.modelo.Producto
import com.example.sistemacafeteria.modelo.DatosCrearProducto
import com.example.sistemacafeteria.modelo.DatosActualizarProducto
import com.example.sistemacafeteria.red.ClienteRetrofit
import com.example.sistemacafeteria.red.RespuestaMensaje
import com.example.sistemacafeteria.seguridad.AlmacenamientoSeguro
import retrofit2.Response

class ProductosRepository(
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

    // Consultar todos los productos.
    suspend fun consultarProductos(): Response<List<Producto>> {
        return api.consultarProductos(obtenerToken())
    }

    // Consultar las categorías.
    suspend fun consultarCategorias(): Response<List<String>> {
        return api.consultarCategorias(obtenerToken())
    }

    // Registrar un producto nuevo.
    suspend fun registrarProducto(
        datos: DatosCrearProducto
    ): Response<Producto> {
        return api.registrarProducto(
            obtenerToken(),
            datos
        )
    }

    // Actualizar un producto existente.
    suspend fun actualizarProducto(
        idProducto: Int,
        datos: DatosActualizarProducto
    ): Response<Producto> {
        return api.actualizarProducto(
            obtenerToken(),
            idProducto,
            datos
        )
    }

    // Eliminar un producto existente.
    suspend fun eliminarProducto(
        idProducto: Int
    ): Response<RespuestaMensaje> {
        return api.eliminarProducto(
            obtenerToken(),
            idProducto
        )
    }
}

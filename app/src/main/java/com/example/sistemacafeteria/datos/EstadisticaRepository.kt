
package com.example.sistemacafeteria.datos

import android.content.Context
import com.example.sistemacafeteria.modelo.ResumenEstadisticas
import com.example.sistemacafeteria.modelo.ProductoMasVendido
import com.example.sistemacafeteria.modelo.VentaDiaria
import com.example.sistemacafeteria.modelo.VentaPorCategoria
import com.example.sistemacafeteria.modelo.HorarioDemanda
import com.example.sistemacafeteria.red.ClienteRetrofit
import com.example.sistemacafeteria.seguridad.AlmacenamientoSeguro
import retrofit2.Response

class EstadisticaRepository(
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

    // Consultar el resumen general de ventas.
    suspend fun consultarResumen(): Response<ResumenEstadisticas> {
        return api.consultarResumenEstadisticas(
            obtenerToken()
        )
    }

    // Consultar los productos más vendidos.
    suspend fun consultarProductosMasVendidos(): Response<List<ProductoMasVendido>> {
        return api.consultarProductosMasVendidos(
            obtenerToken()
        )
    }

    // Consultar las ventas diarias.
    suspend fun consultarVentasDiarias(): Response<List<VentaDiaria>> {
        return api.consultarVentasDiarias(
            obtenerToken()
        )
    }

    // Consultar las ventas por categoría.
    suspend fun consultarVentasPorCategoria(): Response<List<VentaPorCategoria>> {
        return api.consultarVentasPorCategoria(
            obtenerToken()
        )
    }

    // Consultar los horarios con mayor demanda.
    suspend fun consultarHorariosDemanda(): Response<List<HorarioDemanda>> {
        return api.consultarHorariosDemanda(
            obtenerToken()
        )
    }
}

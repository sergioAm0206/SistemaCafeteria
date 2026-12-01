
package com.example.sistemacafeteria.modelovista

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sistemacafeteria.datos.EstadisticaRepository
import com.example.sistemacafeteria.modelo.ResumenEstadisticas
import com.example.sistemacafeteria.modelo.ProductoMasVendido
import com.example.sistemacafeteria.modelo.VentaDiaria
import com.example.sistemacafeteria.modelo.VentaPorCategoria
import com.example.sistemacafeteria.modelo.HorarioDemanda
import kotlinx.coroutines.launch
import java.io.IOException

class EstadisticaViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = EstadisticaRepository(
        application.applicationContext
    )

    // Resultados de las estadísticas.

    var resumen by mutableStateOf<ResumenEstadisticas?>(null)
        private set

    var productosMasVendidos by mutableStateOf<List<ProductoMasVendido>>(emptyList())
        private set

    var ventasDiarias by mutableStateOf<List<VentaDiaria>>(emptyList())
        private set

    var ventasPorCategoria by mutableStateOf<List<VentaPorCategoria>>(emptyList())
        private set

    var horariosDemanda by mutableStateOf<List<HorarioDemanda>>(emptyList())
        private set

    // Estados de la pantalla.

    var cargando by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    // Consultar todas las estadísticas.
    fun consultarEstadisticas() {

        // Evitar solicitudes simultáneas.
        if (cargando) return

        viewModelScope.launch {

            cargando = true
            mensajeError = null

            try {

                // Consultar el resumen general.
                val respuestaResumen = repository.consultarResumen()

                if (!respuestaResumen.isSuccessful) {
                    mensajeError = obtenerMensajeError(
                        respuestaResumen.code()
                    )
                    return@launch
                }

                resumen = respuestaResumen.body()

                if (resumen == null) {
                    mensajeError = "El servidor no devolvió el resumen de ventas."
                    return@launch
                }

                // Consultar los productos más vendidos.
                val respuestaProductos =
                    repository.consultarProductosMasVendidos()

                if (!respuestaProductos.isSuccessful) {
                    mensajeError = obtenerMensajeError(
                        respuestaProductos.code()
                    )
                    return@launch
                }

                productosMasVendidos =
                    respuestaProductos.body() ?: emptyList()

                // Consultar las ventas diarias.
                val respuestaVentas =
                    repository.consultarVentasDiarias()

                if (!respuestaVentas.isSuccessful) {
                    mensajeError = obtenerMensajeError(
                        respuestaVentas.code()
                    )
                    return@launch
                }

                ventasDiarias =
                    respuestaVentas.body() ?: emptyList()

                // Consultar las ventas por categoría.
                val respuestaCategorias =
                    repository.consultarVentasPorCategoria()

                if (!respuestaCategorias.isSuccessful) {
                    mensajeError = obtenerMensajeError(
                        respuestaCategorias.code()
                    )
                    return@launch
                }

                ventasPorCategoria =
                    respuestaCategorias.body() ?: emptyList()

                // Consultar los horarios con mayor demanda.
                val respuestaHorarios =
                    repository.consultarHorariosDemanda()

                if (!respuestaHorarios.isSuccessful) {
                    mensajeError = obtenerMensajeError(
                        respuestaHorarios.code()
                    )
                    return@launch
                }

                horariosDemanda =
                    respuestaHorarios.body() ?: emptyList()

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

    // Obtener mensajes según el código HTTP.
    private fun obtenerMensajeError(codigo: Int): String {

        return when (codigo) {

            401 -> "La sesión ha expirado. Inicia sesión nuevamente."

            403 -> "No tienes permiso para consultar las estadísticas."

            else -> "Error al consultar las estadísticas: $codigo"
        }
    }
}


package com.example.sistemacafeteria.modelovista

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sistemacafeteria.datos.MachineLearningRepository
import com.example.sistemacafeteria.modelo.RespuestaPredicciones
import kotlinx.coroutines.launch
import java.io.IOException

class MachineLearningViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = MachineLearningRepository(
        application.applicationContext
    )

    var respuesta by mutableStateOf<RespuestaPredicciones?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    // Consultar las predicciones del backend.
    fun consultarPredicciones() {

        // Evitar solicitudes simultáneas.
        if (cargando) return

        viewModelScope.launch {

            cargando = true
            mensajeError = null

            try {
                val response = repository.consultarPredicciones()

                if (response.isSuccessful) {

                    respuesta = response.body()

                    if (respuesta == null) {
                        mensajeError =
                            "El servidor no devolvió información."
                    }

                } else {

                    mensajeError = when (response.code()) {
                        401 -> "La sesión ha expirado. Inicia sesión nuevamente."
                        403 -> "No tienes permiso para consultar las predicciones."
                        else -> "Error al consultar las predicciones: ${response.code()}"
                    }
                }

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
}

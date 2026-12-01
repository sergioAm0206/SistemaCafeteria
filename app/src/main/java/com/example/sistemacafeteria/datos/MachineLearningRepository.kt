
package com.example.sistemacafeteria.datos

import android.content.Context
import com.example.sistemacafeteria.modelo.RespuestaPredicciones
import com.example.sistemacafeteria.red.ClienteRetrofit
import com.example.sistemacafeteria.seguridad.AlmacenamientoSeguro
import retrofit2.Response

class MachineLearningRepository(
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

    // Consultar las predicciones de Machine Learning.
    suspend fun consultarPredicciones(): Response<RespuestaPredicciones> {
        return api.consultarPredicciones(
            obtenerToken()
        )
    }
}

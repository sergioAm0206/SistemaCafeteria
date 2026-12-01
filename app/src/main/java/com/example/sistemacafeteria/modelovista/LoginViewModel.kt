
package com.example.sistemacafeteria.modelovista

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sistemacafeteria.modelo.DatosLogin
import com.example.sistemacafeteria.modelo.Usuario
import com.example.sistemacafeteria.red.ClienteRetrofit
import com.example.sistemacafeteria.seguridad.AlmacenamientoSeguro
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    var cargando by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var usuario by mutableStateOf<Usuario?>(null)
        private set

    var inicioExitoso by mutableStateOf(false)
        private set

    fun iniciarSesion(correo: String, password: String) {

        if (correo.isBlank() || password.isBlank()) {
            mensajeError = "Completa todos los campos."
            return
        }

        viewModelScope.launch {

            cargando = true
            mensajeError = null
            inicioExitoso = false

            try {
                val respuesta = ClienteRetrofit.instancia.iniciarSesion(
                    DatosLogin(correo, password)
                )

                if (respuesta.isSuccessful) {

                    val datos = respuesta.body()

                    if (datos != null) {

                        AlmacenamientoSeguro.guardarToken(
                            getApplication(),
                            datos.access_token
                        )

                        usuario = datos.usuario
                        inicioExitoso = true

                    } else {
                        mensajeError = "El servidor no devolvió información."
                    }

                } else {
                    mensajeError = when (respuesta.code()) {
                        401 -> "Correo o contraseña incorrectos."
                        403 -> "No tienes permiso para acceder."
                        else -> "Error del servidor: ${respuesta.code()}"
                    }
                }

            } catch (e: Exception) {
                mensajeError = "No se pudo conectar con el servidor."
            } finally {
                cargando = false
            }
        }
    }

    fun cerrarSesion() {
        AlmacenamientoSeguro.eliminarToken(getApplication())
        usuario = null
        mensajeError = null
        inicioExitoso = false
    }
}

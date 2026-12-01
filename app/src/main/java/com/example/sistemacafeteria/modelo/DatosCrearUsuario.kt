
package com.example.sistemacafeteria.modelo

data class DatosCrearUsuario(
    val nombre: String,
    val apellido: String,
    val correo: String,
    val password: String,
    val telefono: String? = null
)

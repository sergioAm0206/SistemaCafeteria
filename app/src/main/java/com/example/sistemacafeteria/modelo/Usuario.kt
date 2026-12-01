
package com.example.sistemacafeteria.modelo

data class Usuario(
    val id_usuario: Int,
    val nombre: String,
    val apellido: String,
    val correo: String,
    val telefono: String?,
    val rol: String,
    val activo: Boolean,
    val fecha_registro: String,
    val fecha_actualizacion: String
)

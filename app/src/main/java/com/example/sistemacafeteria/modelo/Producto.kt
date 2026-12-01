
package com.example.sistemacafeteria.modelo

data class Producto(
    val id_producto: Int,
    val nombre: String,
    val descripcion: String?,
    val categoria: String,
    val precio: Double,
    val imagen_url: String?,
    val disponible: Boolean,
    val fecha_creacion: String,
    val fecha_actualizacion: String
)

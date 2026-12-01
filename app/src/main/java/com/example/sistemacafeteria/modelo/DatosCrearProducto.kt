package com.example.sistemacafeteria.modelo

data class DatosCrearProducto(
    val nombre: String,
    val descripcion: String?,
    val categoria: String,
    val precio: Double,
    val imagen_url: String?,
    val disponible: Boolean
)
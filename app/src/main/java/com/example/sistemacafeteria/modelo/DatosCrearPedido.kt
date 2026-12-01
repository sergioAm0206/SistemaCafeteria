
package com.example.sistemacafeteria.modelo

data class DatosCrearPedido(
    val detalles: List<DetalleCrearPedido>,
    val observaciones: String? = null
)

data class DetalleCrearPedido(
    val id_producto: Int,
    val cantidad: Int
)

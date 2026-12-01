
package com.example.sistemacafeteria.modelo

import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

// Información de cada producto dentro de un pedido.
data class DetallePedido(

    @SerializedName("id_detalle")
    val idDetalle: Int,

    @SerializedName("id_pedido")
    val idPedido: Int,

    @SerializedName("id_producto")
    val idProducto: Int,

    @SerializedName("nombre_producto")
    val nombreProducto: String,

    val cantidad: Int,

    @SerializedName("precio_unitario")
    val precioUnitario: BigDecimal,

    val subtotal: BigDecimal
)

// Información completa de un pedido.
data class Pedido(

    @SerializedName("id_pedido")
    val idPedido: Int,

    @SerializedName("id_cliente")
    val idCliente: Int,

    @SerializedName("id_administrador")
    val idAdministrador: Int?,

    val estado: String,

    val total: BigDecimal,

    @SerializedName("visible_en_historial")
    val visibleEnHistorial: Boolean,

    @SerializedName("fecha_creacion")
    val fechaCreacion: String,

    @SerializedName("fecha_inicio_preparacion")
    val fechaInicioPreparacion: String?,

    @SerializedName("fecha_listo")
    val fechaListo: String?,

    @SerializedName("fecha_entrega")
    val fechaEntrega: String?,

    val observaciones: String?,

    val detalles: List<DetallePedido>
)

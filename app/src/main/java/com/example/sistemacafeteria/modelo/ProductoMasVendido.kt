package com.example.sistemacafeteria.modelo

import com.google.gson.annotations.SerializedName

data class ProductoMasVendido(

    @SerializedName("id_producto")
    val idProducto: Int,

    @SerializedName("nombre_producto")
    val nombreProducto: String,

    @SerializedName("cantidad_vendida")
    val cantidadVendida: Int,

    @SerializedName("ingresos_generados")
    val ingresosGenerados: Double
)
package com.example.sistemacafeteria.modelo

import com.google.gson.annotations.SerializedName

data class VentaPorCategoria(

    @SerializedName("categoria")
    val categoria: String,

    @SerializedName("cantidad_vendida")
    val cantidadVendida: Int,

    @SerializedName("ingresos_generados")
    val ingresosGenerados: Double
)
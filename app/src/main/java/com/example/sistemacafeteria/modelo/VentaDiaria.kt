
package com.example.sistemacafeteria.modelo

import com.google.gson.annotations.SerializedName

data class VentaDiaria(

    @SerializedName("fecha")
    val fecha: String,

    @SerializedName("total_pedidos")
    val totalPedidos: Int,

    @SerializedName("ingresos")
    val ingresos: Double,

    @SerializedName("unidades_vendidas")
    val unidadesVendidas: Int
)

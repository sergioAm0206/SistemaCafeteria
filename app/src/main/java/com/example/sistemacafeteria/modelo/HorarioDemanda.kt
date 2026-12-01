package com.example.sistemacafeteria.modelo

import com.google.gson.annotations.SerializedName

data class HorarioDemanda(

    @SerializedName("hora")
    val hora: Int,

    @SerializedName("cantidad_pedidos")
    val cantidadPedidos: Int,

    @SerializedName("unidades_vendidas")
    val unidadesVendidas: Int,

    @SerializedName("ingresos_generados")
    val ingresosGenerados: Double
)
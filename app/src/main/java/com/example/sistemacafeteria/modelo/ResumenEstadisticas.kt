
package com.example.sistemacafeteria.modelo

import com.google.gson.annotations.SerializedName

data class ResumenEstadisticas(

    @SerializedName("total_pedidos_entregados")
    val totalPedidosEntregados: Int,

    @SerializedName("ingresos_totales")
    val ingresosTotales: Double,

    @SerializedName("unidades_vendidas")
    val unidadesVendidas: Int
)

package com.example.sistemacafeteria.modelo

import com.google.gson.annotations.SerializedName

data class RespuestaPredicciones(

    @SerializedName("predicciones_exitosas")
    val prediccionesExitosas: Boolean,

    @SerializedName("dias_historial")
    val diasHistorial: Int? = null,

    @SerializedName("dias_faltantes")
    val diasFaltantes: Int? = null,

    @SerializedName("predicciones_guardadas")
    val prediccionesGuardadas: Int? = null,

    @SerializedName("evaluacion")
    val evaluacion: EvaluacionModelo? = null,

    @SerializedName("predicciones")
    val predicciones: List<PrediccionProducto> = emptyList(),

    val mensaje: String
)

data class EvaluacionModelo(

    @SerializedName("evaluacion_exitosa")
    val evaluacionExitosa: Boolean,

    val mae: Double? = null,

    val rmse: Double? = null,

    val mensaje: String
)

data class PrediccionProducto(

    @SerializedName("prediccion_exitosa")
    val prediccionExitosa: Boolean,

    @SerializedName("id_producto")
    val idProducto: Int? = null,

    @SerializedName("nombre_producto")
    val nombreProducto: String? = null,

    @SerializedName("fecha_prediccion")
    val fechaPrediccion: String? = null,

    @SerializedName("unidades_predichas")
    val unidadesPredichas: Int? = null,

    val mensaje: String
)

package com.example.sistemacafeteria.modelo

data class Notificacion(
    val id_notificacion: Int,
    val id_usuario: Int,
    val id_pedido: Int?,
    val tipo: String,
    val titulo: String,
    val mensaje: String,
    val leida: Boolean,
    val enviada: Boolean,
    val fecha_creacion: String,
    val fecha_envio: String?
)

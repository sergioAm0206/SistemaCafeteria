package com.example.sistemacafeteria.modelo

data class RespuestaLogin(
    val mensaje: String,
    val access_token: String,
    val token_type: String,
    val usuario: Usuario
)
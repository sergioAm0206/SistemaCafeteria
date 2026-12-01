
package com.example.sistemacafeteria.red

import com.example.sistemacafeteria.modelo.DatosLogin
import com.example.sistemacafeteria.modelo.RespuestaLogin
import com.example.sistemacafeteria.modelo.Pedido
import com.example.sistemacafeteria.modelo.Notificacion
import com.example.sistemacafeteria.modelo.Producto
import com.example.sistemacafeteria.modelo.DatosCrearPedido
import com.example.sistemacafeteria.modelo.DatosCrearProducto
import com.example.sistemacafeteria.modelo.DatosActualizarProducto
import com.example.sistemacafeteria.modelo.DatosCrearUsuario
import com.example.sistemacafeteria.modelo.Usuario
import com.example.sistemacafeteria.modelo.RespuestaPromocionUsuario

// Modelos de estadísticas.
import com.example.sistemacafeteria.modelo.ResumenEstadisticas
import com.example.sistemacafeteria.modelo.ProductoMasVendido
import com.example.sistemacafeteria.modelo.VentaDiaria
import com.example.sistemacafeteria.modelo.VentaPorCategoria
import com.example.sistemacafeteria.modelo.HorarioDemanda

// Modelo de Machine Learning.
import com.example.sistemacafeteria.modelo.RespuestaPredicciones

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.Path

interface ApiService {

    // =====================================
    // AUTENTICACIÓN
    // =====================================

    @POST("auth/login")
    suspend fun iniciarSesion(
        @Body datos: DatosLogin
    ): Response<RespuestaLogin>


    // =====================================
    // GESTIÓN DE PEDIDOS
    // =====================================

    @POST("pedidos")
    suspend fun crearPedido(
        @Header("Authorization") token: String,
        @Body datos: DatosCrearPedido
    ): Response<Pedido>

    @GET("pedidos")
    suspend fun consultarPedidos(
        @Header("Authorization") token: String
    ): Response<List<Pedido>>

    @GET("pedidos/pendientes")
    suspend fun consultarPedidosPendientes(
        @Header("Authorization") token: String
    ): Response<List<Pedido>>

    @PATCH("pedidos/{id_pedido}/estado")
    suspend fun actualizarEstadoPedido(
        @Header("Authorization") token: String,
        @Path("id_pedido") idPedido: Int,
        @Body datos: DatosActualizarEstado
    ): Response<Pedido>


    // =====================================
    // NOTIFICACIONES
    // =====================================

    @GET("notificaciones")
    suspend fun consultarNotificaciones(
        @Header("Authorization") token: String
    ): Response<List<Notificacion>>

    @GET("notificaciones/no-leidas")
    suspend fun consultarNotificacionesNoLeidas(
        @Header("Authorization") token: String
    ): Response<List<Notificacion>>

    @PUT("notificaciones/{id_notificacion}/leer")
    suspend fun marcarNotificacionLeida(
        @Header("Authorization") token: String,
        @Path("id_notificacion") idNotificacion: Int
    ): Response<RespuestaMensaje>


    // =====================================
    // GESTIÓN DE PRODUCTOS
    // =====================================

    @GET("productos")
    suspend fun consultarProductos(
        @Header("Authorization") token: String
    ): Response<List<Producto>>

    @GET("productos/categorias")
    suspend fun consultarCategorias(
        @Header("Authorization") token: String
    ): Response<List<String>>

    @POST("productos")
    suspend fun registrarProducto(
        @Header("Authorization") token: String,
        @Body datos: DatosCrearProducto
    ): Response<Producto>

    @PUT("productos/{id_producto}")
    suspend fun actualizarProducto(
        @Header("Authorization") token: String,
        @Path("id_producto") idProducto: Int,
        @Body datos: DatosActualizarProducto
    ): Response<Producto>

    @DELETE("productos/{id_producto}")
    suspend fun eliminarProducto(
        @Header("Authorization") token: String,
        @Path("id_producto") idProducto: Int
    ): Response<RespuestaMensaje>


    // =====================================
    // GESTIÓN DE USUARIOS
    // =====================================

    @GET("usuarios")
    suspend fun consultarUsuarios(
        @Header("Authorization") token: String
    ): Response<List<Usuario>>

    @POST("usuarios")
    suspend fun crearUsuario(
        @Header("Authorization") token: String,
        @Body datos: DatosCrearUsuario
    ): Response<Usuario>

    @PUT("usuarios/{id_usuario}/promover")
    suspend fun promoverCliente(
        @Header("Authorization") token: String,
        @Path("id_usuario") idUsuario: Int
    ): Response<RespuestaPromocionUsuario>


    // =====================================
    // ESTADÍSTICAS
    // =====================================

    @GET("estadisticas/resumen")
    suspend fun consultarResumenEstadisticas(
        @Header("Authorization") token: String
    ): Response<ResumenEstadisticas>

    @GET("estadisticas/productos-mas-vendidos")
    suspend fun consultarProductosMasVendidos(
        @Header("Authorization") token: String
    ): Response<List<ProductoMasVendido>>

    @GET("estadisticas/ventas-diarias")
    suspend fun consultarVentasDiarias(
        @Header("Authorization") token: String
    ): Response<List<VentaDiaria>>

    @GET("estadisticas/ventas-por-categoria")
    suspend fun consultarVentasPorCategoria(
        @Header("Authorization") token: String
    ): Response<List<VentaPorCategoria>>

    @GET("estadisticas/horarios-demanda")
    suspend fun consultarHorariosDemanda(
        @Header("Authorization") token: String
    ): Response<List<HorarioDemanda>>


    // =====================================
    // MACHINE LEARNING
    // =====================================

    // Consultar las predicciones de ventas.
    @GET("machine-learning/predicciones")
    suspend fun consultarPredicciones(
        @Header("Authorization") token: String
    ): Response<RespuestaPredicciones>
}


// Datos para actualizar el estado de un pedido.
data class DatosActualizarEstado(
    val estado: String
)


// Respuesta del backend al marcar una notificación como leída.
data class RespuestaMensaje(
    val mensaje: String
)

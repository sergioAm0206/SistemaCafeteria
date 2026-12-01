
package com.example.sistemacafeteria.modelovista

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sistemacafeteria.datos.PedidosRepository
import com.example.sistemacafeteria.modelo.Producto
import com.example.sistemacafeteria.modelo.DatosCrearPedido
import com.example.sistemacafeteria.modelo.DetalleCrearPedido
import kotlinx.coroutines.launch
import java.math.BigDecimal

class CarritoViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = PedidosRepository(application)

    // Productos agregados al carrito.
    var productosCarrito by mutableStateOf<Map<Int, Producto>>(emptyMap())
        private set

    // Cantidades de cada producto.
    var cantidades by mutableStateOf<Map<Int, Int>>(emptyMap())
        private set

    // Observaciones del pedido.
    var observaciones by mutableStateOf("")
        private set

    // Estado de envío.
    var enviandoPedido by mutableStateOf(false)
        private set

    // Mensajes para mostrar en pantalla.
    var mensaje by mutableStateOf<String?>(null)
        private set

    var pedidoExitoso by mutableStateOf(false)
        private set

    // Cantidad total de productos.
    val cantidadTotal: Int
        get() = cantidades.values.sum()

    // Calcular el total del carrito.
    val total: BigDecimal
        get() = productosCarrito.values.fold(BigDecimal.ZERO) { acumulado, producto ->
            val cantidad = cantidades[producto.id_producto] ?: 0

            acumulado.add(
                BigDecimal.valueOf(producto.precio)
                    .multiply(BigDecimal.valueOf(cantidad.toLong()))
            )
        }

    // Agregar un producto.
    fun agregarProducto(producto: Producto) {
        if (!producto.disponible || enviandoPedido) return

        val id = producto.id_producto

        productosCarrito = productosCarrito + (id to producto)

        cantidades = cantidades + (
                id to ((cantidades[id] ?: 0) + 1)
                )

        mensaje = null
    }

    // Aumentar la cantidad.
    fun aumentarCantidad(idProducto: Int) {
        if (enviandoPedido) return

        val cantidadActual = cantidades[idProducto] ?: return

        cantidades = cantidades + (
                idProducto to (cantidadActual + 1)
                )
    }

    // Disminuir la cantidad.
    fun disminuirCantidad(idProducto: Int) {
        if (enviandoPedido) return

        val cantidadActual = cantidades[idProducto] ?: return

        if (cantidadActual <= 1) {
            eliminarProducto(idProducto)
        } else {
            cantidades = cantidades + (
                    idProducto to (cantidadActual - 1)
                    )
        }
    }

    // Eliminar un producto.
    fun eliminarProducto(idProducto: Int) {
        if (enviandoPedido) return

        productosCarrito = productosCarrito - idProducto
        cantidades = cantidades - idProducto
    }

    // Vaciar el carrito.
    fun vaciarCarrito() {
        if (enviandoPedido) return

        productosCarrito = emptyMap()
        cantidades = emptyMap()
        observaciones = ""
        mensaje = null
    }

    // Actualizar observaciones.
    fun actualizarObservaciones(texto: String) {
        observaciones = texto
    }

    // Enviar pedido al backend.
    fun confirmarPedido() {

        if (enviandoPedido) return

        if (productosCarrito.isEmpty()) {
            mensaje = "Agrega productos antes de confirmar el pedido"
            pedidoExitoso = false
            return
        }

        viewModelScope.launch {

            enviandoPedido = true
            mensaje = null
            pedidoExitoso = false

            try {

                val detalles = cantidades.map { (idProducto, cantidad) ->
                    DetalleCrearPedido(
                        id_producto = idProducto,
                        cantidad = cantidad
                    )
                }

                val datos = DatosCrearPedido(
                    detalles = detalles,
                    observaciones = observaciones.trim().ifBlank { null }
                )

                val respuesta = repository.crearPedido(datos)

                if (respuesta.isSuccessful && respuesta.body() != null) {

                    // Vaciar únicamente cuando el servidor confirme el registro.
                    productosCarrito = emptyMap()
                    cantidades = emptyMap()
                    observaciones = ""

                    mensaje = "¡Pedido registrado correctamente!"
                    pedidoExitoso = true

                } else {

                    mensaje = "No se pudo registrar el pedido. Código: ${respuesta.code()}"
                    pedidoExitoso = false
                }

            } catch (e: Exception) {

                mensaje = e.message ?: "Error de conexión al registrar el pedido"
                pedidoExitoso = false

            } finally {

                enviandoPedido = false
            }
        }
    }

    // Limpiar el mensaje.
    fun limpiarMensaje() {
        mensaje = null
        pedidoExitoso = false
    }
}

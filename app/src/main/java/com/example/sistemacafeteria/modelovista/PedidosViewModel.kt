
package com.example.sistemacafeteria.modelovista

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sistemacafeteria.datos.PedidosRepository
import com.example.sistemacafeteria.modelo.Pedido
import kotlinx.coroutines.launch

class PedidosViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = PedidosRepository(application)

    private var todosLosPedidos: List<Pedido> = emptyList()

    var pedidos by mutableStateOf<List<Pedido>>(emptyList())
        private set

    var filtroActual by mutableStateOf("todos")
        private set

    var cargando by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var mensajeExito by mutableStateOf<String?>(null)
        private set

    // Aplicar el filtro seleccionado.
    private fun aplicarFiltro() {

        pedidos = when (filtroActual) {
            "pendiente" ->
                todosLosPedidos.filter { it.estado == "pendiente" }

            "en_preparacion" ->
                todosLosPedidos.filter { it.estado == "en_preparacion" }

            "listo" ->
                todosLosPedidos.filter { it.estado == "listo" }

            "entregado" ->
                todosLosPedidos.filter { it.estado == "entregado" }

            "cancelado" ->
                todosLosPedidos.filter { it.estado == "cancelado" }

            else -> todosLosPedidos
        }
    }

    // Seleccionar una categoría y consultar los pedidos.
    fun seleccionarFiltro(filtro: String) {
        filtroActual = filtro
        consultarPedidos()
    }

    // Consultar todos los pedidos.
    fun consultarPedidos() {

        viewModelScope.launch {

            cargando = true
            mensajeError = null
            mensajeExito = null

            try {

                val respuesta = repository.consultarPedidos()

                if (respuesta.isSuccessful) {

                    todosLosPedidos = respuesta.body() ?: emptyList()
                    aplicarFiltro()

                } else {

                    mensajeError =
                        "Error al consultar pedidos: ${respuesta.code()}"
                }

            } catch (e: Exception) {

                Log.e("PedidosViewModel", "Error al consultar pedidos", e)

                mensajeError =
                    "No se pudieron consultar los pedidos: ${e.message}"

            } finally {

                cargando = false
            }
        }
    }

    // Consultar solamente los pedidos pendientes.
    fun consultarPedidosPendientes() {
        seleccionarFiltro("pendiente")
    }

    // Actualizar el estado de un pedido.
    fun actualizarEstadoPedido(
        idPedido: Int,
        estado: String
    ) {

        viewModelScope.launch {

            cargando = true
            mensajeError = null
            mensajeExito = null

            try {

                val respuesta = repository.actualizarEstadoPedido(
                    idPedido,
                    estado
                )

                if (respuesta.isSuccessful) {

                    val pedidoActualizado = respuesta.body()

                    if (pedidoActualizado != null) {

                        todosLosPedidos = todosLosPedidos.map { pedido ->

                            if (pedido.idPedido == idPedido) {
                                pedidoActualizado
                            } else {
                                pedido
                            }
                        }

                        aplicarFiltro()

                        mensajeExito =
                            "Pedido actualizado correctamente."

                    } else {

                        mensajeError =
                            "El servidor no devolvió el pedido actualizado."
                    }

                } else {

                    mensajeError =
                        "Error al actualizar el pedido: ${respuesta.code()}"
                }

            } catch (e: Exception) {

                mensajeError =
                    "No se pudo actualizar el pedido."

            } finally {

                cargando = false
            }
        }
    }
}

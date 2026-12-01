
package com.example.sistemacafeteria.modelovista

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.sistemacafeteria.datos.ProductosRepository
import com.example.sistemacafeteria.modelo.Producto
import com.example.sistemacafeteria.modelo.DatosCrearProducto
import com.example.sistemacafeteria.modelo.DatosActualizarProducto
import kotlinx.coroutines.launch

class ProductoViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = ProductosRepository(application)

    // Lista de productos.
    var productos by mutableStateOf<List<Producto>>(emptyList())
        private set

    // Lista de categorías.
    var categorias by mutableStateOf<List<String>>(emptyList())
        private set

    // Estado de carga.
    var cargando by mutableStateOf(false)
        private set

    // Mensaje de error.
    var mensajeError by mutableStateOf<String?>(null)
        private set

    // Mensaje de éxito.
    var mensajeExito by mutableStateOf<String?>(null)
        private set

    // Consultar productos.
    fun consultarProductos() {

        viewModelScope.launch {

            cargando = true
            mensajeError = null

            try {

                val respuesta = repository.consultarProductos()

                if (respuesta.isSuccessful) {

                    productos = respuesta.body() ?: emptyList()

                } else {

                    mensajeError = "Error al consultar los productos: ${respuesta.code()}"
                }

            } catch (e: Exception) {

                mensajeError = e.message ?: "Error de conexión con el servidor"

            } finally {

                cargando = false
            }
        }
    }

    // Consultar categorías.
    fun consultarCategorias() {

        viewModelScope.launch {

            try {

                val respuesta = repository.consultarCategorias()

                if (respuesta.isSuccessful) {

                    categorias = respuesta.body() ?: emptyList()

                } else {

                    mensajeError = "Error al consultar las categorías: ${respuesta.code()}"
                }

            } catch (e: Exception) {

                mensajeError = e.message ?: "Error al consultar las categorías"
            }
        }
    }

    // Registrar un producto nuevo.
    fun registrarProducto(datos: DatosCrearProducto) {

        viewModelScope.launch {

            cargando = true
            mensajeError = null
            mensajeExito = null

            try {

                val respuesta = repository.registrarProducto(datos)

                if (respuesta.isSuccessful) {

                    val productoNuevo = respuesta.body()

                    if (productoNuevo != null) {

                        productos = productos + productoNuevo

                        // Actualizar categorías.
                        val respuestaCategorias = repository.consultarCategorias()

                        if (respuestaCategorias.isSuccessful) {
                            categorias = respuestaCategorias.body() ?: emptyList()
                        }

                        mensajeExito = "Producto registrado correctamente"

                    } else {

                        mensajeError = "El servidor no devolvió el producto registrado"
                    }

                } else {

                    mensajeError = "Error al registrar el producto: ${respuesta.code()}"
                }

            } catch (e: Exception) {

                mensajeError = e.message ?: "Error al registrar el producto"

            } finally {

                cargando = false
            }
        }
    }

    // Actualizar un producto existente.
    fun actualizarProducto(
        idProducto: Int,
        datos: DatosActualizarProducto
    ) {

        viewModelScope.launch {

            cargando = true
            mensajeError = null
            mensajeExito = null

            try {

                val respuesta = repository.actualizarProducto(
                    idProducto,
                    datos
                )

                if (respuesta.isSuccessful) {

                    val productoActualizado = respuesta.body()

                    if (productoActualizado != null) {

                        productos = productos.map { producto ->
                            if (producto.id_producto == idProducto) {
                                productoActualizado
                            } else {
                                producto
                            }
                        }

                        // Actualizar categorías.
                        val respuestaCategorias = repository.consultarCategorias()

                        if (respuestaCategorias.isSuccessful) {
                            categorias = respuestaCategorias.body() ?: emptyList()
                        }

                        mensajeExito = "Producto actualizado correctamente"

                    } else {

                        mensajeError = "El servidor no devolvió el producto actualizado"
                    }

                } else {

                    mensajeError = "Error al actualizar el producto: ${respuesta.code()}"
                }

            } catch (e: Exception) {

                mensajeError = e.message ?: "Error al actualizar el producto"

            } finally {

                cargando = false
            }
        }
    }

    // Eliminar un producto existente.
    fun eliminarProducto(idProducto: Int) {

        viewModelScope.launch {

            cargando = true
            mensajeError = null
            mensajeExito = null

            try {

                val respuesta = repository.eliminarProducto(idProducto)

                if (respuesta.isSuccessful) {

                    // Quitar el producto de la lista.
                    productos = productos.filter { producto ->
                        producto.id_producto != idProducto
                    }

                    mensajeExito = respuesta.body()?.mensaje
                        ?: "Producto eliminado correctamente"

                } else {

                    mensajeError = "Error al eliminar el producto: ${respuesta.code()}"
                }

            } catch (e: Exception) {

                mensajeError = e.message ?: "Error al eliminar el producto"

            } finally {

                cargando = false
            }
        }
    }

    // Limpiar mensajes.
    fun limpiarMensajes() {
        mensajeError = null
        mensajeExito = null
    }
}

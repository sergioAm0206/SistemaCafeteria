
package com.example.sistemacafeteria

import android.app.Application
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.sistemacafeteria.interfaz.PantallaLogin
import com.example.sistemacafeteria.interfaz.PantallaPrincipal
import com.example.sistemacafeteria.interfaz.PantallaPedidos
import com.example.sistemacafeteria.interfaz.PantallaProductos
import com.example.sistemacafeteria.interfaz.PantallaCarrito
import com.example.sistemacafeteria.interfaz.PantallaGestionProductos
import com.example.sistemacafeteria.interfaz.PantallaGestionUsuarios
import com.example.sistemacafeteria.interfaz.PantallaEstadisticas
import com.example.sistemacafeteria.interfaz.PantallaMachineLearning
import com.example.sistemacafeteria.interfaz.PantallaNotificaciones

import com.example.sistemacafeteria.modelovista.LoginViewModel
import com.example.sistemacafeteria.modelovista.CarritoViewModel
import com.example.sistemacafeteria.modelovista.ProductoViewModel
import com.example.sistemacafeteria.modelovista.UsuariosViewModel
import com.example.sistemacafeteria.modelovista.EstadisticaViewModel
import com.example.sistemacafeteria.modelovista.MachineLearningViewModel
import com.example.sistemacafeteria.modelovista.NotificacionesViewModel

@Composable
fun AppMovil() {

    val loginViewModel: LoginViewModel = viewModel()
    val carritoViewModel: CarritoViewModel = viewModel()
    val productoViewModel: ProductoViewModel = viewModel()
    val usuariosViewModel: UsuariosViewModel = viewModel()

    // Obtener la instancia de Application.
    val application = LocalContext.current.applicationContext as Application

    // ViewModel de estadísticas.
    val estadisticaViewModel: EstadisticaViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory.getInstance(application)
    )

    // ViewModel de Machine Learning.
    val machineLearningViewModel: MachineLearningViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory.getInstance(application)
    )

    // ViewModel de notificaciones.
    val notificacionesViewModel: NotificacionesViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory.getInstance(application)
    )

    var pantallaActual by remember {
        mutableStateOf("login")
    }

    Surface(
        modifier = Modifier.fillMaxSize()
    ) {

        when (pantallaActual) {

            "login" -> {

                PantallaLogin(
                    loginViewModel = loginViewModel,
                    alIniciarSesion = {
                        pantallaActual = "principal"
                    }
                )
            }

            "principal" -> {

                val usuario = loginViewModel.usuario

                if (usuario != null) {

                    PantallaPrincipal(
                        usuario = usuario,

                        alCerrarSesion = {
                            loginViewModel.cerrarSesion()
                            carritoViewModel.vaciarCarrito()
                            pantallaActual = "login"
                        },

                        alGestionarPedidos = {
                            pantallaActual = "pedidos"
                        },

                        alConsultarProductos = {
                            pantallaActual = "productos"
                        },

                        alGestionarProductos = {
                            pantallaActual = "gestion_productos"
                        },

                        alGestionarUsuarios = {
                            if (
                                usuario.id_usuario == 1 &&
                                usuario.rol == "Administrador"
                            ) {
                                pantallaActual = "gestion_usuarios"
                            }
                        },

                        alConsultarEstadisticas = {
                            if (
                                usuario.id_usuario == 1 &&
                                usuario.rol == "Administrador"
                            ) {
                                pantallaActual = "estadisticas"
                            }
                        },

                        alConsultarMachineLearning = {
                            if (
                                usuario.id_usuario == 1 &&
                                usuario.rol == "Administrador"
                            ) {
                                pantallaActual = "machine_learning"
                            }
                        },

                        alConsultarNotificaciones = {
                            if (
                                usuario.rol == "Cliente" ||
                                usuario.rol == "Administrador"
                            ) {
                                pantallaActual = "notificaciones"
                            }
                        }
                    )

                } else {

                    pantallaActual = "login"
                }
            }

            "pedidos" -> {

                PantallaPedidos(
                    alVolver = {
                        pantallaActual = "principal"
                    }
                )
            }

            "productos" -> {

                PantallaProductos(
                    alVolver = {
                        pantallaActual = "principal"
                    },

                    alVerCarrito = {
                        pantallaActual = "carrito"
                    },

                    carritoViewModel = carritoViewModel
                )
            }

            "carrito" -> {

                PantallaCarrito(
                    alVolver = {
                        pantallaActual = "productos"
                    },

                    carritoViewModel = carritoViewModel
                )
            }

            "gestion_productos" -> {

                PantallaGestionProductos(
                    alVolver = {
                        pantallaActual = "principal"
                    },

                    productoViewModel = productoViewModel
                )
            }

            "gestion_usuarios" -> {

                val usuario = loginViewModel.usuario

                if (
                    usuario != null &&
                    usuario.id_usuario == 1 &&
                    usuario.rol == "Administrador"
                ) {

                    PantallaGestionUsuarios(
                        alVolver = {
                            pantallaActual = "principal"
                        },

                        usuariosViewModel = usuariosViewModel
                    )

                } else {

                    pantallaActual = "principal"
                }
            }

            "estadisticas" -> {

                val usuario = loginViewModel.usuario

                if (
                    usuario != null &&
                    usuario.id_usuario == 1 &&
                    usuario.rol == "Administrador"
                ) {

                    PantallaEstadisticas(
                        viewModel = estadisticaViewModel,
                        alVolver = {
                            pantallaActual = "principal"
                        }
                    )

                } else {

                    pantallaActual = "principal"
                }
            }

            "machine_learning" -> {

                val usuario = loginViewModel.usuario

                if (
                    usuario != null &&
                    usuario.id_usuario == 1 &&
                    usuario.rol == "Administrador"
                ) {

                    PantallaMachineLearning(
                        viewModel = machineLearningViewModel,
                        alVolver = {
                            pantallaActual = "principal"
                        }
                    )

                } else {

                    pantallaActual = "principal"
                }
            }

            // Notificaciones para clientes y administradores.
            "notificaciones" -> {

                val usuario = loginViewModel.usuario

                if (
                    usuario != null &&
                    (
                            usuario.rol == "Cliente" ||
                                    usuario.rol == "Administrador"
                            )
                ) {

                    PantallaNotificaciones(
                        viewModel = notificacionesViewModel,
                        alVolver = {
                            pantallaActual = "principal"
                        }
                    )

                } else {

                    pantallaActual = "principal"
                }
            }
        }
    }
}

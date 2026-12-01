
package com.example.sistemacafeteria.interfaz

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sistemacafeteria.modelovista.CarritoViewModel

@Composable
fun PantallaCarrito(
    alVolver: () -> Unit,
    carritoViewModel: CarritoViewModel
) {

    val productos = carritoViewModel.productosCarrito
    val cantidades = carritoViewModel.cantidades
    val total = carritoViewModel.total
    val mensaje = carritoViewModel.mensaje
    val pedidoExitoso = carritoViewModel.pedidoExitoso
    val enviando = carritoViewModel.enviandoPedido
    val observaciones = carritoViewModel.observaciones

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {

        Text(
            text = "Mi carrito",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = alVolver,
            modifier = Modifier.fillMaxWidth(),
            enabled = !enviando
        ) {
            Text("Volver al catálogo")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (productos.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tu carrito está vacío.",
                    style = MaterialTheme.typography.titleMedium
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(
                    productos.values.toList(),
                    key = { it.id_producto }
                ) { producto ->

                    val cantidad = cantidades[producto.id_producto] ?: 0

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = producto.nombre,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "Precio: $${"%.2f".format(producto.precio)}"
                            )

                            Text(
                                text = "Subtotal: $${"%.2f".format(producto.precio * cantidad)}"
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {

                                OutlinedButton(
                                    onClick = {
                                        carritoViewModel.disminuirCantidad(
                                            producto.id_producto
                                        )
                                    },
                                    enabled = !enviando
                                ) {
                                    Text("-")
                                }

                                Text(
                                    text = cantidad.toString(),
                                    style = MaterialTheme.typography.titleMedium
                                )

                                OutlinedButton(
                                    onClick = {
                                        carritoViewModel.aumentarCantidad(
                                            producto.id_producto
                                        )
                                    },
                                    enabled = !enviando
                                ) {
                                    Text("+")
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                TextButton(
                                    onClick = {
                                        carritoViewModel.eliminarProducto(
                                            producto.id_producto
                                        )
                                    },
                                    enabled = !enviando
                                ) {
                                    Text("Eliminar")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Observaciones",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = observaciones,
                onValueChange = {
                    carritoViewModel.actualizarObservaciones(it)
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Ej. Sin azúcar, sin hielo...")
                },
                enabled = !enviando,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Total: $${total.toPlainString()}",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (mensaje != null) {

                Text(
                    text = mensaje,
                    color = if (pedidoExitoso)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.error
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = {
                    carritoViewModel.confirmarPedido()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !enviando && productos.isNotEmpty()
            ) {

                if (enviando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Confirmar pedido")
                }
            }
        }
    }
}

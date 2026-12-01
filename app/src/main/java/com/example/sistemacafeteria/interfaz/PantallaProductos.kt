package com.example.sistemacafeteria.interfaz

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.sistemacafeteria.modelovista.ProductoViewModel
import com.example.sistemacafeteria.modelovista.CarritoViewModel

@Composable
fun PantallaProductos(
    alVolver: () -> Unit,
    alVerCarrito: () -> Unit,
    carritoViewModel: CarritoViewModel,
    productoViewModel: ProductoViewModel = viewModel()
) {
    val productos = productoViewModel.productos
    val categorias = productoViewModel.categorias
    val cargando = productoViewModel.cargando
    val mensajeError = productoViewModel.mensajeError
    val cantidadCarrito = carritoViewModel.cantidadTotal

    var categoriaSeleccionada by remember {
        mutableStateOf("Todos")
    }

    val productosFiltrados = if (categoriaSeleccionada == "Todos") {
        productos
    } else {
        productos.filter {
            it.categoria == categoriaSeleccionada
        }
    }

    LaunchedEffect(Unit) {
        productoViewModel.consultarProductos()
        productoViewModel.consultarCategorias()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {

        Text(
            text = "Catálogo de productos",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = alVolver,
                modifier = Modifier.weight(1f)
            ) {
                Text("Volver al inicio")
            }

            Button(
                onClick = alVerCarrito,
                modifier = Modifier.weight(1f)
            ) {
                Text("Carrito ($cantidadCarrito)")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Categorías",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = categoriaSeleccionada == "Todos",
                    onClick = { categoriaSeleccionada = "Todos" },
                    label = { Text("Todos") }
                )
            }

            items(categorias) { categoria ->
                FilterChip(
                    selected = categoriaSeleccionada == categoria,
                    onClick = { categoriaSeleccionada = categoria },
                    label = { Text(categoria) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when {
            cargando -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            mensajeError != null -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mensajeError,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            productosFiltrados.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay productos disponibles en esta categoría.")
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = productosFiltrados,
                        key = { it.id_producto }
                    ) { producto ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                if (!producto.imagen_url.isNullOrBlank()) {
                                    AsyncImage(
                                        model = producto.imagen_url,
                                        contentDescription = producto.nombre,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(160.dp)
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))
                                }

                                Text(
                                    text = producto.nombre,
                                    style = MaterialTheme.typography.titleLarge
                                )

                                if (!producto.descripcion.isNullOrBlank()) {
                                    Text(text = producto.descripcion)
                                }

                                Text(text = "Categoría: ${producto.categoria}")
                                Text(text = "Precio: $${"%.2f".format(producto.precio)}")
                                Text(
                                    text = if (producto.disponible) "Disponible" else "No disponible"
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Button(
                                    onClick = { carritoViewModel.agregarProducto(producto) },
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = producto.disponible
                                ) {
                                    Text("Agregar al carrito")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
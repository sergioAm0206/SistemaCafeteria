
package com.example.sistemacafeteria.interfaz

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sistemacafeteria.modelo.Producto
import com.example.sistemacafeteria.modelo.DatosCrearProducto
import com.example.sistemacafeteria.modelo.DatosActualizarProducto
import com.example.sistemacafeteria.modelovista.ProductoViewModel

@Composable
fun PantallaGestionProductos(
    alVolver: () -> Unit,
    productoViewModel: ProductoViewModel = viewModel()
) {

    var mostrarFormulario by remember { mutableStateOf(false) }
    var productoEditar by remember { mutableStateOf<Producto?>(null) }
    var productoDesactivar by remember { mutableStateOf<Producto?>(null) }
    var productoEliminar by remember { mutableStateOf<Producto?>(null) }

    var categoriaSeleccionada by remember {
        mutableStateOf("Todos")
    }

    // Categorías disponibles.
    val categoriasDisponibles = listOf("Todos") +
            productoViewModel.categorias
                .filter { it.isNotBlank() }
                .distinct()

    // Filtrar productos según la categoría seleccionada.
    val productosFiltrados = if (categoriaSeleccionada == "Todos") {
        productoViewModel.productos
    } else {
        productoViewModel.productos.filter {
            it.categoria.equals(
                categoriaSeleccionada,
                ignoreCase = true
            )
        }
    }

    LaunchedEffect(Unit) {
        productoViewModel.limpiarMensajes()
        productoViewModel.consultarProductos()
        productoViewModel.consultarCategorias()
    }

    LaunchedEffect(productoViewModel.mensajeExito) {
        if (productoViewModel.mensajeExito != null) {
            mostrarFormulario = false
            productoEditar = null
            productoDesactivar = null
            productoEliminar = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Text(
            text = "Gestión de productos",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Administra los productos de la cafetería.",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                productoEditar = null
                mostrarFormulario = true
                productoViewModel.limpiarMensajes()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Agregar producto")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mensaje de éxito.
        productoViewModel.mensajeExito?.let { mensaje ->

            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Mensaje de error.
        productoViewModel.mensajeError?.let { mensaje ->

            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.error
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        if (productoViewModel.cargando) {

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        Text(
            text = "Productos registrados",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Selector horizontal de categorías.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            categoriasDisponibles.forEach { categoria ->

                FilterChip(
                    selected = categoriaSeleccionada == categoria,
                    onClick = {
                        categoriaSeleccionada = categoria
                    },
                    label = {
                        Text(categoria)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Productos filtrados.
        if (productoViewModel.productos.isEmpty() &&
            !productoViewModel.cargando
        ) {

            Text("No hay productos registrados.")

        } else if (productosFiltrados.isEmpty() &&
            !productoViewModel.cargando
        ) {

            Text(
                "No hay productos registrados en la categoría " +
                        "\"$categoriaSeleccionada\"."
            )

        } else {

            productosFiltrados.forEach { producto ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = producto.nombre,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text("Categoría: ${producto.categoria}")

                        Text("Precio: $${producto.precio}")

                        Text(
                            text = producto.descripcion
                                ?: "Sin descripción"
                        )

                        Text(
                            text = if (producto.disponible)
                                "Disponible"
                            else
                                "No disponible",
                            color = if (producto.disponible)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.error
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Primera fila: Editar y Activar/Desactivar.
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {

                                OutlinedButton(
                                    onClick = {
                                        productoEditar = producto
                                        mostrarFormulario = true
                                        productoViewModel.limpiarMensajes()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        "Editar",
                                        maxLines = 1
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        productoDesactivar = producto
                                        productoViewModel.limpiarMensajes()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        if (producto.disponible)
                                            "Desactivar"
                                        else
                                            "Activar",
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            // Segunda fila: Eliminar.
                            OutlinedButton(
                                onClick = {
                                    productoEliminar = producto
                                    productoViewModel.limpiarMensajes()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text(
                                    "Eliminar",
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = alVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver al panel principal")
        }
    }

    // Formulario para registrar o editar.
    if (mostrarFormulario) {

        FormularioProductoDialog(
            producto = productoEditar,
            categorias = productoViewModel.categorias,
            alCerrar = {
                mostrarFormulario = false
                productoEditar = null
            },
            alGuardar = {
                    nombre, descripcion, categoria,
                    precio, imagenUrl, disponible ->

                if (productoEditar == null) {

                    productoViewModel.registrarProducto(
                        DatosCrearProducto(
                            nombre = nombre,
                            descripcion = descripcion,
                            categoria = categoria,
                            precio = precio,
                            imagen_url = imagenUrl,
                            disponible = disponible
                        )
                    )

                } else {

                    productoViewModel.actualizarProducto(
                        productoEditar!!.id_producto,
                        DatosActualizarProducto(
                            nombre = nombre,
                            descripcion = descripcion,
                            categoria = categoria,
                            precio = precio,
                            imagen_url = imagenUrl,
                            disponible = disponible
                        )
                    )
                }
            }
        )
    }

    // Confirmación para cambiar disponibilidad.
    productoDesactivar?.let { producto ->

        AlertDialog(
            onDismissRequest = {
                productoDesactivar = null
            },
            title = {
                Text(
                    if (producto.disponible)
                        "Desactivar producto"
                    else
                        "Activar producto"
                )
            },
            text = {
                Text(
                    if (producto.disponible)
                        "¿Deseas desactivar ${producto.nombre}? El producto dejará de estar disponible para los clientes."
                    else
                        "¿Deseas volver a activar ${producto.nombre}?"
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        productoViewModel.actualizarProducto(
                            producto.id_producto,
                            DatosActualizarProducto(
                                nombre = producto.nombre,
                                descripcion = producto.descripcion,
                                categoria = producto.categoria,
                                precio = producto.precio,
                                imagen_url = producto.imagen_url,
                                disponible = !producto.disponible
                            )
                        )

                        productoDesactivar = null
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        productoDesactivar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Confirmación para eliminar un producto.
    productoEliminar?.let { producto ->

        AlertDialog(
            onDismissRequest = {
                productoEliminar = null
            },
            title = {
                Text("Eliminar producto")
            },
            text = {
                Text(
                    "¿Estás seguro de que deseas eliminar " +
                            "${producto.nombre}? Esta acción no se puede deshacer."
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {
                        productoViewModel.eliminarProducto(
                            producto.id_producto
                        )

                        productoEliminar = null
                    }
                ) {
                    Text(
                        "Eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        productoEliminar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormularioProductoDialog(
    producto: Producto?,
    categorias: List<String>,
    alCerrar: () -> Unit,
    alGuardar: (
        String,
        String?,
        String,
        Double,
        String?,
        Boolean
    ) -> Unit
) {

    var nombre by remember(producto) {
        mutableStateOf(producto?.nombre ?: "")
    }

    var descripcion by remember(producto) {
        mutableStateOf(producto?.descripcion ?: "")
    }

    var categoria by remember(producto) {
        mutableStateOf(producto?.categoria ?: "")
    }

    var precio by remember(producto) {
        mutableStateOf(producto?.precio?.toString() ?: "")
    }

    var imagenUrl by remember(producto) {
        mutableStateOf(producto?.imagen_url ?: "")
    }

    var disponible by remember(producto) {
        mutableStateOf(producto?.disponible ?: true)
    }

    var errorFormulario by remember {
        mutableStateOf<String?>(null)
    }

    var categoriaExpandida by remember {
        mutableStateOf(false)
    }

    // Filtrar categorías mientras el administrador escribe.
    val categoriasFiltradas = categorias.filter {
        it.contains(categoria.trim(), ignoreCase = true)
    }

    AlertDialog(
        onDismissRequest = alCerrar,
        title = {
            Text(
                if (producto == null)
                    "Registrar producto"
                else
                    "Editar producto"
            )
        },
        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 450.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        errorFormulario = null
                    },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = {
                        descripcion = it
                    },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Categoría desplegable y editable.
                ExposedDropdownMenuBox(
                    expanded = categoriaExpandida &&
                            categoriasFiltradas.isNotEmpty(),
                    onExpandedChange = {
                        categoriaExpandida = it
                    }
                ) {

                    OutlinedTextField(
                        value = categoria,
                        onValueChange = {
                            categoria = it
                            categoriaExpandida = true
                            errorFormulario = null
                        },
                        label = {
                            Text("Categoría")
                        },
                        placeholder = {
                            Text("Selecciona o escribe una categoría")
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = categoriaExpandida
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(
                                ExposedDropdownMenuAnchorType.PrimaryEditable
                            ),
                        singleLine = true
                    )

                    ExposedDropdownMenu(
                        expanded = categoriaExpandida &&
                                categoriasFiltradas.isNotEmpty(),
                        onDismissRequest = {
                            categoriaExpandida = false
                        }
                    ) {

                        categoriasFiltradas.forEach { categoriaExistente ->

                            DropdownMenuItem(
                                text = {
                                    Text(categoriaExistente)
                                },
                                onClick = {
                                    categoria = categoriaExistente
                                    categoriaExpandida = false
                                    errorFormulario = null
                                }
                            )
                        }
                    }
                }

                Text(
                    text = "Puedes seleccionar una categoría existente o escribir una nueva.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = precio,
                    onValueChange = {
                        precio = it
                        errorFormulario = null
                    },
                    label = {
                        Text("Precio")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    )
                )

                OutlinedTextField(
                    value = imagenUrl,
                    onValueChange = {
                        imagenUrl = it
                    },
                    label = {
                        Text("URL de imagen")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "Producto disponible",
                        modifier = Modifier.weight(1f)
                    )

                    Switch(
                        checked = disponible,
                        onCheckedChange = {
                            disponible = it
                        }
                    )
                }

                errorFormulario?.let {

                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {

            TextButton(
                onClick = {

                    val precioNumerico = precio.toDoubleOrNull()

                    when {

                        nombre.isBlank() -> {
                            errorFormulario =
                                "Escribe el nombre del producto."
                        }

                        categoria.isBlank() -> {
                            errorFormulario =
                                "Escribe o selecciona una categoría."
                        }

                        precioNumerico == null ||
                                precioNumerico <= 0.0 -> {
                            errorFormulario =
                                "Escribe un precio válido."
                        }

                        else -> {

                            categoriaExpandida = false

                            alGuardar(
                                nombre.trim(),
                                descripcion.trim().ifBlank { null },
                                categoria.trim(),
                                precioNumerico,
                                imagenUrl.trim().ifBlank { null },
                                disponible
                            )
                        }
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {

            TextButton(
                onClick = alCerrar
            ) {
                Text("Cancelar")
            }
        }
    )
}

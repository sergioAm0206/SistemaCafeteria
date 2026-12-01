
package com.example.sistemacafeteria.interfaz

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sistemacafeteria.modelovista.EstadisticaViewModel
import java.util.Locale

@Composable
fun PantallaEstadisticas(
    viewModel: EstadisticaViewModel,
    alVolver: () -> Unit
) {

    val resumen = viewModel.resumen
    val productos = viewModel.productosMasVendidos
    val ventas = viewModel.ventasDiarias
    val categorias = viewModel.ventasPorCategoria
    val horarios = viewModel.horariosDemanda

    val cargando = viewModel.cargando
    val mensajeError = viewModel.mensajeError

    // SECCION SELECCIONADA
    // 0 = Resumen
    // 1 = Productos
    // 2 = Ventas diarias
    // 3 = Categorias
    // 4 = Horarios

    val seccionSeleccionada = remember {
        mutableIntStateOf(0)
    }

    LaunchedEffect(Unit) {
        viewModel.consultarEstadisticas()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // ENCABEZADO

        Text(
            text = "Estadísticas de ventas",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Panel administrativo",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = alVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver al panel principal")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                viewModel.consultarEstadisticas()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando
        ) {
            Text("Actualizar estadísticas")
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ESTADO DE CARGA

        if (cargando) {

            CircularProgressIndicator()

            Spacer(modifier = Modifier.height(8.dp))

            Text("Consultando estadísticas...")
        }

        // MENSAJE DE ERROR

        if (mensajeError != null) {

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Error al consultar",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(mensajeError)

                    if (resumen != null) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            "Se conservan los resultados de la consulta anterior."
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // NAVEGACION ENTRE SECCIONES

        Text(
            text = "Selecciona una sección",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        // PRIMERA FILA

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            TarjetaSeccionEstadisticas(
                titulo = "Resumen general",
                seleccionada = seccionSeleccionada.intValue == 0,
                onClick = {
                    seccionSeleccionada.intValue = 0
                },
                modifier = Modifier.weight(1f)
            )

            TarjetaSeccionEstadisticas(
                titulo = "Productos más vendidos",
                seleccionada = seccionSeleccionada.intValue == 1,
                onClick = {
                    seccionSeleccionada.intValue = 1
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // SEGUNDA FILA

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            TarjetaSeccionEstadisticas(
                titulo = "Ventas diarias",
                seleccionada = seccionSeleccionada.intValue == 2,
                onClick = {
                    seccionSeleccionada.intValue = 2
                },
                modifier = Modifier.weight(1f)
            )

            TarjetaSeccionEstadisticas(
                titulo = "Ventas por categoría",
                seleccionada = seccionSeleccionada.intValue == 3,
                onClick = {
                    seccionSeleccionada.intValue = 3
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // TERCERA FILA

        TarjetaSeccionEstadisticas(
            titulo = "Horarios de mayor demanda",
            seleccionada = seccionSeleccionada.intValue == 4,
            onClick = {
                seccionSeleccionada.intValue = 4
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        HorizontalDivider()

        Spacer(modifier = Modifier.height(20.dp))

        // CONTENIDO DE LA SECCION SELECCIONADA

        when (seccionSeleccionada.intValue) {

            // RESUMEN GENERAL

            0 -> {

                Text(
                    text = "Resumen general",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (resumen != null) {

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp)
                        ) {

                            Text(
                                "Pedidos entregados",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = resumen.totalPedidosEntregados.toString(),
                                style = MaterialTheme.typography.headlineMedium
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                "Ingresos totales",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = formatoDinero(resumen.ingresosTotales),
                                style = MaterialTheme.typography.headlineMedium
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                "Unidades vendidas",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = resumen.unidadesVendidas.toString(),
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    }

                } else if (!cargando) {

                    Text("No hay información del resumen disponible.")
                }
            }

            // PRODUCTOS MAS VENDIDOS

            1 -> {

                Text(
                    text = "Productos más vendidos",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (productos.isEmpty()) {

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Todavía no hay productos vendidos disponibles.",
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                } else {

                    productos.forEachIndexed { indice, producto ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Text(
                                    text = "${indice + 1}. ${producto.nombreProducto}",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text("ID del producto: ${producto.idProducto}")

                                Text("Unidades vendidas: ${producto.cantidadVendida}")

                                Text(
                                    "Ingresos generados: ${
                                        formatoDinero(producto.ingresosGenerados)
                                    }"
                                )
                            }
                        }
                    }
                }
            }

            // VENTAS DIARIAS

            2 -> {

                Text(
                    text = "Ventas diarias",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (ventas.isEmpty()) {

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Todavía no hay ventas diarias disponibles.",
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                } else {

                    ventas.forEach { venta ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Text(
                                    text = "Fecha: ${venta.fecha}",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text("Pedidos: ${venta.totalPedidos}")

                                Text(
                                    "Ingresos: ${formatoDinero(venta.ingresos)}"
                                )

                                Text(
                                    "Unidades vendidas: ${venta.unidadesVendidas}"
                                )
                            }
                        }
                    }
                }
            }

            // VENTAS POR CATEGORIA

            3 -> {

                Text(
                    text = "Ventas por categoría",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (categorias.isEmpty()) {

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Todavía no hay ventas por categoría disponibles.",
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                } else {

                    categorias.forEach { categoria ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Text(
                                    text = categoria.categoria,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    "Unidades vendidas: ${categoria.cantidadVendida}"
                                )

                                Text(
                                    "Ingresos generados: ${
                                        formatoDinero(categoria.ingresosGenerados)
                                    }"
                                )
                            }
                        }
                    }
                }
            }

            // HORARIOS DE MAYOR DEMANDA

            4 -> {

                Text(
                    text = "Horarios de mayor demanda",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (horarios.isEmpty()) {

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Todavía no hay información de horarios disponible.",
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                } else {

                    horarios.forEach { horario ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Text(
                                    text = "Horario: ${
                                        String.format(
                                            Locale.getDefault(),
                                            "%02d:00",
                                            horario.hora
                                        )
                                    }",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text("Pedidos: ${horario.cantidadPedidos}")

                                Text(
                                    "Unidades vendidas: ${horario.unidadesVendidas}"
                                )

                                Text(
                                    "Ingresos generados: ${
                                        formatoDinero(horario.ingresosGenerados)
                                    }"
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

// TARJETA DE NAVEGACION

@Composable
private fun TarjetaSeccionEstadisticas(
    titulo: String,
    seleccionada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier
            .heightIn(min = 76.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionada) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp)
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = titulo,
                style = MaterialTheme.typography.titleSmall,
                color = if (seleccionada) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

// FORMATO DE INGRESOS

private fun formatoDinero(cantidad: Double): String {

    return "$" + String.format(
        Locale.getDefault(),
        "%.2f",
        cantidad
    )
}

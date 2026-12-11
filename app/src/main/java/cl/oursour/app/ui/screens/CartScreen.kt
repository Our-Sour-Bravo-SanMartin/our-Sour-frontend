package cl.oursour.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.oursour.app.viewmodel.CartViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CartScreen(
    viewModel: CartViewModel,
    onOpenMenu: () -> Unit,
    onBackClick: () -> Unit
) {
    val formatter =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"))

    var showConfirmation by remember {
        mutableStateOf(false)
    }

    val pedido = viewModel.pedidoConfirmado
    val error = viewModel.errorMessage
    val busy = viewModel.isLoading

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onBackClick,
                    enabled = !busy
                ) {
                    Text("‹", fontSize = 36.sp)
                }

                Text(
                    text = "Carrito",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total", fontWeight = FontWeight.Bold)

                    Text(
                        text = formatter.format(viewModel.total),
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = { showConfirmation = true },
                    enabled = !busy &&
                            error == null &&
                            viewModel.items.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Finalizar compra")
                }

                TextButton(
                    onClick = onOpenMenu,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ir a Menú / Perfil")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            if (busy) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))
            }

            if (error != null) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )

                TextButton(
                    onClick = { viewModel.cargarCarrito() },
                    enabled = !busy
                ) {
                    Text("Reintentar")
                }
            }

            if (viewModel.items.isEmpty() && !busy && error == null) {
                Text("Tu carrito está vacío")
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(
                    items = viewModel.items,
                    key = { it.idDetalleCarrito }
                ) { detalle ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = detalle.producto.nombre,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Precio unitario: " +
                                        formatter.format(detalle.producto.precio)
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        viewModel.disminuir(detalle)
                                    },
                                    enabled = !busy
                                ) {
                                    Text("−")
                                }

                                Text(detalle.cantidad.toString())

                                TextButton(
                                    onClick = {
                                        viewModel.aumentar(detalle)
                                    },
                                    enabled = !busy &&
                                            detalle.cantidad < detalle.producto.stock
                                ) {
                                    Text("+")
                                }

                                Spacer(Modifier.weight(1f))

                                TextButton(
                                    onClick = {
                                        viewModel.eliminar(detalle)
                                    },
                                    enabled = !busy
                                ) {
                                    Text("Eliminar")
                                }
                            }

                            Text(
                                text = "Subtotal: " + formatter.format(
                                    detalle.producto.precio.multiply(
                                        detalle.cantidad.toBigDecimal()
                                    )
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    if (showConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showConfirmation = false
            },
            title = { Text("Confirmar pedido") },
            text = {
                Text(
                    "¿Deseas confirmar el pedido por " +
                            formatter.format(viewModel.total) + "?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmation = false
                        viewModel.confirmarCompra()
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showConfirmation = false }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (pedido != null) {
        AlertDialog(
            onDismissRequest = {
                viewModel.cerrarConfirmacion()
            },
            title = { Text("Pedido confirmado") },
            text = {
                Text(
                    "Pedido Nº ${pedido.idPedido}\n" +
                            "Total: ${formatter.format(pedido.montoTotal)}"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.cerrarConfirmacion()
                    }
                ) {
                    Text("Aceptar")
                }
            }
        )
    }
}

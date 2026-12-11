package cl.oursour.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.oursour.app.viewmodel.OrdersViewModel
import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun OrdersScreen(
    onBackClick: () -> Unit
) {
    val ordersViewModel: OrdersViewModel = viewModel()

    val orders = ordersViewModel.orders
    val isLoading = ordersViewModel.isLoading
    val errorMessage = ordersViewModel.errorMessage

    val currencyFormat =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"))

    val dateFormat = DateTimeFormatter.ofPattern(
        "dd/MM/yyyy HH:mm"
    )

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBackClick) {
                    Text("‹", fontSize = 36.sp)
                }

                Text(
                    text = "Mis pedidos",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                ordersViewModel.isGuest -> {
                    Text("Inicia sesión para consultar tus pedidos")
                }

                isLoading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()

                        Spacer(Modifier.height(12.dp))

                        Text("Cargando pedidos...")
                    }
                }

                errorMessage != null -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = {
                                ordersViewModel.cargarPedidos()
                            }
                        ) {
                            Text("Reintentar")
                        }
                    }
                }

                orders.isEmpty() -> {
                    Text("Todavía no tienes pedidos")
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(
                            top = 12.dp,
                            bottom = 24.dp
                        )
                    ) {
                        items(
                            items = orders,
                            key = { it.idPedido }
                        ) { order ->
                            val fecha = runCatching {
                                LocalDateTime.parse(order.fechaPedido)
                                    .format(dateFormat)
                            }.getOrDefault(order.fechaPedido)

                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Pedido Nº ${order.idPedido}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text("Fecha: $fecha")

                                    Text("Estado: ${order.estado}")

                                    Text(
                                        text = "Total: " +
                                                currencyFormat.format(
                                                    order.montoTotal
                                                ),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
package cl.oursour.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.oursour.app.viewmodel.ProductsViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ProductsScreen(
    quantities: Map<Long, Int>,
    onAddProduct: (Long) -> Unit,
    onGoToCart: () -> Unit,
    onBackClick: () -> Unit,
    isCartBusy: Boolean = false,
    idReceta: Int? = null
) {
    val productsViewModel: ProductsViewModel = viewModel()

    val products = productsViewModel.products
    val isLoading = productsViewModel.isLoading
    val errorMessage = productsViewModel.errorMessage
    val totalProducts = quantities.values.sum()

    val red = Color(0xFFFF2028)
    val currencyFormat =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"))

    LaunchedEffect(idReceta) {
        productsViewModel.cargarProductos(idReceta)
    }

    Scaffold(
        containerColor = Color.White,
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
                    enabled = !isCartBusy
                ) {
                    Text(
                        text = "‹",
                        fontSize = 36.sp,
                        color = Color.Black
                    )
                }

                Text(
                    text = "Productos Our Sour",
                    fontSize = 20.sp,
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
                if (isCartBusy) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(12.dp))
                }

                Button(
                    onClick = onGoToCart,
                    enabled = !isCartBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = red
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Ir al carrito ($totalProducts productos)")
                }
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
                isLoading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()

                        Spacer(Modifier.height(12.dp))

                        Text("Cargando productos...")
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
                                productsViewModel.cargarProductos()
                            }
                        ) {
                            Text("Reintentar")
                        }
                    }
                }

                products.isEmpty() -> {
                    Text(
                        text = if (idReceta == null) {
                            "No hay productos disponibles"
                        } else {
                            "Esta receta aún no tiene productos asociados"
                        }
                    )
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
                            items = products,
                            key = { it.idProducto }
                        ) { product ->
                            val quantity =
                                quantities[product.idProducto] ?: 0

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFF5F5F5)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        text = product.nombre,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    if (!product.descripcion.isNullOrBlank()) {
                                        Spacer(Modifier.height(6.dp))

                                        Text(
                                            text = product.descripcion,
                                            color = Color.DarkGray
                                        )
                                    }

                                    Spacer(Modifier.height(8.dp))

                                    Text(
                                        text = currencyFormat.format(
                                            product.precio
                                        ),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Text(
                                        text = "Stock disponible: ${product.stock}",
                                        color = Color.Gray
                                    )

                                    if (quantity > 0) {
                                        Text(
                                            text = "Agregados: $quantity",
                                            color = Color.DarkGray
                                        )
                                    }

                                    Spacer(Modifier.height(12.dp))

                                    Button(
                                        onClick = {
                                            onAddProduct(product.idProducto)
                                        },
                                        enabled = !isCartBusy &&
                                                product.stock > quantity,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = red
                                        )
                                    ) {
                                        Text(
                                            when {
                                                product.stock <= 0 ->
                                                    "Sin stock"

                                                quantity >= product.stock ->
                                                    "Stock máximo alcanzado"

                                                else -> "Agregar"
                                            }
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
}
package cl.oursour.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.oursour.app.data.model.Category
import cl.oursour.app.data.model.Cocktail
import cl.oursour.app.viewmodel.HomeViewModel

private val OurSourRed = Color(0xFFE92929)
private val LightGray = Color(0xFFE8E8EA)

@Composable
fun HomeScreen(
    onIngredientsClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onCategoryClick: (Category) -> Unit,
    onRecommendedClick: () -> Unit,
    onCocktailClick: (Cocktail) -> Unit,
    onCartClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onProfileClick: () -> Unit,
    onScanQrClick: () -> Unit
) {
    val homeViewModel: HomeViewModel = viewModel()

    val categories = homeViewModel.categories
    val cocktails = homeViewModel.cocktails
    val isLoading = homeViewModel.isLoading
    val errorMessage = homeViewModel.errorMessage

    Scaffold(
        containerColor = Color.White,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "🛒",
                    fontSize = 25.sp,
                    modifier = Modifier.clickable(onClick = onCartClick)
                )

                Text(
                    text = "Our Sour",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "☰",
                    fontSize = 26.sp,
                    modifier = Modifier.clickable(onClick = onProfileClick)
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Text("⌂", fontSize = 25.sp) },
                    label = { Text("Inicio") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onCategoriesClick,
                    icon = { Text("⌕", fontSize = 25.sp) },
                    label = { Text("Buscar") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onFavoritesClick,
                    icon = { Text("♥", fontSize = 23.sp) },
                    label = { Text("Favoritos") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onProfileClick,
                    icon = { Text("●", fontSize = 23.sp) },
                    label = { Text("Perfil") }
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            item {
                HomeBanner(
                    onIngredientsClick = onIngredientsClick
                )
            }

            when {
                isLoading -> {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()

                            Spacer(Modifier.height(12.dp))

                            Text("Cargando catálogo...")
                        }
                    }
                }

                errorMessage != null -> {
                    item {
                        Column {
                            Text(
                                text = errorMessage,
                                color = MaterialTheme.colorScheme.error
                            )

                            TextButton(
                                onClick = {
                                    homeViewModel.cargarHome()
                                }
                            ) {
                                Text("Reintentar")
                            }
                        }
                    }
                }

                else -> {
                    item {
                        Text(
                            text = "Categorías",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(10.dp))

                        if (categories.isEmpty()) {
                            Text("No hay categorías disponibles")
                        } else {
                            LazyRow(
                                horizontalArrangement =
                                    Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = categories,
                                    key = { it.id }
                                ) { category ->
                                    HomeTile(
                                        title = category.name,
                                        symbol = "🍸",
                                        onClick = {
                                            onCategoryClick(category)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Descubre nuestras recetas",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(10.dp))

                        if (cocktails.isEmpty()) {
                            Text("No hay recetas disponibles")
                        } else {
                            LazyRow(
                                horizontalArrangement =
                                    Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = cocktails.take(6),
                                    key = { it.id }
                                ) { cocktail ->
                                    HomeTile(
                                        title = cocktail.name,
                                        symbol = "🍹",
                                        onClick = {
                                            onCocktailClick(cocktail)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onRecommendedClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OurSourRed
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Ver mis recomendaciones")
                }
            }

            item {
                OutlinedButton(
                    onClick = onCategoriesClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Explorar categorías",
                        color = OurSourRed
                    )
                }
            }

            item {
                OutlinedButton(
                    onClick = onScanQrClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "▦ Escanear receta QR",
                        color = OurSourRed
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTile(
    title: String,
    symbol: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(140.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(
                    LightGray,
                    RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = symbol,
                fontSize = 40.sp
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = title,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HomeBanner(
    onIngredientsClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF1F1F1)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🍸", fontSize = 55.sp)

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Selecciona tus ingredientes\ny descubre qué preparar",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onIngredientsClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OurSourRed
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Mis ingredientes")
            }
        }
    }
}

package cl.oursour.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.oursour.app.data.model.Category
import cl.oursour.app.data.model.Cocktail
import cl.oursour.app.viewmodel.CocktailListViewModel

private val LightGray = Color(0xFFF5F5F5)

@Composable
fun CocktailListScreen(
    category: Category?,
    onBackClick: () -> Unit,
    onCocktailClick: (Cocktail) -> Unit
) {
    val recetasViewModel: CocktailListViewModel = viewModel()

    val cocktails by recetasViewModel.cocktails
        .collectAsStateWithLifecycle()

    val isLoading by recetasViewModel.isLoading
        .collectAsStateWithLifecycle()

    val errorMessage by recetasViewModel.errorMessage
        .collectAsStateWithLifecycle()

    var searchText by remember(category?.id) {
        mutableStateOf("")
    }

    val availableCocktails = if (category != null) {
        cocktails.filter { it.categoryId == category.id }
    } else {
        cocktails
    }

    val filteredCocktails = availableCocktails.filter {
        it.name.contains(searchText, ignoreCase = true) ||
                it.description.contains(searchText, ignoreCase = true)
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "←",
                    fontSize = 28.sp,
                    modifier = Modifier.clickable {
                        onBackClick()
                    }
                )

                Spacer(Modifier.width(18.dp))

                Text(
                    text = category?.name ?: "Cócteles",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Buscar cócteles...")
                },
                leadingIcon = {
                    Text("⌕", fontSize = 24.sp)
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(Modifier.height(16.dp))

            when {
                isLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()

                        Spacer(Modifier.height(12.dp))

                        Text("Cargando recetas...")
                    }
                }

                errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = {
                                recetasViewModel.cargarRecetas()
                            }
                        ) {
                            Text("Reintentar")
                        }
                    }
                }

                else -> {
                    Text(
                        text = "${filteredCocktails.size} recetas disponibles",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    Spacer(Modifier.height(12.dp))

                    if (filteredCocktails.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No se encontraron cócteles",
                                color = Color.Gray
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(
                                items = filteredCocktails,
                                key = { it.id }
                            ) { cocktail ->
                                CocktailListCard(
                                    cocktail = cocktail,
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
    }
}

@Composable
private fun CocktailListCard(
    cocktail: Cocktail,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = LightGray
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(65.dp)
                    .background(
                        Color(0xFFE1E1E1),
                        RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🍹",
                    fontSize = 30.sp
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = cocktail.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = cocktail.description,
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "Dificultad: ${cocktail.difficulty}",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            Text(
                text = "›",
                fontSize = 26.sp
            )
        }
    }
}

package cl.oursour.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.oursour.app.data.model.Cocktail
import cl.oursour.app.domain.CocktailRecommendation
import cl.oursour.app.viewmodel.RecommendedViewModel

private val OurSourRed = Color(0xFFE92929)

@Composable
fun RecommendedScreen(
    viewModel: RecommendedViewModel,
    onBackClick: () -> Unit,
    onCocktailClick: (Cocktail) -> Unit
) {
    val selectedIds = viewModel.selectedIngredientIds
    val recommendations = viewModel.recommendations
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage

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
                    text = "Cócteles recomendados",
                    fontSize = 20.sp,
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
                isLoading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()

                        Spacer(Modifier.height(12.dp))

                        Text("Cargando recomendaciones...")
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
                                viewModel.cargarRecomendaciones()
                            }
                        ) {
                            Text("Reintentar")
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        item {
                            Text(
                                text = "Recetas ordenadas según los ingredientes " +
                                        "que tienes disponibles.",
                                fontSize = 14.sp,
                                color = Color.DarkGray
                            )
                        }

                        if (selectedIds.isEmpty()) {
                            item {
                                Text(
                                    text = "Todavía no has seleccionado " +
                                            "ingredientes. Selecciónalos en " +
                                            "Mis ingredientes para obtener " +
                                            "recomendaciones personalizadas.",
                                    color = Color.Gray
                                )
                            }
                        }

                        if (recommendations.isEmpty()) {
                            item {
                                Text(
                                    text = "No hay recomendaciones disponibles",
                                    color = Color.Gray
                                )
                            }
                        }

                        items(
                            items = recommendations,
                            key = { it.cocktail.id }
                        ) { recommendation ->
                            RecommendationCard(
                                recommendation = recommendation,
                                onClick = {
                                    onCocktailClick(recommendation.cocktail)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecommendationCard(
    recommendation: CocktailRecommendation,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF5F5F5)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🍹",
                fontSize = 35.sp
            )

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = recommendation.cocktail.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    text = if (recommendation.canPrepare) {
                        "✓ Puedes prepararlo"
                    } else {
                        val missing = recommendation.missingIngredients

                        if (missing == 1) {
                            "Te falta 1 ingrediente"
                        } else {
                            "Te faltan $missing ingredientes"
                        }
                    },
                    fontSize = 13.sp,
                    color = if (recommendation.canPrepare) {
                        Color(0xFF2E7D32)
                    } else {
                        Color.DarkGray
                    }
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "${recommendation.availableIngredients} de " +
                            "${recommendation.totalRequiredIngredients} ingredientes",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Text(
                text = "›",
                fontSize = 25.sp,
                color = OurSourRed
            )
        }
    }
}

package cl.oursour.app.ui.screens
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import cl.oursour.app.data.model.Cocktail
import cl.oursour.app.viewmodel.CocktailDetailViewModel

private val OurSourRed = Color(0xFFE92929)
private val LightGray = Color(0xFFF2F2F2)

@Composable
fun CocktailDetailScreen(
    cocktail: Cocktail,
    viewModel: CocktailDetailViewModel,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onBackClick: () -> Unit,
    onProductsClick: () -> Unit
) {
    LaunchedEffect(cocktail.id) {
        viewModel.selectCocktail(cocktail.id)
        viewModel.registrarVista(cocktail.id)
    }

    val ingredients by viewModel.ingredients.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Color.White,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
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
                    text = "Detalle del cóctel",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = if (isFavorite) "♥" else "♡",
                    fontSize = 28.sp,
                    color = OurSourRed,
                    modifier = Modifier.clickable {
                        onFavoriteClick()
                    }
                )
            }
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(
                            LightGray,
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🍹",
                        fontSize = 75.sp
                    )
                }
            }

            item {
                Text(
                    text = cocktail.name,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = cocktail.description,
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DetailChip(
                        "❄ ${cocktail.preparationTemperature}"
                    )

                    DetailChip(
                        "Dificultad: ${cocktail.difficulty}"
                    )
                }
            }

            item {
                Text(
                    text = "Ingredientes",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                when {
                    isLoading -> {
                        CircularProgressIndicator()
                    }

                    errorMessage != null -> {
                        Column {
                            Text(
                                text = errorMessage.orEmpty(),
                                color = MaterialTheme.colorScheme.error
                            )

                            TextButton(
                                onClick = {
                                    viewModel.cargarIngredientes()
                                }
                            ) {
                                Text("Reintentar")
                            }
                        }
                    }

                    ingredients.isEmpty() -> {
                        Text("Esta receta no tiene ingredientes registrados")
                    }
                }
            }

            items(
                ingredients,
                key = { it.ingredient.id }
            ) { detail ->

                val ingredientId = detail.ingredient.id

                val checked = viewModel.isIngredientChecked(ingredientId)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            LightGray,
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,

                        onCheckedChange = { isChecked ->
                            viewModel.setIngredientChecked(
                                ingredientId = ingredientId,
                                checked = isChecked
                            )
                        },

                        colors = CheckboxDefaults.colors(
                            checkedColor = OurSourRed
                        )
                    )

                    Column {
                        Text(
                            text = detail.ingredient.name,
                            fontSize = 15.sp
                        )

                        Text(
                            text = buildString {
                                append(detail.quantity ?: "Sin cantidad")
                                if (detail.isOptional) {
                                    append(" · Opcional")
                                }
                            },
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Preparación",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            items(cocktail.instructions.size) { index ->

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${index + 1}.",
                        fontWeight = FontWeight.Bold,
                        color = OurSourRed
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        text = cocktail.instructions[index],
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                }
            }

            item {
                Button(
                    onClick = onProductsClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OurSourRed
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Ver productos Our Sour")
                }
            }
        }
    }
}

@Composable
private fun DetailChip(text: String) {
    Surface(
        color = LightGray,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 8.dp
            ),
            fontSize = 12.sp
        )
    }
}

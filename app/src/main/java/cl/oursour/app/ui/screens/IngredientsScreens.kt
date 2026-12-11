package cl.oursour.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.oursour.app.viewmodel.IngredientsViewModel

private val OurSourRed = Color(0xFFE92929)

@Composable
fun IngredientsScreen(
    viewModel: IngredientsViewModel,
    onBackClick: () -> Unit,
    onRecommendationsClick: () -> Unit,
    onSearch: (String) -> Unit
) {
    val searchText = viewModel.searchText
    val ingredients = viewModel.filteredIngredients
    val selectedCount = viewModel.selectedIngredientCount
    val isLoading = viewModel.isLoading
    val isSaving = viewModel.isSaving
    val errorMessage = viewModel.errorMessage

    val canInteract =
        !isLoading && !isSaving && errorMessage == null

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
                    modifier = Modifier.clickable(
                        enabled = !isSaving,
                        onClick = onBackClick
                    )
                )

                Spacer(Modifier.width(18.dp))

                Text(
                    text = "Mis ingredientes",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(16.dp)
            ) {
                Button(
                    onClick = onRecommendationsClick,
                    enabled = canInteract,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OurSourRed
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Ver recomendaciones")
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
            Text(
                text = "Selecciona los ingredientes que tienes " +
                        "disponibles para descubrir qué cócteles " +
                        "puedes preparar.",
                fontSize = 14.sp,
                color = Color.DarkGray
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = searchText,
                onValueChange = {
                    viewModel.updateSearchText(it)
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Buscar ingredientes...")
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        val term = searchText.trim()

                        if (term.isNotEmpty()) {
                            onSearch(term)
                        }
                    }
                )
            )

            Spacer(Modifier.height(16.dp))

            if (isSaving) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = "Guardando selección...",
                        fontSize = 13.sp
                    )
                }
            } else if (!isLoading && errorMessage == null) {
                Text(
                    text = "$selectedCount ingredientes seleccionados",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }

            Spacer(Modifier.height(12.dp))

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

                        Text("Cargando ingredientes...")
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
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = {
                                viewModel.cargarIngredientes()
                            }
                        ) {
                            Text("Reintentar")
                        }
                    }
                }

                ingredients.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No se encontraron ingredientes",
                            color = Color.Gray
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(
                            items = ingredients,
                            key = { it.id }
                        ) { ingredient ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = canInteract) {
                                        viewModel.toggleIngredient(
                                            ingredient.id
                                        )
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = ingredient.name,
                                        fontSize = 16.sp
                                    )

                                    Text(
                                        text = ingredient.category,
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }

                                Checkbox(
                                    checked = viewModel.isIngredientSelected(
                                        ingredient.id
                                    ),
                                    onCheckedChange = {
                                        viewModel.toggleIngredient(
                                            ingredient.id
                                        )
                                    },
                                    enabled = canInteract,
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = OurSourRed
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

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
import cl.oursour.app.viewmodel.CategoryViewModel

private val LightGray = Color(0xFFF1F1F1)

@Composable
fun CategoriesScreen(
    onBackClick: () -> Unit,
    onCategoryClick: (Category) -> Unit
) {
    val categoryViewModel: CategoryViewModel = viewModel()

    val categories by categoryViewModel.categories
        .collectAsStateWithLifecycle()

    val isLoading by categoryViewModel.isLoading
        .collectAsStateWithLifecycle()

    val errorMessage by categoryViewModel.errorMessage
        .collectAsStateWithLifecycle()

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
                    text = "Categorías",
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
                isLoading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()

                        Spacer(Modifier.height(12.dp))

                        Text("Cargando categorías...")
                    }
                }

                errorMessage != null -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = {
                                categoryViewModel.cargarCategorias()
                            }
                        ) {
                            Text("Reintentar")
                        }
                    }
                }

                categories.isEmpty() -> {
                    Text(
                        text = "No hay categorías disponibles",
                        color = Color.Gray
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(
                            top = 8.dp,
                            bottom = 24.dp
                        )
                    ) {
                        item {
                            Text(
                                text = "Explora nuestras recetas y encuentra " +
                                        "tu próximo cóctel favorito.",
                                fontSize = 14.sp,
                                color = Color.DarkGray
                            )
                        }

                        items(
                            items = categories,
                            key = { it.id }
                        ) { category ->
                            CategoryCard(
                                category = category,
                                onClick = {
                                    onCategoryClick(category)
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
private fun CategoryCard(
    category: Category,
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
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        Color(0xFFE1E1E1),
                        RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🍸",
                    fontSize = 25.sp
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = category.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = category.description,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Text(
                text = "›",
                fontSize = 26.sp,
                color = Color.DarkGray
            )
        }
    }
}

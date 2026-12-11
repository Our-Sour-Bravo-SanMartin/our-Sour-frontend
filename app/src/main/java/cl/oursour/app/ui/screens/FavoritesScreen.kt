
package cl.oursour.app.ui.screens

import androidx.compose.foundation.background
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

private val OurSourRed = Color(0xFFE92929)
private val LightGray = Color(0xFFF5F5F5)

@Composable
fun FavoritesScreen(
    favorites: List<Cocktail>,
    onBackClick: () -> Unit,
    onCocktailClick: (Cocktail) -> Unit,
    onRemoveFavorite: (Cocktail) -> Unit
) {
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
                    text = "Mis favoritos",
                    fontSize = 22.sp,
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

            Text(
                text = "${favorites.size} recetas favoritas",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(Modifier.height(16.dp))

            if (favorites.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "♡",
                            fontSize = 64.sp,
                            color = OurSourRed
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = "Aún no tienes favoritos",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "Explora nuestras recetas y guarda " +
                                    "las que más te gusten.",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }

            } else {

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(
                        favorites,
                        key = { it.id }
                    ) { cocktail ->

                        FavoriteCocktailCard(
                            cocktail = cocktail,
                            onClick = {
                                onCocktailClick(cocktail)
                            },
                            onRemoveClick = {
                                onRemoveFavorite(cocktail)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteCocktailCard(
    cocktail: Cocktail,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit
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
                    .size(60.dp)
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

            Spacer(Modifier.width(12.dp))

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
                    color = Color.Gray
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "Dificultad: ${cocktail.difficulty}",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            Text(
                text = "♥",
                fontSize = 28.sp,
                color = OurSourRed,
                modifier = Modifier
                    .clickable {
                        onRemoveClick()
                    }
                    .padding(4.dp)
            )
        }
    }
}

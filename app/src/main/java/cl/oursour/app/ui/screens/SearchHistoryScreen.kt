package cl.oursour.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.oursour.app.viewmodel.SearchHistoryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SearchHistoryScreen(
    viewModel: SearchHistoryViewModel,
    onBackClick: () -> Unit
) {
    val history by viewModel.searchHistory.collectAsStateWithLifecycle()

    var showClearConfirmation by remember {
        mutableStateOf(false)
    }

    val dateFormat = remember {
        SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale.forLanguageTag("es-CL")
        )
    }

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
                    text = "Historial de búsquedas",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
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
            if (history.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Todavía no tienes búsquedas guardadas")
                }
            } else {
                TextButton(
                    onClick = {
                        showClearConfirmation = true
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Borrar historial")
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(
                        items = history,
                        key = { it.searchId }
                    ) { search ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = search.searchTerm,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(6.dp))

                                Text(
                                    text = when (search.searchType) {
                                        "RECETA" -> "Receta"
                                        "INGREDIENTE" -> "Ingrediente"
                                        "CATEGORIA" -> "Categoría"
                                        else -> search.searchType
                                    }
                                )

                                Text(
                                    text = dateFormat.format(
                                        Date(search.timestamp)
                                    )
                                )

                                TextButton(
                                    onClick = {
                                        viewModel.deleteSearch(
                                            search.searchId
                                        )
                                    },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Eliminar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showClearConfirmation = false
            },
            title = {
                Text("Borrar historial")
            },
            text = {
                Text(
                    "¿Deseas eliminar todas las búsquedas " +
                            "del historial actual?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirmation = false
                        viewModel.clearHistory()
                    }
                ) {
                    Text("Borrar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showClearConfirmation = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}
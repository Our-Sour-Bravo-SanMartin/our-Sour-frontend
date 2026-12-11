package cl.oursour.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.oursour.app.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onSearchClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onClearHistoryClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val profileViewModel: ProfileViewModel = viewModel()

    val red = Color(0xFFFF2028)
    val gray = Color(0xFF888888)

    var selectedOption by remember {
        mutableStateOf<String?>(null)
    }

    var showProfile by remember {
        mutableStateOf(false)
    }

    var showSettings by remember {
        mutableStateOf(false)
    }

    var showClearHistoryConfirmation by remember {
        mutableStateOf(false)
    }

    var showLogoutConfirmation by remember {
        mutableStateOf(false)
    }

    var showChangePassword by remember {
        mutableStateOf(false)
    }

    Scaffold(
        containerColor = Color(0xFFF8F8F8),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .statusBarsPadding()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onBackClick,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.width(40.dp)
                ) {
                    Text(
                        text = "‹",
                        fontSize = 36.sp,
                        color = Color.Black
                    )
                }

                Text(
                    text = "Menú",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    color = Color.Black
                )
            }
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .navigationBarsPadding()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileNavigationButton(
                    symbol = "⌂",
                    text = "Inicio",
                    color = gray,
                    onClick = onHomeClick
                )

                ProfileNavigationButton(
                    symbol = "⌕",
                    text = "Buscar",
                    color = gray,
                    onClick = onSearchClick
                )

                ProfileNavigationButton(
                    symbol = "♥",
                    text = "Favoritos",
                    color = gray,
                    onClick = onFavoritesClick
                )

                ProfileNavigationButton(
                    symbol = "●",
                    text = "Perfil",
                    color = red,
                    onClick = {}
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (profileViewModel.isGuest) {
                Text(
                    text = "Estás navegando como invitado",
                    color = Color.DarkGray
                )

                Spacer(Modifier.height(16.dp))
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White
            ) {
                Column {
                    ProfileMenuItem(
                        symbol = "●",
                        title = "Mi perfil",
                        onClick = {
                            profileViewModel.cargarPerfil()
                            showProfile = true
                        }
                    )

                    if (!profileViewModel.isGuest) {
                        HorizontalDivider()

                        ProfileMenuItem(
                            symbol = "⚿",
                            title = "Cambiar contraseña",
                            onClick = {
                                showChangePassword = true
                            }
                        )
                    }

                    HorizontalDivider()

                    ProfileMenuItem(
                        symbol = "▤",
                        title = "Mis pedidos",
                        onClick = onOrdersClick
                    )

                    HorizontalDivider()

                    ProfileMenuItem(
                        symbol = "♥",
                        title = "Favoritos",
                        onClick = onFavoritesClick
                    )

                    HorizontalDivider()

                    ProfileMenuItem(
                        symbol = "⌕",
                        title = "Historial de búsquedas",
                        onClick = onHistoryClick
                    )

                    HorizontalDivider()

                    ProfileMenuItem(
                        symbol = "⚙",
                        title = "Configuración",
                        onClick = {
                            showSettings = true
                        }
                    )

                    HorizontalDivider()

                    ProfileMenuItem(
                        symbol = "?",
                        title = "Ayuda",
                        onClick = {
                            selectedOption = "Ayuda"
                        }
                    )

                    HorizontalDivider()

                    ProfileMenuItem(
                        symbol = "↪",
                        title = if (profileViewModel.isGuest) {
                            "Ir al inicio de sesión"
                        } else {
                            "Cerrar sesión"
                        },
                        onClick = {
                            if (profileViewModel.isGuest) {
                                onLogoutClick()
                            } else {
                                showLogoutConfirmation = true
                            }
                        }
                    )
                }
            }
        }
    }

    if (showChangePassword) {
        ChangePasswordDialog(
            onDismiss = {
                showChangePassword = false
            }
        )
    }

    if (showProfile) {
        val busy =
            profileViewModel.isLoading || profileViewModel.isSaving

        AlertDialog(
            onDismissRequest = {
                if (!busy) {
                    showProfile = false
                }
            },
            title = {
                Text("Mi perfil")
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when {
                        profileViewModel.isGuest -> {
                            Text(
                                "Inicia sesión para consultar y editar tu perfil."
                            )
                        }

                        profileViewModel.isLoading -> {
                            CircularProgressIndicator()
                            Text("Cargando perfil...")
                        }

                        else -> {
                            if (profileViewModel.perfilCargado) {
                                OutlinedTextField(
                                    value = profileViewModel.nombre,
                                    onValueChange = {
                                        profileViewModel.actualizarNombre(it)
                                    },
                                    label = { Text("Nombre") },
                                    singleLine = true,
                                    enabled = !busy,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = profileViewModel.apellido,
                                    onValueChange = {
                                        profileViewModel.actualizarApellido(it)
                                    },
                                    label = { Text("Apellido") },
                                    singleLine = true,
                                    enabled = !busy,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = profileViewModel.correo,
                                    onValueChange = {},
                                    label = { Text("Correo electrónico") },
                                    readOnly = true,
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            val error = profileViewModel.errorMessage
                            val success = profileViewModel.successMessage

                            if (error != null) {
                                Text(
                                    text = error,
                                    color = MaterialTheme.colorScheme.error
                                )

                                if (!profileViewModel.perfilCargado) {
                                    TextButton(
                                        onClick = {
                                            profileViewModel.cargarPerfil()
                                        }
                                    ) {
                                        Text("Reintentar")
                                    }
                                }
                            }

                            if (success != null) {
                                Text(
                                    text = success,
                                    color = Color(0xFF2E7D32)
                                )
                            }

                            if (profileViewModel.isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp)
                                )

                                Text("Guardando cambios...")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (!profileViewModel.isGuest) {
                    TextButton(
                        onClick = {
                            profileViewModel.guardarPerfil()
                        },
                        enabled = !busy &&
                                profileViewModel.perfilCargado
                    ) {
                        Text("Guardar", color = red)
                    }
                } else {
                    TextButton(
                        onClick = {
                            showProfile = false
                            onLogoutClick()
                        }
                    ) {
                        Text("Iniciar sesión")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showProfile = false
                    },
                    enabled = !busy
                ) {
                    Text("Cerrar")
                }
            }
        )
    }

    if (selectedOption != null) {
        AlertDialog(
            onDismissRequest = {
                selectedOption = null
            },
            title = {
                Text(selectedOption.orEmpty())
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Ingredientes y recomendaciones",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "En Mis ingredientes selecciona lo que tienes disponible. " +
                                "Después pulsa Ver recomendaciones para conocer " +
                                "qué recetas puedes preparar y cuántos ingredientes faltan. " +
                                "Con una cuenta, tu selección se guarda; " +
                                "como invitado es temporal."
                    )

                    Text(
                        text = "Favoritos",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Pulsa el corazón de una receta para guardarla. " +
                                "Los favoritos se conservan en este dispositivo " +
                                "y están separados por cuenta y para invitados. " +
                                "Necesitas conexión para consultar los datos de las recetas."
                    )

                    Text(
                        text = "Historial de búsquedas",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Al buscar ingredientes, pulsa Buscar en el teclado " +
                                "para guardar el término. Puedes consultar el historial " +
                                "desde el menú y borrarlo desde Configuración."
                    )

                    Text(
                        text = "Productos y pedidos",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Inicia sesión para agregar productos al carrito. " +
                                "Puedes modificar cantidades y eliminar productos. " +
                                "Al confirmar el pedido se actualiza el stock. " +
                                "Consulta tus compras en Mis pedidos."
                    )

                    Text(
                        text = "Escáner QR",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Desde Inicio, pulsa Escanear receta QR y apunta " +
                                "a un código de receta de Our Sour para abrir su detalle."
                    )

                    Text(
                        text = "Conexión y sesión",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "El catálogo, las recomendaciones y las compras requieren " +
                                "conexión con el servidor. Si aparece un aviso " +
                                "de sesión vencida, cierra sesión y vuelve a ingresar."
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedOption = null
                    }
                ) {
                    Text("Aceptar", color = red)
                }
            }
        )
    }

    if (showSettings) {
        AlertDialog(
            onDismissRequest = {
                showSettings = false
            },
            title = {
                Text("Configuración")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "El historial de búsquedas se guarda " +
                                "localmente en este dispositivo."
                    )

                    OutlinedButton(
                        onClick = {
                            showSettings = false
                            showClearHistoryConfirmation = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Borrar mi historial de búsquedas")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSettings = false
                    }
                ) {
                    Text("Cerrar")
                }
            }
        )
    }

    if (showClearHistoryConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showClearHistoryConfirmation = false
            },
            title = {
                Text("Borrar historial")
            },
            text = {
                Text(
                    "¿Deseas eliminar el historial de búsquedas " +
                            "de la cuenta actual en este dispositivo? " +
                            "Si navegas como invitado, se eliminará " +
                            "únicamente el historial de invitados. " +
                            "Tus favoritos se conservarán."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearHistoryConfirmation = false
                        onClearHistoryClick()
                    }
                ) {
                    Text("Borrar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showClearHistoryConfirmation = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showLogoutConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showLogoutConfirmation = false
            },
            title = {
                Text("Cerrar sesión")
            },
            text = {
                Text("¿Deseas salir de la sesión actual?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirmation = false
                        onLogoutClick()
                    }
                ) {
                    Text("Salir", color = red)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirmation = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun ProfileMenuItem(
    symbol: String,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .height(62.dp)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = symbol,
            fontSize = 24.sp,
            color = Color.Gray,
            modifier = Modifier.width(36.dp)
        )

        Text(
            text = title,
            fontSize = 16.sp,
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = "›",
            fontSize = 28.sp,
            color = Color.Black
        )
    }
}

@Composable
private fun ProfileNavigationButton(
    symbol: String,
    text: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = symbol,
            fontSize = 26.sp,
            color = color
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = text,
            fontSize = 12.sp,
            color = color
        )
    }
}


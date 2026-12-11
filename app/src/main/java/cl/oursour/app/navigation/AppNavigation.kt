package cl.oursour.app.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.oursour.app.OurSourApplication
import cl.oursour.app.data.model.Category
import cl.oursour.app.data.model.Cocktail
import cl.oursour.app.data.repository.AuthRepository
import cl.oursour.app.data.repository.CocktailRepository
import cl.oursour.app.data.repository.FavoritesRepository
import cl.oursour.app.data.repository.SearchHistoryRepository
import cl.oursour.app.ui.screens.*
import cl.oursour.app.viewmodel.*
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import cl.oursour.app.data.remote.SessionManager
import androidx.compose.runtime.saveable.rememberSaveable

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current

    val application =
        context.applicationContext as OurSourApplication

    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(
            AuthRepository()
        )
    )

    val isLoading by authViewModel.isLoading.collectAsState()
    val authError by authViewModel.errorMessage.collectAsState()

    val registrationSuccessful by
    authViewModel.registrationSuccessful.collectAsState()

    val isAuthenticated by
    authViewModel.isAuthenticated.collectAsState()

    val favoritesFactory = viewModelFactory {
        initializer {
            FavoritesViewModel(
                FavoritesRepository(
                    application.database.favoriteDao()
                )
            )
        }
    }

    val favoritesViewModel: FavoritesViewModel = viewModel(
        factory = favoritesFactory
    )

    LaunchedEffect(isAuthenticated) {
        favoritesViewModel.seleccionarUsuario(
            SessionManager.usuario?.idUsuario
        )
    }

    val favoriteCocktailIds by
    favoritesViewModel.favoriteCocktailIds.collectAsState()

    val cartViewModel: CartViewModel = viewModel()

    LaunchedEffect(isAuthenticated) {
        cartViewModel.limpiarSesion()
    }

    val searchHistoryFactory = viewModelFactory {
        initializer {
            SearchHistoryViewModel(
                SearchHistoryRepository(
                    application.database.searchHistoryDao()
                )
            )
        }
    }

    val searchHistoryViewModel: SearchHistoryViewModel = viewModel(
        factory = searchHistoryFactory
    )

    LaunchedEffect(isAuthenticated) {
        searchHistoryViewModel.seleccionarUsuario(
            SessionManager.usuario?.idUsuario
        )
    }

    var selectedCategory by rememberSaveable {
        mutableStateOf<Category?>(null)
    }

    var selectedCocktail by rememberSaveable {
        mutableStateOf<Cocktail?>(null)
    }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.LOGIN
    ) {

        // INICIO DE SESIÓN

        composable(AppRoutes.LOGIN) {
            LaunchedEffect(isAuthenticated) {
                if (isAuthenticated) {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.LOGIN) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            }

            LoginScreen(
                isLoading = isLoading,
                errorMessage = authError,

                onLoginClick = { email, password ->
                    authViewModel.login(email, password)
                },

                onRegisterClick = {
                    authViewModel.clearError()
                    navController.navigate(AppRoutes.REGISTER)
                },

                onGuestClick = {
                    authViewModel.logout()
                    navController.navigate(AppRoutes.HOME)
                },
            )
        }

        // REGISTRO

        composable(AppRoutes.REGISTER) {
            LaunchedEffect(registrationSuccessful) {
                if (registrationSuccessful) {
                    authViewModel.resetRegistration()
                    navController.popBackStack()
                }
            }

            RegisterScreen(
                isLoading = isLoading,
                errorMessage = authError,

                onRegisterClick = { name, surname, email, password ->
                    authViewModel.register(
                        name = name,
                        surname = surname,
                        email = email,
                        password = password
                    )
                },

                onBackClick = {
                    authViewModel.clearError()
                    navController.popBackStack()
                }
            )
        }

        // HOME

        composable(AppRoutes.HOME) {
            val qrViewModel: QrViewModel = viewModel()

            val recetaQr = qrViewModel.cocktail
            val errorQr = qrViewModel.errorMessage

            LaunchedEffect(recetaQr) {
                if (recetaQr != null) {
                    selectedCocktail = recetaQr
                    qrViewModel.limpiarResultado()
                    navController.navigate(AppRoutes.COCKTAIL_DETAIL)
                }
            }

            LaunchedEffect(errorQr) {
                if (errorQr != null) {
                    Toast.makeText(
                        context,
                        errorQr,
                        Toast.LENGTH_LONG
                    ).show()

                    qrViewModel.limpiarResultado()
                }
            }

            HomeScreen(
                onIngredientsClick = {
                    navController.navigate(AppRoutes.INGREDIENTS)
                },

                onCategoriesClick = {
                    navController.navigate(AppRoutes.CATEGORIES)
                },

                onCategoryClick = { category ->
                    selectedCategory = category
                    navController.navigate(AppRoutes.COCKTAIL_LIST)
                },

                onRecommendedClick = {
                    navController.navigate(AppRoutes.RECOMMENDED)
                },

                onCocktailClick = { cocktail ->
                    selectedCocktail = cocktail
                    navController.navigate(AppRoutes.COCKTAIL_DETAIL)
                },

                onCartClick = {
                    navController.navigate(AppRoutes.CART)
                },

                onFavoritesClick = {
                    navController.navigate(AppRoutes.FAVORITES)
                },

                onProfileClick = {
                    navController.navigate(AppRoutes.PROFILE)
                },

                onScanQrClick = {
                    if (!qrViewModel.isLoading) {
                        qrViewModel.limpiarResultado()

                        val options = GmsBarcodeScannerOptions.Builder()
                            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                            .build()

                        val scanner =
                            GmsBarcodeScanning.getClient(context, options)

                        scanner.startScan()
                            .addOnSuccessListener { barcode ->
                                Toast.makeText(
                                    context,
                                    "Consultando receta...",
                                    Toast.LENGTH_SHORT
                                ).show()

                                qrViewModel.buscarReceta(
                                    barcode.rawValue.orEmpty()
                                )
                            }
                            .addOnFailureListener {
                                Toast.makeText(
                                    context,
                                    "No se pudo escanear el código QR",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    }
                }
            )
        }

        // CATEGORÍAS

        composable(AppRoutes.CATEGORIES) {
            CategoriesScreen(
                onBackClick = {
                    navController.popBackStack()
                },

                onCategoryClick = { category ->
                    selectedCategory = category
                    navController.navigate(AppRoutes.COCKTAIL_LIST)
                }
            )
        }

        // LISTA DE RECETAS

        composable(AppRoutes.COCKTAIL_LIST) {
            CocktailListScreen(
                category = selectedCategory,

                onBackClick = {
                    navController.popBackStack()
                },

                onCocktailClick = { cocktail ->
                    selectedCocktail = cocktail
                    navController.navigate(AppRoutes.COCKTAIL_DETAIL)
                }
            )
        }

        // DETALLE DE RECETA

        composable(AppRoutes.COCKTAIL_DETAIL) {
            val cocktail = selectedCocktail

            val cocktailDetailViewModel: CocktailDetailViewModel =
                viewModel()

            if (cocktail != null) {
                CocktailDetailScreen(
                    cocktail = cocktail,
                    viewModel = cocktailDetailViewModel,
                    isFavorite = cocktail.id in favoriteCocktailIds,

                    onFavoriteClick = {
                        favoritesViewModel.toggleFavorite(cocktail.id)
                    },

                    onBackClick = {
                        navController.popBackStack()
                    },

                    onProductsClick = {
                        navController.navigate(AppRoutes.PRODUCTS)
                    }
                )
            }
        }

        // FAVORITOS: IDENTIFICADORES EN ROOM Y RECETAS DEL BACKEND

        composable(AppRoutes.FAVORITES) {
            val recetasViewModel: CocktailListViewModel = viewModel()

            val recetas by
            recetasViewModel.cocktails.collectAsState()

            val cargando by
            recetasViewModel.isLoading.collectAsState()

            val error by
            recetasViewModel.errorMessage.collectAsState()

            when {
                cargando -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                error != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = error.orEmpty(),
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

                        TextButton(
                            onClick = {
                                navController.popBackStack()
                            }
                        ) {
                            Text("Volver")
                        }
                    }
                }

                else -> {
                    FavoritesScreen(
                        favorites = recetas.filter {
                            it.id in favoriteCocktailIds
                        },

                        onBackClick = {
                            navController.popBackStack()
                        },

                        onCocktailClick = { cocktail ->
                            selectedCocktail = cocktail
                            navController.navigate(
                                AppRoutes.COCKTAIL_DETAIL
                            )
                        },

                        onRemoveFavorite = { cocktail ->
                            favoritesViewModel.removeFavorite(
                                cocktail.id
                            )
                        }
                    )
                }
            }
        }

        // INGREDIENTES

        composable(AppRoutes.INGREDIENTS) {
            val ingredientsViewModel: IngredientsViewModel = viewModel()

            IngredientsScreen(
                viewModel = ingredientsViewModel,

                onBackClick = {
                    navController.popBackStack()
                },

                onRecommendationsClick = {
                    navController.navigate(AppRoutes.RECOMMENDED)
                },

                onSearch = { term ->
                    searchHistoryViewModel.addSearch(
                        searchTerm = term,
                        searchType = "INGREDIENTE"
                    )
                }
            )
        }

        // RECOMENDACIONES

        composable(AppRoutes.RECOMMENDED) {
            val recommendedViewModel: RecommendedViewModel = viewModel()

            RecommendedScreen(
                viewModel = recommendedViewModel,

                onBackClick = {
                    navController.popBackStack()
                },

                onCocktailClick = { cocktail ->
                    selectedCocktail = cocktail
                    navController.navigate(AppRoutes.COCKTAIL_DETAIL)
                }
            )
        }

        // PRODUCTOS

        composable(AppRoutes.PRODUCTS) {
            LaunchedEffect(Unit) {
                cartViewModel.cargarCarrito()
            }

            val cartError = cartViewModel.errorMessage

            LaunchedEffect(cartError) {
                if (cartError != null) {
                    Toast.makeText(
                        context,
                        cartError,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            ProductsScreen(
                idReceta = selectedCocktail?.id,
                quantities = cartViewModel.quantities,
                isCartBusy = cartViewModel.isLoading,

                onAddProduct = { idProducto ->
                    cartViewModel.agregarProducto(idProducto)
                },

                onGoToCart = {
                    navController.navigate(AppRoutes.CART)
                },

                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // CARRITO

        composable(AppRoutes.CART) {
            LaunchedEffect(Unit) {
                cartViewModel.cargarCarrito()
            }

            CartScreen(
                viewModel = cartViewModel,

                onOpenMenu = {
                    navController.navigate(AppRoutes.PROFILE)
                },

                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // PERFIL

        composable(AppRoutes.PROFILE) {
            ProfileScreen(
                onBackClick = {
                    navController.popBackStack()
                },

                onHomeClick = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.HOME) {
                            inclusive = false
                        }

                        launchSingleTop = true
                    }
                },

                onSearchClick = {
                    navController.navigate(AppRoutes.CATEGORIES)
                },

                onFavoritesClick = {
                    navController.navigate(AppRoutes.FAVORITES)
                },

                onOrdersClick = {
                    navController.navigate(AppRoutes.ORDERS)
                },

                onHistoryClick = {
                    navController.navigate(AppRoutes.SEARCH_HISTORY)
                },

                onClearHistoryClick = {
                    searchHistoryViewModel.clearHistory()
                },

                onLogoutClick = {
                    cartViewModel.limpiarSesion()
                    authViewModel.logout()

                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppRoutes.ORDERS) {
            OrdersScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoutes.SEARCH_HISTORY) {
            SearchHistoryScreen(
                viewModel = searchHistoryViewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
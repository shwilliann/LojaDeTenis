package com.shwilliann.lojadetenis.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.shwilliann.lojadetenis.data.model.Product
import com.shwilliann.lojadetenis.ui.screens.admin.AdminScreen
import com.shwilliann.lojadetenis.ui.screens.admin.AppConfigFormScreen
import com.shwilliann.lojadetenis.ui.screens.admin.ProductFormScreen
import com.shwilliann.lojadetenis.ui.screens.auth.LoginScreen
import com.shwilliann.lojadetenis.ui.screens.auth.RegisterScreen
import com.shwilliann.lojadetenis.ui.screens.auth.SplashScreen
import com.shwilliann.lojadetenis.ui.screens.cart.CartScreen
import com.shwilliann.lojadetenis.ui.screens.home.HomeScreen
import com.shwilliann.lojadetenis.ui.screens.orders.OrdersScreen
import com.shwilliann.lojadetenis.ui.screens.product.ProductDetailsScreen
import com.shwilliann.lojadetenis.utils.Constants
import com.shwilliann.lojadetenis.viewmodel.AppConfigViewModel
import com.shwilliann.lojadetenis.viewmodel.AuthViewModel
import com.shwilliann.lojadetenis.viewmodel.CartViewModel
import com.shwilliann.lojadetenis.viewmodel.OrderViewModel
import com.shwilliann.lojadetenis.viewmodel.ProductViewModel

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = viewModel()
    val productViewModel: ProductViewModel = viewModel()
    val cartViewModel: CartViewModel = viewModel()
    val orderViewModel: OrderViewModel = viewModel()
    val appConfigViewModel: AppConfigViewModel = viewModel()

    val authState = authViewModel.uiState
    val productState = productViewModel.uiState
    val cartState = cartViewModel.uiState
    val orderState = orderViewModel.uiState
    val appConfigState = appConfigViewModel.uiState

    var productToEdit by remember {
        mutableStateOf<Product?>(null)
    }

    var selectedProduct by remember {
        mutableStateOf<Product?>(null)
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen()

            LaunchedEffect(authState.isLoading, authState.isAuthenticated) {
                if (!authState.isLoading) {
                    if (authState.isAuthenticated) {
                        productViewModel.loadProducts()
                        appConfigViewModel.loadAppConfig()

                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.SPLASH) {
                                inclusive = true
                            }
                        }
                    } else {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.SPLASH) {
                                inclusive = true
                            }
                        }
                    }
                }
            }
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                uiState = authState,
                onLoginClick = { email, password ->
                    authViewModel.login(email, password)
                },
                onRegisterClick = {
                    authViewModel.clearMessages()
                    navController.navigate(Routes.REGISTER)
                },
                onResetPasswordClick = { email ->
                    authViewModel.resetPassword(email)
                },
                onLoggedIn = {
                    productViewModel.loadProducts()
                    appConfigViewModel.loadAppConfig()

                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                },
                onClearMessages = {
                    authViewModel.clearMessages()
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                uiState = authState,
                onRegisterClick = { name, email, password ->
                    authViewModel.register(name, email, password)
                },
                onBackClick = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                },
                onRegistered = {
                    productViewModel.loadProducts()
                    appConfigViewModel.loadAppConfig()

                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                },
                onClearMessages = {
                    authViewModel.clearMessages()
                }
            )
        }

        composable(Routes.HOME) {
            val isAdmin = authState.user?.role == Constants.ROLE_ADMIN

            LaunchedEffect(Unit) {
                productViewModel.loadProducts()
                appConfigViewModel.loadAppConfig()
            }

            HomeScreen(
                user = authState.user,
                appConfig = appConfigState.config,
                productUiState = productState,
                isAdmin = isAdmin,
                cartItemsCount = cartState.totalItems,
                onCartClick = {
                    navController.navigate(Routes.CART)
                },
                onOrdersClick = {
                    navController.navigate(Routes.ORDERS)
                },
                onProductClick = { product ->
                    selectedProduct = product
                    navController.navigate(Routes.PRODUCT_DETAILS)
                },
                onSearchChange = { query ->
                    productViewModel.updateSearchQuery(query)
                },
                onCategorySelected = { category ->
                    productViewModel.selectCategory(category)
                },
                onSeedProductsClick = {
                    productViewModel.seedSampleProducts()
                },
                onAdminClick = {
                    navController.navigate(Routes.ADMIN)
                },
                onConfigClick = {
                    navController.navigate(Routes.APP_CONFIG)
                },
                onLogoutClick = {
                    authViewModel.logout()
                    cartViewModel.clearMessages()

                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0)
                    }
                }
            )
        }

        composable(Routes.PRODUCT_DETAILS) {
            ProductDetailsScreen(
                product = selectedProduct,
                cartItemsCount = cartState.totalItems,
                onBackClick = {
                    navController.popBackStack()
                },
                onAddToCartClick = { product ->
                    cartViewModel.addProduct(product)
                },
                onCartClick = {
                    navController.navigate(Routes.CART)
                }
            )
        }

        composable(Routes.CART) {
            CartScreen(
                cartUiState = cartState,
                onBackClick = {
                    navController.popBackStack()
                },
                onIncreaseQuantity = { productId ->
                    cartViewModel.increaseQuantity(productId)
                },
                onDecreaseQuantity = { productId ->
                    cartViewModel.decreaseQuantity(productId)
                },
                onRemoveProduct = { productId ->
                    cartViewModel.removeProduct(productId)
                },
                onCheckoutClick = {
                    cartViewModel.finishOrder(
                        user = authState.user,
                        onFinished = {
                            productViewModel.loadProducts()
                        }
                    )
                }
            )
        }

        composable(Routes.ORDERS) {
            val isAdmin = authState.user?.role == Constants.ROLE_ADMIN
            val userId = authState.user?.uid.orEmpty()

            LaunchedEffect(userId, isAdmin) {
                if (isAdmin) {
                    orderViewModel.loadAllOrders()
                } else {
                    orderViewModel.loadUserOrders(userId)
                }
            }

            OrdersScreen(
                orderUiState = orderState,
                isAdmin = isAdmin,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.ADMIN) {
            LaunchedEffect(Unit) {
                productViewModel.loadProducts()
            }

            AdminScreen(
                productUiState = productState,
                onBackClick = {
                    navController.popBackStack()
                },
                onAddProductClick = {
                    productToEdit = null
                    navController.navigate(Routes.PRODUCT_FORM)
                },
                onEditProductClick = { product ->
                    productToEdit = product
                    navController.navigate(Routes.PRODUCT_FORM)
                },
                onSearchChange = { query ->
                    productViewModel.updateSearchQuery(query)
                },
                onCategorySelected = { category ->
                    productViewModel.selectCategory(category)
                },
                onIncreaseQuantity = { product ->
                    productViewModel.updateQuantity(
                        productId = product.id,
                        newQuantity = product.quantity + 1
                    )
                },
                onDecreaseQuantity = { product ->
                    productViewModel.updateQuantity(
                        productId = product.id,
                        newQuantity = product.quantity - 1
                    )
                },
                onDeleteProduct = { productId ->
                    productViewModel.deleteProduct(productId)
                }
            )
        }

        composable(Routes.PRODUCT_FORM) {
            ProductFormScreen(
                productToEdit = productToEdit,
                onBackClick = {
                    navController.popBackStack()
                },
                onSaveClick = { product ->
                    if (productToEdit == null) {
                        productViewModel.addProduct(product)
                    } else {
                        productViewModel.updateProduct(product)
                    }

                    productToEdit = null
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.APP_CONFIG) {
            AppConfigFormScreen(
                config = appConfigState.config,
                isLoading = appConfigState.isLoading,
                errorMessage = appConfigState.errorMessage,
                successMessage = appConfigState.successMessage,
                onBackClick = {
                    navController.popBackStack()
                },
                onSaveClick = { config ->
                    appConfigViewModel.updateAppConfig(config)
                },
                onClearMessages = {
                    appConfigViewModel.clearMessages()
                }
            )
        }
    }
}
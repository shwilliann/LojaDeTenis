package com.shwilliann.lojadetenis.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.shwilliann.lojadetenis.data.model.AppConfig
import com.shwilliann.lojadetenis.data.model.AppUser
import com.shwilliann.lojadetenis.data.model.Product
import com.shwilliann.lojadetenis.ui.components.ProductCard
import com.shwilliann.lojadetenis.utils.Constants
import com.shwilliann.lojadetenis.viewmodel.ProductUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    user: AppUser?,
    appConfig: AppConfig,
    productUiState: ProductUiState,
    isAdmin: Boolean,
    cartItemsCount: Int,
    onCartClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onProductClick: (Product) -> Unit,
    onSearchChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onSeedProductsClick: () -> Unit,
    onAdminClick: () -> Unit,
    onConfigClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(WindowInsets.statusBars.asPaddingValues())
            .padding(WindowInsets.navigationBars.asPaddingValues())
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = appConfig.storeName,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        text = "Olá, ${user?.name ?: "Cliente"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            navigationIcon = {
                Icon(
                    imageVector = Icons.Rounded.ShoppingBag,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 16.dp)
                )
            },
            actions = {
                IconButton(onClick = onOrdersClick) {
                    Icon(
                        imageVector = Icons.Rounded.ReceiptLong,
                        contentDescription = null
                    )
                }

                IconButton(onClick = onCartClick) {
                    Box {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCart,
                            contentDescription = null
                        )

                        if (cartItemsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .background(
                                        color = MaterialTheme.colorScheme.error,
                                        shape = RoundedCornerShape(50)
                                    )
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = cartItemsCount.toString(),
                                    color = MaterialTheme.colorScheme.onError,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (isAdmin) {
                    IconButton(onClick = onConfigClick) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(onClick = onAdminClick) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                IconButton(onClick = onLogoutClick) {
                    Icon(
                        imageVector = Icons.Rounded.Logout,
                        contentDescription = null
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        if (productUiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 18.dp,
                    end = 18.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    HomeBanner(
                        appConfig = appConfig,
                        isAdmin = isAdmin,
                        hasProducts = productUiState.products.isNotEmpty(),
                        onSeedProductsClick = onSeedProductsClick
                    )
                }

                item {
                    OutlinedTextField(
                        value = productUiState.searchQuery,
                        onValueChange = onSearchChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(text = "Buscar tênis, meias, cintos, relógios...")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }

                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Constants.productCategories.forEach { category ->
                            FilterChip(
                                selected = productUiState.selectedCategory == category,
                                onClick = {
                                    onCategorySelected(category)
                                },
                                label = {
                                    Text(text = category)
                                }
                            )
                        }
                    }
                }

                if (productUiState.errorMessage != null) {
                    item {
                        Text(
                            text = productUiState.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (productUiState.successMessage != null) {
                    item {
                        Text(
                            text = productUiState.successMessage,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Produtos",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Text(
                                text = "${productUiState.filteredProducts.size} itens encontrados",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        AssistChip(
                            onClick = {},
                            label = {
                                Text(text = productUiState.selectedCategory)
                            }
                        )
                    }
                }

                if (productUiState.filteredProducts.isEmpty()) {
                    item {
                        EmptyProductsBox(
                            isAdmin = isAdmin,
                            hasProducts = productUiState.products.isNotEmpty(),
                            onSeedProductsClick = onSeedProductsClick
                        )
                    }
                } else {
                    items(
                        items = productUiState.filteredProducts,
                        key = { product -> product.id }
                    ) { product ->
                        ProductCard(
                            product = product,
                            onClick = {
                                onProductClick(product)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeBanner(
    appConfig: AppConfig,
    isAdmin: Boolean,
    hasProducts: Boolean,
    onSeedProductsClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        shape = RoundedCornerShape(28.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                )
        ) {
            if (appConfig.bannerImageUrl.isNotBlank()) {
                AsyncImage(
                    model = appConfig.bannerImageUrl,
                    contentDescription = appConfig.bannerTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.scrim.copy(alpha = 0.72f),
                                MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f),
                                MaterialTheme.colorScheme.scrim.copy(alpha = 0.08f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(22.dp)
            ) {
                Text(
                    text = appConfig.storeSubtitle,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = appConfig.bannerTitle,
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(top = 6.dp)
                )

                Text(
                    text = appConfig.bannerDescription,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                    modifier = Modifier.padding(top = 8.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isAdmin && !hasProducts) {
                    Button(
                        onClick = onSeedProductsClick
                    ) {
                        Text(text = "Adicionar produtos de exemplo")
                    }
                } else {
                    TextButton(
                        onClick = {}
                    ) {
                        Text(
                            text = appConfig.offerButtonText,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyProductsBox(
    isAdmin: Boolean,
    hasProducts: Boolean,
    onSeedProductsClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.ShoppingBag,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Nenhum produto encontrado",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 12.dp)
            )

            Text(
                text = if (hasProducts) {
                    "Nenhum produto corresponde à sua busca ou categoria selecionada."
                } else {
                    "Cadastre produtos ou use os exemplos para popular sua loja."
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )

            if (isAdmin && !hasProducts) {
                Button(
                    onClick = onSeedProductsClick,
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text(text = "Adicionar exemplos")
                }
            }
        }
    }
}
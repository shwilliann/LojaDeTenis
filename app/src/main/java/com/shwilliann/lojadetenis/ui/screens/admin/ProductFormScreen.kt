package com.shwilliann.lojadetenis.ui.screens.admin

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Inventory
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.shwilliann.lojadetenis.data.model.Product
import com.shwilliann.lojadetenis.utils.Constants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormScreen(
    productToEdit: Product?,
    onBackClick: () -> Unit,
    onSaveClick: (Product) -> Unit
) {
    val isEditing = productToEdit != null

    var name by remember(productToEdit?.id) {
        mutableStateOf(productToEdit?.name ?: "")
    }

    var brand by remember(productToEdit?.id) {
        mutableStateOf(productToEdit?.brand ?: "")
    }

    var category by remember(productToEdit?.id) {
        mutableStateOf(productToEdit?.category ?: "Tênis")
    }

    var description by remember(productToEdit?.id) {
        mutableStateOf(productToEdit?.description ?: "")
    }

    var priceText by remember(productToEdit?.id) {
        mutableStateOf(productToEdit?.price?.toString()?.replace(".", ",") ?: "")
    }

    var oldPriceText by remember(productToEdit?.id) {
        mutableStateOf(productToEdit?.oldPrice?.toString()?.replace(".", ",") ?: "")
    }

    var quantityText by remember(productToEdit?.id) {
        mutableStateOf(productToEdit?.quantity?.toString() ?: "")
    }

    var imageUrl by remember(productToEdit?.id) {
        mutableStateOf(productToEdit?.imageUrl ?: "")
    }

    var sizesText by remember(productToEdit?.id) {
        mutableStateOf(productToEdit?.sizes?.joinToString(", ") ?: "")
    }

    var colorsText by remember(productToEdit?.id) {
        mutableStateOf(productToEdit?.colors?.joinToString(", ") ?: "")
    }

    var featured by remember(productToEdit?.id) {
        mutableStateOf(productToEdit?.featured ?: false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .padding(WindowInsets.statusBars.asPaddingValues())
            .padding(WindowInsets.navigationBars.asPaddingValues()),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isEditing) "Editar produto" else "Novo produto",
                            fontWeight = FontWeight.ExtraBold
                        )

                        Text(
                            text = if (isEditing) {
                                "Atualize as informações do produto"
                            } else {
                                "Cadastre um novo item na loja"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowBack,
                            contentDescription = null
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProductImagePreview(
                imageUrl = imageUrl,
                productName = name
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Informações principais",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )

                    ProductTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            errorMessage = null
                        },
                        label = "Nome do produto",
                        icon = Icons.Rounded.Title
                    )

                    ProductTextField(
                        value = brand,
                        onValueChange = {
                            brand = it
                            errorMessage = null
                        },
                        label = "Marca",
                        icon = Icons.Rounded.WorkspacePremium
                    )

                    CategoryDropdown(
                        selectedCategory = category,
                        onCategorySelected = {
                            category = it
                            errorMessage = null
                        }
                    )

                    ProductTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            errorMessage = null
                        },
                        label = "Descrição",
                        icon = Icons.Rounded.Sell,
                        minLines = 3,
                        singleLine = false
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Preço e estoque",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )

                    ProductTextField(
                        value = priceText,
                        onValueChange = {
                            priceText = it
                            errorMessage = null
                        },
                        label = "Preço atual",
                        icon = Icons.Rounded.LocalOffer,
                        keyboardType = KeyboardType.Decimal
                    )

                    ProductTextField(
                        value = oldPriceText,
                        onValueChange = {
                            oldPriceText = it
                            errorMessage = null
                        },
                        label = "Preço antigo, opcional",
                        icon = Icons.Rounded.LocalOffer,
                        keyboardType = KeyboardType.Decimal
                    )

                    ProductTextField(
                        value = quantityText,
                        onValueChange = {
                            quantityText = it
                            errorMessage = null
                        },
                        label = "Quantidade em estoque",
                        icon = Icons.Rounded.Inventory,
                        keyboardType = KeyboardType.Number
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Imagem e variações",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )

                    ProductTextField(
                        value = imageUrl,
                        onValueChange = {
                            imageUrl = it
                            errorMessage = null
                        },
                        label = "URL da imagem",
                        icon = Icons.Rounded.Image
                    )

                    ProductTextField(
                        value = sizesText,
                        onValueChange = {
                            sizesText = it
                            errorMessage = null
                        },
                        label = "Tamanhos separados por vírgula",
                        icon = Icons.Rounded.Straighten
                    )

                    ProductTextField(
                        value = colorsText,
                        onValueChange = {
                            colorsText = it
                            errorMessage = null
                        },
                        label = "Cores separadas por vírgula",
                        icon = Icons.Rounded.Palette
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        ) {
                            Text(
                                text = "Produto em destaque",
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Aparece com selo de destaque nos cards.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Switch(
                            checked = featured,
                            onCheckedChange = {
                                featured = it
                            }
                        )
                    }
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = {
                    val price = parseDouble(priceText)
                    val oldPrice = parseNullableDouble(oldPriceText)
                    val quantity = quantityText.toIntOrNull()

                    when {
                        name.trim().isBlank() -> {
                            errorMessage = "Digite o nome do produto."
                        }

                        brand.trim().isBlank() -> {
                            errorMessage = "Digite a marca do produto."
                        }

                        category.trim().isBlank() -> {
                            errorMessage = "Selecione a categoria."
                        }

                        description.trim().isBlank() -> {
                            errorMessage = "Digite a descrição do produto."
                        }

                        price == null || price <= 0.0 -> {
                            errorMessage = "Digite um preço válido."
                        }

                        quantity == null || quantity < 0 -> {
                            errorMessage = "Digite uma quantidade válida."
                        }

                        imageUrl.trim().isBlank() -> {
                            errorMessage = "Cole a URL da imagem do produto."
                        }

                        else -> {
                            val product = Product(
                                id = productToEdit?.id ?: "",
                                name = name.trim(),
                                brand = brand.trim(),
                                category = category.trim(),
                                description = description.trim(),
                                price = price,
                                oldPrice = oldPrice,
                                quantity = quantity,
                                imageUrl = imageUrl.trim(),
                                sizes = splitTextList(sizesText),
                                colors = splitTextList(colorsText),
                                featured = featured,
                                createdAt = productToEdit?.createdAt ?: System.currentTimeMillis(),
                                updatedAt = System.currentTimeMillis()
                            )

                            onSaveClick(product)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                contentPadding = PaddingValues(horizontal = 18.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isEditing) "Salvar alterações" else "Adicionar produto",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ProductImagePreview(
    imageUrl: String,
    productName: String
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp)
    ) {
        if (imageUrl.isBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Prévia da imagem",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        } else {
            AsyncImage(
                model = imageUrl,
                contentDescription = productName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    }
}

@Composable
private fun ProductTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    minLines: Int = 1,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(text = label)
        },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null
            )
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        minLines = minLines,
        singleLine = singleLine,
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            focusedLabelColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryDropdown(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    val categories = Constants.productCategories.filter {
        it != "Todos"
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            expanded = !expanded
        }
    ) {
        OutlinedTextField(
            value = selectedCategory,
            onValueChange = {},
            readOnly = true,
            label = {
                Text(text = "Categoria")
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Sell,
                    contentDescription = null
                )
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            },
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                focusedLabelColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            categories.forEach { category ->
                DropdownMenuItem(
                    text = {
                        Text(text = category)
                    },
                    onClick = {
                        onCategorySelected(category)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun parseDouble(value: String): Double? {
    return value
        .trim()
        .replace(",", ".")
        .toDoubleOrNull()
}

private fun parseNullableDouble(value: String): Double? {
    if (value.trim().isBlank()) {
        return null
    }

    return parseDouble(value)
}

private fun splitTextList(value: String): List<String> {
    return value
        .split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() }
}
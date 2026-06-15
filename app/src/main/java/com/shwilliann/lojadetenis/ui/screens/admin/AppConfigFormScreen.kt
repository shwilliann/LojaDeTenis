package com.shwilliann.lojadetenis.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.shwilliann.lojadetenis.data.model.AppConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppConfigFormScreen(
    config: AppConfig,
    isLoading: Boolean,
    errorMessage: String?,
    successMessage: String?,
    onBackClick: () -> Unit,
    onSaveClick: (AppConfig) -> Unit,
    onClearMessages: () -> Unit
) {
    var storeName by remember(config.updatedAt) {
        mutableStateOf(config.storeName)
    }

    var storeSubtitle by remember(config.updatedAt) {
        mutableStateOf(config.storeSubtitle)
    }

    var bannerTitle by remember(config.updatedAt) {
        mutableStateOf(config.bannerTitle)
    }

    var bannerDescription by remember(config.updatedAt) {
        mutableStateOf(config.bannerDescription)
    }

    var bannerImageUrl by remember(config.updatedAt) {
        mutableStateOf(config.bannerImageUrl)
    }

    var offerButtonText by remember(config.updatedAt) {
        mutableStateOf(config.offerButtonText)
    }

    var primaryCategory by remember(config.updatedAt) {
        mutableStateOf(config.primaryCategory)
    }

    var localError by remember {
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
                            text = "Editar loja",
                            fontWeight = FontWeight.ExtraBold
                        )

                        Text(
                            text = "Informações vindas do Firestore",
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
            StorePreviewCard(
                storeName = storeName,
                storeSubtitle = storeSubtitle,
                bannerTitle = bannerTitle,
                bannerDescription = bannerDescription,
                bannerImageUrl = bannerImageUrl
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Dados principais",
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleLarge
                    )

                    ConfigTextField(
                        value = storeName,
                        onValueChange = {
                            storeName = it
                            localError = null
                            onClearMessages()
                        },
                        label = "Nome da loja",
                        icon = Icons.Rounded.Storefront
                    )

                    ConfigTextField(
                        value = storeSubtitle,
                        onValueChange = {
                            storeSubtitle = it
                            localError = null
                            onClearMessages()
                        },
                        label = "Subtítulo da loja",
                        icon = Icons.Rounded.Info,
                        singleLine = false,
                        minLines = 2
                    )

                    ConfigTextField(
                        value = primaryCategory,
                        onValueChange = {
                            primaryCategory = it
                            localError = null
                            onClearMessages()
                        },
                        label = "Categoria principal",
                        icon = Icons.Rounded.LocalOffer
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Banner da Home",
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleLarge
                    )

                    ConfigTextField(
                        value = bannerTitle,
                        onValueChange = {
                            bannerTitle = it
                            localError = null
                            onClearMessages()
                        },
                        label = "Título do banner",
                        icon = Icons.Rounded.Title
                    )

                    ConfigTextField(
                        value = bannerDescription,
                        onValueChange = {
                            bannerDescription = it
                            localError = null
                            onClearMessages()
                        },
                        label = "Descrição do banner",
                        icon = Icons.Rounded.Info,
                        singleLine = false,
                        minLines = 3
                    )

                    ConfigTextField(
                        value = bannerImageUrl,
                        onValueChange = {
                            bannerImageUrl = it
                            localError = null
                            onClearMessages()
                        },
                        label = "URL da imagem do banner",
                        icon = Icons.Rounded.Image,
                        singleLine = false,
                        minLines = 2
                    )

                    ConfigTextField(
                        value = offerButtonText,
                        onValueChange = {
                            offerButtonText = it
                            localError = null
                            onClearMessages()
                        },
                        label = "Texto do botão de oferta",
                        icon = Icons.Rounded.LocalOffer
                    )
                }
            }

            if (localError != null) {
                Text(
                    text = localError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }

            if (successMessage != null) {
                Text(
                    text = successMessage,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = {
                    when {
                        storeName.trim().isBlank() -> {
                            localError = "Digite o nome da loja."
                        }

                        storeSubtitle.trim().isBlank() -> {
                            localError = "Digite o subtítulo da loja."
                        }

                        bannerTitle.trim().isBlank() -> {
                            localError = "Digite o título do banner."
                        }

                        bannerDescription.trim().isBlank() -> {
                            localError = "Digite a descrição do banner."
                        }

                        bannerImageUrl.trim().isBlank() -> {
                            localError = "Cole a URL da imagem do banner."
                        }

                        offerButtonText.trim().isBlank() -> {
                            localError = "Digite o texto do botão."
                        }

                        else -> {
                            val updatedConfig = config.copy(
                                storeName = storeName.trim(),
                                storeSubtitle = storeSubtitle.trim(),
                                bannerTitle = bannerTitle.trim(),
                                bannerDescription = bannerDescription.trim(),
                                bannerImageUrl = bannerImageUrl.trim(),
                                offerButtonText = offerButtonText.trim(),
                                primaryCategory = primaryCategory.trim().ifBlank { "Tênis" },
                                updatedAt = System.currentTimeMillis()
                            )

                            onSaveClick(updatedConfig)
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                contentPadding = PaddingValues(horizontal = 18.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null
                )

                Text(
                    text = if (isLoading) "Salvando..." else "Salvar informações",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StorePreviewCard(
    storeName: String,
    storeSubtitle: String,
    bannerTitle: String,
    bannerDescription: String,
    bannerImageUrl: String
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(MaterialTheme.colorScheme.primaryContainer)
        ) {
            if (bannerImageUrl.isNotBlank()) {
                AsyncImage(
                    model = bannerImageUrl,
                    contentDescription = bannerTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.45f))
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
            ) {
                Text(
                    text = storeName.ifBlank { "Nome da loja" },
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = storeSubtitle.ifBlank { "Subtítulo da loja" },
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                    modifier = Modifier.padding(top = 4.dp)
                )

                Text(
                    text = bannerTitle.ifBlank { "Título do banner" },
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(top = 14.dp)
                )

                Text(
                    text = bannerDescription.ifBlank { "Descrição do banner" },
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ConfigTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1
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
        singleLine = singleLine,
        minLines = minLines,
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            focusedLabelColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
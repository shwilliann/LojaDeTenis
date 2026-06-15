package com.shwilliann.lojadetenis.data.model

data class AppConfig(
    val id: String = "main",
    val storeName: String = "Sneaker Store",
    val storeSubtitle: String = "Tênis, acessórios e estilo em um só lugar",
    val bannerTitle: String = "Coleção Premium",
    val bannerDescription: String = "Tênis, meias, cintos e relógios com visual moderno para sua loja.",
    val bannerImageUrl: String = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=1200&q=80",
    val offerButtonText: String = "Confira as ofertas",
    val primaryCategory: String = "Tênis",
    val updatedAt: Long = System.currentTimeMillis()
)
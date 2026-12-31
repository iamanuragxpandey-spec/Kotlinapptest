package com.example.spotify_activity.model

data class ProductModel(
    var productId: String = "",
    var productName: String = "",
    var price: Double = 0.0,
    var description: String = "",
    var categoryId: String = "",
    var imageUrl: String = ""
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "productId" to productId,
            "productName" to productName,
            "price" to price,
            "description" to description,
            "categoryId" to categoryId,
            "imageUrl" to imageUrl
        )
    }
}

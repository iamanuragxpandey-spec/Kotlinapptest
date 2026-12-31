package com.example.spotify_activity.viewmodel

import androidx.lifecycle.ViewModel
import com.example.spotify_activity.model.ProductModel
import com.example.spotify_activity.repo.ProductRepo

class ProductViewModel(private val repo: ProductRepo) : ViewModel() {
    fun addProduct(model: ProductModel, callback: (Boolean, String) -> Unit) {
        repo.createProduct(
            name = model.productName,
            description = model.description,
            price = model.price,
            categoryId = model.categoryId,
            imageUrl = model.imageUrl,
            callback = callback
        )
    }

    fun updateProduct(productId: String, model: ProductModel, callback: (Boolean, String) -> Unit) {
        repo.updateProduct(productId, model, callback)
    }

    fun deleteProduct(productId: String, callback: (Boolean, String) -> Unit) {
        repo.deleteProduct(productId, callback)
    }
}

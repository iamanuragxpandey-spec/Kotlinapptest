package com.example.spotify_activity.repo

import com.example.spotify_activity.model.ProductModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ProductRepoImpl: ProductRepo {
    val database: FirebaseDatabase = FirebaseDatabase.getInstance("https://nd-learn-default-rtdb.asia-southeast1.firebasedatabase.app")
    val ref: DatabaseReference = database.getReference("product")

    override fun createProduct(
        name: String,
        description: String,
        price: Double,
        categoryId: String,
        imageUrl: String,
        callback: (Boolean, String) -> Unit
    ) {
        val id = ref.push().key
        if (id == null) {
            callback(false, "Could not generate product key")
            return
        }
        val product = ProductModel(
            productId = id,
            productName = name,
            description = description,
            price = price,
            categoryId = categoryId,
            imageUrl = imageUrl
        )
        ref.child(id).setValue(product)
            .addOnSuccessListener {
                callback(true, "Product Added")
            }
            .addOnFailureListener { e ->
                callback(false, e.message ?: "Failed to add product")
            }
    }

    override fun updateProduct(
        productId: String,
        model: ProductModel,
        callback: (Boolean, String) -> Unit
    ) {
        if (productId.isBlank()) {
            callback(false, "Invalid product ID")
            return
        }
        ref.child(productId).updateChildren(model.toMap())
            .addOnSuccessListener { callback(true, "Product updated successfully") }
            .addOnFailureListener { callback(false, it.message ?: "Failed to update") }
    }

    override fun deleteProduct(
        productId: String,
        callback: (Boolean, String) -> Unit
    ) {
        if (productId.isBlank()) {
            callback(false, "Invalid product ID")
            return
        }
        ref.child(productId).removeValue()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Product deleted successfully")
                } else {
                    callback(false, task.exception?.message ?: "Failed to delete product")
                }
            }
    }

    override fun getProductById(
        productId: String,
        callback: (Boolean, String, ProductModel?) -> Unit
    ) {
        ref.child(productId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val data = try {
                        snapshot.getValue(ProductModel::class.java)
                    } catch (_: Exception) {
                        null
                    }
                    if (data != null) {
                        if (data.productId.isBlank()) {
                            data.productId = snapshot.key ?: ""
                        }
                        callback(true, "Data fetched successfully", data)
                    } else {
                        callback(false, "Failed to parse product data", null)
                    }
                } else {
                    callback(false, "Data does not exist", null)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun getAllProduct(
        callback: (Boolean, String, List<ProductModel>?) -> Unit
    ) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val _allProduct = mutableListOf<ProductModel>()
                    for (data in snapshot.children) {
                        val product = try {
                            data.getValue(ProductModel::class.java)
                        } catch (_: Exception) {
                            null
                        }
                        if (product != null) {
                            if (product.productId.isBlank()) {
                                product.productId = data.key ?: ""
                            }
                            _allProduct.add(product)
                        }
                    }
                    callback(true, "Data fetched", _allProduct)
                } else {
                    callback(true, "No products found", emptyList())
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }
}

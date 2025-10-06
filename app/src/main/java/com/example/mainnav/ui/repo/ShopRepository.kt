package com.example.mainnav.data

import com.example.mainnav.model.Product
import com.google.firebase.firestore.FirebaseFirestore

class ShopRepository {
    private val db = FirebaseFirestore.getInstance()

    fun getProducts(onSuccess: (List<Product>) -> Unit, onError: (String) -> Unit) {
        db.collection("products").get()
            .addOnSuccessListener { q ->
                val list = q.documents.mapNotNull { d ->
                    val title = d.getString("title") ?: return@mapNotNull null
                    val price = d.getDouble("price") ?: 0.0
                    val image = d.getString("imageUrl") ?: ""
                    val cat = d.getString("category") ?: ""
                    val requestCount = d.getLong("requestCount") ?: 0L
                    Product(d.id, title, price, image, cat)
                }
                onSuccess(list)
            }
            .addOnFailureListener { onError(it.localizedMessage ?: "error") }
    }
}

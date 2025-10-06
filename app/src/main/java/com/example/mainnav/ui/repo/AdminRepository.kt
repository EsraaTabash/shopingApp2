package com.example.mainnav.data

import com.example.mainnav.model.Category
import com.example.mainnav.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class AdminRepository {
    private val db = FirebaseFirestore.getInstance()

    fun listenCategories(onChange: (List<Category>) -> Unit): ListenerRegistration {
        return db.collection("categories").addSnapshotListener { snap, _ ->
            val list = snap?.documents?.map {
                Category(
                    id = it.id,
                    name = it.getString("name") ?: "",
                    iconUrl = it.getString("iconUrl") ?: ""
                )
            } ?: emptyList()
            onChange(list)
        }
    }

    fun addCategory(name: String, iconUrl: String, onDone: (Boolean) -> Unit) {
        val map = mapOf("name" to name, "iconUrl" to iconUrl)
        db.collection("categories").add(map).addOnCompleteListener { onDone(it.isSuccessful) }
    }

    fun updateCategory(id: String, name: String, iconUrl: String, onDone: (Boolean) -> Unit) {
        val map = mapOf("name" to name, "iconUrl" to iconUrl)
        db.collection("categories").document(id).set(map).addOnCompleteListener { onDone(it.isSuccessful) }
    }

    fun deleteCategory(id: String, onDone: (Boolean) -> Unit) {
        db.collection("categories").document(id).delete().addOnCompleteListener { onDone(it.isSuccessful) }
    }

    fun listenProducts(onChange: (List<Product>) -> Unit): ListenerRegistration {
        return db.collection("products").addSnapshotListener { snap, _ ->
            val list = snap?.documents?.map {
                Product(
                    id = it.id,
                    title = it.getString("title") ?: "",
                    price = it.getDouble("price") ?: 0.0,
                    imageUrl = it.getString("imageUrl") ?: "",
                    category = it.getString("category") ?: ""
                )
            } ?: emptyList()
            onChange(list)
        }
    }

    fun addProduct(title: String, price: Double, imageUrl: String, category: String, onDone: (Boolean) -> Unit) {
        val map = mapOf("title" to title, "price" to price, "imageUrl" to imageUrl, "category" to category)
        db.collection("products").add(map).addOnCompleteListener { onDone(it.isSuccessful) }
    }

    fun updateProduct(id: String, title: String, price: Double, imageUrl: String, category: String, onDone: (Boolean) -> Unit) {
        val map = mapOf("title" to title, "price" to price, "imageUrl" to imageUrl, "category" to category)
        db.collection("products").document(id).set(map).addOnCompleteListener { onDone(it.isSuccessful) }
    }

    fun deleteProduct(id: String, onDone: (Boolean) -> Unit) {
        db.collection("products").document(id).delete().addOnCompleteListener { onDone(it.isSuccessful) }
    }
}

package com.example.mainnav.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class OrderRepository {
    private val db = FirebaseFirestore.getInstance()
    private val uid get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    fun createOrder(total: Double, onDone: (Boolean) -> Unit) {
        val u = uid
        if (u.isEmpty()) { onDone(false); return }

        val cartItemsRef = db.collection("carts").document(u).collection("items")

        cartItemsRef.get()
            .addOnSuccessListener { snap ->
                if (snap == null || snap.isEmpty) { onDone(false); return@addOnSuccessListener }

                val orderRef = db.collection("orders").document()
                val batch = db.batch()

                batch.set(orderRef, mapOf(
                    "userId" to u,
                    "total" to total,
                    "createdAt" to FieldValue.serverTimestamp()
                ))

                snap.documents.forEach { d ->
                    val productId = d.getString("productId") ?: d.getString("id") ?: d.id
                    val title     = d.getString("title") ?: ""
                    val price     = d.getDouble("price") ?: 0.0
                    val qty       = (d.getLong("qty") ?: 0L).toInt().coerceAtLeast(0)
                    val imageUrl  = d.getString("imageUrl")

                    val itemRef = orderRef.collection("items").document(productId)
                    batch.set(itemRef, mapOf(
                        "productId" to productId,
                        "title" to title,
                        "price" to price,
                        "qty" to qty,
                        "imageUrl" to imageUrl
                    ))

                    if (qty > 0) {
                        val productRef = db.collection("products").document(productId)
                        batch.update(productRef, "requestCount", FieldValue.increment(qty.toLong()))
                    }
                }

                batch.commit()
                    .addOnSuccessListener { onDone(true) }
                    .addOnFailureListener  { onDone(false) }
            }
            .addOnFailureListener { onDone(false) }
    }
}

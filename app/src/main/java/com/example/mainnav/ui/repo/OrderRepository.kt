package com.example.mainnav.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class OrderRepository {
    private val db = FirebaseFirestore.getInstance()
    private val uid get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    fun createOrder(total: Double, onDone: (Boolean) -> Unit) {
        if (uid.isEmpty()) { onDone(false); return }
        val order = hashMapOf("userId" to uid, "total" to total, "timestamp" to System.currentTimeMillis())
        db.collection("orders").add(order).addOnCompleteListener { onDone(it.isSuccessful) }
    }
}

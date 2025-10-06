package com.example.mainnav.data

import com.example.mainnav.model.CartItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CartRepository {
    private val db = FirebaseFirestore.getInstance()
    private val uid get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    fun add(item: CartItem, onDone: (Boolean) -> Unit) {
        if (uid.isEmpty()) { onDone(false); return }
        val ref = db.collection("carts").document(uid).collection("items").document(item.id)
        ref.get().addOnSuccessListener { d ->
            val q = (d.getLong("qty")?.toInt() ?: 0) + item.qty
            val map = mapOf("title" to item.title, "price" to item.price, "imageUrl" to item.imageUrl, "qty" to q)
            ref.set(map).addOnCompleteListener { onDone(it.isSuccessful) }
        }.addOnFailureListener { onDone(false) }
    }

    fun listen(onChange: (List<CartItem>) -> Unit) {
        if (uid.isEmpty()) { onChange(emptyList()); return }
        db.collection("carts").document(uid).collection("items")
            .addSnapshotListener { snap, _ ->
                val list = snap?.documents?.map {
                    CartItem(
                        id = it.id,
                        title = it.getString("title") ?: "",
                        price = it.getDouble("price") ?: 0.0,
                        imageUrl = it.getString("imageUrl") ?: "",
                        qty = it.getLong("qty")?.toInt() ?: 1
                    )
                } ?: emptyList()
                onChange(list)
            }
    }

    fun updateQty(id: String, qty: Int, onDone: (Boolean) -> Unit) {
        if (uid.isEmpty()) { onDone(false); return }
        val ref = db.collection("carts").document(uid).collection("items").document(id)
        if (qty <= 0) ref.delete().addOnCompleteListener { onDone(it.isSuccessful) }
        else ref.update("qty", qty).addOnCompleteListener { onDone(it.isSuccessful) }
    }

    fun remove(id: String, onDone: (Boolean) -> Unit) {
        if (uid.isEmpty()) { onDone(false); return }
        db.collection("carts").document(uid).collection("items").document(id)
            .delete().addOnCompleteListener { onDone(it.isSuccessful) }
    }

    fun clear(onDone: (Boolean) -> Unit) {
        if (uid.isEmpty()) { onDone(false); return }
        db.collection("carts").document(uid).collection("items").get()
            .addOnSuccessListener { q ->
                val b = db.batch()
                q.documents.forEach { b.delete(it.reference) }
                b.commit().addOnCompleteListener { onDone(it.isSuccessful) }
            }.addOnFailureListener { onDone(false) }
    }
}

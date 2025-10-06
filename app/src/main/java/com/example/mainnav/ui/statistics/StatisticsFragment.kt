package com.example.mainnav.ui.statistics

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.mainnav.R
import com.google.firebase.firestore.FirebaseFirestore

class StatisticsFragment : Fragment() {

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = FirebaseFirestore.getInstance()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_statics, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val totalSalesText = view.findViewById<TextView>(R.id.totalSalesText)
        val ordersCountText = view.findViewById<TextView>(R.id.ordersCountText)
        val usersCountText = view.findViewById<TextView>(R.id.usersCountText)

        db.collection("orders").get()
            .addOnSuccessListener { snap ->
                val total = snap.documents.sumOf { it.getDouble("total") ?: 0.0 }
                val count = snap.size()
                totalSalesText.text = "Total Sales: $${"%.2f".format(total)}"
                ordersCountText.text = "Orders: $count"
            }

        db.collection("users").get()
            .addOnSuccessListener { snap ->
                usersCountText.text = "Users: ${snap.size()}"
            }
    }
}

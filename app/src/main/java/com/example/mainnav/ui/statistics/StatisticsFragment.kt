package com.example.mainnav.ui.statistics

import android.os.Bundle
import android.view.*
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.mainnav.R
import com.google.firebase.firestore.FirebaseFirestore

class StatisticsFragment : Fragment() {
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_statics, container, false) // أو fragment_statistics
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val totalSales = view.findViewById<TextView>(R.id.totalSalesText)
        val ordersCount = view.findViewById<TextView>(R.id.ordersCountText)
        val usersCount = view.findViewById<TextView>(R.id.usersCountText)

        db.collection("orders").addSnapshotListener { snap, _ ->
            val count = snap?.size() ?: 0
            val total = snap?.documents?.sumOf { it.getDouble("total") ?: 0.0 } ?: 0.0
            ordersCount.text = "Orders: $count"
            totalSales.text = "Total Sales: $${"%.2f".format(total)}"
        }
        db.collection("users").addSnapshotListener { snap, _ ->
            usersCount.text = "Users: ${snap?.size() ?: 0}"
        }
    }
}

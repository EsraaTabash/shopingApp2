package com.example.mainnav.ui.statistics

import android.os.Bundle
import android.view.*
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.mainnav.R
import com.google.android.material.card.MaterialCardView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class StatisticsFragment : Fragment() {
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_statics, container, false) // إبقِ اسم الملف كما هو عندك
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val totalSales = view.findViewById<TextView>(R.id.totalSalesText)
        val ordersCount = view.findViewById<TextView>(R.id.ordersCountText)
        val usersCount  = view.findViewById<TextView>(R.id.usersCountText)

        val topCard  = view.findViewById<MaterialCardView>(R.id.topCard)
        val topImage = view.findViewById<ImageView>(R.id.topImage)
        val topTitle = view.findViewById<TextView>(R.id.topTitle)
        val topQty   = view.findViewById<TextView>(R.id.topQty)

        db.collection("orders").addSnapshotListener { snap, _ ->
            val count = snap?.size() ?: 0
            val total = snap?.documents?.sumOf { it.getDouble("total") ?: 0.0 } ?: 0.0
            ordersCount.text = "Orders: $count"
            totalSales.text  = "Total Sales: $${"%.2f".format(total)}"
        }
        db.collection("users").addSnapshotListener { snap, _ ->
            usersCount.text = "Users: ${snap?.size() ?: 0}"
        }

        db.collection("products")
            .orderBy("requestCount", Query.Direction.DESCENDING)
            .limit(1)
            .addSnapshotListener { snap, e ->
                if (e != null) {
                    val card = view.findViewById<MaterialCardView>(R.id.topCard)
                    card.visibility = View.GONE
                    return@addSnapshotListener
                }
                val doc = snap?.documents?.firstOrNull()
                if (doc == null) {
                    topCard.visibility = View.GONE
                    return@addSnapshotListener
                }

                topCard.visibility = View.VISIBLE
                val title = doc.getString("title") ?: "Product"
                val qty   = (doc.getLong("requestCount") ?: 0L).toInt()
                val img   = doc.getString("imageUrl")

                topTitle.text = title
                topQty.text   = "x$qty"

                if (!img.isNullOrBlank()) {
                    topImage.visibility = View.VISIBLE
                    Glide.with(this).load(img).into(topImage)
                } else {
                    topImage.setImageResource(R.drawable.ic_launcher_background)
                }
            }

    }
}

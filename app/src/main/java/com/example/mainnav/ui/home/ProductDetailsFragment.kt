package com.example.mainnav.ui.product

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.mainnav.R
import com.example.mainnav.data.CartRepository
import com.example.mainnav.model.CartItem

class ProductDetailsFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_product_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val img = view.findViewById<ImageView>(R.id.detailImage)
        val title = view.findViewById<TextView>(R.id.detailTitle)
        val price = view.findViewById<TextView>(R.id.detailPrice)
        val add = view.findViewById<Button>(R.id.addToCartButton)

        val id = arguments?.getString("id").orEmpty()
        val t = arguments?.getString("title").orEmpty()
        val p = arguments?.getDouble("price") ?: 0.0
        val u = arguments?.getString("imageUrl").orEmpty()

        title.text = t
        price.text = "$" + String.format("%.2f", p)
        Glide.with(img).load(u).centerCrop().into(img)

        val repo = CartRepository()
        add.setOnClickListener {
            repo.add(CartItem(id, t, p, u, 1)) { }
        }
    }

    companion object {
        fun args(id: String, title: String, price: Double, imageUrl: String) = Bundle().apply {
            putString("id", id); putString("title", title); putDouble("price", price); putString("imageUrl", imageUrl)
        }
    }
}

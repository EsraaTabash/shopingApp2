package com.example.mainnav.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mainnav.R
import com.example.mainnav.model.Product

class ProductGridAdapter(
    private val onClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductGridAdapter.VH>() {

    private val all = mutableListOf<Product>()
    private val visible = mutableListOf<Product>()

    fun submit(list: List<Product>) {
        all.clear(); all.addAll(list)
        visible.clear()
        visible.addAll(list)
        notifyDataSetChanged()
    }



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return VH(v, onClick)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(visible[position])

    override fun getItemCount(): Int = visible.size

    class VH(itemView: View, private val onClick: (Product) -> Unit) : RecyclerView.ViewHolder(itemView) {
        private val img: ImageView = itemView.findViewById(R.id.productImage)
        private val title: TextView = itemView.findViewById(R.id.productTitle)
        private val price: TextView = itemView.findViewById(R.id.productPrice)
        private var item: Product? = null

        init {
            itemView.setOnClickListener {
                item?.let(onClick)
            }
        }

        fun bind(p: Product) {
            item = p
            title.text = p.title
            price.text = "$" + String.format("%.2f", p.price)
            Glide.with(img.context).load(p.imageUrl).centerCrop().into(img)
        }

    }
    fun filter(q: String) {
        val query = q.trim().lowercase()
        visible.clear()
        if (query.isEmpty()) {
            visible.addAll(all)
        } else {
            visible.addAll(all.filter {
                it.title.lowercase().contains(query) || it.category.lowercase().contains(query)
            })
        }
        notifyDataSetChanged()
    }
}

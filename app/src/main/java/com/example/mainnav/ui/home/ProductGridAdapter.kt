package com.example.mainnav.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mainnav.R
import com.example.mainnav.model.Product

class ProductGridAdapter(
    private val onOpen: (Product) -> Unit,
    private val onAdd: (Product) -> Unit
) : RecyclerView.Adapter<ProductGridAdapter.VH>() {

    private val all = mutableListOf<Product>()
    private val visible = mutableListOf<Product>()

    fun submit(list: List<Product>) {
        val diff = DiffUtil.calculateDiff(D(all.toList(), list))
        all.clear(); all.addAll(list)
        visible.clear(); visible.addAll(list)
        diff.dispatchUpdatesTo(this)
    }

    fun filter(q: String) {
        val s = q.trim().lowercase()
        val target = if (s.isEmpty()) all else all.filter {
            it.title.lowercase().contains(s) || it.category.lowercase().contains(s)
        }
        val diff = DiffUtil.calculateDiff(D(visible.toList(), target))
        visible.clear(); visible.addAll(target)
        diff.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return VH(v, onOpen, onAdd)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(visible[position])

    override fun getItemCount(): Int = visible.size

    override fun getItemId(position: Int): Long = visible[position].id.hashCode().toLong()

    class VH(
        itemView: View,
        private val onOpen: (Product) -> Unit,
        private val onAdd: (Product) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val img: ImageView = itemView.findViewById(R.id.productImage)
        private val title: TextView = itemView.findViewById(R.id.productTitle)
        private val price: TextView = itemView.findViewById(R.id.productPrice)
        private val add: ImageView? = itemView.findViewById(R.id.productAddIcon)
        private var p: Product? = null

        init {
            itemView.setOnClickListener { p?.let(onOpen) }
            add?.setOnClickListener { p?.let(onAdd) }
        }

        fun bind(x: Product) {
            p = x
            title.text = x.title
            price.text = "$" + String.format("%.2f", x.price)
            Glide.with(img.context).load(x.imageUrl).centerCrop().into(img)
        }
    }

    private class D(
        private val old: List<Product>,
        private val new: List<Product>
    ) : DiffUtil.Callback() {
        override fun getOldListSize() = old.size
        override fun getNewListSize() = new.size
        override fun areItemsTheSame(o: Int, n: Int) = old[o].id == new[n].id
        override fun areContentsTheSame(o: Int, n: Int) = old[o] == new[n]
    }
}

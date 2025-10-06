package com.example.mainnav.ui.adminPanel

import android.view.*
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mainnav.R
import com.example.mainnav.model.Product
class ProductAdminAdapter(
    private val onEdit: (Product) -> Unit,
    private val onDelete: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdminAdapter.VH>() {

    private val data = mutableListOf<Product>()

    fun submit(list: List<Product>) {
        data.clear(); data.addAll(list); notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_admin_product, parent, false)
        return VH(v, onEdit, onDelete)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(data[position])

    override fun getItemCount(): Int = data.size

    class VH(
        itemView: View,
        private val onEdit: (Product) -> Unit,
        private val onDelete: (Product) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val img: ImageView = itemView.findViewById(R.id.productImage)
        private val title: TextView = itemView.findViewById(R.id.productTitle)
        private val price: TextView = itemView.findViewById(R.id.productPrice)
        private val cat: TextView = itemView.findViewById(R.id.productCategory)
        private val edit: ImageButton = itemView.findViewById(R.id.btnEdit)
        private val del: ImageButton = itemView.findViewById(R.id.btnDelete)

        private var current: Product? = null

        init {
            edit.setOnClickListener { current?.let(onEdit) }
            del.setOnClickListener { current?.let(onDelete) }
        }

        fun bind(p: Product) {
            current = p
            title.text = p.title
            price.text = "$" + String.format("%.2f", p.price)
            cat.text = p.category
            Glide.with(img).load(p.imageUrl).centerCrop().into(img)
        }
    }
}

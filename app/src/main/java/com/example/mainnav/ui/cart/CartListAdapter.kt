package com.example.mainnav.ui.cart

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mainnav.R
import com.example.mainnav.model.CartItem

class CartListAdapter(
    private val onQty: (id: String, newQty: Int) -> Unit,
    private val onRemove: (id: String) -> Unit
) : RecyclerView.Adapter<CartListAdapter.VH>() {

    private val data = mutableListOf<CartItem>()

    fun submit(list: List<CartItem>) {
        data.clear(); data.addAll(list); notifyDataSetChanged()
    }

    fun total(): Double = data.sumOf { it.price * it.qty }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return VH(v, onQty, onRemove)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(data[position])

    override fun getItemCount(): Int = data.size

    class VH(
        itemView: View,
        private val onQty: (id: String, q: Int) -> Unit,
        private val onRemove: (id: String) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val img: ImageView = itemView.findViewById(R.id.itemImage)
        private val title: TextView = itemView.findViewById(R.id.itemTitle)
        private val price: TextView = itemView.findViewById(R.id.itemPrice)
        private val qty: TextView = itemView.findViewById(R.id.itemQty)
        private val minus: Button = itemView.findViewById(R.id.btnMinus)
        private val plus: Button = itemView.findViewById(R.id.btnPlus)
        private val remove: ImageButton = itemView.findViewById(R.id.btnRemove)

        private var current: CartItem? = null

        fun bind(x: CartItem) {
            current = x
            title.text = x.title
            price.text = "$" + String.format("%.2f", x.price)
            qty.text = x.qty.toString()
            Glide.with(img).load(x.imageUrl).centerCrop().into(img)

            minus.setOnClickListener { current?.let { c -> onQty(c.id.toString(), c.qty - 1) } }
            plus.setOnClickListener  { current?.let { c -> onQty(c.id.toString(), c.qty + 1) } }
            remove.setOnClickListener{ current?.let { c -> onRemove(c.id.toString()) } }
        }
    }
}

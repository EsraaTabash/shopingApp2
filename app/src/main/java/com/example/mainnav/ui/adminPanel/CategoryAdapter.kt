package com.example.mainnav.ui.adminPanel

import android.view.*
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mainnav.R
import com.example.mainnav.model.Category

class CategoryAdapter(
    private val onEdit: (Category) -> Unit,
    private val onDelete: (Category) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.VH>() {

    private val data = mutableListOf<Category>()

    fun submit(list: List<Category>) {
        data.clear(); data.addAll(list); notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_admin_category, parent, false)
        return VH(v, onEdit, onDelete)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(data[position])

    override fun getItemCount(): Int = data.size

    class VH(
        itemView: View,
        private val onEdit: (Category) -> Unit,
        private val onDelete: (Category) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val icon: ImageView = itemView.findViewById(R.id.categoryIcon)
        private val name: TextView = itemView.findViewById(R.id.categoryName)
        private val edit: ImageButton = itemView.findViewById(R.id.btnEdit)
        private val del: ImageButton = itemView.findViewById(R.id.btnDelete)

        private var current: Category? = null

        init {
            edit.setOnClickListener { current?.let(onEdit) }
            del.setOnClickListener { current?.let(onDelete) }
        }

        fun bind(c: Category) {
            current = c
            name.text = c.name
            Glide.with(icon).load(c.iconUrl).into(icon)
        }
    }
}

package com.example.mainnav.ui.adminPanel

import android.app.AlertDialog
import android.os.Bundle
import android.view.*
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mainnav.R
import com.example.mainnav.data.AdminRepository
import com.example.mainnav.model.Product
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.ListenerRegistration

class AdminProductsFragment : Fragment() {

    private lateinit var repo: AdminRepository
    private lateinit var recycler: RecyclerView
    private lateinit var fab: FloatingActionButton
    private lateinit var adapter: ProductAdminAdapter
    private var reg: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = AdminRepository()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_admin_products, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        recycler = view.findViewById(R.id.productsRecycler)
        fab = view.findViewById(R.id.addProductFab)
        adapter = ProductAdminAdapter(
            onEdit = { showProductDialog(it) },
            onDelete = { p -> repo.deleteProduct(p.id) { } }
        )
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter
        fab.setOnClickListener { showProductDialog(null) }
    }

    override fun onStart() {
        super.onStart()
        reg = repo.listenProducts { adapter.submit(it) }
    }

    override fun onStop() {
        super.onStop()
        reg?.remove(); reg = null
    }

    private fun showProductDialog(item: Product?) {
        val d = AlertDialog.Builder(requireContext()).create()
        val v = layoutInflater.inflate(R.layout.dialog_product, null)
        val title = v.findViewById<EditText>(R.id.inputTitle)
        val price = v.findViewById<EditText>(R.id.inputPrice)
        val image = v.findViewById<EditText>(R.id.inputImage)
        val cat = v.findViewById<EditText>(R.id.inputCategory)
        val save = v.findViewById<Button>(R.id.btnSave)
        val cancel = v.findViewById<Button>(R.id.btnCancel)
        title.setText(item?.title.orEmpty())
        price.setText(if (item!=null) item.price.toString() else "")
        image.setText(item?.imageUrl.orEmpty())
        cat.setText(item?.category.orEmpty())
        save.setOnClickListener {
            val t = title.text.toString().trim()
            val p = price.text.toString().toDoubleOrNull() ?: 0.0
            val u = image.text.toString().trim()
            val c = cat.text.toString().trim()
            if (item == null) repo.addProduct(t, p, u, c) { d.dismiss() }
            else repo.updateProduct(item.id, t, p, u, c) { d.dismiss() }
        }
        cancel.setOnClickListener { d.dismiss() }
        d.setView(v); d.show()
    }
}

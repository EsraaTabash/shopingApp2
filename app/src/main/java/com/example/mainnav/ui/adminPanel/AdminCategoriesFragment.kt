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
import com.example.mainnav.model.Category
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.ListenerRegistration

class AdminCategoriesFragment : Fragment() {

    private lateinit var repo: AdminRepository
    private lateinit var recycler: RecyclerView
    private lateinit var fab: FloatingActionButton
    private lateinit var adapter: CategoryAdapter
    private var reg: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = AdminRepository()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_admin_categories, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        recycler = view.findViewById(R.id.categoriesRecycler)
        fab = view.findViewById(R.id.addCategoryFab)
        adapter = CategoryAdapter(
            onEdit = { showCategoryDialog(it) },
            onDelete = { c -> repo.deleteCategory(c.id) { } }
        )
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter
        fab.setOnClickListener { showCategoryDialog(null) }
    }

    override fun onStart() {
        super.onStart()
        reg = repo.listenCategories { adapter.submit(it) }
    }

    override fun onStop() {
        super.onStop()
        reg?.remove(); reg = null
    }

    private fun showCategoryDialog(item: Category?) {
        val d = AlertDialog.Builder(requireContext()).create()
        val v = layoutInflater.inflate(R.layout.dialog_category, null)
        val name = v.findViewById<EditText>(R.id.inputCategoryName)
        val icon = v.findViewById<EditText>(R.id.inputCategoryIcon)
        val save = v.findViewById<Button>(R.id.btnSave)
        val cancel = v.findViewById<Button>(R.id.btnCancel)
        name.setText(item?.name.orEmpty())
        icon.setText(item?.iconUrl.orEmpty())
        save.setOnClickListener {
            val n = name.text.toString().trim()
            val i = icon.text.toString().trim()
            if (item == null) repo.addCategory(n, i) { d.dismiss() }
            else repo.updateCategory(item.id, n, i) { d.dismiss() }
        }
        cancel.setOnClickListener { d.dismiss() }
        d.setView(v); d.show()
    }
}

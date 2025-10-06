package com.example.mainnav.ui.home

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mainnav.R
import com.example.mainnav.data.CartRepository
import com.example.mainnav.data.ShopRepository
import com.example.mainnav.model.CartItem
import com.example.mainnav.model.Product
import com.example.mainnav.ui.product.ProductDetailsFragment

class HomeFragment : Fragment() {

    private lateinit var repo: ShopRepository
    private lateinit var cartRepo: CartRepository
    private lateinit var recycler: RecyclerView
    private lateinit var search: EditText
    private lateinit var adapter: ProductGridAdapter
    private val debounce = Handler(Looper.getMainLooper())
    private var pending: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = ShopRepository()
        cartRepo = CartRepository()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        recycler = view.findViewById(R.id.homeRecycler)
        search = view.findViewById(R.id.searchView)

        adapter = ProductGridAdapter(
            onOpen = { p -> openDetails(p) },
            onAdd = { p -> cartRepo.add(CartItem(p.id, p.title, p.price, p.imageUrl, 1)) { } }
        )
        adapter.setHasStableIds(true)
        recycler.layoutManager = GridLayoutManager(requireContext(), 2)
        recycler.adapter = adapter

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                pending?.let { debounce.removeCallbacks(it) }
                val r = Runnable { adapter.filter(s?.toString().orEmpty()) }
                pending = r
                debounce.postDelayed(r, 250)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        repo.getProducts(
            onSuccess = { list -> adapter.submit(list.sortedBy { it.title.lowercase() }) },
            onError = { _ -> }
        )
    }

    private fun openDetails(p: Product) {
        val f = ProductDetailsFragment()
        f.arguments = ProductDetailsFragment.args(p.id, p.title, p.price, p.imageUrl)
        parentFragmentManager.beginTransaction()
            .replace(R.id.frameLayout, f)
            .addToBackStack(null)
            .commit()
    }
}

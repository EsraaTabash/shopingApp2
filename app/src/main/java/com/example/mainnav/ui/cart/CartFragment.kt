package com.example.mainnav.ui.cart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mainnav.R
import com.example.mainnav.data.CartRepository

class CartFragment : Fragment() {

    private lateinit var repo: CartRepository
    private lateinit var recycler: RecyclerView
    private lateinit var totalText: TextView
    private lateinit var checkoutButton: Button
    private lateinit var adapter: CartListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = CartRepository()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_cart, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        recycler = view.findViewById(R.id.cartRecycler)
        totalText = view.findViewById(R.id.totalText)
        checkoutButton = view.findViewById(R.id.checkoutButton)

        adapter = CartListAdapter(
            onQty = { id, q -> repo.updateQty(id, q) { } },
            onRemove = { id -> repo.remove(id) { } }
        )
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        repo.listen { list ->
            adapter.submit(list)
            totalText.text = "Total: $" + String.format("%.2f", adapter.total())
        }

        checkoutButton.setOnClickListener {
            val sum = adapter.total()
            val orderRepo = com.example.mainnav.data.OrderRepository()
            orderRepo.createOrder(sum) { ok ->
                if (ok) repo.clear { }
            }
        }

    }
}

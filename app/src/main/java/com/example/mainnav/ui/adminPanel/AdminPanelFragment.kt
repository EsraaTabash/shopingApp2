package com.example.mainnav.ui.adminPanel

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.mainnav.R
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class AdminPanelFragment : Fragment(R.layout.fragment_admin_panel) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val tabs = view.findViewById<TabLayout>(R.id.tabLayout)
        val pager = view.findViewById<ViewPager2>(R.id.viewPager)

        if (pager.adapter == null) {
            val adapter = AdminPagerAdapter(this).apply {
                stateRestorationPolicy =
                    RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
            }
            pager.adapter = adapter

            TabLayoutMediator(tabs, pager) { tab, pos ->
                tab.text = if (pos == 0) "Categories" else "Products"
            }.attach()
        }
    }
}

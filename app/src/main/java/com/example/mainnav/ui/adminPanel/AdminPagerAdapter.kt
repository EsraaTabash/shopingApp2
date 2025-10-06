package com.example.mainnav.ui.adminPanel

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class AdminPagerAdapter(parent: Fragment) : FragmentStateAdapter(parent) {
    override fun getItemCount() = 2
    override fun createFragment(position: Int): Fragment =
        if (position == 0) AdminCategoriesFragment() else AdminProductsFragment()
}

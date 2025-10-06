package com.example.mainnav.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.mainnav.R
import com.example.mainnav.ui.cart.CartFragment
import com.example.mainnav.ui.home.HomeFragment
import com.example.mainnav.ui.profile.ProfileFragment
import com.example.mainnav.ui.statistics.StatisticsFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainNavActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView
    private var isAdmin: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_nav)

        bottomNav = findViewById(R.id.bottomNavigationView)
        isAdmin = intent.getBooleanExtra("isAdmin", false)

        if (!isAdmin) {
            bottomNav.menu.removeItem(R.id.nav_statistics)
        }

        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { loadFragment(HomeFragment()); true }
                R.id.nav_cart -> { loadFragment(CartFragment()); true }
                R.id.nav_profile -> { loadFragment(ProfileFragment()); true }
                R.id.nav_statistics -> { if (isAdmin) loadFragment(StatisticsFragment()); true }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frameLayout, fragment)
            .commit()
    }
}

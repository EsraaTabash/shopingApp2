package com.example.mainnav.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.mainnav.R
import com.example.mainnav.ui.adminPanel.AdminPanelFragment
import com.example.mainnav.ui.cart.CartFragment
import com.example.mainnav.ui.home.HomeFragment
import com.example.mainnav.ui.profile.ProfileFragment
import com.example.mainnav.ui.statistics.StatisticsFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainNavActivity : AppCompatActivity() {

    private lateinit var bottomNavigationView: BottomNavigationView

    private val statisticsFragment = StatisticsFragment()
    private val adminDashboardFragment = AdminPanelFragment()
    private val homeFragment = HomeFragment()
    private val profileFragment = ProfileFragment()
    private val cartFragment = CartFragment()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_nav)
        pushSampleData()
        bottomNavigationView = findViewById(R.id.bottomNavigationView)

        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(user.uid)
            .get()
            .addOnSuccessListener { doc ->
                val isAdmin = doc.getBoolean("isAdmin") ?: false
                setupBottomNav(isAdmin)
            }
            .addOnFailureListener {
                setupBottomNav(false)
            }
    }

    private fun setCurrentFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frameLayout, fragment)
            .commit()
    }

    private fun setupBottomNav(isAdmin: Boolean) {
        bottomNavigationView.menu.clear()
        bottomNavigationView.inflateMenu(if (isAdmin) R.menu.menu_admin_bottom else R.menu.menu_user_bottom)

        if (isAdmin) {
            setCurrentFragment(adminDashboardFragment)
            bottomNavigationView.selectedItemId = R.id.nav_dashboard
        } else {
            setCurrentFragment(homeFragment)
            bottomNavigationView.selectedItemId = R.id.nav_home
        }

        bottomNavigationView.setOnItemSelectedListener { item ->
            if (bottomNavigationView.selectedItemId == item.itemId) return@setOnItemSelectedListener true
            when (item.itemId) {
                R.id.nav_home -> { setCurrentFragment(homeFragment); true }
                R.id.nav_cart -> {
                    if (!isAdmin) {
                    setCurrentFragment(cartFragment); true
                }
                else false
                }
                R.id.nav_profile -> {
                    if (!isAdmin) {
                        setCurrentFragment(profileFragment); true
                    } else false
                }
                R.id.nav_statistics -> {
                    if (isAdmin) {
                        setCurrentFragment(statisticsFragment); true
                    } else false
                }
                R.id.nav_dashboard -> {
                    if (isAdmin) {
                        setCurrentFragment(adminDashboardFragment); true
                    } else false
                }
                else -> false
            }
        }
    }

    private fun setCartBadge(count: Int) {
        val badge = bottomNavigationView.getOrCreateBadge(R.id.nav_cart)
        if (count > 0) {
            badge.isVisible = true
            badge.number = count
        } else {
            badge.isVisible = false
        }
    }

    override fun onResume() {
        super.onResume()
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance()
            .collection("carts").document(uid).collection("items")
            .get()
            .addOnSuccessListener { snap ->
                val totalCount = snap.documents.sumOf { it.getLong("qty")?.toInt() ?: 0 }
                setCartBadge(totalCount)
            }
    }

    val sampleCategories = listOf(
        mapOf("name" to "Electronics", "description" to "Smart devices and gadgets"),
        mapOf("name" to "Fashion", "description" to "Clothes and accessories")
    )

    val sampleProducts = listOf(
        // Electronics
        mapOf("title" to "Smartphone X", "price" to 599.99, "imageUrl" to "https://picsum.photos/200?1", "category" to "Electronics"),
        mapOf("title" to "Wireless Headphones", "price" to 89.50, "imageUrl" to "https://picsum.photos/200?2", "category" to "Electronics"),
        mapOf("title" to "Smartwatch Pro", "price" to 129.00, "imageUrl" to "https://picsum.photos/200?3", "category" to "Electronics"),
        mapOf("title" to "Gaming Laptop", "price" to 999.99, "imageUrl" to "https://picsum.photos/200?4", "category" to "Electronics"),

        // Fashion
        mapOf("title" to "Men T-Shirt", "price" to 25.00, "imageUrl" to "https://picsum.photos/200?5", "category" to "Fashion"),
        mapOf("title" to "Leather Jacket", "price" to 120.00, "imageUrl" to "https://picsum.photos/200?6", "category" to "Fashion"),
        mapOf("title" to "Sneakers", "price" to 75.99, "imageUrl" to "https://picsum.photos/200?7", "category" to "Fashion"),
        mapOf("title" to "Handbag", "price" to 49.99, "imageUrl" to "https://picsum.photos/200?8", "category" to "Fashion")
    )
    fun pushSampleData() {
        val db = FirebaseFirestore.getInstance()

        // 1) رفع الفئات
        for (cat in sampleCategories) {
            db.collection("categories").add(cat)
        }

        // 2) رفع المنتجات
        for (prod in sampleProducts) {
            db.collection("products").add(prod)
        }
    }
}

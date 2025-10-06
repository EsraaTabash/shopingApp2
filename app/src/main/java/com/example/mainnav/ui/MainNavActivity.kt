package com.example.mainnav.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import com.example.mainnav.R
import com.example.mainnav.ui.adminPanel.AdminPanelFragment
import com.example.mainnav.ui.cart.CartFragment
import com.example.mainnav.ui.home.HomeFragment
import com.example.mainnav.ui.profile.ProfileFragment
import com.example.mainnav.ui.statistics.StatisticsFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainNavActivity : AppCompatActivity(R.layout.activity_main_nav) {

    private lateinit var bottomNavigationView: BottomNavigationView

    private val TAG_HOME = "tag_home"
    private val TAG_CART = "tag_cart"
    private val TAG_PROFILE = "tag_profile"
    private val TAG_STATS = "tag_stats"
    private val TAG_ADMIN = "tag_admin"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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

    private fun switchTo(tag: String, factory: () -> Fragment) {
        val fm = supportFragmentManager
        val current = fm.fragments.firstOrNull { it.isVisible }

        val target = fm.findFragmentByTag(tag) ?: factory().also {
            fm.commit {
                setReorderingAllowed(true)
                add(R.id.frameLayout, it, tag)
            }
        }

        if (current === target) return

        fm.commit {
            setReorderingAllowed(true)
            current?.let { hide(it) }
            show(target)
            setPrimaryNavigationFragment(target)
        }
    }

    private fun setupBottomNav(isAdmin: Boolean) {
        bottomNavigationView.menu.clear()
        bottomNavigationView.inflateMenu(if (isAdmin) R.menu.menu_admin_bottom else R.menu.menu_user_bottom)

        // شاشة البداية
        if (isAdmin) {
            switchTo(TAG_ADMIN) { AdminPanelFragment() }
            bottomNavigationView.selectedItemId = R.id.nav_dashboard
        } else {
            switchTo(TAG_HOME) { HomeFragment() }
            bottomNavigationView.selectedItemId = R.id.nav_home
        }

        bottomNavigationView.setOnItemSelectedListener { item ->
            if (bottomNavigationView.selectedItemId == item.itemId) return@setOnItemSelectedListener true

            when (item.itemId) {
                R.id.nav_home -> {
                    switchTo(TAG_HOME) { HomeFragment() }; true
                }
                R.id.nav_cart -> {
                    if (!isAdmin) {
                        switchTo(TAG_CART) { CartFragment() }; true
                    } else false
                }
                R.id.nav_profile -> {
                    switchTo(TAG_PROFILE) { ProfileFragment() }
                    true
                }
                R.id.nav_statistics -> {
                    if (isAdmin) {
                        switchTo(TAG_STATS) { StatisticsFragment() }; true
                    } else false
                }
                R.id.nav_dashboard -> {
                    if (isAdmin) {
                        switchTo(TAG_ADMIN) { AdminPanelFragment() }; true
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
}

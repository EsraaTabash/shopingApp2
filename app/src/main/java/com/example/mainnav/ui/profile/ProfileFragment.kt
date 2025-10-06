package com.example.mainnav.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.mainnav.R
import com.example.mainnav.ui.LoginActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileFragment : Fragment() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val avatar = view.findViewById<ImageView>(R.id.avatarImage)
        val name = view.findViewById<TextView>(R.id.nameText)
        val email = view.findViewById<TextView>(R.id.emailText)
        val logout = view.findViewById<Button>(R.id.logoutButton)

        val u = auth.currentUser
        email.text = u?.email.orEmpty()
        if (u != null) {
            db.collection("users").document(u.uid).get().addOnSuccessListener {
                name.text = it.getString("fullName") ?: "User"
            }
        }
        logout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finish()
        }
    }
}

package com.example.mainnav.ui

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.mainnav.R
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var nameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var isAdminCheckBox: CheckBox
    private lateinit var signupButton: Button
    private lateinit var loginButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        nameInput = findViewById(R.id.nameEditText)
        emailInput = findViewById(R.id.emailEditText)
        passwordInput = findViewById(R.id.passwordEditText)
        isAdminCheckBox = findViewById(R.id.isAdminCheckBox)
        signupButton = findViewById(R.id.signupButton)
        loginButton = findViewById(R.id.loginButton)

        signupButton.setOnClickListener { handleSignup() }
        loginButton.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun handleSignup() {
        val name = nameInput.text.toString().trim()
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString().trim()
        val isAdmin = isAdminCheckBox.isChecked

        if (name.isEmpty()) {
            nameInput.error = "Please enter full name"
            nameInput.requestFocus()
            return
        }

        if (email.isEmpty()) {
            emailInput.error = "Please enter email"
            emailInput.requestFocus()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.error = "Invalid email format"
            emailInput.requestFocus()
            return
        }

        if (password.isEmpty()) {
            passwordInput.error = "Please enter password"
            passwordInput.requestFocus()
            return
        }

        if (password.length < 6) {
            passwordInput.error = "Password must be at least 6 characters"
            passwordInput.requestFocus()
            return
        }

        signupButton.isEnabled = false
        loginButton.isEnabled = false

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid
                if (uid == null) {
                    Toast.makeText(this, "Signup failed", Toast.LENGTH_SHORT).show()
                    signupButton.isEnabled = true
                    loginButton.isEnabled = true
                    return@addOnSuccessListener
                }

                val userDoc = hashMapOf(
                    "uid" to uid,
                    "fullName" to name,
                    "email" to email,
                    "isAdmin" to isAdmin,
                    "createdAt" to Timestamp.now(),
                    "updatedAt" to Timestamp.now()
                )

                db.collection("users").document(uid).set(userDoc)
                    .addOnSuccessListener {
                        val intent = Intent(this, MainNavActivity::class.java)
                        intent.putExtra("isAdmin", isAdmin)
                        startActivity(intent)
                        finish()
                    }
                    .addOnFailureListener { e ->
                        val code = (e as? com.google.firebase.auth.FirebaseAuthException)?.errorCode ?: "UNKNOWN"
                        android.util.Log.e("AUTH", "Signup error code=$code", e)
                        Toast.makeText(this, code, Toast.LENGTH_LONG).show()
                    }


            }
            .addOnFailureListener { e ->
                Toast.makeText(this, e.localizedMessage ?: "Signup failed", Toast.LENGTH_SHORT).show()
                signupButton.isEnabled = true
                loginButton.isEnabled = true
            }
    }
}

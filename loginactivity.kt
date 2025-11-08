package Encrypted.Password.Manager

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

/**
 * Activity responsible for user login (sign-in with email and master password).
 * This activity is set as the LAUNCHER in the AndroidManifest.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var loginButton: Button
    private lateinit var navigateToSignupText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login) // Uses activity_login.xml layout

        // 1. Initialize Firebase Auth
        auth = FirebaseAuth.getInstance()

        // 2. Initialize UI elements (IDs match activity_login.xml)
        emailEditText = findViewById(R.id.emailEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        loginButton = findViewById(R.id.loginButton)
        navigateToSignupText = findViewById(R.id.navigateToSignupText)

        // 3. Login Button Listener
        loginButton.setOnClickListener {
            performLogin()
        }

        // 4. Navigation to Signup Activity
        navigateToSignupText.setOnClickListener {
            // Start the SignupActivity
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }

    override fun onStart() {
        super.onStart()
        // Check if the user is already signed in.
        val currentUser = auth.currentUser
        if (currentUser != null) {
            // User is already logged in, navigate directly to the Main Vault
            Toast.makeText(this, "Already logged in.", Toast.LENGTH_SHORT).show()
            navigateToMainActivity()
        }
    }

    /**
     * Attempts to sign the user in with provided email and password using Firebase.
     */
    private fun performLogin() {
        val email = emailEditText.text.toString().trim()
        // Note: In a real app, the master password is used to derive the encryption key,
        // but for Firebase Auth, we send the raw password for verification.
        val password = passwordEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter both email and master password.", Toast.LENGTH_SHORT).show()
            return
        }

        // Use Firebase signInWithEmailAndPassword method
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Login successful
                    Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
                    navigateToMainActivity()
                } else {
                    // Login failed, display error message (e.g., wrong password)
                    Toast.makeText(
                        this,
                        "Authentication failed: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    /**
     * Navigates the user to the main password vault activity (MainActivity).
     * The flags ensure that the user cannot press the back button to return to the login screen.
     */
    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        // CRITICAL: Clear the back stack
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
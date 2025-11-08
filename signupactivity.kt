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
 * Activity responsible for new user registration (sign-up with email and password).
 */
class SignupActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var signupButton: Button
    private lateinit var navigateToLoginText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup) // Uses activity_signup.xml layout

        // 1. Initialize Firebase Auth
        auth = FirebaseAuth.getInstance()

        // 2. Initialize UI elements (IDs must match activity_signup.xml)
        emailEditText = findViewById(R.id.emailEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        signupButton = findViewById(R.id.signupButton)
        navigateToLoginText = findViewById(R.id.navigateToLoginText)

        // 3. Sign Up Button Listener
        signupButton.setOnClickListener {
            performSignup()
        }

        // 4. Navigation back to Login Activity
        navigateToLoginText.setOnClickListener {
            // Simply finish this activity to go back to the LoginActivity (if it's in the stack)
            finish()
        }
    }

    /**
     * Attempts to create a new user account with Firebase.
     */
    private fun performSignup() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter both email and a master password.", Toast.LENGTH_SHORT).show()
            return
        }

        // Basic password length validation
        if (password.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters long.", Toast.LENGTH_SHORT).show()
            return
        }

        // Use Firebase createUserWithEmailAndPassword method
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Sign up successful
                    Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()
                    navigateToMainActivity()
                } else {
                    // Sign up failed, display error message (e.g., email already in use)
                    Toast.makeText(
                        this,
                        "Registration failed: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    /**
     * Navigates the user to the main password vault activity (MainActivity).
     */
    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        // Clear the back stack so the user can't press 'Back' to return to Login/Signup
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
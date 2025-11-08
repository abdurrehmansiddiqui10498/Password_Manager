package Encrypted.Password.Manager

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private lateinit var masterKey: String // Critical: Needs to be securely derived from user's master password

    // UI elements for adding a password
    private lateinit var websiteEditText: EditText
    private lateinit var usernameEditText: EditText
    private lateinit var passwordEditText: EditText // Unencrypted password input
    private lateinit var notesEditText: EditText
    private lateinit var savePasswordButton: Button

    // UI elements for displaying the list
    private lateinit var passwordsRecyclerView: RecyclerView
    private lateinit var passwordAdapter: PasswordAdapter
    private val passwordList = mutableListOf<PasswordEntry>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()

        // CRITICAL NOTE: In a real app, the masterKey would be derived from the
        // user's master password right after login and stored securely (e.g., in memory).
        // For this demo, we use a placeholder key.
        masterKey = "MySecretAppKey12345"

        // --- Link UI elements for New Entry ---
        websiteEditText = findViewById(R.id.websiteEditText)
        usernameEditText = findViewById(R.id.usernameEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        notesEditText = findViewById(R.id.notesEditText)
        savePasswordButton = findViewById(R.id.savePasswordButton)

        // --- Setup RecyclerView and Adapter ---
        passwordsRecyclerView = findViewById(R.id.passwordsRecyclerView)
        passwordsRecyclerView.layoutManager = LinearLayoutManager(this)

        // Initialize adapter, passing the callback functions
        passwordAdapter = PasswordAdapter(
            passwordList,
            onViewClick = { entry -> showDecryptedPassword(entry) },
            onDeleteClick = { entryId -> deletePasswordEntry(entryId) }
        )
        passwordsRecyclerView.adapter = passwordAdapter

        // --- Listeners ---
        savePasswordButton.setOnClickListener {
            savePasswordEntry()
        }

        // --- Load data into the RecyclerView ---
        loadUserPasswords()
    }

    override fun onStart() {
        super.onStart()
        // If the user is somehow not logged in, send them back to Login
        if (auth.currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    /**
     * Handles encrypting the new entry and saving it to Firebase Realtime Database.
     */
    private fun savePasswordEntry() {
        val userId = auth.currentUser?.uid ?: run {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show()
            return
        }

        val website = websiteEditText.text.toString().trim()
        val username = usernameEditText.text.toString().trim()
        val rawPassword = passwordEditText.text.toString().trim()
        val notes = notesEditText.text.toString().trim()

        if (website.isEmpty() || username.isEmpty() || rawPassword.isEmpty()) {
            Toast.makeText(this, "Please fill out all required fields.", Toast.LENGTH_SHORT).show()
            return
        }

        // 1. ENCRYPT the password
        val encryptedPassword = MyEncryptionUtility.encrypt(rawPassword, masterKey)

        // 2. Create the data object
        val newEntry = PasswordEntry(
            website = website,
            username = username,
            encryptedPassword = encryptedPassword,
            notes = notes
        )

        // 3. Save to Firebase
        val passwordsRef = database.getReference("users").child(userId).child("passwords")
        passwordsRef.push().setValue(newEntry)
            .addOnSuccessListener {
                Toast.makeText(this, "Password saved and encrypted!", Toast.LENGTH_SHORT).show()
                // Clear inputs after successful save
                websiteEditText.text.clear()
                usernameEditText.text.clear()
                passwordEditText.text.clear()
                notesEditText.text.clear()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to save: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    /**
     * Sets up a real-time listener to automatically load and update the RecyclerView.
     */
    private fun loadUserPasswords() {
        val userId = auth.currentUser?.uid ?: return

        val passwordsRef = database.getReference("users").child(userId).child("passwords")

        passwordsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val newList = mutableListOf<PasswordEntry>()
                // Iterate through all children (password entries)
                for (postSnapshot in snapshot.children) {
                    val entry = postSnapshot.getValue(PasswordEntry::class.java)
                    if (entry != null) {
                        // Crucial: Set the 'id' field using the Firebase push key
                        entry.id = postSnapshot.key
                        newList.add(entry)
                    }
                }
                // Update the RecyclerView via the adapter
                passwordAdapter.updateList(newList)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Failed to load data: ${error.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    /**
     * Decrypts the password for a given entry and displays it in a dialog (or similar).
     * This is called via the onViewClick lambda from the PasswordAdapter.
     */
    private fun showDecryptedPassword(entry: PasswordEntry) {
        // Ensure the encrypted data is not null
        val encryptedText = entry.encryptedPassword ?: run {
            Toast.makeText(this, "No encrypted data found.", Toast.LENGTH_SHORT).show()
            return
        }

        // 1. DECRYPT the password
        val decryptedPassword = MyEncryptionUtility.decrypt(encryptedText, masterKey)

        // 2. Display the result (Using a Toast for simplicity, a Modal/AlertDialog is better)
        Toast.makeText(
            this,
            "Password for ${entry.website}: $decryptedPassword",
            Toast.LENGTH_LONG
        ).show()
    }

    /**
     * Deletes a specific password entry from Firebase.
     * This is called via the onDeleteClick lambda from the PasswordAdapter.
     */
    private fun deletePasswordEntry(entryToDeleteId: String) {
        val userId = auth.currentUser?.uid ?: return
        val passwordRef = database.getReference("users")
            .child(userId)
            .child("passwords")
            .child(entryToDeleteId)

        passwordRef.removeValue()
            .addOnSuccessListener {
                // The loadUserPasswords listener will handle the UI update automatically
                Toast.makeText(this, "Entry deleted.", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to delete: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}
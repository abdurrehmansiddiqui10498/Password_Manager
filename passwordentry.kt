package Encrypted.Password.Manager

/**
 * Data class representing a single encrypted password entry.
 *
 * NOTE: All properties are defined as 'var' and nullable to ensure compatibility
 * with Firebase Realtime Database's automatic serialization and deserialization.
 */
data class PasswordEntry(
    // The unique ID assigned by Firebase when the entry is pushed.
    // This is crucial for updating or deleting specific entries.
    var id: String? = null,

    // Basic fields for the entry.
    var website: String? = null,
    var username: String? = null,

    // CRITICAL: This is the field that holds the Base64/Encrypted string, NOT the raw password.
    var encryptedPassword: String? = null,
    
    // Optional notes field.
    var notes: String? = null
)
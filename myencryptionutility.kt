package Encrypted.Password.Manager

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Utility class for handling AES-256 encryption and decryption.
 *
 * NOTE: This implementation is for demonstration. A production app must:
 * 1. Securely derive the 'masterKey' (e.g., using PBKDF2/Scrypt from a user's master password).
 * 2. Securely store/retrieve the derived key using Android Keystore.
 * 3. Use an industry-standard library (like Google Tink) for safer cryptography.
 */
object MyEncryptionUtility {

    // AES-256 GCM is a recommended secure mode
    private const val ALGORITHM = "AES"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val KEY_SIZE = 256 // AES-256
    private const val IV_SIZE = 12 // GCM recommended IV size

    /**
     * Encrypts plaintext using AES-256 and a provided key.
     * The result includes the IV prepended to the ciphertext.
     *
     * @param plaintext The password string to encrypt.
     * @param masterKey The secret key (e.g., derived from user's master password).
     * @return A Base64-encoded string: [IV] + ":" + [Ciphertext]
     */
    fun encrypt(plaintext: String, masterKey: ByteArray): String {
        // 1. Prepare the key and IV
        val secretKey: SecretKey = SecretKeySpec(masterKey, ALGORITHM)
        val cipher = Cipher.getInstance(TRANSFORMATION)

        // Generate a new, unique Initialization Vector (IV) for every encryption
        val iv = ByteArray(IV_SIZE)
        SecureRandom().nextBytes(iv)
        val ivSpec = IvParameterSpec(iv)

        // 2. Initialize and encrypt
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec)
        val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))

        // 3. Combine IV and Ciphertext and encode
        // We need to store the IV alongside the ciphertext to decrypt it later
        val combined = iv + ciphertext
        return Base64.encodeToString(combined, Base64.DEFAULT)
    }

    /**
     * Decrypts a Base64-encoded string back into plaintext.
     *
     * @param encryptedData The Base64-encoded string ([IV]:[Ciphertext]).
     * @param masterKey The secret key used for encryption.
     * @return The original plaintext password.
     */
    fun decrypt(encryptedData: String, masterKey: ByteArray): String {
        // 1. Decode and separate IV from Ciphertext
        val decodedData = Base64.decode(encryptedData, Base64.DEFAULT)
        if (decodedData.size < IV_SIZE) {
            throw IllegalArgumentException("Invalid encrypted data format or size.")
        }

        val iv = decodedData.copyOfRange(0, IV_SIZE)
        val ciphertextWithTag = decodedData.copyOfRange(IV_SIZE, decodedData.size)

        // 2. Prepare the key and IV
        val secretKey: SecretKey = SecretKeySpec(masterKey, ALGORITHM)
        val ivSpec = IvParameterSpec(iv)
        val cipher = Cipher.getInstance(TRANSFORMATION)

        // 3. Initialize and decrypt
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec)
        val plaintextBytes = cipher.doFinal(ciphertextWithTag)

        return String(plaintextBytes, Charsets.UTF_8)
    }

    // ======================================================================
    // KEY MANAGEMENT (Requires further secure implementation)
    // ======================================================================

    /**
     * A placeholder function to simulate a secure master key retrieval.
     * In a real app, this key would be derived/retrieved securely.
     */
    fun getDummyMasterKey(): ByteArray {
        // WARNING: NEVER hardcode a key like this in a real application!
        // This is a 32-byte (256-bit) key for demonstration.
        return "thisisverylongandverysecurekeyfor32bytes!".toByteArray(Charsets.UTF_8).copyOf(32)
    }
}
package Encrypted.Password.Manager

import android.util.Base64

/**
 * WARNING: This is a placeholder utility for demonstrating the application flow.
 * In a production password manager, you MUST use strong cryptography like AES-256
 * with a securely derived key (e.g., using PBKDF2 from the user's master password).
 *
 * For demonstration, we use Base64 encoding/decoding to simulate the encryption
 * and decryption process.
 */
object MyEncryptionUtility {

    // Simulates encryption by encoding the plain text to Base64
    fun encrypt(plainText: String, masterKey: String): String {
        // NOTE: The masterKey is ignored here, but kept in the function signature
        // to remind you where the key derivation would be used.
        return Base64.encodeToString(plainText.toByteArray(), Base64.DEFAULT)
    }

    // Simulates decryption by decoding the Base64 string back to plain text
    fun decrypt(cipherText: String, masterKey: String): String {
        // NOTE: The masterKey is ignored here, but kept in the function signature.
        return try {
            Base64.decode(cipherText, Base64.DEFAULT).toString(Charsets.UTF_8)
        } catch (e: IllegalArgumentException) {
            "Decryption Error: Invalid format"
        }
    }
}
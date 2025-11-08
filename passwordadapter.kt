package Encrypted.Password.Manager

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// 1. Define the adapter class. It takes two functions (lambdas) in its constructor:
//    - onViewClick: Called when the user wants to see the password.
//    - onDeleteClick: Called when the user wants to delete the entry.
class PasswordAdapter(
    private val passwordList: MutableList<PasswordEntry>,
    private val onViewClick: (PasswordEntry) -> Unit,
    private val onDeleteClick: (String) -> Unit
) : RecyclerView.Adapter<PasswordAdapter.PasswordViewHolder>() {

    // 2. ViewHolder: Holds references to the views in password_item.xml
    inner class PasswordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val websiteTextView: TextView = itemView.findViewById(R.id.websiteTextView)
        val usernameTextView: TextView = itemView.findViewById(R.id.usernameTextView)
        val viewPasswordButton: ImageButton = itemView.findViewById(R.id.viewPasswordButton)
        val deleteButton: ImageButton = itemView.findViewById(R.id.deleteButton)

        // Binds the data from a PasswordEntry object to the views
        fun bind(entry: PasswordEntry) {
            websiteTextView.text = entry.website
            usernameTextView.text = entry.username

            // Set up click listener for viewing the password
            viewPasswordButton.setOnClickListener {
                onViewClick(entry) // Calls the function passed from MainActivity
            }

            // Set up click listener for deleting the entry
            deleteButton.setOnClickListener {
                // Ensure the ID exists before attempting deletion
                entry.id?.let { entryId ->
                    onDeleteClick(entryId) // Calls the function passed from MainActivity
                }
            }
        }
    }

    // 3. Creates new ViewHolders (when the RecyclerView needs them)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PasswordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.password_item, parent, false)
        return PasswordViewHolder(view)
    }

    // 4. Binds data to an existing ViewHolder
    override fun onBindViewHolder(holder: PasswordViewHolder, position: Int) {
        val entry = passwordList[position]
        holder.bind(entry)
    }

    // 5. Returns the total number of items in the list
    override fun getItemCount(): Int = passwordList.size

    /**
     * Helper method to update the data list and notify the adapter of the changes.
     * This is called by MainActivity when new data is fetched from Firebase.
     */
    fun updateList(newList: List<PasswordEntry>) {
        passwordList.clear()
        passwordList.addAll(newList)
        notifyDataSetChanged()
    }
}
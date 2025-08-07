package com.anton.password_gen_app.presentation.ui.passwordList

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.anton.password_gen_app.R
import com.anton.password_gen_app.databinding.ItemListPasswordBinding
import com.anton.password_gen_app.data.local.dao.model.Password
import com.anton.password_gen_app.data.local.dao.model.SourceType


class PasswordListAdapter(
    private val onCopy: (Password) -> Unit,
    private val onDelete: (Password) -> Unit
) : ListAdapter<Password, PasswordListAdapter.PasswordViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PasswordViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemListPasswordBinding.inflate(inflater, parent, false)
        return PasswordViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PasswordViewHolder, position: Int) {
        val password = getItem(position)
        holder.bind(password)
    }

    inner class PasswordViewHolder(private val binding: ItemListPasswordBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(password: Password) = with(binding) {
            val context = binding.root.context
            passwordText.text = password.value

            if (password.source == SourceType.GENERATED) {
                entropyText.visibility = View.VISIBLE
                charsetText.visibility = View.VISIBLE

                entropyText.text = context.getString(R.string.entropy_label, password.entropy)
                charsetText.text = context.getString(R.string.charset_label, password.charSet ?: "")
            } else {
                entropyText.visibility = View.GONE
                charsetText.visibility = View.GONE
            }

            copyButton.contentDescription = context.getString(R.string.copy_description)
            deleteButton.contentDescription = context.getString(R.string.delete_description)

            copyButton.setOnClickListener { onCopy(password) }
            deleteButton.setOnClickListener { onDelete(password) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Password>() {
        override fun areItemsTheSame(oldItem: Password, newItem: Password) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Password, newItem: Password) = oldItem == newItem
    }
}


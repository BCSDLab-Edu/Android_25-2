package com.example.android_25_2

import androidx.recyclerview.widget.RecyclerView
import com.example.android_25_2.databinding.ItemUserBinding

class UserViewHolder(
    private val binding: ItemUserBinding,
    private val onItemClick: (String) -> Unit
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(user: User) {
        binding.user = user
        binding.executePendingBindings()
        binding.root.setOnClickListener {
            onItemClick(user.login)
        }
    }
}

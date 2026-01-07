package com.example.android_25_2

import androidx.recyclerview.widget.RecyclerView
import com.example.android_25_2.databinding.ItemRepositoryBinding

class RepositoryViewHolder(
    private val binding: ItemRepositoryBinding,
    private val onItemClick: (String) -> Unit
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(repository: Repository) {
        binding.repository = repository
        binding.executePendingBindings()
        binding.root.setOnClickListener {
            onItemClick(repository.html_url)
        }
    }
}
package com.example.android_25_2

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.android_25_2.MainActivity.Companion.user_name
import com.example.android_25_2.databinding.ActivityRepositoryBinding

class RepositoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRepositoryBinding
    private lateinit var viewModel: RepositoryViewModel
    private lateinit var adapter: RepositoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRepositoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        viewModel = ViewModelProvider(this)[RepositoryViewModel::class.java]
        val username = intent.getStringExtra(user_name) ?: ""

        title = "$username's Repositories"

        setupRecyclerView()
        observeViewModel()

        viewModel.loadRepositories(username)
    }

    private fun setupRecyclerView() {
        adapter = RepositoryAdapter { url ->
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse(url)
            startActivity(intent)
        }

        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val lastVisible = layoutManager.findLastVisibleItemPosition()
                val totalCount = layoutManager.itemCount

                if (lastVisible >= totalCount - 5) {
                    viewModel.loadMore()
                }
            }
        })
    }

    private fun observeViewModel() {
        viewModel.repositories.observe(this) { repositories ->
            adapter.submitList(repositories)
        }
    }
}
package com.example.android_25_2

import android.os.Bundle
import android.content.Intent
import android.util.Log
import androidx.lifecycle.ViewModelProvider
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.android_25_2.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: UserSearchViewModel
    private lateinit var adapter: UserAdapter
    companion object {
        const val user_name = "username"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("MainActivity", "🚀 onCreate 시작")
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel = ViewModelProvider(this)[UserSearchViewModel::class.java]

        setupRecyclerView()
        setupSearchView()
        observeViewModel()
        Log.d("MainActivity", "✅ onCreate 완료")
    }

    private fun setupRecyclerView() {
        Log.d("MainActivity", "📦 RecyclerView 설정")
        adapter = UserAdapter { username ->
            val intent = Intent(this, RepositoryActivity::class.java)
            intent.putExtra(user_name, username)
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

    private fun setupSearchView() {
        Log.d("MainActivity", "🔍 SearchView 설정")
        binding.editSearch.addTextChangedListener { text ->
            val query = text.toString()
            Log.d("MainActivity", "⌨️ 텍스트 변경: '$query'")
            viewModel.searchUsers(query)
        }
        Log.d("MainActivity", "✅ SearchView 리스너 등록 완료")
    }

    private fun observeViewModel() {
        Log.d("MainActivity", "👀 ViewModel 관찰 시작")
        viewModel.users.observe(this) { users ->
            Log.d("MainActivity", "📱 사용자 목록 업데이트: ${users.size}개")
            adapter.submitList(users)
        }
    }
}
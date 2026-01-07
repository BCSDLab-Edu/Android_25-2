package com.example.android_25_2

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class UserSearchViewModel : ViewModel() {

    private val apiService = GitHubApiService.create()
    private val _users = MutableLiveData<List<User>>()
    val users: LiveData<List<User>> = _users
    private var searchJob: Job? = null
    private var currentPage = 1
    private var currentQuery = ""

    fun searchUsers(query: String) {
        Log.d("UserSearchViewModel", "🔍 searchUsers 호출: '$query'")
        if (query.isEmpty()) {
            Log.d("UserSearchViewModel", "❌ 검색어 비어있음")
            _users.value = emptyList()
            return
        }
        searchJob = viewModelScope.launch {
            Log.d("UserSearchViewModel", "⏰ 300ms 대기 시작")
            delay(300)

            currentQuery = query
            currentPage = 1

            try {
                Log.d("UserSearchViewModel", "🌐 API 호출 시작: $query")
                val response = apiService.searchUsers(query, currentPage, 30)
                Log.d("UserSearchViewModel", "✅ 결과 받음: ${response.items.size}개")
                _users.value = response.items
            } catch (e: Exception) {
                Log.e("UserSearchViewModel", "❌ 에러 발생: ${e.message}", e)
                _users.value = emptyList()
            }
        }
    }

    fun loadMore() {
        if (currentQuery.isEmpty()) {
            return
        }

        viewModelScope.launch {
            try {
                currentPage += 1

                val response = apiService.searchUsers(currentQuery, currentPage, 30)
                val currentList = _users.value ?: emptyList()
                val newList = currentList + response.items

                _users.value = newList
            } catch (e: Exception) {
                currentPage -= 1
            }
        }
    }
}
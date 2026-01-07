package com.example.android_25_2

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class RepositoryViewModel : ViewModel() {

    private val apiService = GitHubApiService.create()
    private val _repositories = MutableLiveData<List<Repository>>()
    val repositories: LiveData<List<Repository>> = _repositories
    private var currentPage = 1
    private var currentUsername = ""

    fun loadRepositories(username: String) {
        currentUsername = username
        currentPage = 1

        viewModelScope.launch {
            try {
                val repos = apiService.getUserRepositories(username, currentPage, 30)
                _repositories.value = repos
            } catch (e: Exception) {
                _repositories.value = emptyList()
            }
        }
    }

    fun loadMore() {
        if (currentUsername.isEmpty()) {
            return
        }

        viewModelScope.launch {
            try {
                currentPage += 1
                val repos = apiService.getUserRepositories(currentUsername, currentPage, 30)
                val currentList = _repositories.value ?: emptyList()
                val newList = currentList + repos

                _repositories.value = newList
            } catch (e: Exception) {
                currentPage -= 1
            }
        }
    }
}
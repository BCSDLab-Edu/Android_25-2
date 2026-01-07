package com.example.android_25_2

data class User(
    val id: Long,
    val login: String,
    val html_url: String
)

data class UserSearchResponse(
    val total_count: Int,
    val items: List<User>
)
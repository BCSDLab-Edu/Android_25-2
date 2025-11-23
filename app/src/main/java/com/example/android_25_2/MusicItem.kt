package com.example.android_25_2

import android.net.Uri

data class MusicItem (
    val displayName: String,
    val duration: Int,
    val artist: String,
    val uri: Uri
)
package com.example.vibesync

data class Song(
    val title: String,
    val artist: String,
    val durationInSeconds: Int,
    val imageResId: Int,
    val songResId: Int
)
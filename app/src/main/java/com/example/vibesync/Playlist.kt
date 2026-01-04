package com.example.vibesync

// This defines a single playlist
data class Playlist(
    val id: Long = System.currentTimeMillis(), // Unique ID for each playlist
    var name: String,
    val songs: MutableList<Song> = mutableListOf()
)
package com.example.vibesync

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object PlaylistManager {

    private const val PREFS_NAME = "VibeSyncPrefs"
    private const val PLAYLISTS_KEY = "user_playlists"
    private val gson = Gson()

    private var playlists: MutableList<Playlist> = mutableListOf()

    fun loadPlaylists(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, AppCompatActivity.MODE_PRIVATE)
        val json = prefs.getString(PLAYLISTS_KEY, null)
        if (json != null) {
            val type = object : TypeToken<MutableList<Playlist>>() {}.type
            playlists = gson.fromJson(json, type)
        }
    }

    private fun savePlaylists(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, AppCompatActivity.MODE_PRIVATE).edit()
        val json = gson.toJson(playlists)
        prefs.putString(PLAYLISTS_KEY, json)
        prefs.apply()
    }

    fun createPlaylist(context: Context, name: String) {
        playlists.add(Playlist(name = name))
        savePlaylists(context)
    }

    fun addSongToPlaylist(context: Context, song: Song, playlist: Playlist): Boolean {
        val existingPlaylist = playlists.find { it.id == playlist.id }
        return if (existingPlaylist != null && !existingPlaylist.songs.contains(song)) {
            existingPlaylist.songs.add(song)
            savePlaylists(context)
            true
        } else {
            false
        }
    }

    // --- THE MISSING FUNCTION IS NOW ADDED HERE ---
    fun removeSongFromPlaylist(context: Context, song: Song, playlist: Playlist) {
        val existingPlaylist = playlists.find { it.id == playlist.id }
        // Remove the song from the found playlist
        existingPlaylist?.songs?.remove(song)
        // Save the changes to the phone's memory
        savePlaylists(context)
    }

    fun deletePlaylist(context: Context, playlist: Playlist) {
        playlists.removeAll { it.id == playlist.id }
        savePlaylists(context)
    }

    fun getPlaylists(): List<Playlist> {
        return playlists.toList()
    }

    fun getPlaylistById(id: Long): Playlist? {
        return playlists.find { it.id == id }
    }
}
package com.example.vibesync

import android.app.AlertDialog
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.PopupMenu
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.vibesync.databinding.DialogAddToPlaylistBinding
import com.example.vibesync.databinding.ItemSongVerticalBinding

class SongAdapterVertical(
    private var songList: List<Song>,
    private val onSongClicked: (Song) -> Unit
) : RecyclerView.Adapter<SongAdapterVertical.SongViewHolder>() {

    private var currentPlaylistForRemoval: Playlist? = null
    private var onSongRemovedCallback: (() -> Unit)? = null

    fun setPlaylistContext(playlist: Playlist, onSongRemoved: () -> Unit) {
        this.currentPlaylistForRemoval = playlist
        this.onSongRemovedCallback = onSongRemoved
    }

    inner class SongViewHolder(private val binding: ItemSongVerticalBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(song: Song) {
            binding.albumArtImageView.setImageResource(song.imageResId)
            binding.songTitleTextView.text = song.title
            binding.artistNameTextView.text = song.artist
            itemView.setOnClickListener { onSongClicked(song) }

            binding.songMenuButton.setOnClickListener { view ->
                val popup = PopupMenu(itemView.context, view)
                popup.inflate(R.menu.song_popup_menu)

                val removeItem = popup.menu.findItem(R.id.popup_remove_from_playlist)
                removeItem.isVisible = (currentPlaylistForRemoval != null)

                popup.setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        R.id.popup_share -> {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                val shareText = "Check out this song on VibeSync: ${song.title} by ${song.artist}"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            itemView.context.startActivity(Intent.createChooser(shareIntent, "Share Song Via"))
                            true
                        }
                        R.id.popup_add_to_playlist -> {
                            showAddToPlaylistDialog(song)
                            true
                        }
                        R.id.popup_remove_from_playlist -> {
                            currentPlaylistForRemoval?.let { playlist ->
                                PlaylistManager.removeSongFromPlaylist(itemView.context, song, playlist)
                                Toast.makeText(itemView.context, "Removed from ${playlist.name}", Toast.LENGTH_SHORT).show()
                                onSongRemovedCallback?.invoke()
                            }
                            true
                        }
                        R.id.popup_delete -> {
                            Toast.makeText(itemView.context, "${song.title} - Delete clicked", Toast.LENGTH_SHORT).show()
                            true
                        }
                        else -> false
                    }
                }
                popup.show()
            }
        }

        private fun showAddToPlaylistDialog(song: Song) {
            val context = itemView.context
            val playlists = PlaylistManager.getPlaylists()

            if (playlists.isEmpty()) {
                showCreatePlaylistDialog(song, true)
                return
            }

            val options = playlists.map { it.name }.toMutableList()
            options.add(0, "Create New Playlist")

            val dialogBinding = DialogAddToPlaylistBinding.inflate(LayoutInflater.from(context))
            val adapter = ArrayAdapter(context, android.R.layout.simple_list_item_1, options)
            dialogBinding.playlistsListView.adapter = adapter

            val dialog = AlertDialog.Builder(context).setView(dialogBinding.root).create()

            dialogBinding.playlistsListView.setOnItemClickListener { _, _, position, _ ->
                if (position == 0) {
                    showCreatePlaylistDialog(song, false)
                } else {
                    val selectedPlaylist = playlists[position - 1]
                    val wasAdded = PlaylistManager.addSongToPlaylist(context, song, selectedPlaylist)
                    val message = if (wasAdded) "Added to ${selectedPlaylist.name}" else "Song is already in ${selectedPlaylist.name}"
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            dialog.show()
        }

        private fun showCreatePlaylistDialog(song: Song, mustCreate: Boolean) {
            val context = itemView.context
            val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_create_playlist, null)
            val playlistNameEditText = dialogView.findViewById<EditText>(R.id.playlistNameEditText)

            val builder = AlertDialog.Builder(context)
                .setView(dialogView)
                .setPositiveButton("Create") { _, _ ->
                    val playlistName = playlistNameEditText.text.toString()
                    if (playlistName.isNotBlank()) {
                        PlaylistManager.createPlaylist(context, playlistName)
                        val newPlaylist = PlaylistManager.getPlaylists().last()
                        PlaylistManager.addSongToPlaylist(context, song, newPlaylist)
                        Toast.makeText(context, "Created '${playlistName}' and added song", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Playlist name cannot be empty", Toast.LENGTH_SHORT).show()
                    }
                }

            if (!mustCreate) {
                builder.setNegativeButton("Cancel", null)
            }

            builder.setCancelable(!mustCreate)
            builder.show()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
        val binding =
            ItemSongVerticalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SongViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
        holder.bind(songList[position])
    }

    override fun getItemCount(): Int = songList.size

    fun updateList(newList: List<Song>) {
        songList = newList
        notifyDataSetChanged()
    }
}
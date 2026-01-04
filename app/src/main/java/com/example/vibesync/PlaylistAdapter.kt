package com.example.vibesync

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.vibesync.databinding.ItemPlaylistBinding

class PlaylistAdapter(
    private var playlists: List<Playlist>,
    private val onPlaylistClicked: (Playlist) -> Unit,
    // This function allows the adapter to tell the fragment when to refresh
    private val onPlaylistDeleted: () -> Unit
) : RecyclerView.Adapter<PlaylistAdapter.PlaylistViewHolder>() {

    inner class PlaylistViewHolder(private val binding: ItemPlaylistBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(playlist: Playlist) {
            binding.playlistNameTextView.text = playlist.name
            val songCountText = "${playlist.songs.size} songs"
            binding.songCountTextView.text = songCountText

            if (playlist.songs.isNotEmpty()) {
                binding.playlistIconImageView.setImageResource(playlist.songs.first().imageResId)
            } else {
                binding.playlistIconImageView.setImageResource(R.drawable.miserlou)
            }

            itemView.setOnClickListener { onPlaylistClicked(playlist) }

            binding.playlistMenuButton.setOnClickListener { view ->
                val popup = PopupMenu(itemView.context, view)
                popup.inflate(R.menu.playlist_popup_menu)
                popup.setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        R.id.popup_delete_playlist -> {
                            showDeleteConfirmationDialog(playlist)
                            true
                        }
                        else -> false
                    }
                }
                popup.show()
            }
        }

        private fun showDeleteConfirmationDialog(playlist: Playlist) {
            AlertDialog.Builder(itemView.context)
                .setTitle("Delete Playlist")
                .setMessage("Are you sure you want to delete '${playlist.name}'?")
                .setPositiveButton("Delete") { _, _ ->
                    PlaylistManager.deletePlaylist(itemView.context, playlist)
                    Toast.makeText(itemView.context, "'${playlist.name}' was deleted", Toast.LENGTH_SHORT).show()
                    // This is the key: it calls the function in the fragment
                    onPlaylistDeleted()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlaylistViewHolder {
        val binding =
            ItemPlaylistBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PlaylistViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PlaylistViewHolder, position: Int) {
        holder.bind(playlists[position])
    }

    override fun getItemCount(): Int = playlists.size

    fun updatePlaylists(newPlaylists: List<Playlist>) {
        playlists = newPlaylists
        notifyDataSetChanged()
    }
}
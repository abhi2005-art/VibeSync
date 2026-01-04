package com.example.vibesync

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vibesync.databinding.FragmentLibraryBinding

class LibraryFragment : Fragment() {

    private var _binding: FragmentLibraryBinding? = null
    private val binding get() = _binding!!
    private lateinit var playlistAdapter: PlaylistAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLibraryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
    }

    override fun onResume() {
        super.onResume()
        // Now that the adapter is set up correctly, this will work.
        playlistAdapter.updatePlaylists(PlaylistManager.getPlaylists())
    }

    private fun setupRecyclerView() {
        val onPlaylistClick: (Playlist) -> Unit = { playlist ->
            val intent = Intent(requireContext(), PlaylistDetailsActivity::class.java)
            intent.putExtra(PlaylistDetailsActivity.EXTRA_PLAYLIST_ID, playlist.id)
            startActivity(intent)
        }

        // THE FIX IS HERE: We now pass the third required argument to the adapter
        val onPlaylistDeleted = {
            // When the adapter tells us a playlist was deleted, we just refresh the list
            playlistAdapter.updatePlaylists(PlaylistManager.getPlaylists())
        }

        playlistAdapter = PlaylistAdapter(emptyList(), onPlaylistClick, onPlaylistDeleted)
        binding.playlistsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.playlistsRecyclerView.adapter = playlistAdapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
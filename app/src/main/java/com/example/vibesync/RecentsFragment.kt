package com.example.vibesync

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vibesync.databinding.FragmentRecentsBinding

class RecentsFragment : Fragment() {

    private var _binding: FragmentRecentsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recentlyPlayedSongs = MusicPlayerManager.getHistory()

        val onSongClick: (Song) -> Unit = { song ->
            // When playing from recents, the playlist *is* the history list
            MusicPlayerManager.playSong(requireContext(), song, recentlyPlayedSongs)
            startActivity(Intent(requireContext(), NowPlayingActivity::class.java))
        }

        binding.recentsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recentsRecyclerView.adapter = SongAdapterVertical(recentlyPlayedSongs, onSongClick)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
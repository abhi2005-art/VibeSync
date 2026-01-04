package com.example.vibesync

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vibesync.databinding.FragmentSoundCapsuleBinding

class SoundCapsuleFragment : Fragment() {

    private var _binding: FragmentSoundCapsuleBinding? = null
    private val binding get() = _binding!!

    // For this example, we'll just use the master song list, shuffled
    private val songList = listOf(
        Song("Humble", "Kendrick Lamar", 177, R.drawable.humble, R.raw.humble),
        Song("Miserlou", "Dick Dale", 135, R.drawable.miserlou, R.raw.miserlou),
        Song("Sao Paulo", "The Weeknd", 240, R.drawable.saopaulo, R.raw.saopaulo),
        Song("Vem Vem", "Artist B", 210, R.drawable.vemvem, R.raw.vemvem),
        Song("F1", "Hans Zimmer", 185, R.drawable.f1, R.raw.f1)
    ).shuffled()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSoundCapsuleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val onSongClick: (Song) -> Unit = { song ->
            MusicPlayerManager.playSong(requireContext(), song, songList)
            startActivity(Intent(requireContext(), NowPlayingActivity::class.java))
        }

        binding.soundCapsuleRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.soundCapsuleRecyclerView.adapter = SongAdapterVertical(songList, onSongClick)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
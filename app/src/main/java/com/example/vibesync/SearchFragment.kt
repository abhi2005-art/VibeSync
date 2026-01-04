package com.example.vibesync

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vibesync.databinding.FragmentSearchBinding

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private lateinit var searchAdapter: SongAdapterVertical
    private var currentFilteredList: List<Song> = emptyList()

    private val songList = listOf(
        Song("Humble", "Kendrick Lamar", 177, R.drawable.humble, R.raw.humble),
        Song("Miserlou", "Dick Dale", 135, R.drawable.miserlou, R.raw.miserlou),
        Song("Sao Paulo", "The Weeknd", 240, R.drawable.saopaulo, R.raw.saopaulo),
        Song("Vem Vem", "Artist B", 210, R.drawable.vemvem, R.raw.vemvem),
        Song("F1", "Hans Zimmer", 185, R.drawable.f1, R.raw.f1)
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearchBar()
    }

    private fun setupRecyclerView() {
        val onSongClick: (Song) -> Unit = { song ->
            MusicPlayerManager.playSong(requireContext(), song, currentFilteredList)
            startActivity(Intent(requireContext(), NowPlayingActivity::class.java))
        }
        searchAdapter = SongAdapterVertical(emptyList(), onSongClick)
        binding.searchResultsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.searchResultsRecyclerView.adapter = searchAdapter
    }

    private fun setupSearchBar() {
        binding.searchEditText.addTextChangedListener { text ->
            val query = text.toString().lowercase().trim()
            currentFilteredList = if (query.isNotEmpty()) {
                songList.filter { song ->
                    song.title.lowercase().contains(query) ||
                            song.artist.lowercase().contains(query)
                }
            } else {
                emptyList()
            }
            searchAdapter.updateList(currentFilteredList)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
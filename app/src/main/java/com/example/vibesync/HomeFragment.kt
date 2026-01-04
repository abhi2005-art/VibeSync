package com.example.vibesync

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vibesync.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val profileActivityLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val detailsUpdated = result.data?.getBooleanExtra("details_updated", false) ?: false
            if (detailsUpdated) {
                loadProfileDetails()
            }
        }
    }

    private val songList = listOf(
        Song("Humble", "Kendrick Lamar", 177, R.drawable.humble, R.raw.humble),
        Song("Miserlou", "Dick Dale", 135, R.drawable.miserlou, R.raw.miserlou),
        Song("Sao Paulo", "The Weeknd", 240, R.drawable.saopaulo, R.raw.saopaulo),
        Song("Vem Vem", "Artist B", 210, R.drawable.vemvem, R.raw.vemvem),
        Song("F1", "Hans Zimmer", 185, R.drawable.f1, R.raw.f1)
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerViews()
        setupHeader()
        loadProfileDetails()
        loadProfileImage()
    }

    override fun onResume() {
        super.onResume()
        loadProfileDetails()
        loadProfileImage()
    }

    private fun setupRecyclerViews() {
        val onSongClick: (Song, List<Song>) -> Unit = { song, playlist ->
            MusicPlayerManager.playSong(requireContext(), song, playlist)
            startActivity(Intent(requireContext(), NowPlayingActivity::class.java))
        }

        binding.recentlyPlayedRecyclerView.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.recentlyPlayedRecyclerView.adapter = SongAdapterHorizontal(songList) { song ->
            onSongClick(song, songList)
        }

        val shuffledList = songList.shuffled()
        binding.recommendedRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recommendedRecyclerView.adapter = SongAdapterVertical(shuffledList) { song ->
            onSongClick(song, shuffledList)
        }
    }

    private fun setupHeader() {
        binding.profileCardView.setOnClickListener {
            (activity as? MainActivity)?.openDrawer()
        }
    }

    private fun loadProfileDetails() {
        val prefs = requireActivity().getSharedPreferences("VibeSyncPrefs", Context.MODE_PRIVATE)
        binding.userNameTextView.text = prefs.getString("user_name", "Bobby")
        binding.userStatusTextView.text = "Premium Member"
    }

    private fun loadProfileImage() {
        val prefs = requireActivity().getSharedPreferences("VibeSyncPrefs", Context.MODE_PRIVATE)
        val uriString = prefs.getString("profile_image_uri", null)
        if (uriString != null) {
            binding.profileImageButton.setImageURI(Uri.parse(uriString))
        } else {
            binding.profileImageButton.setImageResource(R.drawable.ic_default_profile)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
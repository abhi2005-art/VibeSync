package com.example.vibesync

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vibesync.databinding.FragmentWhatsNewBinding

class WhatsNewFragment : Fragment() {

    private var _binding: FragmentWhatsNewBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWhatsNewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val newFeatures = listOf(
            WhatsNewItem("Navigation Drawer", "Access settings, recents, and more by tapping your profile picture on the home screen.", "1.1.0"),
            WhatsNewItem("Playlist Management", "You can now create your own playlists and add or remove songs from them.", "1.1.0"),
            WhatsNewItem("Welcome to VibeSync", "The first version of your favorite new music app is here!", "1.0.0")
        )

        binding.whatsNewRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.whatsNewRecyclerView.adapter = WhatsNewAdapter(newFeatures)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
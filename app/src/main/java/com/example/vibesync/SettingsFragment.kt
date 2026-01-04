package com.example.vibesync

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.vibesync.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.appearanceSetting.setOnClickListener {
            showThemeChooserDialog()
        }
    }

    private fun showThemeChooserDialog() {
        val themes = arrayOf("VibeSync Dark (Default)", "Spotify Green", "VibeSync Light")
        AlertDialog.Builder(requireContext())
            .setTitle("Choose Theme")
            .setItems(themes) { _, which ->
                val selectedTheme = when (which) {
                    0 -> ThemeManager.Theme.RED
                    1 -> ThemeManager.Theme.GREEN
                    2 -> ThemeManager.Theme.LIGHT
                    else -> ThemeManager.Theme.RED
                }
                // Tell the manager to set the theme and restart the activity
                ThemeManager.setCurrentTheme(requireActivity(), selectedTheme)
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
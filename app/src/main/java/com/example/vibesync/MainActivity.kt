package com.example.vibesync

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import com.example.vibesync.databinding.ActivityMainBinding

// THE FIX IS HERE: It now inherits from our custom BaseActivity
class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState) // Important: super.onCreate() must be called
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        PlaylistManager.loadPlaylists(this)

        if (savedInstanceState == null) {
            replaceFragment(HomeFragment(), "Home")
        }

        setupBottomNavigation()
        setupDrawer()
        setupMusicPlayerObservers()
        setupBackButtonHandler()
    }

    override fun onResume() {
        super.onResume()
        updateMiniPlayerUI(MusicPlayerManager.currentSong.value)
        updateNavHeader()
    }

    fun openDrawer() {
        binding.drawerLayout.openDrawer(GravityCompat.START)
    }

    private fun setupBackButtonHandler() {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        }
        onBackPressedDispatcher.addCallback(this, callback)
    }

    private fun setupDrawer() {
        binding.navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_whats_new -> replaceFragment(WhatsNewFragment(), "What's New")
                R.id.nav_sound_capsule -> replaceFragment(SoundCapsuleFragment(), "Sound Capsule")
                R.id.nav_recents -> replaceFragment(RecentsFragment(), "Recents")
                R.id.nav_settings -> replaceFragment(SettingsFragment(), "Settings")
            }
            binding.drawerLayout.closeDrawers()
            true
        }

        val headerView = binding.navView.getHeaderView(0)
        val viewProfile = headerView.findViewById<TextView>(R.id.headerViewProfile)
        viewProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            binding.drawerLayout.closeDrawers()
        }
    }

    private fun updateNavHeader() {
        val headerView = binding.navView.getHeaderView(0)
        val headerImage = headerView.findViewById<ImageView>(R.id.headerProfileImage)
        val headerName = headerView.findViewById<TextView>(R.id.headerUserName)

        val prefs = getSharedPreferences("VibeSyncPrefs", MODE_PRIVATE)
        headerName.text = prefs.getString("user_name", "Bobby")

        val uriString = prefs.getString("profile_image_uri", null)
        if (uriString != null) {
            headerImage.setImageURI(Uri.parse(uriString))
        } else {
            headerImage.setImageResource(R.drawable.ic_default_profile)
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> replaceFragment(HomeFragment(), "Home")
                R.id.nav_search -> replaceFragment(SearchFragment(), "Search")
                R.id.nav_library -> replaceFragment(LibraryFragment(), "Library")
            }
            true
        }
    }

    private fun replaceFragment(fragment: Fragment, tag: String) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment, tag)
            .commit()
    }

    private fun setupMusicPlayerObservers() {
        MusicPlayerManager.currentSong.observe(this) { song ->
            updateMiniPlayerUI(song)
        }
        MusicPlayerManager.isPlaying.observe(this) { isPlaying ->
            binding.miniPlayerPlayPause.setImageResource(
                if (isPlaying) android.R.drawable.ic_media_pause
                else android.R.drawable.ic_media_play
            )
        }
    }

    private fun updateMiniPlayerUI(song: Song?) {
        if (song != null) {
            binding.miniPlayerContainer.visibility = View.VISIBLE
            binding.miniPlayerAlbumArt.setImageResource(song.imageResId)
            binding.miniPlayerTitle.text = song.title
            binding.miniPlayerArtist.text = song.artist

            binding.miniPlayerContainer.setOnClickListener {
                startActivity(Intent(this, NowPlayingActivity::class.java))
            }
            binding.miniPlayerPlayPause.setOnClickListener {
                MusicPlayerManager.pauseOrResume()
            }
            binding.miniPlayerNextButton.setOnClickListener {
                MusicPlayerManager.playNextSong()
            }
            binding.miniPlayerCloseButton.setOnClickListener {
                MusicPlayerManager.stopPlayer()
            }
        } else {
            binding.miniPlayerContainer.visibility = View.GONE
        }
    }
}
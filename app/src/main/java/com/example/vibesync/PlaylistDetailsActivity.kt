package com.example.vibesync

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vibesync.databinding.ActivityPlaylistDetailsBinding
import java.util.concurrent.TimeUnit

class PlaylistDetailsActivity : BaseActivity() {

    private lateinit var binding: ActivityPlaylistDetailsBinding
    private var currentPlaylist: Playlist? = null
    private lateinit var songAdapter: SongAdapterVertical

    companion object {
        const val EXTRA_PLAYLIST_ID = "extra_playlist_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlaylistDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val playlistId = intent.getLongExtra(EXTRA_PLAYLIST_ID, -1)
        if (playlistId == -1L) {
            finish()
            return
        }

        loadPlaylist(playlistId)
        if (currentPlaylist == null) {
            finish()
            return
        }

        setupUI()
        setupRecyclerView()
        setupClickListeners()
    }

    private fun refreshPlaylist() {
        currentPlaylist?.id?.let {
            loadPlaylist(it)
            songAdapter.updateList(currentPlaylist?.songs ?: emptyList())
            updateHeaderInfo()
        }
    }

    private fun loadPlaylist(id: Long) {
        currentPlaylist = PlaylistManager.getPlaylistById(id)
    }

    private fun setupUI() {
        binding.toolbar.title = currentPlaylist?.name
        updateHeaderInfo()
    }

    private fun updateHeaderInfo() {
        currentPlaylist?.let { playlist ->
            binding.playlistNameTextView.text = playlist.name
            if (playlist.songs.isNotEmpty()) {
                binding.playlistCoverImageView.setImageResource(playlist.songs.first().imageResId)
            } else {
                binding.playlistCoverImageView.setImageResource(R.drawable.miserlou)
            }
            val totalSeconds = playlist.songs.sumOf { it.durationInSeconds }
            val formattedDuration = formatDuration(totalSeconds)
            val infoText = "${playlist.songs.size} songs, $formattedDuration"
            binding.playlistInfoTextView.text = infoText
        }
    }

    private fun setupRecyclerView() {
        currentPlaylist?.let { playlist ->
            val onSongClick: (Song) -> Unit = { song ->
                MusicPlayerManager.playSong(this, song, playlist.songs)
                startActivity(Intent(this, NowPlayingActivity::class.java))
            }

            songAdapter = SongAdapterVertical(playlist.songs.toMutableList(), onSongClick)

            // **THE FIX IS HERE: We "tell" the adapter it's inside a playlist**
            songAdapter.setPlaylistContext(playlist) {
                // This is the function that gets called when a song is removed
                refreshPlaylist()
            }

            binding.playlistSongsRecyclerView.layoutManager = LinearLayoutManager(this)
            binding.playlistSongsRecyclerView.adapter = songAdapter
        }
    }

    private fun setupClickListeners() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        binding.shufflePlayFab.setOnClickListener {
            currentPlaylist?.let { playlist ->
                if (playlist.songs.isNotEmpty()) {
                    val shuffledList = playlist.songs.shuffled()
                    MusicPlayerManager.playSong(this, shuffledList.first(), shuffledList)
                    startActivity(Intent(this, NowPlayingActivity::class.java))
                }
            }
        }
    }

    private fun formatDuration(totalSeconds: Int): String {
        val minutes = TimeUnit.SECONDS.toMinutes(totalSeconds.toLong())
        val seconds = totalSeconds - TimeUnit.MINUTES.toSeconds(minutes)
        return String.format("%d min %d sec", minutes, seconds)
    }
}
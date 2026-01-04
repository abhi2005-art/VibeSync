package com.example.vibesync

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.GestureDetector
import android.view.MotionEvent
import android.widget.SeekBar
import androidx.core.view.GestureDetectorCompat
import com.example.vibesync.databinding.ActivityNowPlayingBinding
import com.google.android.material.color.MaterialColors
import java.util.concurrent.TimeUnit
import kotlin.math.abs

class NowPlayingActivity : BaseActivity() {

    private lateinit var binding: ActivityNowPlayingBinding
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var runnable: Runnable
    private lateinit var gestureDetector: GestureDetectorCompat

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNowPlayingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
        setupClickListeners()
        setupSwipeControls()
        updateShuffleAndRepeatButtons()
    }

    override fun onResume() {
        super.onResume()
        if (MusicPlayerManager.isPlaying.value == true) {
            startSeekBarUpdate()
        }
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(runnable)
    }

    private fun setupSwipeControls() {
        gestureDetector = GestureDetectorCompat(this, object : GestureDetector.SimpleOnGestureListener() {
            private val SWIPE_THRESHOLD = 100
            private val SWIPE_VELOCITY_THRESHOLD = 100

            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                if (e1 == null) return false
                val diffX = e2.x - e1.x
                if (abs(diffX) > SWIPE_THRESHOLD && abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                    if (diffX > 0) MusicPlayerManager.playPreviousSong()
                    else MusicPlayerManager.playNextSong()
                    return true
                }
                return super.onFling(e1, e2, velocityX, velocityY)
            }
        })

        binding.albumArtCard.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            true
        }
    }

    private fun setupObservers() {
        MusicPlayerManager.currentSong.observe(this) { song ->
            song?.let { updateUI(it) }
        }

        MusicPlayerManager.isPlaying.observe(this) { isPlaying ->
            binding.playPauseButton.setImageResource(
                if (isPlaying) android.R.drawable.ic_media_pause
                else android.R.drawable.ic_media_play
            )
        }
    }

    private fun updateUI(song: Song) {
        binding.toolbar.title = "Now Playing"
        binding.albumArtImageView.setImageResource(song.imageResId)
        binding.albumArtBackground.setImageResource(song.imageResId)
        binding.songTitleTextView.text = song.title
        binding.artistNameTextView.text = song.artist
        binding.seekBar.max = MusicPlayerManager.getDuration()
        binding.totalDurationTextView.text = formatDuration(MusicPlayerManager.getDuration())
        startSeekBarUpdate()
    }

    private fun setupClickListeners() {
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.playPauseButton.setOnClickListener { MusicPlayerManager.pauseOrResume() }
        binding.nextButton.setOnClickListener { MusicPlayerManager.playNextSong() }
        binding.previousButton.setOnClickListener { MusicPlayerManager.playPreviousSong() }

        binding.shuffleButton.setOnClickListener {
            MusicPlayerManager.toggleShuffle()
            updateShuffleAndRepeatButtons()
        }

        binding.repeatButton.setOnClickListener {
            MusicPlayerManager.toggleRepeat()
            updateShuffleAndRepeatButtons()
        }

        binding.seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) MusicPlayerManager.seekTo(progress)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun updateShuffleAndRepeatButtons() {
        // This is the correct, theme-aware way to get colors that will not crash
        val activeColor = MaterialColors.getColor(binding.root, com.google.android.material.R.attr.colorPrimary)
        val inactiveColor = MaterialColors.getColor(binding.root, com.google.android.material.R.attr.colorOnSurface, Color.GRAY)

        binding.shuffleButton.setColorFilter(if (MusicPlayerManager.isShuffleOn()) activeColor else inactiveColor)
        binding.repeatButton.setColorFilter(if (MusicPlayerManager.isRepeatOn()) activeColor else inactiveColor)
    }

    private fun startSeekBarUpdate() {
        if (::runnable.isInitialized) handler.removeCallbacks(runnable)
        runnable = Runnable {
            val currentPosition = MusicPlayerManager.getCurrentPosition()
            binding.seekBar.progress = currentPosition
            binding.currentTimeTextView.text = formatDuration(currentPosition)
            handler.postDelayed(runnable, 1000)
        }
        handler.postDelayed(runnable, 1000)
    }

    private fun formatDuration(millis: Int): String {
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis.toLong())
        val seconds = TimeUnit.MILLISECONDS.toSeconds(millis.toLong()) - TimeUnit.MINUTES.toSeconds(minutes)
        return String.format("%02d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(runnable)
    }
}
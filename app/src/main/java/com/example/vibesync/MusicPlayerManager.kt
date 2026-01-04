package com.example.vibesync

import android.content.Context
import android.media.MediaPlayer
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

object MusicPlayerManager {

    private var mediaPlayer: MediaPlayer? = null
    private var originalPlaylist: List<Song> = emptyList()
    private var playingQueue: List<Song> = emptyList()
    private var currentQueueIndex: Int = -1
    private var appContext: Context? = null

    private var isShuffleOn: Boolean = false
    private var isRepeatOn: Boolean = false

    private val history: MutableList<Song> = mutableListOf()

    private val _currentSong = MutableLiveData<Song?>()
    val currentSong: LiveData<Song?> get() = _currentSong

    private val _isPlaying = MutableLiveData<Boolean>()
    val isPlaying: LiveData<Boolean> get() = _isPlaying

    fun playSong(context: Context, song: Song, playlist: List<Song>) {
        appContext = context.applicationContext
        originalPlaylist = playlist
        updatePlayingQueue()
        currentQueueIndex = playingQueue.indexOf(song).takeIf { it != -1 } ?: 0

        if (playingQueue.isNotEmpty()) {
            _play(playingQueue[currentQueueIndex])
        }
    }

    private fun _play(song: Song) {
        addToHistory(song)
        appContext?.let { context ->
            mediaPlayer?.release()
            _currentSong.value = song
            _isPlaying.value = true
            mediaPlayer = MediaPlayer.create(context, song.songResId)?.apply {
                start()
                setOnCompletionListener {
                    if (isRepeatOn) {
                        _play(song)
                    } else {
                        playNextSong()
                    }
                }
            }
        }
    }

    fun playNextSong() {
        if (playingQueue.isNotEmpty()) {
            currentQueueIndex = (currentQueueIndex + 1) % playingQueue.size
            _play(playingQueue[currentQueueIndex])
        }
    }

    fun playPreviousSong() {
        if (playingQueue.isNotEmpty()) {
            currentQueueIndex = if (currentQueueIndex - 1 < 0) {
                playingQueue.size - 1
            } else {
                currentQueueIndex - 1
            }
            _play(playingQueue[currentQueueIndex])
        }
    }

    fun toggleShuffle() {
        isShuffleOn = !isShuffleOn
        updatePlayingQueue()
    }

    fun toggleRepeat() {
        isRepeatOn = !isRepeatOn
    }

    private fun updatePlayingQueue() {
        val currentSong = _currentSong.value
        playingQueue = if (isShuffleOn) {
            originalPlaylist.shuffled()
        } else {
            originalPlaylist
        }
        currentQueueIndex = if (currentSong != null) playingQueue.indexOf(currentSong) else -1
    }

    fun isShuffleOn(): Boolean = isShuffleOn
    fun isRepeatOn(): Boolean = isRepeatOn

    private fun addToHistory(song: Song) {
        history.remove(song)
        history.add(0, song)
    }

    fun getHistory(): List<Song> = history.toList()

    fun stopPlayer() {
        mediaPlayer?.release()
        mediaPlayer = null
        _currentSong.value = null
        _isPlaying.value = false
    }

    fun pauseOrResume() {
        mediaPlayer?.let {
            if (it.isPlaying) { it.pause(); _isPlaying.value = false }
            else { it.start(); _isPlaying.value = true }
        }
    }

    fun seekTo(position: Int) { mediaPlayer?.seekTo(position) }
    fun getCurrentPosition(): Int = mediaPlayer?.currentPosition ?: 0
    fun getDuration(): Int = mediaPlayer?.duration ?: 0
}
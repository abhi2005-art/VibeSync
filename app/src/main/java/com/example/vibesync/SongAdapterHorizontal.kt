package com.example.vibesync

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.vibesync.databinding.ItemSongHorizontalBinding

class SongAdapterHorizontal(
    private val songList: List<Song>,
    private val onSongClicked: (Song) -> Unit
) : RecyclerView.Adapter<SongAdapterHorizontal.SongViewHolder>() {

    inner class SongViewHolder(private val binding: ItemSongHorizontalBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(song: Song) {
            binding.albumArtImageView.setImageResource(song.imageResId)
            binding.songTitleTextView.text = song.title
            itemView.setOnClickListener { onSongClicked(song) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
        val binding =
            ItemSongHorizontalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SongViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
        holder.bind(songList[position])
    }

    override fun getItemCount(): Int = songList.size
}
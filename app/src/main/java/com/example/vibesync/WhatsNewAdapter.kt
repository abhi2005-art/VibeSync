package com.example.vibesync

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.vibesync.databinding.ItemWhatsNewBinding

class WhatsNewAdapter(private val items: List<WhatsNewItem>) :
    RecyclerView.Adapter<WhatsNewAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemWhatsNewBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: WhatsNewItem) {
            binding.versionTextView.text = "VERSION ${item.version}"
            binding.titleTextView.text = item.title
            binding.descriptionTextView.text = item.description
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ItemWhatsNewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}
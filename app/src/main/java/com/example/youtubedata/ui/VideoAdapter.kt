package com.example.youtubedata.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.youtubedata.R
import com.example.youtubedata.data.model.VideoSummary
import com.example.youtubedata.databinding.ItemVideoBinding
import java.text.NumberFormat
import java.util.Locale

class VideoAdapter : ListAdapter<VideoSummary, VideoAdapter.VideoViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val binding = ItemVideoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VideoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class VideoViewHolder(
        private val binding: ItemVideoBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(video: VideoSummary) {
            binding.textTitle.text = video.title
            binding.textChannel.text = video.channelTitle
            val metaParts = buildList {
                video.viewCount?.let {
                    add("${NumberFormat.getIntegerInstance(Locale.US).format(it)} views")
                }
                if (video.publishedDate.isNotBlank()) {
                    add(video.publishedDate)
                }
            }
            binding.textMeta.text = metaParts.joinToString(" • ")

            if (video.thumbnailUrl.isNotBlank()) {
                Glide.with(binding.imageThumbnail)
                    .load(video.thumbnailUrl)
                    .centerCrop()
                    .placeholder(R.drawable.ic_home_black_24dp)
                    .into(binding.imageThumbnail)
            } else {
                binding.imageThumbnail.setImageResource(R.drawable.ic_home_black_24dp)
            }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<VideoSummary>() {
        override fun areItemsTheSame(oldItem: VideoSummary, newItem: VideoSummary): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: VideoSummary, newItem: VideoSummary): Boolean =
            oldItem == newItem
    }
}

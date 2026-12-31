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
import java.util.Locale

class VideoAdapter(
    private val onVideoClick: (VideoSummary) -> Unit
) : ListAdapter<VideoSummary, VideoAdapter.VideoViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val binding = ItemVideoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VideoViewHolder(binding, onVideoClick)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class VideoViewHolder(
        private val binding: ItemVideoBinding,
        private val onVideoClick: (VideoSummary) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(video: VideoSummary) {
            binding.textTitle.text = video.title
            binding.textChannel.text = video.channelTitle
            val metaParts = buildList {
                video.viewCount?.let { add("${formatCompactCount(it)} views") }
                if (video.publishedDate.isNotBlank()) {
                    add(video.publishedDate)
                }
            }
            binding.textMeta.text = metaParts.joinToString(" • ")

            if (video.thumbnailUrl.isNotBlank()) {
                Glide.with(binding.imageThumbnail)
                    .load(video.thumbnailUrl)
                    .centerCrop()
                    .placeholder(R.drawable.ic_play_circle_24)
                    .into(binding.imageThumbnail)
            } else {
                Glide.with(binding.imageThumbnail).clear(binding.imageThumbnail)
                binding.imageThumbnail.setImageResource(R.drawable.ic_play_circle_24)
            }

            binding.root.setOnClickListener { onVideoClick(video) }
        }
    }

    companion object {
        fun formatCompactCount(count: Long): String {
            val safe = count.coerceAtLeast(0L)
            return when {
                safe >= 1_000_000_000L -> String.format(Locale.US, "%.1fB", safe / 1_000_000_000.0)
                safe >= 1_000_000L -> String.format(Locale.US, "%.1fM", safe / 1_000_000.0)
                safe >= 1_000L -> String.format(Locale.US, "%.1fK", safe / 1_000.0)
                else -> safe.toString()
            }.replace(".0", "")
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<VideoSummary>() {
        override fun areItemsTheSame(oldItem: VideoSummary, newItem: VideoSummary): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: VideoSummary, newItem: VideoSummary): Boolean =
            oldItem == newItem
    }
}

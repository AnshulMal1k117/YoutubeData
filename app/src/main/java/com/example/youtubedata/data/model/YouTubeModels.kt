package com.example.youtubedata.data.model

import com.google.gson.annotations.SerializedName

data class SearchResponse(
    val items: List<SearchItem> = emptyList()
)

data class SearchItem(
    val id: ResourceId? = null,
    val snippet: VideoSnippet? = null
)

data class ResourceId(
    val kind: String? = null,
    val videoId: String? = null
)

data class VideosResponse(
    val items: List<VideoItem> = emptyList()
)

data class VideoItem(
    val id: String? = null,
    val snippet: VideoSnippet? = null,
    val statistics: VideoStatistics? = null
)

data class VideoSnippet(
    val title: String? = null,
    val channelTitle: String? = null,
    val publishedAt: String? = null,
    val thumbnails: Thumbnails? = null
)

data class Thumbnails(
    val default: Thumbnail? = null,
    val medium: Thumbnail? = null,
    val high: Thumbnail? = null
) {
    fun bestUrl(): String = high?.url ?: medium?.url ?: default?.url ?: ""
}

data class Thumbnail(
    val url: String? = null
)

data class VideoStatistics(
    @SerializedName("viewCount")
    val viewCount: String? = null,
    @SerializedName("likeCount")
    val likeCount: String? = null
)

data class VideoSummary(
    val id: String,
    val title: String,
    val channelTitle: String,
    val thumbnailUrl: String,
    val publishedDate: String,
    val viewCount: Long? = null
) {
    fun watchUrl(): String = "https://www.youtube.com/watch?v=$id"
}

fun decodeHtmlEntities(raw: String): String =
    raw.replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&#x27;", "'")
        .replace("&apos;", "'")

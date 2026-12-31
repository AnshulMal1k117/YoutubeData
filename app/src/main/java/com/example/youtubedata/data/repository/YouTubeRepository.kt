package com.example.youtubedata.data.repository

import com.example.youtubedata.BuildConfig
import com.example.youtubedata.data.model.SearchItem
import com.example.youtubedata.data.model.VideoItem
import com.example.youtubedata.data.model.VideoSummary
import com.example.youtubedata.data.model.decodeHtmlEntities
import com.example.youtubedata.data.remote.YouTubeApiClient
import com.example.youtubedata.data.remote.YouTubeApiService

interface YouTubeRepository {
    fun isApiKeyConfigured(): Boolean
    suspend fun searchVideos(query: String, maxResults: Int = 15): Result<List<VideoSummary>>
    suspend fun getPopularVideos(regionCode: String = "US", maxResults: Int = 15): Result<List<VideoSummary>>
}

class YouTubeRepositoryImpl(
    private val service: YouTubeApiService = YouTubeApiClient.service,
    private val apiKeyProvider: () -> String = { BuildConfig.YOUTUBE_API_KEY }
) : YouTubeRepository {

    override fun isApiKeyConfigured(): Boolean = apiKeyProvider().isNotBlank()

    override suspend fun searchVideos(query: String, maxResults: Int): Result<List<VideoSummary>> {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter a search query."))
        }
        val apiKey = resolveApiKey() ?: return missingKeyResult()
        return runCatching {
            val response = service.searchVideos(
                query = trimmedQuery,
                maxResults = maxResults.coerceIn(1, 50),
                apiKey = apiKey
            )
            response.items.mapNotNull { it.toSummary() }
        }
    }

    override suspend fun getPopularVideos(regionCode: String, maxResults: Int): Result<List<VideoSummary>> {
        val apiKey = resolveApiKey() ?: return missingKeyResult()
        return runCatching {
            val response = service.getPopularVideos(
                regionCode = regionCode.trim().ifEmpty { "US" },
                maxResults = maxResults.coerceIn(1, 50),
                apiKey = apiKey
            )
            response.items.mapNotNull { it.toSummary() }
        }
    }

    private fun resolveApiKey(): String? = apiKeyProvider().trim().takeIf { it.isNotEmpty() }

    private fun missingKeyResult(): Result<List<VideoSummary>> =
        Result.failure(
            IllegalStateException(
                "YOUTUBE_API_KEY is not configured. Add it to local.properties or set the environment variable."
            )
        )

    private fun SearchItem.toSummary(): VideoSummary? {
        val videoId = id?.videoId?.takeIf { it.isNotBlank() } ?: return null
        val itemSnippet = snippet ?: return null
        val title = itemSnippet.title?.takeIf { it.isNotBlank() } ?: return null
        val channel = itemSnippet.channelTitle.orEmpty().ifBlank { "Unknown channel" }
        return VideoSummary(
            id = videoId,
            title = decodeHtmlEntities(title),
            channelTitle = decodeHtmlEntities(channel),
            thumbnailUrl = itemSnippet.thumbnails?.bestUrl().orEmpty(),
            publishedDate = itemSnippet.publishedAt.orEmpty().take(10)
        )
    }

    private fun VideoItem.toSummary(): VideoSummary? {
        val videoId = id?.takeIf { it.isNotBlank() } ?: return null
        val itemSnippet = snippet ?: return null
        val title = itemSnippet.title?.takeIf { it.isNotBlank() } ?: return null
        val channel = itemSnippet.channelTitle.orEmpty().ifBlank { "Unknown channel" }
        return VideoSummary(
            id = videoId,
            title = decodeHtmlEntities(title),
            channelTitle = decodeHtmlEntities(channel),
            thumbnailUrl = itemSnippet.thumbnails?.bestUrl().orEmpty(),
            publishedDate = itemSnippet.publishedAt.orEmpty().take(10),
            viewCount = statistics?.viewCount?.toLongOrNull()
        )
    }
}

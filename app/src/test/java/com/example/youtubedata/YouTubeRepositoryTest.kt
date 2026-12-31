package com.example.youtubedata

import com.example.youtubedata.data.model.ResourceId
import com.example.youtubedata.data.model.SearchItem
import com.example.youtubedata.data.model.SearchResponse
import com.example.youtubedata.data.model.Thumbnail
import com.example.youtubedata.data.model.Thumbnails
import com.example.youtubedata.data.model.VideoItem
import com.example.youtubedata.data.model.VideoSnippet
import com.example.youtubedata.data.model.VideoStatistics
import com.example.youtubedata.data.model.VideoSummary
import com.example.youtubedata.data.model.VideosResponse
import com.example.youtubedata.data.model.decodeHtmlEntities
import com.example.youtubedata.data.remote.YouTubeApiService
import com.example.youtubedata.data.repository.YouTubeRepositoryImpl
import com.example.youtubedata.ui.VideoAdapter
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class YouTubeRepositoryTest {

    private class FakeYouTubeApiService(
        private val searchResult: SearchResponse = SearchResponse(),
        private val popularResult: VideosResponse = VideosResponse(),
        private val shouldFail: Boolean = false
    ) : YouTubeApiService {
        var searchCalls = 0
        var lastQuery: String? = null
        var lastMaxResults: Int? = null
        var lastApiKey: String? = null

        override suspend fun searchVideos(
            part: String,
            type: String,
            query: String,
            maxResults: Int,
            apiKey: String
        ): SearchResponse {
            searchCalls++
            lastQuery = query
            lastMaxResults = maxResults
            lastApiKey = apiKey
            if (shouldFail) throw RuntimeException("Network error")
            return searchResult
        }

        override suspend fun getPopularVideos(
            part: String,
            chart: String,
            regionCode: String,
            maxResults: Int,
            apiKey: String
        ): VideosResponse {
            lastMaxResults = maxResults
            lastApiKey = apiKey
            if (shouldFail) throw RuntimeException("Network error")
            return popularResult
        }
    }

    @Test
    fun searchVideos_missingApiKey_failsWithoutNetworkCall() = runBlocking {
        val fake = FakeYouTubeApiService()
        val repo = YouTubeRepositoryImpl(service = fake, apiKeyProvider = { "" })

        assertFalse(repo.isApiKeyConfigured())
        val result = repo.searchVideos("kotlin")

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message.orEmpty().contains("YOUTUBE_API_KEY"))
        assertEquals(0, fake.searchCalls)
    }

    @Test
    fun searchVideos_blankQuery_failsWithoutNetworkCall() = runBlocking {
        val fake = FakeYouTubeApiService()
        val repo = YouTubeRepositoryImpl(service = fake, apiKeyProvider = { "test-key" })

        val result = repo.searchVideos("   ")

        assertTrue(result.isFailure)
        assertEquals(0, fake.searchCalls)
    }

    @Test
    fun searchVideos_mapsValidItemsAndFiltersIncompleteOnes() = runBlocking {
        val fake = FakeYouTubeApiService(
            searchResult = SearchResponse(
                items = listOf(
                    SearchItem(
                        id = ResourceId(videoId = "abc123"),
                        snippet = VideoSnippet(
                            title = "Kotlin Coroutines",
                            channelTitle = "Dev Channel",
                            publishedAt = "2024-02-18T10:00:00Z",
                            thumbnails = Thumbnails(
                                default = Thumbnail("https://example.com/default.jpg"),
                                medium = Thumbnail("https://example.com/medium.jpg")
                            )
                        )
                    ),
                    SearchItem(
                        id = ResourceId(videoId = ""),
                        snippet = VideoSnippet(title = "Should be skipped")
                    ),
                    SearchItem(
                        id = ResourceId(videoId = "def456"),
                        snippet = VideoSnippet(title = "   ")
                    )
                )
            )
        )
        val repo = YouTubeRepositoryImpl(service = fake, apiKeyProvider = { "test-key" })

        val result = repo.searchVideos("  kotlin  ", maxResults = 100)

        assertTrue(result.isSuccess)
        val videos = result.getOrThrow()
        assertEquals(1, videos.size)
        assertEquals("abc123", videos[0].id)
        assertEquals("Kotlin Coroutines", videos[0].title)
        assertEquals("https://example.com/medium.jpg", videos[0].thumbnailUrl)
        assertEquals("2024-02-18", videos[0].publishedDate)
        assertEquals("kotlin", fake.lastQuery)
        assertEquals(50, fake.lastMaxResults)
        assertEquals("test-key", fake.lastApiKey)
    }

    @Test
    fun getPopularVideos_parsesViewCountAndPropagatesErrors() = runBlocking {
        val fake = FakeYouTubeApiService(
            popularResult = VideosResponse(
                items = listOf(
                    VideoItem(
                        id = "vid1",
                        snippet = VideoSnippet(
                            title = "Trending Clip",
                            channelTitle = "",
                            publishedAt = "2025-01-01T00:00:00Z",
                            thumbnails = Thumbnails(high = Thumbnail("https://example.com/high.jpg"))
                        ),
                        statistics = VideoStatistics(viewCount = "12345")
                    )
                )
            )
        )
        val repo = YouTubeRepositoryImpl(service = fake, apiKeyProvider = { "test-key" })

        val ok = repo.getPopularVideos()
        assertTrue(ok.isSuccess)
        assertEquals(12345L, ok.getOrThrow()[0].viewCount)
        assertEquals("Unknown channel", ok.getOrThrow()[0].channelTitle)

        val failingRepo = YouTubeRepositoryImpl(
            service = FakeYouTubeApiService(shouldFail = true),
            apiKeyProvider = { "test-key" }
        )
        val err = failingRepo.getPopularVideos()
        assertTrue(err.isFailure)
        assertEquals("Network error", err.exceptionOrNull()?.message)
    }

    @Test
    fun decodeHtmlEntities_andWatchUrl_andCompactCount_behaveProperly() {
        assertEquals(
            "Tom & Jerry's \"Best\" <Clips>",
            decodeHtmlEntities("Tom &amp; Jerry&#39;s &quot;Best&quot; &lt;Clips&gt;")
        )
        val summary = VideoSummary("abc_123", "Test", "Channel", "", "2025-01-01", 1250L)
        assertEquals("https://www.youtube.com/watch?v=abc_123", summary.watchUrl())
        assertEquals("0", VideoAdapter.formatCompactCount(-10L))
        assertEquals("950", VideoAdapter.formatCompactCount(950L))
        assertEquals("1.2K", VideoAdapter.formatCompactCount(1_240L))
        assertEquals("2M", VideoAdapter.formatCompactCount(2_000_000L))
        assertEquals("3.4B", VideoAdapter.formatCompactCount(3_420_000_000L))
    }
}

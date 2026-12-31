package com.example.youtubedata.data.remote

import com.example.youtubedata.data.model.SearchResponse
import com.example.youtubedata.data.model.VideosResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface YouTubeApiService {

    @GET("youtube/v3/search")
    suspend fun searchVideos(
        @Query("part") part: String = "snippet",
        @Query("type") type: String = "video",
        @Query("q") query: String,
        @Query("maxResults") maxResults: Int = 15,
        @Query("key") apiKey: String
    ): SearchResponse

    @GET("youtube/v3/videos")
    suspend fun getPopularVideos(
        @Query("part") part: String = "snippet,statistics",
        @Query("chart") chart: String = "mostPopular",
        @Query("regionCode") regionCode: String = "US",
        @Query("maxResults") maxResults: Int = 15,
        @Query("key") apiKey: String
    ): VideosResponse
}

package com.example.youtubedata.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.youtubedata.data.model.VideoSummary
import com.example.youtubedata.data.repository.YouTubeRepository
import com.example.youtubedata.data.repository.YouTubeRepositoryImpl
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: YouTubeRepository = YouTubeRepositoryImpl()
) : ViewModel() {

    private val _videos = MutableLiveData<List<VideoSummary>>(emptyList())
    val videos: LiveData<List<VideoSummary>> = _videos

    private val _statusMessage = MutableLiveData(
        if (repository.isApiKeyConfigured()) {
            "Tap Refresh to load popular videos."
        } else {
            "YOUTUBE_API_KEY not configured. Add it to local.properties to load popular videos."
        }
    )
    val statusMessage: LiveData<String> = _statusMessage

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadPopularVideos(regionCode: String = "US") {
        viewModelScope.launch {
            _isLoading.value = true
            _statusMessage.value = "Loading popular videos..."
            repository.getPopularVideos(regionCode)
                .onSuccess { results ->
                    _videos.value = results
                    _statusMessage.value = if (results.isEmpty()) {
                        "No popular videos returned."
                    } else {
                        "Popular in $regionCode (${results.size})"
                    }
                }
                .onFailure { error ->
                    _videos.value = emptyList()
                    _statusMessage.value = error.message ?: "Unable to load popular videos."
                }
            _isLoading.value = false
        }
    }
}

package com.example.youtubedata.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.youtubedata.data.model.VideoSummary
import com.example.youtubedata.data.repository.YouTubeRepository
import com.example.youtubedata.data.repository.YouTubeRepositoryImpl
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: YouTubeRepository = YouTubeRepositoryImpl()
) : ViewModel() {

    private val _videos = MutableLiveData<List<VideoSummary>>(emptyList())
    val videos: LiveData<List<VideoSummary>> = _videos

    private val _statusMessage = MutableLiveData(
        if (repository.isApiKeyConfigured()) {
            "Search YouTube videos above."
        } else {
            "YOUTUBE_API_KEY not configured. Add it to local.properties to search YouTube."
        }
    )
    val statusMessage: LiveData<String> = _statusMessage

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun search(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _statusMessage.value = "Searching..."
            repository.searchVideos(query)
                .onSuccess { results ->
                    _videos.value = results
                    _statusMessage.value = if (results.isEmpty()) {
                        "No videos found."
                    } else {
                        "${results.size} result(s)"
                    }
                }
                .onFailure { error ->
                    _videos.value = emptyList()
                    _statusMessage.value = error.message ?: "Unable to search videos."
                }
            _isLoading.value = false
        }
    }
}

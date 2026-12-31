package com.example.youtubedata.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.youtubedata.data.model.VideoSummary
import com.example.youtubedata.data.repository.YouTubeRepository
import com.example.youtubedata.data.repository.YouTubeRepositoryImpl
import kotlinx.coroutines.launch

sealed class VideoFeedState {
    data object Idle : VideoFeedState()
    data object Loading : VideoFeedState()
    data class Success(val items: List<VideoSummary>, val summary: String) : VideoFeedState()
    data object Empty : VideoFeedState()
    data class Error(val message: String, val isMissingKey: Boolean = false) : VideoFeedState()
}

class HomeViewModel(
    private val repository: YouTubeRepository = YouTubeRepositoryImpl()
) : ViewModel() {

    private val _state = MutableLiveData<VideoFeedState>(
        if (repository.isApiKeyConfigured()) {
            VideoFeedState.Idle
        } else {
            VideoFeedState.Error(
                message = "Add YOUTUBE_API_KEY to local.properties and rebuild to search YouTube.",
                isMissingKey = true
            )
        }
    )
    val state: LiveData<VideoFeedState> = _state

    var lastQuery: String = ""
        private set

    fun search(query: String) {
        val trimmed = query.trim()
        lastQuery = trimmed
        if (trimmed.isEmpty()) {
            _state.value = VideoFeedState.Error("Enter a keyword to search YouTube.")
            return
        }
        viewModelScope.launch {
            _state.value = VideoFeedState.Loading
            repository.searchVideos(trimmed)
                .onSuccess { results ->
                    _state.value = if (results.isEmpty()) {
                        VideoFeedState.Empty
                    } else {
                        val label = if (results.size == 1) "1 result" else "${results.size} results"
                        VideoFeedState.Success(results, "$label for \"$trimmed\"")
                    }
                }
                .onFailure { error ->
                    val message = error.message ?: "Unable to search videos."
                    _state.value = VideoFeedState.Error(
                        message = message,
                        isMissingKey = !repository.isApiKeyConfigured()
                    )
                }
        }
    }

    fun retry() {
        if (lastQuery.isNotBlank()) {
            search(lastQuery)
        } else if (!repository.isApiKeyConfigured()) {
            _state.value = VideoFeedState.Error(
                message = "Add YOUTUBE_API_KEY to local.properties and rebuild to search YouTube.",
                isMissingKey = true
            )
        } else {
            _state.value = VideoFeedState.Idle
        }
    }
}

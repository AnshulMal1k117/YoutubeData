package com.example.youtubedata.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.youtubedata.data.repository.YouTubeRepository
import com.example.youtubedata.data.repository.YouTubeRepositoryImpl
import com.example.youtubedata.ui.home.VideoFeedState
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: YouTubeRepository = YouTubeRepositoryImpl()
) : ViewModel() {

    private val _state = MutableLiveData<VideoFeedState>(
        if (repository.isApiKeyConfigured()) {
            VideoFeedState.Idle
        } else {
            VideoFeedState.Error(
                message = "Add YOUTUBE_API_KEY to local.properties and rebuild to load trending videos.",
                isMissingKey = true
            )
        }
    )
    val state: LiveData<VideoFeedState> = _state

    var currentRegion: String = "US"
        private set

    private var hasAutoLoaded = false

    fun autoLoadIfNeeded() {
        if (!hasAutoLoaded && repository.isApiKeyConfigured()) {
            hasAutoLoaded = true
            loadPopularVideos(currentRegion)
        }
    }

    fun loadPopularVideos(regionCode: String = currentRegion) {
        currentRegion = regionCode
        viewModelScope.launch {
            _state.value = VideoFeedState.Loading
            repository.getPopularVideos(regionCode)
                .onSuccess { results ->
                    _state.value = if (results.isEmpty()) {
                        VideoFeedState.Empty
                    } else {
                        VideoFeedState.Success(results, "Trending in $regionCode · ${results.size} videos")
                    }
                }
                .onFailure { error ->
                    val message = error.message ?: "Unable to load trending videos."
                    _state.value = VideoFeedState.Error(
                        message = message,
                        isMissingKey = !repository.isApiKeyConfigured()
                    )
                }
        }
    }
}

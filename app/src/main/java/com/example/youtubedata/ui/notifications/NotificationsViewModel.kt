package com.example.youtubedata.ui.notifications

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.youtubedata.BuildConfig

class NotificationsViewModel : ViewModel() {

    private val _text = MutableLiveData<String>().apply {
        value = if (BuildConfig.YOUTUBE_API_KEY.isNotBlank()) {
            "YouTube Data API v3 key is configured."
        } else {
            "YouTube Data API v3 key is not configured.\n\nAdd YOUTUBE_API_KEY=your_key to local.properties (see local.properties.example) and rebuild."
        }
    }
    val text: LiveData<String> = _text
}

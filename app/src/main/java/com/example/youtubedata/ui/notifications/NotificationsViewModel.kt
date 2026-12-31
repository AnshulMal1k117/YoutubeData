package com.example.youtubedata.ui.notifications

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.youtubedata.BuildConfig

class NotificationsViewModel : ViewModel() {

    private val _isKeyConfigured = MutableLiveData(BuildConfig.YOUTUBE_API_KEY.isNotBlank())
    val isKeyConfigured: LiveData<Boolean> = _isKeyConfigured
}

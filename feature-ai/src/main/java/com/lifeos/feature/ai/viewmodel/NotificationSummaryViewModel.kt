package com.lifeos.feature.ai.viewmodel

import android.app.Application
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.domain.model.NotificationRecord
import com.lifeos.domain.repository.NotificationRepository
import com.lifeos.feature.ai.notification.NotificationSummarizer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationSummaryViewModel @Inject constructor(
    application: Application,
    private val notificationRepository: NotificationRepository,
    private val summarizer: NotificationSummarizer
) : AndroidViewModel(application) {

    private val _notifications = MutableStateFlow<List<NotificationRecord>>(emptyList())
    val notifications: StateFlow<List<NotificationRecord>> = _notifications

    private val _summary = MutableStateFlow("")
    val summary: StateFlow<String> = _summary

    private val _isSummarizing = MutableStateFlow(false)
    val isSummarizing: StateFlow<Boolean> = _isSummarizing

    private val _isListenerEnabled = MutableStateFlow(false)
    val isListenerEnabled: StateFlow<Boolean> = _isListenerEnabled

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        viewModelScope.launch {
            refreshNotifications()
            refreshListenerState()
        }
    }

    private suspend fun refreshNotifications() {
        val records = notificationRepository.getAll().getOrNull() ?: emptyList()
        _notifications.value = records
    }

    fun refreshListenerState() {
        val context = getApplication<Application>()
        val flat = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        )
        _isListenerEnabled.value = flat != null && flat.contains(context.packageName)
    }

    fun summarizeAll() {
        viewModelScope.launch {
            val current = _notifications.value
            val result = summarizer.summarize(current)
            _summary.value = result
            _error.value = summarizer.error.value
            refreshNotifications()
        }
    }

    fun clearSummary() {
        _summary.value = ""
        _error.value = null
        summarizer.clearSummary()
    }

    fun clearAll() {
        viewModelScope.launch {
            notificationRepository.deleteAll()
            _notifications.value = emptyList()
            _summary.value = ""
        }
    }

    fun markRead(id: String) {
        viewModelScope.launch {
            notificationRepository.markRead(id)
            refreshNotifications()
        }
    }

    fun dismiss(id: String) {
        viewModelScope.launch {
            notificationRepository.deleteById(id)
            refreshNotifications()
        }
    }
}
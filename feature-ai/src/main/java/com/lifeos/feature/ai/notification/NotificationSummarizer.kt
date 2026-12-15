package com.lifeos.feature.ai.notification

import com.lifeos.common.Result
import com.lifeos.domain.model.NotificationRecord
import com.lifeos.domain.repository.NotificationRepository
import com.lifeos.feature.ai.rag.RagEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Singleton summarizer that collects unread notifications and asks the LifeOS AI
 * ([RagEngine.sendMessage]) to condense them into a concise digest.
 */
@Singleton
class NotificationSummarizer @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val ragEngine: RagEngine
) {
    private val _summary = MutableStateFlow("")
    val summary: StateFlow<String> = _summary

    private val _isSummarizing = MutableStateFlow(false)
    val isSummarizing: StateFlow<Boolean> = _isSummarizing

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    /**
     * Reads recent notifications from Room, builds a compact prompt and
     * delegates the actual summarization to [RagEngine.sendMessage].
     */
    suspend fun summarize(notifications: List<NotificationRecord>? = null, limit: Int = 20): String {
        val records = notifications
            ?: notificationRepository.getUnread().getOrNull()?.takeIf { it.isNotEmpty() }
            ?: notificationRepository.getAll().getOrNull()?.take(limit)
            ?: emptyList()

        if (records.isEmpty()) {
            _error.value = null
            _summary.value = "No notifications to summarize yet."
            return _summary.value
        }

        _isSummarizing.value = true
        _error.value = null
        try {
            val lines = records.take(limit).joinToString(separator = "\n") { record ->
                "- ${record.appName} — ${record.title}: ${record.text}"
            }
            val prompt = buildString {
                appendLine("Summarize the following notifications from my phone into a short, scannable digest.")
                appendLine("Group by app, highlight anything that needs action, and skip fluff.")
                appendLine()
                append(lines)
            }

            val result: Result<com.lifeos.domain.model.AIResponse> = ragEngine.sendMessage(prompt)
            val summaryText = when (result) {
                is Result.Success -> result.value.content
                is Result.Failure -> {
                    _error.value = result.exception.message ?: "Summarization failed"
                    "Sorry, I couldn't summarize your notifications right now."
                }
                else -> "Sorry, I couldn't summarize your notifications right now."
            }
            _summary.value = summaryText

            records.forEach { record ->
                if (!record.isRead) notificationRepository.markRead(record.id)
            }
        } finally {
            _isSummarizing.value = false
        }
        return _summary.value
    }

    fun clearSummary() {
        _summary.value = ""
    }
}

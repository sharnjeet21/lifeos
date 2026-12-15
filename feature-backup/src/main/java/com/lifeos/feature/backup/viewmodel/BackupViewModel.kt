package com.lifeos.feature.backup.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.feature.backup.engine.BackupEngine
import com.lifeos.domain.model.BackupConfig
import com.lifeos.domain.model.BackupRecord
import com.lifeos.domain.model.RestoreRecord
import com.lifeos.domain.model.BackupType
import com.lifeos.domain.model.RestoreType
import com.lifeos.domain.model.ScheduleType
import com.lifeos.domain.model.StorageType
import com.lifeos.domain.model.EncryptionAlgorithm
import com.lifeos.domain.model.KeyDerivation
import com.lifeos.domain.model.CloudProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BackupViewModel @Inject constructor(
    application: Application,
    private val engine: BackupEngine
) : ViewModel() {

    private val _selectedConfigId = MutableStateFlow<String?>(null)
    val selectedConfigId = _selectedConfigId.asStateFlow()

    val configs = engine.configs
    val records = engine.records
    val syncStatus = engine.syncStatus
    val currentOperation = engine.currentOperation

    sealed interface UiEvent {
        data class CreateConfig(val config: BackupConfig) : UiEvent
        data class UpdateConfig(val config: BackupConfig) : UiEvent
        data class DeleteConfig(val configId: String) : UiEvent
        data class SelectConfig(val configId: String?) : UiEvent
        data class RunBackup(val configId: String, val type: BackupType) : UiEvent
        data class RestoreBackup(val backupId: String, val type: RestoreType) : UiEvent
        data class VerifyBackup(val backupId: String) : UiEvent
        data class SyncToCloud(val configId: String) : UiEvent
        object Refresh : UiEvent
    }

    fun onEvent(event: UiEvent) {
        when (event) {
            is UiEvent.CreateConfig -> {
                viewModelScope.launch {
                    engine.createConfig(event.config)
                }
            }
            is UiEvent.UpdateConfig -> {
                viewModelScope.launch {
                    engine.updateConfig(event.config)
                }
            }
            is UiEvent.DeleteConfig -> {
                viewModelScope.launch {
                    engine.deleteConfig(event.configId)
                }
            }
            is UiEvent.SelectConfig -> {
                _selectedConfigId.value = event.configId
            }
            is UiEvent.RunBackup -> {
                viewModelScope.launch {
                    engine.runBackup(event.configId, event.type)
                }
            }
            is UiEvent.RestoreBackup -> {
                viewModelScope.launch {
                    engine.restoreBackup(event.backupId, event.type)
                }
            }
            is UiEvent.VerifyBackup -> {
                viewModelScope.launch {
                    // Would call verify
                }
            }
            is UiEvent.SyncToCloud -> {
                viewModelScope.launch {
                    engine.syncToCloud(event.configId)
                }
            }
            is UiEvent.Refresh -> {
                // Trigger reload
            }
        }
    }

    fun getSelectedConfig(): BackupConfig? {
        val selectedId = _selectedConfigId.value
        return selectedId?.let { id -> engine.configs.value.find { config -> config.id == id } }
    }

    fun getRecordsForSelectedConfig(): List<BackupRecord> {
        val selectedId = _selectedConfigId.value
        return selectedId?.let { id ->
            engine.records.value.filter { record -> record.configId == id }
        } ?: emptyList()
    }
}
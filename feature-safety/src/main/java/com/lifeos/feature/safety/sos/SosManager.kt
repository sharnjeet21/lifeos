package com.lifeos.feature.safety.sos

import android.app.Application
import android.content.Context
import android.media.AudioManager
import android.media.MediaRecorder
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Vibrator
import android.telephony.SmsManager
import android.telephony.TelephonyManager
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.domain.model.EmergencyInfo
import com.lifeos.domain.model.SafetyContact
import com.lifeos.domain.model.SafetyEvent
import com.lifeos.domain.model.SOSConfiguration
import com.lifeos.domain.model.SOSTriggerMethod
import com.lifeos.domain.model.SafetyEventType
import com.lifeos.domain.repository.SafetyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import java.io.File
import java.time.Instant

@Singleton
class SosManager @Inject constructor(
    private val application: Application,
    private val safetyRepository: SafetyRepository,
    private val scope: CoroutineScope
) {
    // SOS State
    private val _sosState = MutableStateFlow<SosState>(SosState.IDLE)
    val sosState: StateFlow<SosState> = _sosState
    
    private val _countdownSeconds = MutableStateFlow(0)
    val countdownSeconds: StateFlow<Int> = _countdownSeconds
    
    private var config: SOSConfiguration = SOSConfiguration(
        triggerMethod = SOSTriggerMethod.AUTOMATIC_FALL,
        countdownSeconds = 5,
        autoCallEmergency = false,
        emergencyNumber = "112",
        sendLocationToContacts = true,
        sendAudioRecording = false,
        recordingDurationSeconds = 30,
        fakeCallEnabled = true,
        fakeCallDelaySeconds = 3,
        silentMode = false,
        requiredUnlock = false
    )
    private var emergencyInfo: EmergencyInfo = EmergencyInfo(
        bloodType = null,
        allergies = emptyList(),
        medications = emptyList(),
        conditions = emptyList(),
        emergencyContacts = emptyList(),
        doctorName = null,
        doctorPhone = null,
        insuranceProvider = null,
        insurancePolicyNumber = null,
        organDonor = false
    )
    private var safetyContacts: List<SafetyContact> = emptyList()
    
    // Countdown job
    private var countdownJob: kotlinx.coroutines.Job? = null
    private var mediaRecorder: MediaRecorder? = null
    private var recordingFile: File? = null
    private var toneGenerator: ToneGenerator? = null
    
    sealed interface SosState {
        object IDLE : SosState
        data class COUNTDOWN(val secondsRemaining: Int) : SosState
        object ACTIVE : SosState
        object CANCELLED : SosState
        object COMPLETED : SosState
        data class ERROR(val message: String) : SosState
    }
    
    suspend fun initialize(): Result<Unit> = withIO {
        val configResult = safetyRepository.getSOSConfiguration()
        config = configResult.getOrElse { config }

        val contactsResult = safetyRepository.getEmergencyContacts()
        safetyContacts = contactsResult.getOrElse { emptyList() }

        // Initialize ToneGenerator for alarm sound
        toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, ToneGenerator.MAX_VOLUME)

        Result.success(Unit)
    }
    
    suspend fun triggerSos(
        triggerMethod: SOSTriggerMethod,
        locationLatitude: Double? = null,
        locationLongitude: Double? = null,
        message: String? = null
    ): Result<Unit> = withIO {
        _sosState.value = SosState.COUNTDOWN(config.countdownSeconds)
        _countdownSeconds.value = config.countdownSeconds
        
        // Start countdown
        countdownJob?.cancel()
        countdownJob = scope.launch {
            for (i in config.countdownSeconds downTo 1) {
                _countdownSeconds.value = i
                _sosState.value = SosState.COUNTDOWN(i)
                delay(1000)
            }
            
            // Execute SOS
            executeSos(triggerMethod, locationLatitude, locationLongitude, message)
        }
        
        Result.success(Unit)
    }
    
    fun cancelSos() {
        countdownJob?.cancel()
        countdownJob = null
        _sosState.value = SosState.CANCELLED
        _countdownSeconds.value = 0
    }
    
    private fun executeSos(
        triggerMethod: SOSTriggerMethod,
        locationLatitude: Double?,
        locationLongitude: Double?,
        message: String?
    ) {
        _sosState.value = SosState.ACTIVE
        
        scope.launch(Dispatchers.IO) {
            try {
                // Create safety event
                val safetyEvent = SafetyEvent(
                    type = SafetyEventType.SOS_TRIGGERED,
                    timestamp = Instant.now(),
                    locationLatitude = locationLatitude,
                    locationLongitude = locationLongitude,
                    message = message ?: "SOS triggered via $triggerMethod",
                    contactsNotified = safetyContacts.map { it.phoneNumber },
                    emergencyServicesCalled = config.autoCallEmergency
                )
                
                val eventResult = safetyRepository.insertSafetyEvent(safetyEvent)
                eventResult.onFailure { e ->
                    // Log error
                }
                
                // Send SMS to emergency contacts
                if (config.sendLocationToContacts && safetyContacts.isNotEmpty()) {
                    sendEmergencySms(locationLatitude, locationLongitude, message)
                }
                
                // Call emergency services if configured
                if (config.autoCallEmergency) {
                    callEmergencyServices()
                }
                
                // Start audio recording if configured
                if (config.sendAudioRecording) {
                    startAudioRecording()
                }
                
                // Trigger fake call if enabled
                if (config.fakeCallEnabled) {
                    triggerFakeCall()
                }

                // Play alarm sound on SOS completion (unless silent mode)
                if (!config.silentMode) {
                    playAlarmSound()
                }

                _sosState.value = SosState.COMPLETED
                
            } catch (e: Exception) {
                _sosState.value = SosState.ERROR(e.message ?: "SOS failed")
            }
        }
    }
    
    private fun sendEmergencySms(lat: Double?, lon: Double?, message: String?) {
        val smsManager = SmsManager.getDefault()
        val locationText = if (lat != null && lon != null) {
            "https://maps.google.com/?q=$lat,$lon"
        } else {
            "Location unavailable"
        }
        
        val fullMessage = """
            EMERGENCY ALERT from LifeOS
            ${message ?: "SOS triggered"}
            Location: $locationText
            Time: ${java.time.Instant.now()}
        """.trimIndent()
        
        for (contact in safetyContacts) {
            try {
                smsManager.sendTextMessage(contact.phoneNumber, null, fullMessage, null, null)
            } catch (e: Exception) {
                // Log error
            }
        }
    }
    
    private fun callEmergencyServices() {
        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_CALL).apply {
                data = android.net.Uri.parse("tel:${config.emergencyNumber}")
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            application.startActivity(intent)
        } catch (e: Exception) {
            // Log error
        }
    }
    
    private fun startAudioRecording() {
        try {
            recordingFile = File(application.cacheDir, "sos_recording_${System.currentTimeMillis()}.3gp")
            mediaRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                setOutputFile(recordingFile!!.absolutePath)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                prepare()
                start()
            }
        } catch (e: Exception) {
            // Log error
        }
    }
    
    private fun stopAudioRecording(): String? {
        return try {
            mediaRecorder?.stop()
            mediaRecorder?.release()
            mediaRecorder = null
            recordingFile?.absolutePath
        } catch (e: Exception) {
            null
        } finally {
            mediaRecorder?.release()
            mediaRecorder = null
        }
    }
    
    private fun triggerFakeCall() {
        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                data = android.net.Uri.parse("tel:+15551234567") // Fake number
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            application.startActivity(intent)
        } catch (e: Exception) {
            // Log error
        }
    }

    private fun playAlarmSound() {
        // Use ToneGenerator for a looping alarm sound on STREAM_ALARM
        if (toneGenerator != null) {
            // Play a repeating pattern: 3 beeps, pause, repeat
            scope.launch(Dispatchers.IO) {
                repeat(10) { // Play for ~10 seconds
                    if (toneGenerator != null) {
                        toneGenerator!!.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 500)
                        delay(500)
                        toneGenerator!!.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 500)
                        delay(500)
                        toneGenerator!!.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 500)
                        delay(1500)
                    }
                }
            }
        }
    }

    suspend fun updateConfig(newConfig: SOSConfiguration): Result<Unit> = withIO {
        config = newConfig
        safetyRepository.insertSOSConfiguration(newConfig)
    }
    
    suspend fun updateEmergencyInfo(newInfo: EmergencyInfo): Result<Unit> = withIO {
        emergencyInfo = newInfo
        // Note: insertEmergencyInfo method needs to be added to SafetyRepository
        Result.success(Unit)
    }
    
    fun getCurrentConfig(): SOSConfiguration = config
    fun getEmergencyInfo(): EmergencyInfo = emergencyInfo
    fun getSafetyContacts(): List<SafetyContact> = safetyContacts
}

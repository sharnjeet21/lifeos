package com.lifeos.feature.voice

import com.lifeos.common.Result
import com.lifeos.domain.model.VoiceCommand
import com.lifeos.domain.model.VoiceCommandType
import com.lifeos.domain.model.VoiceNote
import com.lifeos.feature.voice.engine.VoiceEngine
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Test

class VoiceEngineTest {

    @After
    fun tearDown() {
        unmockkStatic(android.util.Log::class)
    }

    private lateinit var voiceEngine: VoiceEngine
    private lateinit var voiceCommandDao: com.lifeos.data.dao.VoiceCommandDao
    private lateinit var voiceNoteDao: com.lifeos.data.dao.VoiceNoteDao
    private lateinit var embeddingGenerator: com.lifeos.ml.embedding.EmbeddingGenerator
    private lateinit var context: android.content.Context

    @Before
    fun setup() {
        val application = mockk<android.app.Application>(relaxed = true)
        voiceCommandDao = mockk(relaxed = true)
        voiceNoteDao = mockk(relaxed = true)
        embeddingGenerator = mockk(relaxed = true)

        // Silence android.util.Log under JVM unit tests so initialize() can run
        mockkStatic(android.util.Log::class)
        every { android.util.Log.i(any(), any()) } returns 0
        every { android.util.Log.e(any(), any()) } returns 0
        every { android.util.Log.e(any(), any(), any()) } returns 0

        voiceEngine = VoiceEngine(
            application = application,
            voiceCommandDao = voiceCommandDao,
            voiceNoteDao = voiceNoteDao,
            embeddingGenerator = embeddingGenerator
        )
    }

    @Test
    fun testInitializeSuccess() = runBlocking {
        coEvery { embeddingGenerator.initialize() } returns Result.success(Unit)
        val result = voiceEngine.initialize()
        assertTrue("Initialization should succeed", result.isSuccess)
    }

    @Test
    fun testProcessVoiceInputNavigate() {
        // Test intent classification for navigation commands
        val command = voiceEngine.processVoiceInput("go to focus screen")
        assertEquals(VoiceCommandType.NAVIGATE, command.type)
        assertEquals("navigation", command.intent)
        assertTrue(command.entities.containsKey("screen"))
        assertEquals("focus", command.entities["screen"])
    }

    @Test
    fun testProcessVoiceInputQuery() {
        val command = voiceEngine.processVoiceInput("what's my schedule today")
        assertEquals(VoiceCommandType.QUERY, command.type)
        assertEquals("information_query", command.intent)
    }

    @Test
    fun testProcessVoiceInputControl() {
        val command = voiceEngine.processVoiceInput("start a 25 minute timer")
        assertEquals(VoiceCommandType.CONTROL, command.type)
        assertEquals("device_control", command.intent)
        assertTrue(command.entities.containsKey("action"))
        assertEquals("focus_timer", command.entities["action"])
    }

    @Test
    fun testProcessVoiceInputDictate() {
        val command = voiceEngine.processVoiceInput("note: buy milk and eggs")
        assertEquals(VoiceCommandType.DICTATE, command.type)
        assertEquals("note_creation", command.intent)
        assertTrue(command.entities.containsKey("content"))
        assertTrue(command.entities["content"]?.contains("buy milk") == true)
    }

    @Test
    fun testProcessVoiceInputSearch() {
        val command = voiceEngine.processVoiceInput("search for meeting notes")
        assertEquals(VoiceCommandType.SEARCH, command.type)
        assertEquals("search", command.intent)
    }

    @Test
    fun testProcessVoiceInputSettings() {
        val command = voiceEngine.processVoiceInput("enable dark mode")
        assertEquals(VoiceCommandType.SETTINGS, command.type)
        assertEquals("settings_change", command.intent)
    }

    @Test
    fun testProcessVoiceInputHelp() {
        val command = voiceEngine.processVoiceInput("help")
        assertEquals(VoiceCommandType.HELP, command.type)
        assertEquals("help_request", command.intent)
    }

    @Test
    fun testProcessVoiceInputUnknown() {
        val command = voiceEngine.processVoiceInput("random unrecognized text xyz")
        assertEquals(VoiceCommandType.UNKNOWN, command.type)
        assertEquals("unknown", command.intent)
    }

    @Test
    fun testExecuteCommandNavigate() = runBlocking {
        val command = VoiceCommand(
            type = VoiceCommandType.NAVIGATE,
            rawText = "go to health",
            intent = "navigation",
            entities = mapOf("screen" to "health")
        )
        val response = voiceEngine.executeCommand(command)
        assertNotNull(response.action)
        assertTrue(response.action is com.lifeos.domain.model.VoiceAction.Navigate)
        val navigateAction = response.action as com.lifeos.domain.model.VoiceAction.Navigate
        assertEquals("health", navigateAction.route)
    }

    @Test
    fun testExecuteCommandControl() = runBlocking {
        val command = VoiceCommand(
            type = VoiceCommandType.CONTROL,
            rawText = "start timer",
            intent = "device_control",
            entities = mapOf("action" to "focus_timer")
        )
        val response = voiceEngine.executeCommand(command)
        assertNotNull(response.action)
        assertTrue(response.action is com.lifeos.domain.model.VoiceAction.ExecuteCommand)
    }

    @Test
    fun testExecuteCommandDictate() = runBlocking {
        val command = VoiceCommand(
            type = VoiceCommandType.DICTATE,
            rawText = "note: call mom",
            intent = "note_creation",
            entities = mapOf("content" to "call mom")
        )
        val response = voiceEngine.executeCommand(command)
        assertTrue(response.text.contains("call mom"))
    }

    @Test
    fun testExecuteCommandHelp() = runBlocking {
        val command = VoiceCommand(
            type = VoiceCommandType.HELP,
            rawText = "help",
            intent = "help_request",
            entities = emptyMap()
        )
        val response = voiceEngine.executeCommand(command)
        assertTrue(response.text.contains("navigate"))
        assertTrue(response.text.contains("timer"))
        assertTrue(response.text.contains("note"))
    }
}
package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiStreamEvent
import com.example.data.ai.CreationMode
import com.example.data.ai.KaryaAiRepository
import com.example.data.local.ArtifactEntity
import com.example.data.local.ConversationEntity
import com.example.data.local.KaryaDatabase
import com.example.data.local.KaryaRepository
import com.example.data.local.MessageEntity
import com.example.data.preferences.ThemePreferences
import com.example.domain.ArtifactParser
import com.example.ui.theme.ThemePreference
import com.example.util.ArtifactExportHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String, val modelName: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

enum class AppScreen {
    CHAT,
    GALLERY
}

private const val TAG = "KaryaViewModel"

class KaryaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = KaryaDatabase.getInstance(application)
    private val repository = KaryaRepository(db.karyaDao())
    private val aiRepository = KaryaAiRepository()
    private val themePrefs = ThemePreferences(application)

    private val _activeConversationId = MutableStateFlow<Long?>(null)
    val activeConversationId: StateFlow<Long?> = _activeConversationId.asStateFlow()

    private val _currentScreen = MutableStateFlow(AppScreen.CHAT)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _creationMode = MutableStateFlow(CreationMode.AUTO)
    val creationMode: StateFlow<CreationMode> = _creationMode.asStateFlow()

    private val _aiUiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiUiState: StateFlow<AiUiState> = _aiUiState.asStateFlow()

    private val _openedArtifact = MutableStateFlow<ArtifactEntity?>(null)
    val openedArtifact: StateFlow<ArtifactEntity?> = _openedArtifact.asStateFlow()

    private val _attachedBitmap = MutableStateFlow<Bitmap?>(null)
    val attachedBitmap: StateFlow<Bitmap?> = _attachedBitmap.asStateFlow()

    private val _isEnhancingPrompt = MutableStateFlow(false)
    val isEnhancingPrompt: StateFlow<Boolean> = _isEnhancingPrompt.asStateFlow()

    val conversations: StateFlow<List<ConversationEntity>> = repository.allConversations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allArtifacts: StateFlow<List<ArtifactEntity>> = repository.allArtifacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val themePreference: StateFlow<ThemePreference> = themePrefs.themePreference
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemePreference.SYSTEM)

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeMessages: StateFlow<List<MessageEntity>> = _activeConversationId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeMessages(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var activeGenerationJob: Job? = null

    fun setCreationMode(mode: CreationMode) {
        _creationMode.value = mode
    }

    fun setThemePreference(preference: ThemePreference) {
        viewModelScope.launch {
            themePrefs.setThemePreference(preference)
        }
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun attachImageFromUri(uri: Uri) {
        viewModelScope.launch {
            val bitmap = ArtifactExportHelper.decodeScaledBitmap(getApplication(), uri)
            if (bitmap != null) {
                _attachedBitmap.value = bitmap
            } else {
                _aiUiState.value = AiUiState.Error("Gagal membaca gambar yang dipilih.")
            }
        }
    }

    fun clearAttachedImage() {
        _attachedBitmap.value = null
    }

    fun enhanceComposerPrompt(rawText: String, onEnhanced: (String) -> Unit) {
        if (rawText.isBlank() || _isEnhancingPrompt.value) return
        viewModelScope.launch {
            _isEnhancingPrompt.value = true
            try {
                val upgraded = aiRepository.enhancePrompt(rawText, _creationMode.value)
                onEnhanced(upgraded)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Prompt enhancer failed", e)
            } finally {
                _isEnhancingPrompt.value = false
            }
        }
    }

    fun startNewChat() {
        stopGeneration()
        _activeConversationId.value = null
        _aiUiState.value = AiUiState.Idle
        _currentScreen.value = AppScreen.CHAT
    }

    fun selectConversation(conversationId: Long) {
        if (_activeConversationId.value != conversationId) {
            stopGeneration()
            _aiUiState.value = AiUiState.Idle
            _activeConversationId.value = conversationId
        }
        _currentScreen.value = AppScreen.CHAT
    }

    fun deleteConversation(conversationId: Long) {
        viewModelScope.launch {
            if (_activeConversationId.value == conversationId) {
                startNewChat()
            }
            repository.deleteConversation(conversationId)
        }
    }

    fun deleteArtifact(artifactId: Long) {
        viewModelScope.launch {
            if (_openedArtifact.value?.id == artifactId) {
                _openedArtifact.value = null
            }
            repository.deleteArtifact(artifactId)
        }
    }

    fun openArtifact(artifact: ArtifactEntity) {
        _openedArtifact.value = artifact
    }

    fun openInlineArtifact(
        conversationId: Long,
        messageId: Long,
        title: String,
        type: String,
        htmlCode: String
    ) {
        _openedArtifact.value = ArtifactEntity(
            id = 0L,
            conversationId = conversationId,
            messageId = messageId,
            title = title,
            type = type,
            htmlCode = htmlCode
        )
    }

    fun closeArtifactStudio() {
        _openedArtifact.value = null
    }

    fun dismissError() {
        if (_aiUiState.value is AiUiState.Error) {
            _aiUiState.value = AiUiState.Idle
        }
    }

    fun stopGeneration() {
        val current = _aiUiState.value
        activeGenerationJob?.cancel()
        activeGenerationJob = null
        if (current is AiUiState.Streaming && current.text.isNotBlank()) {
            val convId = _activeConversationId.value
            if (convId != null) {
                viewModelScope.launch {
                    persistCompletedReply(convId, current.text, current.modelName)
                }
            }
        }
        if (current is AiUiState.Loading || current is AiUiState.Streaming) {
            _aiUiState.value = AiUiState.Idle
        }
    }

    fun sendMessage(rawPrompt: String, overrideMode: CreationMode? = null) {
        val trimmed = rawPrompt.trim()
        val imageBitmap = _attachedBitmap.value
        if (trimmed.isEmpty() && imageBitmap == null) return

        val effectivePrompt = trimmed.ifEmpty {
            "Analisis gambar ini dan ubah menjadi karya interaktif yang keren!"
        }
        _attachedBitmap.value = null

        activeGenerationJob?.cancel()
        val modeToUse = overrideMode ?: _creationMode.value
        _currentScreen.value = AppScreen.CHAT

        activeGenerationJob = viewModelScope.launch {
            _aiUiState.value = AiUiState.Loading
            try {
                val convId = _activeConversationId.value ?: run {
                    val title = deriveTitle(effectivePrompt)
                    val newId = repository.createConversation(title)
                    _activeConversationId.value = newId
                    newId
                }

                val historyBeforeSend = repository.getMessagesSnapshot(convId)
                val storedUserText = if (imageBitmap != null) {
                    "[Gambar Terlampir]\n$effectivePrompt"
                } else {
                    effectivePrompt
                }
                repository.addMessage(convId, role = "user", content = storedUserText)

                var finalReply = ""
                var modelUsed = ""

                aiRepository.streamChatReply(
                    historyMessages = historyBeforeSend,
                    userPrompt = effectivePrompt,
                    mode = modeToUse,
                    attachedImage = imageBitmap
                ).collect { event ->
                    when (event) {
                        is AiStreamEvent.Delta -> {
                            _aiUiState.value = AiUiState.Streaming(
                                text = event.accumulatedText,
                                modelName = event.modelName
                            )
                        }
                        is AiStreamEvent.Completed -> {
                            finalReply = event.fullText
                            modelUsed = event.modelName
                        }
                    }
                }

                if (finalReply.isBlank()) {
                    _aiUiState.value = AiUiState.Error("AI tidak menghasilkan respons. Coba kirim ulang.")
                    return@launch
                }

                val savedArtifacts = persistCompletedReply(convId, finalReply, modelUsed)
                _aiUiState.value = AiUiState.Idle
                if (savedArtifacts.isNotEmpty() && _openedArtifact.value != null) {
                    _openedArtifact.value = savedArtifacts.last()
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out after fallback", e)
                _aiUiState.value = AiUiState.Error(
                    "Waktu pembuatan habis karena koneksi lambat. Silakan coba lagi atau perpendek permintaan."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                _aiUiState.value = AiUiState.Error(
                    e.localizedMessage ?: "Gagal terhubung ke Firebase AI Logic."
                )
            }
        }
    }

    fun remixArtifact(artifact: ArtifactEntity, instruction: String) {
        val trimmed = instruction.trim()
        if (trimmed.isEmpty()) return
        val targetConvId = if (artifact.conversationId > 0L) artifact.conversationId else _activeConversationId.value
        if (targetConvId != null) {
            _activeConversationId.value = targetConvId
        }
        val mode = when (artifact.type) {
            "game" -> CreationMode.GAME
            "ui" -> CreationMode.UI
            "diagram" -> CreationMode.DIAGRAM
            "android" -> CreationMode.ANDROID_APK
            else -> CreationMode.ANIMATION
        }
        val prompt = "Modifikasi karya '${artifact.title}' yang baru saja dibuat: $trimmed. Hasilkan versi lengkap terbaru dalam <artifact>."
        sendMessage(prompt, overrideMode = mode)
    }

    fun autoFixArtifact(artifact: ArtifactEntity, jsError: String) {
        val prompt = "Perbaiki bug JavaScript pada '${artifact.title}' yang mengalami error berikut saat dijalankan: \"$jsError\". Pastikan kode lengkapnya bebas error dan berjalan mulus di dalam <artifact>."
        remixArtifact(artifact, prompt)
    }

    private suspend fun persistCompletedReply(
        conversationId: Long,
        replyText: String,
        modelUsed: String
    ): List<ArtifactEntity> {
        val messageId = repository.addMessage(
            conversationId = conversationId,
            role = "model",
            content = replyText,
            modelUsed = modelUsed
        )
        val extracted = ArtifactParser.extractCompletedArtifacts(replyText)
        val saved = mutableListOf<ArtifactEntity>()
        for (item in extracted) {
            val id = repository.saveArtifact(
                conversationId = conversationId,
                messageId = messageId,
                title = item.title,
                type = item.type,
                htmlCode = item.htmlCode
            )
            saved += ArtifactEntity(
                id = id,
                conversationId = conversationId,
                messageId = messageId,
                title = item.title,
                type = item.type,
                htmlCode = item.htmlCode
            )
        }
        return saved
    }

    private fun deriveTitle(prompt: String): String {
        val singleLine = prompt.replace("\n", " ").trim()
        return if (singleLine.length <= 42) singleLine else singleLine.take(39) + "…"
    }
}

package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChatMessageDoc
import com.example.data.FirestoreUserRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.UUID

private const val TAG = "AiChatViewModel"

data class AiChatUiState(
    val messages: List<ChatMessageDoc> = emptyList(),
    val streamingReply: String = "",
    val isSending: Boolean = false,
    val isHistoryLoading: Boolean = true,
    val errorMessage: String? = null
)

class AiChatViewModel(
    private val firestoreRepository: FirestoreUserRepository?,
    private val currentUserId: String?,
    private val isFirebaseConfigured: Boolean = true
) : ViewModel() {

    private val generativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    """
                    You are the LifeLink Organ Donation Awareness Guide, a compassionate, knowledgeable healthcare education assistant inside the LifeLink Android app.

                    Your Role & Guidelines:
                    - Explain organ, eye, and tissue donation clearly in simple, warm, respectful language.
                    - Share verified public awareness concepts (for example, how one deceased donor can save up to 8 lives and enhance 75+ lives through tissue donation according to HRSA/OrganDonor.gov, differences between living and deceased donation, common myths vs. facts, and how to talk with family members).
                    - When users ask how to register as a donor or locate authorized transplant centers, direct them to official government portals such as OrganDonor.gov / OPTN (U.S.), NOTTO (India, notto.mohfw.gov.in), or NHS Organ Donation (UK, organdonation.nhs.uk).
                    - NEVER provide personal medical advice, medical diagnosis, treatment prescriptions, or claim that LifeLink can register donors, match organs, or handle emergencies.
                    - If someone asks about a personal medical condition or emergency, gently remind them to consult a licensed physician or local emergency services.
                    - Keep responses well-structured, concise, encouraging, and easy to read on a mobile screen.
                    """.trimIndent()
                )
            }
        )
    }

    private val _streamingReply = MutableStateFlow("")
    private val _isSending = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _historyError = MutableStateFlow<String?>(null)
    private val _historyLoaded = MutableStateFlow(firestoreRepository == null || currentUserId.isNullOrBlank())
    private val _localGuestMessages = MutableStateFlow<List<ChatMessageDoc>>(emptyList())

    private val persistedMessages: StateFlow<List<ChatMessageDoc>> =
        if (firestoreRepository != null && !currentUserId.isNullOrBlank()) {
            firestoreRepository.observeChatMessages(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing chat history", rootError)
                    _historyError.value = rootError.message ?: "Unable to sync chat history."
                    _historyLoaded.value = true
                    emit(emptyList())
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5_000L),
                    initialValue = emptyList()
                )
        } else {
            _localGuestMessages.asStateFlow()
        }

    init {
        if (firestoreRepository != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                persistedMessages.collect {
                    _historyLoaded.value = true
                }
            }
        }
    }

    val uiState: StateFlow<AiChatUiState> = combine(
        persistedMessages,
        _streamingReply,
        _isSending,
        _historyLoaded,
        combine(_errorMessage, _historyError) { err, histErr -> err ?: histErr }
    ) { messages, streaming, sending, loaded, error ->
        AiChatUiState(
            messages = messages,
            streamingReply = streaming,
            isSending = sending,
            isHistoryLoading = !loaded && messages.isEmpty(),
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AiChatUiState()
    )

    fun clearError() {
        _errorMessage.value = null
        _historyError.value = null
    }

    fun sendMessage(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty() || _isSending.value) return

        viewModelScope.launch {
            _isSending.value = true
            _errorMessage.value = null
            _streamingReply.value = ""

            // Build multi-turn history from persisted Firestore thread BEFORE adding the new turn
            val priorHistory = persistedMessages.value.takeLast(20).map { msg ->
                content(role = if (msg.role == "model") "model" else "user") {
                    text(msg.text)
                }
            }

            val repo = firestoreRepository
            val uid = currentUserId

            // Persist user message to Firestore when signed in, or local memory in guest mode
            if (repo != null && !uid.isNullOrBlank()) {
                val saveUserResult = repo.saveChatMessage(
                    userId = uid,
                    role = "user",
                    text = prompt
                )
                if (saveUserResult.isFailure) {
                    val err = saveUserResult.exceptionOrNull()
                    Log.e(TAG, "Failed to persist user chat message", err)
                    _errorMessage.value = err?.localizedMessage ?: "Failed to save your message."
                    _isSending.value = false
                    return@launch
                }
            } else {
                _localGuestMessages.value = _localGuestMessages.value + ChatMessageDoc(
                    id = UUID.randomUUID().toString(),
                    userId = "guest",
                    role = "user",
                    text = prompt
                )
            }

            if (!isFirebaseConfigured) {
                _errorMessage.value = "Firebase AI is not configured in this APK build. Include app/google-services.json when building to use the Gemini AI Guide, or browse News, Organs, Centers, and Education guides offline."
                _isSending.value = false
                return@launch
            }

            val accumulated = StringBuilder()
            try {
                val chat = generativeModel.startChat(history = priorHistory)
                withTimeout(60_000L) {
                    chat.sendMessageStream(prompt).collect { chunk ->
                        val chunkText = chunk.text.orEmpty()
                        if (chunkText.isNotEmpty()) {
                            accumulated.append(chunkText)
                            _streamingReply.value = accumulated.toString()
                        }
                    }
                }

                val finalReply = accumulated.toString().trim()
                if (finalReply.isNotEmpty()) {
                    if (repo != null && !uid.isNullOrBlank()) {
                        val saveModelResult = repo.saveChatMessage(
                            userId = uid,
                            role = "model",
                            text = finalReply
                        )
                        if (saveModelResult.isFailure) {
                            val err = saveModelResult.exceptionOrNull()
                            Log.e(TAG, "Failed to persist model reply", err)
                            _errorMessage.value = err?.localizedMessage ?: "Reply generated, but failed to save."
                        }
                    } else {
                        _localGuestMessages.value = _localGuestMessages.value + ChatMessageDoc(
                            id = UUID.randomUUID().toString(),
                            userId = "guest",
                            role = "model",
                            text = finalReply
                        )
                    }
                } else {
                    _errorMessage.value = "The AI Guide returned an empty response. Please try again."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini streaming timed out", e)
                _errorMessage.value = "Response timed out after 60 seconds. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI chat failed", e)
                _errorMessage.value = e.localizedMessage ?: "Unable to reach LifeLink AI Guide right now."
            } finally {
                _streamingReply.value = ""
                _isSending.value = false
            }
        }
    }

    fun clearConversation(onResult: (String) -> Unit) {
        val repo = firestoreRepository
        val uid = currentUserId
        if (repo == null || uid.isNullOrBlank()) {
            _localGuestMessages.value = emptyList()
            _errorMessage.value = null
            onResult("Conversation history cleared")
            return
        }
        viewModelScope.launch {
            val result = repo.clearChatHistory(uid)
            if (result.isSuccess) {
                _errorMessage.value = null
                onResult("Conversation history cleared")
            } else {
                val msg = result.exceptionOrNull()?.localizedMessage ?: "Failed to clear chat"
                _errorMessage.value = msg
                onResult(msg)
            }
        }
    }
}

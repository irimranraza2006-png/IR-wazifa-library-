package com.example.data.model

enum class RuhaniChatRole {
    USER,
    ASSISTANT
}

enum class RuhaniChatSourceMode {
    ONLINE_AI,
    OFFLINE_LIBRARY,
    ERROR_WITH_FALLBACK
}

data class RuhaniChatMessage(
    val id: String,
    val role: RuhaniChatRole,
    val text: String,
    val recommendedItemIds: List<String> = emptyList(),
    val isStreaming: Boolean = false,
    val sourceMode: RuhaniChatSourceMode = RuhaniChatSourceMode.ONLINE_AI,
    val errorDetail: String? = null,
    val timestampMs: Long = System.currentTimeMillis()
)

data class RuhaniAiChatUiState(
    val messages: List<RuhaniChatMessage> = emptyList(),
    val isGenerating: Boolean = false,
    val isOnlineAvailable: Boolean = true
)

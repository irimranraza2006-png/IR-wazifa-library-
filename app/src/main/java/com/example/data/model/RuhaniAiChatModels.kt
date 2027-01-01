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

enum class RuhaniAiResponseStyle {
    BALANCED,
    CONCISE,
    DETAILED
}

data class RuhaniChatMessage(
    val id: String,
    val role: RuhaniChatRole,
    val text: String,
    val recommendedItemIds: List<String> = emptyList(),
    val recommendedWaqts: Map<String, List<String>> = emptyMap(),
    val followUpSuggestions: List<String> = emptyList(),
    val isStreaming: Boolean = false,
    val sourceMode: RuhaniChatSourceMode = RuhaniChatSourceMode.ONLINE_AI,
    val errorDetail: String? = null,
    val timestampMs: Long = System.currentTimeMillis()
)

data class RuhaniChatSessionSummary(
    val id: String,
    val title: String,
    val preview: String,
    val messageCount: Int,
    val updatedAtMs: Long
)

data class AiUserMemoryItem(
    val id: String,
    val fact: String,
    val updatedAtMs: Long = System.currentTimeMillis()
)

data class RuhaniAiChatUiState(
    val activeSessionId: String = "default",
    val sessions: List<RuhaniChatSessionSummary> = emptyList(),
    val messages: List<RuhaniChatMessage> = emptyList(),
    val userMemories: List<AiUserMemoryItem> = emptyList(),
    val isGenerating: Boolean = false,
    val isOnlineAvailable: Boolean = true,
    val responseStyle: RuhaniAiResponseStyle = RuhaniAiResponseStyle.BALANCED
)

data class RuhaniAiScope(
    val key: String,
    val title: String,
    val subtitle: String = "",
    val allowedCollectionIds: Set<String> = emptySet(),
    val contextHint: String = "",
    val starterPrompts: List<String> = emptyList(),
    val activeItemId: String? = null,
    val activeChapterTitle: String? = null
)


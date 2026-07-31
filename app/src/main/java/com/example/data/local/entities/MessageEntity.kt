package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey
    val id: String,
    val conversationId: String,
    val role: String, // "user", "assistant", "system"
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val modelName: String = "Vertex AI",
    val thinkContent: String? = null,
    val toolCallsJson: String? = null,
    val attachmentsJson: String? = null,
    val responseVariantsJson: String? = null, // serialized List<String>
    val isError: Boolean = false,
    val tokensUsed: Int = 0
)

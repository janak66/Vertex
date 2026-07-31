package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "knowledge_docs")
data class KnowledgeDocEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val fileType: String, // PDF, DOCX, CSV, TXT, JSON
    val content: String,
    val tokenCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

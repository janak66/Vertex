package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prompt_templates")
data class PromptTemplateEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val prompt: String,
    val category: String = "Productivity",
    val shortcut: String = "/prompt"
)

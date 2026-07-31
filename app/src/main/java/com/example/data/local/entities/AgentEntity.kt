package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agents")
data class AgentEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val role: String,
    val description: String,
    val systemPrompt: String,
    val iconName: String = "SmartToy",
    val category: String = "General",
    val isCustom: Boolean = false
)

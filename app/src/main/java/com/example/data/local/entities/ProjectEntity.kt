package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val colorHex: String = "#7C3AED",
    val iconName: String = "Folder",
    val createdAt: Long = System.currentTimeMillis()
)

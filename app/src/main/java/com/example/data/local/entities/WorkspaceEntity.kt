package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workspaces")
data class WorkspaceEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val isTeam: Boolean = false,
    val memberCount: Int = 1,
    val iconName: String = "Work"
)

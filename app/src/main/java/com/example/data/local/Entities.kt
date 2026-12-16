package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agents")
data class AgentEntity(
    @PrimaryKey val id: String,
    val name: String,
    val roleTitle: String,
    val telegramHandle: String,
    val engineModel: String,
    val status: String,
    val currentTaskSummary: String,
    val elapsedMinutes: Int,
    val heartbeatOk: Boolean,
    val pipelineOrder: Int
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val clientName: String,
    val niche: String,
    val crmStage: String,
    val domainUrl: String,
    val telegramBot: String,
    val dealAmountRub: Int,
    val skinmorphScore: Int,
    val skinmorphNote: String,
    val isFocusOfDay: Boolean,
    val isFlagship: Boolean,
    val updatedAtMillis: Long
)

@Entity(tableName = "issues")
data class IssueEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val title: String,
    val description: String,
    val assigneeAgentId: String,
    val status: String,
    val priority: String,
    val reviewComment: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fromAgentId: String,
    val toAgentId: String,
    val projectId: String,
    val summary: String,
    val statusTag: String,
    val timestampMillis: Long
)

@Entity(tableName = "paperclip_config")
data class PaperclipConfigEntity(
    @PrimaryKey val id: Int = 1,
    val baseUrl: String,
    val apiToken: String,
    val isConnected: Boolean,
    val lastSyncMillis: Long,
    val lastSyncMessage: String
)

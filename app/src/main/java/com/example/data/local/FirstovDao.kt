package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FirstovDao {
    @Query("SELECT * FROM agents ORDER BY pipelineOrder ASC")
    fun observeAgents(): Flow<List<AgentEntity>>

    @Query("SELECT * FROM agents")
    suspend fun observeAgentsOnce(): List<AgentEntity>

    @Query("SELECT COUNT(*) FROM agents")
    suspend fun countAgents(): Int

    @Query("SELECT * FROM agents WHERE id = :id LIMIT 1")
    suspend fun getAgentById(id: String): AgentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAgents(agents: List<AgentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAgent(agent: AgentEntity)

    @Query("SELECT * FROM projects ORDER BY isFocusOfDay DESC, updatedAtMillis DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    suspend fun getProjectById(id: String): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProjects(projects: List<ProjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: ProjectEntity)

    @Query("SELECT * FROM issues ORDER BY updatedAtMillis DESC")
    fun observeIssues(): Flow<List<IssueEntity>>

    @Query("SELECT * FROM issues WHERE id = :id LIMIT 1")
    suspend fun getIssueById(id: String): IssueEntity?

    @Query("SELECT COUNT(*) FROM issues")
    suspend fun countIssues(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIssues(issues: List<IssueEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIssue(issue: IssueEntity)

    @Query("SELECT * FROM activity_logs ORDER BY timestampMillis DESC LIMIT 40")
    fun observeActivityLogs(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLogs(logs: List<ActivityLogEntity>)

    @Query("SELECT * FROM paperclip_config WHERE id = 1 LIMIT 1")
    fun observePaperclipConfig(): Flow<PaperclipConfigEntity?>

    @Query("SELECT * FROM paperclip_config WHERE id = 1 LIMIT 1")
    suspend fun getPaperclipConfig(): PaperclipConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPaperclipConfig(config: PaperclipConfigEntity)
}

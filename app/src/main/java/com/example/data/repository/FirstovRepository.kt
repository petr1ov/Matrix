package com.example.data.repository

import com.example.data.local.ActivityLogEntity
import com.example.data.local.AgentEntity
import com.example.data.local.FirstovDao
import com.example.data.local.FirstovSeedData
import com.example.data.local.IssueEntity
import com.example.data.local.PaperclipConfigEntity
import com.example.data.local.ProjectEntity
import com.example.data.model.AgentStatus
import com.example.data.model.CrmStage
import com.example.data.model.IssuePriority
import com.example.data.model.IssueStatus
import com.example.data.remote.CreateIssueRequest
import com.example.data.remote.PaperclipApiService
import com.example.data.remote.UpdateAgentRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.Locale

class FirstovRepository(private val dao: FirstovDao) {

    val agents: Flow<List<AgentEntity>> = dao.observeAgents()
    val projects: Flow<List<ProjectEntity>> = dao.observeProjects()
    val issues: Flow<List<IssueEntity>> = dao.observeIssues()
    val activityLogs: Flow<List<ActivityLogEntity>> = dao.observeActivityLogs()
    val paperclipConfig: Flow<PaperclipConfigEntity?> = dao.observePaperclipConfig()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.countAgents() == 0) {
            val now = System.currentTimeMillis()
            dao.upsertAgents(FirstovSeedData.defaultAgents())
            dao.upsertProjects(FirstovSeedData.defaultProjects(now))
            dao.upsertIssues(FirstovSeedData.defaultIssues(now))
            dao.insertActivityLogs(FirstovSeedData.defaultActivityLogs(now))
            dao.upsertPaperclipConfig(FirstovSeedData.defaultConfig())
        }
    }

    suspend fun approveIssue(issueId: String) = withContext(Dispatchers.IO) {
        val issue = dao.getIssueById(issueId) ?: return@withContext
        val now = System.currentTimeMillis()
        dao.upsertIssue(
            issue.copy(
                status = IssueStatus.DONE.apiValue,
                reviewComment = "Принято Петром (PASS)",
                updatedAtMillis = now
            )
        )
        dao.insertActivityLog(
            ActivityLogEntity(
                fromAgentId = "qa",
                toAgentId = "morpheus",
                projectId = issue.projectId,
                summary = "${issue.id} принят в прод: ${issue.title}",
                statusTag = "done",
                timestampMillis = now
            )
        )
    }

    suspend fun returnIssueForRework(issueId: String, comment: String) = withContext(Dispatchers.IO) {
        val issue = dao.getIssueById(issueId) ?: return@withContext
        val now = System.currentTimeMillis()
        val cleanComment = comment.trim().ifBlank { "Требуется доработка по замечаниям Петра" }
        dao.upsertIssue(
            issue.copy(
                status = IssueStatus.TODO.apiValue,
                assigneeAgentId = "architect",
                reviewComment = cleanComment,
                updatedAtMillis = now
            )
        )
        dao.insertActivityLog(
            ActivityLogEntity(
                fromAgentId = "morpheus",
                toAgentId = "architect",
                projectId = issue.projectId,
                summary = "${issue.id} возвращён на доработку: $cleanComment",
                statusTag = "todo",
                timestampMillis = now
            )
        )
    }

    suspend fun unblockIssue(issueId: String) = withContext(Dispatchers.IO) {
        val issue = dao.getIssueById(issueId) ?: return@withContext
        val now = System.currentTimeMillis()
        dao.upsertIssue(
            issue.copy(
                status = IssueStatus.IN_PROGRESS.apiValue,
                reviewComment = "Блокер снят Петром",
                updatedAtMillis = now
            )
        )
        dao.insertActivityLog(
            ActivityLogEntity(
                fromAgentId = "morpheus",
                toAgentId = issue.assigneeAgentId,
                projectId = issue.projectId,
                summary = "${issue.id} разблокирован и возвращён в работу",
                statusTag = "in_progress",
                timestampMillis = now
            )
        )
    }

    suspend fun updateIssueStatus(issueId: String, newStatus: IssueStatus) = withContext(Dispatchers.IO) {
        val issue = dao.getIssueById(issueId) ?: return@withContext
        val now = System.currentTimeMillis()
        val nextAssignee = if (newStatus == IssueStatus.IN_REVIEW) "qa" else issue.assigneeAgentId
        dao.upsertIssue(
            issue.copy(
                status = newStatus.apiValue,
                assigneeAgentId = nextAssignee,
                updatedAtMillis = now
            )
        )
        dao.insertActivityLog(
            ActivityLogEntity(
                fromAgentId = issue.assigneeAgentId,
                toAgentId = nextAssignee,
                projectId = issue.projectId,
                summary = "${issue.id} → ${newStatus.label}: ${issue.title}",
                statusTag = newStatus.apiValue,
                timestampMillis = now
            )
        )
    }

    suspend fun createIssue(
        projectId: String,
        title: String,
        description: String,
        assigneeAgentId: String,
        priority: IssuePriority
    ) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val nextNum = 101 + dao.countIssues()
        val issueId = "PC-$nextNum"
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return@withContext

        val entity = IssueEntity(
            id = issueId,
            projectId = projectId,
            title = cleanTitle,
            description = description.trim(),
            assigneeAgentId = assigneeAgentId,
            status = IssueStatus.TODO.apiValue,
            priority = priority.name,
            reviewComment = "",
            updatedAtMillis = now
        )
        dao.upsertIssue(entity)

        val agent = dao.getAgentById(assigneeAgentId)
        if (agent != null && AgentStatus.fromRaw(agent.status) == AgentStatus.IDLE) {
            dao.upsertAgent(
                agent.copy(
                    status = AgentStatus.WORKING.name,
                    currentTaskSummary = cleanTitle,
                    elapsedMinutes = 1
                )
            )
        }

        dao.insertActivityLog(
            ActivityLogEntity(
                fromAgentId = "morpheus",
                toAgentId = assigneeAgentId,
                projectId = projectId,
                summary = "Создана задача $issueId: $cleanTitle",
                statusTag = "todo",
                timestampMillis = now
            )
        )

        // Best-effort push to Paperclip if connected
        val config = dao.getPaperclipConfig()
        if (config != null && config.isConnected && config.baseUrl.isNotBlank()) {
            runCatching {
                val api = PaperclipApiService.create(config.baseUrl, config.apiToken)
                api.createIssue(
                    CreateIssueRequest(
                        title = cleanTitle,
                        description = description.trim(),
                        assignee = assigneeAgentId,
                        project = projectId,
                        status = IssueStatus.TODO.apiValue,
                        priority = priority.name.lowercase(Locale.ROOT)
                    )
                )
            }
        }
    }

    suspend fun restartAndSwitchAgentModel(
        agentId: String,
        newModel: String
    ) = withContext(Dispatchers.IO) {
        val agent = dao.getAgentById(agentId) ?: return@withContext
        val now = System.currentTimeMillis()
        val updated = agent.copy(
            engineModel = newModel,
            status = AgentStatus.WORKING.name,
            heartbeatOk = true,
            elapsedMinutes = 1,
            currentTaskSummary = if (agent.currentTaskSummary.startsWith("Завис")) {
                "Перезапущено на $newModel — продолжает работу"
            } else {
                agent.currentTaskSummary
            }
        )
        dao.upsertAgent(updated)
        dao.insertActivityLog(
            ActivityLogEntity(
                fromAgentId = "morpheus",
                toAgentId = agentId,
                projectId = "matrix_hq",
                summary = "${agent.name} реанимирован: модель → $newModel, heartbeat сброшен",
                statusTag = "working",
                timestampMillis = now
            )
        )

        val config = dao.getPaperclipConfig()
        if (config != null && config.isConnected && config.baseUrl.isNotBlank()) {
            runCatching {
                val api = PaperclipApiService.create(config.baseUrl, config.apiToken)
                api.upsertAgent(
                    UpdateAgentRequest(
                        id = agentId,
                        status = "working",
                        model = newModel
                    )
                )
            }
        }
    }

    suspend fun toggleProjectFocus(projectId: String) = withContext(Dispatchers.IO) {
        val project = dao.getProjectById(projectId) ?: return@withContext
        val now = System.currentTimeMillis()
        val nextFocus = !project.isFocusOfDay
        dao.upsertProject(
            project.copy(
                isFocusOfDay = nextFocus,
                updatedAtMillis = now
            )
        )
        dao.insertActivityLog(
            ActivityLogEntity(
                fromAgentId = "morpheus",
                toAgentId = "architect",
                projectId = projectId,
                summary = if (nextFocus) {
                    "${project.name} поднят в «Фокус дня» — приоритет повышен"
                } else {
                    "${project.name} снят с «Фокуса дня»"
                },
                statusTag = if (nextFocus) "priority" else "info",
                timestampMillis = now
            )
        )
    }

    suspend fun updateProjectSkinmorph(
        projectId: String,
        score: Int,
        note: String
    ) = withContext(Dispatchers.IO) {
        val project = dao.getProjectById(projectId) ?: return@withContext
        val now = System.currentTimeMillis()
        dao.upsertProject(
            project.copy(
                skinmorphScore = score.coerceIn(1, 10),
                skinmorphNote = note.trim(),
                updatedAtMillis = now
            )
        )
        dao.insertActivityLog(
            ActivityLogEntity(
                fromAgentId = "pythia",
                toAgentId = "morpheus",
                projectId = projectId,
                summary = "Оценка Skinmorph по ${project.name}: $score/10",
                statusTag = "metric",
                timestampMillis = now
            )
        )
    }

    suspend fun updateProjectCrmStage(
        projectId: String,
        stage: CrmStage
    ) = withContext(Dispatchers.IO) {
        val project = dao.getProjectById(projectId) ?: return@withContext
        val now = System.currentTimeMillis()
        dao.upsertProject(
            project.copy(
                crmStage = stage.name,
                isFlagship = stage == CrmStage.FLAGSHIP,
                updatedAtMillis = now
            )
        )
        dao.insertActivityLog(
            ActivityLogEntity(
                fromAgentId = "trinity",
                toAgentId = "morpheus",
                projectId = projectId,
                summary = "${project.name} переведён в этап CRM «${stage.label}»",
                statusTag = "crm",
                timestampMillis = now
            )
        )
    }

    suspend fun createProject(
        name: String,
        clientName: String,
        niche: String,
        crmStage: CrmStage,
        domainUrl: String,
        dealAmountRub: Int
    ) = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return@withContext
        val now = System.currentTimeMillis()
        val slug = cleanName.lowercase(Locale.ROOT)
            .replace(Regex("[^a-zа-я0-9]+"), "_")
            .trim('_')
            .ifBlank { "project" } + "_${now % 10000}"

        dao.upsertProject(
            ProjectEntity(
                id = slug,
                name = cleanName,
                clientName = clientName.trim().ifBlank { "Новый клиент" },
                niche = niche.trim().ifBlank { "AI-автоматизация" },
                crmStage = crmStage.name,
                domainUrl = domainUrl.trim(),
                telegramBot = "EspoCRM",
                dealAmountRub = dealAmountRub.coerceAtLeast(0),
                skinmorphScore = 7,
                skinmorphNote = "Стартовый этап проекта",
                isFocusOfDay = false,
                isFlagship = crmStage == CrmStage.FLAGSHIP,
                updatedAtMillis = now
            )
        )
        dao.insertActivityLog(
            ActivityLogEntity(
                fromAgentId = "trinity",
                toAgentId = "morpheus",
                projectId = slug,
                summary = "Добавлен проект «$cleanName» (${clientName.trim().ifBlank { "клиент" }})",
                statusTag = "crm",
                timestampMillis = now
            )
        )
    }

    suspend fun syncWithPaperclip(baseUrl: String, token: String): Result<String> =
        withContext(Dispatchers.IO) {
            val cleanUrl = baseUrl.trim().ifBlank { "https://lab.petrfirstov.ru/" }
            val now = System.currentTimeMillis()
            if (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) {
                val msg = "URL должен начинаться с http:// или https://"
                dao.upsertPaperclipConfig(
                    PaperclipConfigEntity(
                        baseUrl = cleanUrl,
                        apiToken = token.trim(),
                        isConnected = false,
                        lastSyncMillis = now,
                        lastSyncMessage = msg
                    )
                )
                return@withContext Result.failure(IllegalArgumentException(msg))
            }

            return@withContext try {
                val api = PaperclipApiService.create(cleanUrl, token.trim())
                val remoteIssues = api.getIssues()
                val remoteAgents = api.getAgents()

                if (remoteIssues.isNotEmpty()) {
                    val mapped = remoteIssues.mapIndexedNotNull { idx, dto ->
                        val title = dto.title?.takeIf { it.isNotBlank() } ?: return@mapIndexedNotNull null
                        IssueEntity(
                            id = dto.id?.takeIf { it.isNotBlank() } ?: "PC-R${idx + 1}",
                            projectId = dto.project?.takeIf { it.isNotBlank() } ?: "matrix_hq",
                            title = title,
                            description = dto.description.orEmpty(),
                            assigneeAgentId = dto.assignee?.lowercase(Locale.ROOT)?.takeIf { it.isNotBlank() } ?: "morpheus",
                            status = IssueStatus.fromRaw(dto.status.orEmpty()).apiValue,
                            priority = IssuePriority.fromRaw(dto.priority.orEmpty()).name,
                            reviewComment = "",
                            updatedAtMillis = now
                        )
                    }
                    if (mapped.isNotEmpty()) dao.upsertIssues(mapped)
                }

                remoteAgents.forEach { dto ->
                    val agentId = dto.id?.lowercase(Locale.ROOT) ?: dto.name?.lowercase(Locale.ROOT)
                    if (!agentId.isNullOrBlank()) {
                        val existing = dao.getAgentById(agentId)
                        if (existing != null) {
                            dao.upsertAgent(
                                existing.copy(
                                    status = AgentStatus.fromRaw(dto.status ?: existing.status).name,
                                    engineModel = dto.model?.takeIf { it.isNotBlank() } ?: existing.engineModel,
                                    heartbeatOk = !dto.status.equals("stuck", ignoreCase = true)
                                )
                            )
                        }
                    }
                }

                val msg = "Синхронизировано: ${remoteAgents.size} агентов, ${remoteIssues.size} задач"
                dao.upsertPaperclipConfig(
                    PaperclipConfigEntity(
                        baseUrl = cleanUrl,
                        apiToken = token.trim(),
                        isConnected = true,
                        lastSyncMillis = now,
                        lastSyncMessage = msg
                    )
                )
                Result.success(msg)
            } catch (e: Exception) {
                val msg = "Paperclip недоступен (${e.javaClass.simpleName}) — активен локальный кэш"
                dao.upsertPaperclipConfig(
                    PaperclipConfigEntity(
                        baseUrl = cleanUrl,
                        apiToken = token.trim(),
                        isConnected = false,
                        lastSyncMillis = now,
                        lastSyncMessage = msg
                    )
                )
                Result.failure(e)
            }
        }
}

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
                val companyId = api.getCompanies().firstOrNull()?.id
                if (companyId != null) {
                    api.createCompanyIssue(
                        companyId = companyId,
                        request = mapOf(
                            "title" to cleanTitle,
                            "description" to description.trim(),
                            "priority" to priority.name.lowercase(Locale.ROOT)
                        )
                    )
                }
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
                val companyId = api.getCompanies().firstOrNull()?.id ?: return@runCatching
                val remoteId = api.getCompanyAgents(companyId)
                    .firstOrNull { agentIdByName(it.name) == agentId }
                    ?.id
                    ?: return@runCatching
                api.clearAgentError(remoteId)
                api.wakeAgent(remoteId)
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


    private fun parseIsoMillis(raw: String?): Long {
        if (raw.isNullOrBlank()) return System.currentTimeMillis()
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX"
        )
        for (pattern in patterns) {
            try {
                val format = java.text.SimpleDateFormat(pattern, java.util.Locale.US)
                format.timeZone = java.util.TimeZone.getTimeZone("UTC")
                val date = format.parse(raw)
                if (date != null) return date.time
            } catch (_: Exception) {
                // try next
            }
        }
        return System.currentTimeMillis()
    }

    private fun agentIdByName(name: String?): String {
        val key = (name ?: "").trim().lowercase(Locale.ROOT)
        return when {
            key.contains("morpheus") || key.contains("морфеус") -> "morpheus"
            key.contains("neo") || key.contains("нео") -> "neo"
            key.contains("trinity") || key.contains("тринити") -> "trinity"
            key.contains("architect") || key.contains("архитектор") -> "architect"
            key.contains("smith") || key.contains("смит") -> "smith"
            key.contains("pythia") || key.contains("пифия") -> "pythia"
            key.contains("sati") || key.contains("qa") || key.contains("quality") -> "qa"
            key.contains("tank") || key.contains("devops") || key.contains("инфраструктур") -> "tank"
            key.contains("seraph") || key.contains("security") || key.contains("безопасн") -> "seraph"
            else -> key.ifBlank { "agent" }
        }
    }

    private fun projectIdByName(id: String?, name: String?): String {
        val key = ((name ?: "") + " " + (id ?: "")).lowercase(Locale.ROOT)
        return when {
            key.contains("фабрика") || key.contains("здоров") -> "fabrika"
            key.contains("контур") || key.contains("строй") -> "konturstroy"
            key.contains("rentflow") || key.contains("аренд") -> "rentflow"
            key.contains("автопост") -> "autopost"
            key.contains("tutor") -> "ai_tutor"
            key.contains("coach") || key.contains("коуч") -> "team_coach"
            key.contains("rop") || key.contains("продаж") -> "rop_tools"
            else -> "matrix_hq"
        }
    }

    private fun statusFor(apiStatus: String?): AgentStatus {
        val raw = (apiStatus ?: "").lowercase(Locale.ROOT)
        return when (raw) {
            "running", "active", "working", "busy" -> AgentStatus.WORKING
            "error", "failed", "crashed" -> AgentStatus.ERROR
            "stuck", "paused" -> AgentStatus.STUCK
            else -> AgentStatus.IDLE
        }
    }

    suspend fun syncWithPaperclip(baseUrl: String, token: String): Result<String> =
        withContext(Dispatchers.IO) {
            val cleanUrl = baseUrl.trim().ifBlank { "https://api.157-228-157-79.sslip.io/" }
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
                val companies = api.getCompanies()
                val company = companies.firstOrNull()
                    ?: return@withContext Result.failure(IllegalStateException("Нет ни одной компании в Paperclip"))

                val remoteIssues = api.getCompanyIssues(company.id!!)
                val remoteAgents = api.getCompanyAgents(company.id)
                val remoteProjects = runCatching { api.getCompanyProjects(company.id) }.getOrDefault(emptyList())
                val remoteActivity = runCatching { api.getCompanyActivity(company.id) }.getOrDefault(emptyList())

                val projectNameById = remoteProjects.associate { it.id to it.name }

                val knownAgents = dao.observeAgentsOnce()
                val knownById = knownAgents.associateBy { it.id }
                val updatedAgents = remoteAgents.mapIndexed { idx, dto ->
                    val agentId = agentIdByName(dto.name)
                    val existing = knownById[agentId]
                    val status = statusFor(dto.status)
                    AgentEntity(
                        id = agentId,
                        name = dto.name ?: existing?.name ?: agentId,
                        roleTitle = dto.title?.takeIf { it.isNotBlank() }
                            ?: dto.role?.takeIf { it.isNotBlank() }
                            ?: existing?.roleTitle ?: "",
                        telegramHandle = existing?.telegramHandle ?: "",
                        engineModel = existing?.engineModel ?: "paperclip",
                        status = status.name,
                        currentTaskSummary = when (status) {
                            AgentStatus.ERROR -> dto.errorReason?.takeIf { it.isNotBlank() } ?: "Ошибка агента"
                            AgentStatus.WORKING -> "Работает"
                            else -> existing?.currentTaskSummary ?: ""
                        },
                        elapsedMinutes = existing?.elapsedMinutes ?: 0,
                        heartbeatOk = status != AgentStatus.ERROR && status != AgentStatus.STUCK,
                        pipelineOrder = existing?.pipelineOrder ?: (100 + idx)
                    )
                }
                if (updatedAgents.isNotEmpty()) dao.upsertAgents(updatedAgents)

                val mapped = remoteIssues.mapIndexedNotNull { idx, dto ->
                    val title = dto.title?.takeIf { it.isNotBlank() } ?: return@mapIndexedNotNull null
                    IssueEntity(
                        id = dto.id?.takeIf { it.isNotBlank() } ?: "PC-R${idx + 1}",
                        projectId = projectIdByName(dto.projectId, projectNameById[dto.projectId]),
                        title = if (dto.identifier.isNullOrBlank()) title else "${dto.identifier} · $title",
                        description = dto.description.orEmpty(),
                        assigneeAgentId = if (dto.assigneeAgentId != null) agentIdByName(dto.assigneeAgentId) else "morpheus",
                        status = IssueStatus.fromRaw(dto.status.orEmpty()).apiValue,
                        priority = IssuePriority.fromRaw(dto.priority.orEmpty()).name,
                        reviewComment = "",
                        updatedAtMillis = parseIsoMillis(dto.updatedAt)
                    )
                }
                if (mapped.isNotEmpty()) dao.upsertIssues(mapped)

                val logs = remoteActivity.take(60).map { dto ->
                    ActivityLogEntity(
                        fromAgentId = agentIdByName(dto.agentId ?: dto.actorId),
                        toAgentId = "morpheus",
                        projectId = "matrix_hq",
                        summary = "${dto.action ?: "activity"} ${dto.entityType ?: ""}".trim(),
                        statusTag = "info",
                        timestampMillis = parseIsoMillis(dto.createdAt)
                    )
                }
                if (logs.isNotEmpty()) dao.insertActivityLogs(logs)

                val msg = "Синхронизировано: ${updatedAgents.size} агентов, ${mapped.size} задач, ${logs.size} событий · ${company.name}"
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
                val httpCode = (e as? retrofit2.HttpException)?.code()
                val msg = when (httpCode) {
                    401, 403 -> "Нужен токен Paperclip: доступа нет (HTTP $httpCode). Вставь Bearer Token и повтори."
                    404 -> "Paperclip: адрес не найден (404). Проверь Base URL."
                    null -> "Paperclip недоступен (${e.javaClass.simpleName}) — активен локальный кэш"
                    else -> "Paperclip недоступен (HTTP $httpCode) — активен локальный кэш"
                }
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

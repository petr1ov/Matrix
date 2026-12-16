package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ActivityLogEntity
import com.example.data.local.AgentEntity
import com.example.data.local.FirstovDatabase
import com.example.data.local.IssueEntity
import com.example.data.local.PaperclipConfigEntity
import com.example.data.local.ProjectEntity
import com.example.data.model.AgentStatus
import com.example.data.model.CrmStage
import com.example.data.model.IssuePriority
import com.example.data.model.IssueStatus
import com.example.data.repository.FirstovRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HqTab {
    HQ_AGENTS,
    PROJECTS_CRM
}

enum class CrmFilter(val label: String) {
    ALL("Все"),
    LEAD("Лид / КП"),
    IN_DEV("В работе"),
    LIVE("На проде"),
    FLAGSHIP("Флагманы")
}

sealed interface DecisionItem {
    val key: String

    data class StuckAgent(val agent: AgentEntity) : DecisionItem {
        override val key: String = "agent_${agent.id}"
    }

    data class ReviewIssue(val issue: IssueEntity, val projectName: String) : DecisionItem {
        override val key: String = "review_${issue.id}"
    }

    data class BlockedIssue(val issue: IssueEntity, val projectName: String) : DecisionItem {
        override val key: String = "blocked_${issue.id}"
    }
}

data class ProjectSummaryUi(
    val project: ProjectEntity,
    val doneIssues: List<IssueEntity>,
    val activeIssues: List<IssueEntity>,
    val nextIssues: List<IssueEntity>,
    val progressFraction: Float
) {
    val totalCount: Int get() = doneIssues.size + activeIssues.size + nextIssues.size
}

data class FirstovUiState(
    val selectedTab: HqTab = HqTab.HQ_AGENTS,
    val selectedCrmFilter: CrmFilter = CrmFilter.ALL,
    val selectedProjectId: String? = null,
    val selectedAgentId: String? = null,
    val agents: List<AgentEntity> = emptyList(),
    val projects: List<ProjectSummaryUi> = emptyList(),
    val filteredProjects: List<ProjectSummaryUi> = emptyList(),
    val issues: List<IssueEntity> = emptyList(),
    val decisions: List<DecisionItem> = emptyList(),
    val activityLogs: List<ActivityLogEntity> = emptyList(),
    val paperclipConfig: PaperclipConfigEntity? = null,
    val activeAgentsCount: Int = 0,
    val activeIssuesCount: Int = 0,
    val liveProjectsCount: Int = 0,
    val avgSkinmorph: Double = 0.0,
    val totalPipelineRub: Int = 0,
    val isSyncing: Boolean = false,
    val snackbarMessage: String? = null
)

private data class LocalNavState(
    val selectedTab: HqTab = HqTab.HQ_AGENTS,
    val selectedCrmFilter: CrmFilter = CrmFilter.ALL,
    val selectedProjectId: String? = null,
    val selectedAgentId: String? = null,
    val isSyncing: Boolean = false,
    val snackbarMessage: String? = null
)

class FirstovViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FirstovRepository = FirstovRepository(
        FirstovDatabase.getInstance(application).firstovDao()
    )

    private val navState = MutableStateFlow(LocalNavState())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val uiState: StateFlow<FirstovUiState> = combine(
        repository.agents,
        repository.projects,
        repository.issues,
        repository.activityLogs,
        repository.paperclipConfig,
        navState
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val agents = values[0] as List<AgentEntity>
        @Suppress("UNCHECKED_CAST")
        val projects = values[1] as List<ProjectEntity>
        @Suppress("UNCHECKED_CAST")
        val issues = values[2] as List<IssueEntity>
        @Suppress("UNCHECKED_CAST")
        val logs = values[3] as List<ActivityLogEntity>
        val config = values[4] as PaperclipConfigEntity?
        val local = values[5] as LocalNavState

        val projectNameMap = projects.associate { it.id to it.name }
        val issuesByProject = issues.groupBy { it.projectId }

        val projectSummaries = projects.map { project ->
            val projectIssues = issuesByProject[project.id].orEmpty()
            val done = projectIssues.filter { IssueStatus.fromRaw(it.status) == IssueStatus.DONE }
            val active = projectIssues.filter {
                val st = IssueStatus.fromRaw(it.status)
                st == IssueStatus.IN_PROGRESS || st == IssueStatus.IN_REVIEW || st == IssueStatus.BLOCKED
            }
            val next = projectIssues.filter {
                val st = IssueStatus.fromRaw(it.status)
                st == IssueStatus.TODO || st == IssueStatus.BACKLOG
            }
            val total = done.size + active.size + next.size
            val progress = if (total == 0) 0f else {
                (done.size + active.size * 0.35f) / total.toFloat()
            }.coerceIn(0f, 1f)

            ProjectSummaryUi(
                project = project,
                doneIssues = done,
                activeIssues = active,
                nextIssues = next,
                progressFraction = progress
            )
        }

        val filtered = when (local.selectedCrmFilter) {
            CrmFilter.ALL -> projectSummaries
            CrmFilter.LEAD -> projectSummaries.filter { CrmStage.fromRaw(it.project.crmStage) == CrmStage.LEAD }
            CrmFilter.IN_DEV -> projectSummaries.filter { CrmStage.fromRaw(it.project.crmStage) == CrmStage.IN_DEV }
            CrmFilter.LIVE -> projectSummaries.filter { CrmStage.fromRaw(it.project.crmStage) == CrmStage.LIVE }
            CrmFilter.FLAGSHIP -> projectSummaries.filter {
                CrmStage.fromRaw(it.project.crmStage) == CrmStage.FLAGSHIP || it.project.isFlagship
            }
        }

        val decisions = buildList {
            agents.filter {
                val st = AgentStatus.fromRaw(it.status)
                st == AgentStatus.STUCK || st == AgentStatus.ERROR || !it.heartbeatOk
            }.forEach { add(DecisionItem.StuckAgent(it)) }

            issues.filter { IssueStatus.fromRaw(it.status) == IssueStatus.IN_REVIEW }
                .forEach { issue ->
                    add(DecisionItem.ReviewIssue(issue, projectNameMap[issue.projectId] ?: issue.projectId))
                }

            issues.filter { IssueStatus.fromRaw(it.status) == IssueStatus.BLOCKED }
                .forEach { issue ->
                    add(DecisionItem.BlockedIssue(issue, projectNameMap[issue.projectId] ?: issue.projectId))
                }
        }

        val workingAgents = agents.count { AgentStatus.fromRaw(it.status) == AgentStatus.WORKING }
        val activeIssues = issues.count {
            val st = IssueStatus.fromRaw(it.status)
            st == IssueStatus.IN_PROGRESS || st == IssueStatus.IN_REVIEW || st == IssueStatus.TODO
        }
        val liveCount = projects.count { CrmStage.fromRaw(it.crmStage) == CrmStage.LIVE }
        val avgScore = if (projects.isEmpty()) 0.0 else projects.map { it.skinmorphScore }.average()
        val pipelineRub = projects.sumOf { it.dealAmountRub }

        FirstovUiState(
            selectedTab = local.selectedTab,
            selectedCrmFilter = local.selectedCrmFilter,
            selectedProjectId = local.selectedProjectId,
            selectedAgentId = local.selectedAgentId,
            agents = agents,
            projects = projectSummaries,
            filteredProjects = filtered,
            issues = issues,
            decisions = decisions,
            activityLogs = logs,
            paperclipConfig = config,
            activeAgentsCount = workingAgents,
            activeIssuesCount = activeIssues,
            liveProjectsCount = liveCount,
            avgSkinmorph = avgScore,
            totalPipelineRub = pipelineRub,
            isSyncing = local.isSyncing,
            snackbarMessage = local.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FirstovUiState()
    )

    fun selectTab(tab: HqTab) {
        navState.value = navState.value.copy(selectedTab = tab, selectedProjectId = null)
    }

    fun selectCrmFilter(filter: CrmFilter) {
        navState.value = navState.value.copy(selectedCrmFilter = filter)
    }

    fun openProject(projectId: String) {
        navState.value = navState.value.copy(
            selectedTab = HqTab.PROJECTS_CRM,
            selectedProjectId = projectId
        )
    }

    fun closeProject() {
        navState.value = navState.value.copy(selectedProjectId = null)
    }

    fun inspectAgent(agentId: String?) {
        navState.value = navState.value.copy(selectedAgentId = agentId)
    }

    fun clearSnackbar() {
        navState.value = navState.value.copy(snackbarMessage = null)
    }

    private fun showSnackbar(message: String) {
        navState.value = navState.value.copy(snackbarMessage = message)
    }

    fun approveIssue(issueId: String) {
        viewModelScope.launch {
            repository.approveIssue(issueId)
            showSnackbar("$issueId принят → статус done")
        }
    }

    fun returnIssueForRework(issueId: String, comment: String) {
        viewModelScope.launch {
            repository.returnIssueForRework(issueId, comment)
            showSnackbar("$issueId возвращён Архитектору в todo")
        }
    }

    fun unblockIssue(issueId: String) {
        viewModelScope.launch {
            repository.unblockIssue(issueId)
            showSnackbar("$issueId разблокирован → в работе")
        }
    }

    fun updateIssueStatus(issueId: String, status: IssueStatus) {
        viewModelScope.launch {
            repository.updateIssueStatus(issueId, status)
            showSnackbar("$issueId → ${status.label}")
        }
    }

    fun createIssue(
        projectId: String,
        title: String,
        description: String,
        assigneeAgentId: String,
        priority: IssuePriority
    ) {
        viewModelScope.launch {
            repository.createIssue(projectId, title, description, assigneeAgentId, priority)
            showSnackbar("Задача поставлена в Paperclip")
        }
    }

    fun restartAgentWithModel(agentId: String, newModel: String) {
        viewModelScope.launch {
            repository.restartAndSwitchAgentModel(agentId, newModel)
            showSnackbar("Агент перезапущен на $newModel")
        }
    }

    fun toggleProjectFocus(projectId: String) {
        viewModelScope.launch {
            repository.toggleProjectFocus(projectId)
        }
    }

    fun updateProjectSkinmorph(projectId: String, score: Int, note: String) {
        viewModelScope.launch {
            repository.updateProjectSkinmorph(projectId, score, note)
            showSnackbar("Оценка Skinmorph сохранена: $score/10")
        }
    }

    fun updateProjectCrmStage(projectId: String, stage: CrmStage) {
        viewModelScope.launch {
            repository.updateProjectCrmStage(projectId, stage)
            showSnackbar("Этап CRM → ${stage.label}")
        }
    }

    fun createProject(
        name: String,
        clientName: String,
        niche: String,
        crmStage: CrmStage,
        domainUrl: String,
        dealAmountRub: Int
    ) {
        viewModelScope.launch {
            repository.createProject(name, clientName, niche, crmStage, domainUrl, dealAmountRub)
            showSnackbar("Проект «$name» добавлен в CRM")
        }
    }

    fun syncWithPaperclip(baseUrl: String, token: String) {
        viewModelScope.launch {
            navState.value = navState.value.copy(isSyncing = true)
            val result = repository.syncWithPaperclip(baseUrl, token)
            val msg = result.fold(
                onSuccess = { it },
                onFailure = { err -> err.message?.takeIf { it.isNotBlank() } ?: "Локальный кэш активен: Paperclip недоступен по сети" }
            )
            navState.value = navState.value.copy(isSyncing = false, snackbarMessage = msg)
        }
    }
}

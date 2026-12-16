package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.IssueEntity
import com.example.ui.FirstovViewModel
import com.example.ui.HqTab
import com.example.ui.dialogs.CreateProjectDialog
import com.example.ui.dialogs.CreateTaskDialog
import com.example.ui.dialogs.PaperclipSyncDialog
import com.example.ui.dialogs.ReworkCommentDialog
import com.example.ui.hq.AgentInspectorSheet
import com.example.ui.hq.HqAgentScreen
import com.example.ui.projects.ProjectDetailScreen
import com.example.ui.projects.ProjectsCrmScreen
import com.example.ui.theme.AmberReview
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.EmeraldOnContainer
import com.example.ui.theme.FirstovHqTheme
import com.example.ui.theme.InkMuted
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.ObsidianSurface

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            FirstovHqTheme {
                FirstovHqApp()
            }
        }
    }
}

@Composable
fun FirstovHqApp(
    viewModel: FirstovViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showCreateTaskDialog by remember { mutableStateOf(false) }
    var prefillProjectId by remember { mutableStateOf<String?>(null) }
    var prefillAgentId by remember { mutableStateOf<String?>(null) }
    var reworkTargetIssue by remember { mutableStateOf<IssueEntity?>(null) }
    var showCreateProjectDialog by remember { mutableStateOf(false) }
    var showSyncDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val selectedProjectSummary = remember(uiState.selectedProjectId, uiState.projects) {
        uiState.projects.firstOrNull { it.project.id == uiState.selectedProjectId }
    }

    val inspectedAgent = remember(uiState.selectedAgentId, uiState.agents) {
        uiState.agents.firstOrNull { it.id == uiState.selectedAgentId }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianCanvas)
    ) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianCanvas,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && selectedProjectSummary == null) {
                    NavigationBar(
                        containerColor = ObsidianSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        NavigationBarItem(
                            selected = uiState.selectedTab == HqTab.HQ_AGENTS,
                            onClick = { viewModel.selectTab(HqTab.HQ_AGENTS) },
                            modifier = Modifier.testTag("nav_tab_hq"),
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (uiState.decisions.isNotEmpty()) {
                                            Badge(containerColor = AmberReview, contentColor = ObsidianCanvas) {
                                                Text("${uiState.decisions.size}")
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (uiState.selectedTab == HqTab.HQ_AGENTS) {
                                            Icons.Rounded.Hub
                                        } else {
                                            Icons.Outlined.Hub
                                        },
                                        contentDescription = stringResource(R.string.tab_hq)
                                    )
                                }
                            },
                            label = { Text(stringResource(R.string.tab_hq)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldLive,
                                selectedTextColor = EmeraldOnContainer,
                                indicatorColor = EmeraldContainer,
                                unselectedIconColor = InkMuted,
                                unselectedTextColor = InkMuted
                            )
                        )

                        NavigationBarItem(
                            selected = uiState.selectedTab == HqTab.PROJECTS_CRM,
                            onClick = { viewModel.selectTab(HqTab.PROJECTS_CRM) },
                            modifier = Modifier.testTag("nav_tab_projects"),
                            icon = {
                                Icon(
                                    imageVector = if (uiState.selectedTab == HqTab.PROJECTS_CRM) {
                                        Icons.Rounded.FolderCopy
                                    } else {
                                        Icons.Outlined.FolderCopy
                                    },
                                    contentDescription = stringResource(R.string.tab_projects_crm)
                                )
                            },
                            label = { Text(stringResource(R.string.tab_projects_crm)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldLive,
                                selectedTextColor = EmeraldOnContainer,
                                indicatorColor = EmeraldContainer,
                                unselectedIconColor = InkMuted,
                                unselectedTextColor = InkMuted
                            )
                        )
                    }
                }
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = {
                        prefillProjectId = selectedProjectSummary?.project?.id
                        prefillAgentId = null
                        showCreateTaskDialog = true
                    },
                    modifier = Modifier.testTag("fab_new_task"),
                    containerColor = EmeraldLive,
                    contentColor = ObsidianCanvas,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.fab_new_task),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        NavigationRailItem(
                            selected = uiState.selectedTab == HqTab.HQ_AGENTS,
                            onClick = { viewModel.selectTab(HqTab.HQ_AGENTS) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (uiState.decisions.isNotEmpty()) {
                                            Badge(containerColor = AmberReview, contentColor = ObsidianCanvas) {
                                                Text("${uiState.decisions.size}")
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (uiState.selectedTab == HqTab.HQ_AGENTS) {
                                            Icons.Rounded.Hub
                                        } else {
                                            Icons.Outlined.Hub
                                        },
                                        contentDescription = stringResource(R.string.tab_hq)
                                    )
                                }
                            },
                            label = { Text(stringResource(R.string.tab_hq)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = EmeraldLive,
                                selectedTextColor = EmeraldOnContainer,
                                indicatorColor = EmeraldContainer,
                                unselectedIconColor = InkMuted,
                                unselectedTextColor = InkMuted
                            )
                        )
                        NavigationRailItem(
                            selected = uiState.selectedTab == HqTab.PROJECTS_CRM,
                            onClick = { viewModel.selectTab(HqTab.PROJECTS_CRM) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.selectedTab == HqTab.PROJECTS_CRM) {
                                        Icons.Rounded.FolderCopy
                                    } else {
                                        Icons.Outlined.FolderCopy
                                    },
                                    contentDescription = stringResource(R.string.tab_projects_crm)
                                )
                            },
                            label = { Text(stringResource(R.string.tab_projects_crm)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = EmeraldLive,
                                selectedTextColor = EmeraldOnContainer,
                                indicatorColor = EmeraldContainer,
                                unselectedIconColor = InkMuted,
                                unselectedTextColor = InkMuted
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 860.dp)
                    ) {
                        if (selectedProjectSummary != null) {
                            ProjectDetailScreen(
                                summary = selectedProjectSummary,
                                onBack = { viewModel.closeProject() },
                                onToggleFocus = { viewModel.toggleProjectFocus(it) },
                                onChangeCrmStage = { id, stage -> viewModel.updateProjectCrmStage(id, stage) },
                                onSaveSkinmorph = { id, score, note ->
                                    viewModel.updateProjectSkinmorph(id, score, note)
                                },
                                onApproveIssue = { viewModel.approveIssue(it) },
                                onRequestRework = { reworkTargetIssue = it },
                                onUpdateIssueStatus = { id, status -> viewModel.updateIssueStatus(id, status) },
                                onCreateTaskForProject = { projId ->
                                    prefillProjectId = projId
                                    prefillAgentId = "architect"
                                    showCreateTaskDialog = true
                                }
                            )
                        } else {
                            Crossfade(
                                targetState = uiState.selectedTab,
                                label = "main_tab_crossfade"
                            ) { tab ->
                                when (tab) {
                                    HqTab.HQ_AGENTS -> HqAgentScreen(
                                        uiState = uiState,
                                        onOpenSyncDialog = { showSyncDialog = true },
                                        onInspectAgent = { viewModel.inspectAgent(it) },
                                        onApproveIssue = { viewModel.approveIssue(it) },
                                        onRequestRework = { reworkTargetIssue = it },
                                        onUnblockIssue = { viewModel.unblockIssue(it) },
                                        onQuickRestartAgent = { agent ->
                                            viewModel.restartAgentWithModel(
                                                agentId = agent.id,
                                                newModel = "deepseek-r1-pro-fallback"
                                            )
                                        }
                                    )

                                    HqTab.PROJECTS_CRM -> ProjectsCrmScreen(
                                        uiState = uiState,
                                        onSelectFilter = { viewModel.selectCrmFilter(it) },
                                        onOpenProject = { viewModel.openProject(it) },
                                        onToggleFocus = { viewModel.toggleProjectFocus(it) },
                                        onOpenCreateProject = { showCreateProjectDialog = true }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (inspectedAgent != null) {
        val agentIssues = uiState.issues.filter { it.assigneeAgentId == inspectedAgent.id }
        AgentInspectorSheet(
            agent = inspectedAgent,
            assignedIssues = agentIssues,
            onDismiss = { viewModel.inspectAgent(null) },
            onRestartWithModel = { id, model -> viewModel.restartAgentWithModel(id, model) },
            onAdvanceIssueStatus = { issueId, nextStatus ->
                viewModel.updateIssueStatus(issueId, nextStatus)
            },
            onCreateTaskForAgent = { agentId ->
                prefillProjectId = uiState.projects.firstOrNull()?.project?.id
                prefillAgentId = agentId
                showCreateTaskDialog = true
            }
        )
    }

    if (showCreateTaskDialog) {
        CreateTaskDialog(
            projects = uiState.projects.map { it.project },
            agents = uiState.agents,
            initialProjectId = prefillProjectId,
            initialAgentId = prefillAgentId,
            onDismiss = { showCreateTaskDialog = false },
            onConfirm = { projectId, title, description, agentId, priority ->
                viewModel.createIssue(projectId, title, description, agentId, priority)
            }
        )
    }

    reworkTargetIssue?.let { issue ->
        ReworkCommentDialog(
            issue = issue,
            onDismiss = { reworkTargetIssue = null },
            onConfirm = { comment ->
                viewModel.returnIssueForRework(issue.id, comment)
            }
        )
    }

    if (showCreateProjectDialog) {
        CreateProjectDialog(
            onDismiss = { showCreateProjectDialog = false },
            onConfirm = { name, client, niche, stage, domain, dealRub ->
                viewModel.createProject(name, client, niche, stage, domain, dealRub)
            }
        )
    }

    if (showSyncDialog) {
        PaperclipSyncDialog(
            config = uiState.paperclipConfig,
            isSyncing = uiState.isSyncing,
            onDismiss = { showSyncDialog = false },
            onSync = { url, token ->
                viewModel.syncWithPaperclip(url, token)
            }
        )
    }
}

package com.example.ui.hq

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.AgentEntity
import com.example.data.local.IssueEntity
import com.example.data.model.AgentStatus
import com.example.data.model.AvailableCodeModels
import com.example.data.model.IssueStatus
import com.example.ui.components.StatusPill
import com.example.ui.components.agentStatusColors
import com.example.ui.components.issueStatusColors
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanFlow
import com.example.ui.theme.CyanOnContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianBorderSubtle
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentInspectorSheet(
    agent: AgentEntity,
    assignedIssues: List<IssueEntity>,
    onDismiss: () -> Unit,
    onRestartWithModel: (String, String) -> Unit,
    onAdvanceIssueStatus: (String, IssueStatus) -> Unit,
    onCreateTaskForAgent: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedModel by remember(agent.id, agent.engineModel) {
        mutableStateOf(agent.engineModel)
    }
    val status = AgentStatus.fromRaw(agent.status)
    val (dotColor, bgColor) = agentStatusColors(status)

    val modelChoices = remember(agent.id, agent.engineModel) {
        if (agent.id == "architect") {
            AvailableCodeModels
        } else {
            listOf(agent.engineModel, "Hermes Prime Fallback", "deepseek-v4.1-flash-free").distinct()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = agent.name,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "${agent.roleTitle} • ${agent.telegramHandle}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = status.label,
                    dotColor = dotColor,
                    containerColor = bgColor,
                    contentColor = dotColor
                )
            }

            Surface(
                color = ObsidianSurfaceElevated,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, ObsidianBorderSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "ТЕКУЩИЙ КОНТЕКСТ",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanFlow
                    )
                    Text(
                        text = agent.currentTaskSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Модель / Движок провайдера",
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    modelChoices.forEach { model ->
                        val isSelected = selectedModel == model
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedModel = model },
                            label = {
                                Text(
                                    text = model,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            leadingIcon = if (isSelected) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanContainer,
                                selectedLabelColor = CyanOnContainer,
                                selectedLeadingIconColor = CyanFlow
                            )
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        onRestartWithModel(agent.id, selectedModel)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("inspector_restart_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldLive,
                        contentColor = ObsidianCanvas
                    ),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Применить и перезапустить", style = MaterialTheme.typography.labelLarge)
                }
            }

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onCreateTaskForAgent(agent.id)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("inspector_assign_task_button"),
                border = BorderStroke(1.dp, ObsidianBorder),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddTask,
                    contentDescription = null,
                    tint = CyanFlow,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Поставить задачу на ${agent.name}", style = MaterialTheme.typography.labelLarge)
            }

            HorizontalDivider(color = ObsidianBorderSubtle)

            Text(
                text = "Очередь задач агента (${assignedIssues.size})",
                style = MaterialTheme.typography.titleSmall
            )

            if (assignedIssues.isEmpty()) {
                Text(
                    text = "Активных задач в Paperclip нет",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                assignedIssues.forEach { issue ->
                    val st = IssueStatus.fromRaw(issue.status)
                    val (dot, bg, fg) = issueStatusColors(st)
                    Surface(
                        color = ObsidianCanvas,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, ObsidianBorderSubtle)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = issue.id,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyanFlow
                                )
                                StatusPill(
                                    text = st.label,
                                    dotColor = dot,
                                    containerColor = bg,
                                    contentColor = fg
                                )
                            }
                            Text(
                                text = issue.title,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            val nextAction: Pair<String, IssueStatus>? = when (st) {
                                IssueStatus.TODO, IssueStatus.BACKLOG -> "Запустить в работу" to IssueStatus.IN_PROGRESS
                                IssueStatus.IN_PROGRESS -> "Отправить на QA" to IssueStatus.IN_REVIEW
                                IssueStatus.IN_REVIEW -> "Принять (done)" to IssueStatus.DONE
                                IssueStatus.BLOCKED -> "Снять блокер" to IssueStatus.IN_PROGRESS
                                else -> null
                            }
                            if (nextAction != null) {
                                OutlinedButton(
                                    onClick = { onAdvanceIssueStatus(issue.id, nextAction.second) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    border = BorderStroke(1.dp, ObsidianBorder),
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(nextAction.first, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

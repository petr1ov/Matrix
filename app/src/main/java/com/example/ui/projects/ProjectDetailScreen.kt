package com.example.ui.projects

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.IssueEntity
import com.example.data.model.CrmStage
import com.example.data.model.IssueStatus
import com.example.ui.ProjectSummaryUi
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.agentDisplayName
import com.example.ui.components.crmStageColors
import com.example.ui.components.formatRubles
import com.example.ui.components.issueStatusColors
import com.example.ui.theme.AmberReview
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanFlow
import com.example.ui.theme.CyanOnContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.InkMuted
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianBorderSubtle
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import kotlin.math.roundToInt

@Composable
fun ProjectDetailScreen(
    summary: ProjectSummaryUi,
    onBack: () -> Unit,
    onToggleFocus: (String) -> Unit,
    onChangeCrmStage: (String, CrmStage) -> Unit,
    onSaveSkinmorph: (String, Int, String) -> Unit,
    onApproveIssue: (String) -> Unit,
    onRequestRework: (IssueEntity) -> Unit,
    onUpdateIssueStatus: (String, IssueStatus) -> Unit,
    onCreateTaskForProject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val project = summary.project
    val stage = CrmStage.fromRaw(project.crmStage)
    val (stageDot, _, _) = crmStageColors(stage)

    var scoreSlider by remember(project.id, project.skinmorphScore) {
        mutableFloatStateOf(project.skinmorphScore.toFloat())
    }
    var noteInput by remember(project.id, project.skinmorphNote) {
        mutableStateOf(project.skinmorphNote)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "detail_topbar") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("project_detail_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                    Column {
                        Text(
                            text = project.name,
                            style = MaterialTheme.typography.headlineMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${project.clientName} • ${project.niche}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (project.domainUrl.isNotBlank()) {
                        IconButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(project.domainUrl))
                                    )
                                }
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = stringResource(R.string.cd_open_domain),
                                tint = CyanFlow
                            )
                        }
                    }
                    IconButton(
                        onClick = { onToggleFocus(project.id) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (project.isFocusOfDay) {
                                Icons.Rounded.LocalFireDepartment
                            } else {
                                Icons.Rounded.PushPin
                            },
                            contentDescription = stringResource(R.string.cd_focus_toggle),
                            tint = if (project.isFocusOfDay) AmberReview else InkMuted
                        )
                    }
                }
            }
        }

        // CRM & Progress Card
        item(key = "crm_control_card") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = ObsidianSurface,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, ObsidianBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "СДЕЛКА / КОНТУР",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                            Text(
                                text = "${formatRubles(project.dealAmountRub)} • ${project.telegramBot}",
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldLive
                            )
                        }
                        Text(
                            text = "${(summary.progressFraction * 100).toInt()}%",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = stageDot
                        )
                    }

                    LinearProgressIndicator(
                        progress = { summary.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape),
                        color = stageDot,
                        trackColor = ObsidianSurfaceElevated
                    )

                    Text(
                        text = "Этап в воронке CRM",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CrmStage.entries.forEach { option ->
                            val isSelected = stage == option
                            FilterChip(
                                selected = isSelected,
                                onClick = { onChangeCrmStage(project.id, option) },
                                modifier = Modifier.heightIn(min = 48.dp),
                                label = { Text(option.label, style = MaterialTheme.typography.labelLarge) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanContainer,
                                    selectedLabelColor = CyanOnContainer
                                )
                            )
                        }
                    }
                }
            }
        }

        // Skinmorph Evaluation Card
        item(key = "skinmorph_card") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = ObsidianSurface,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, AmberReview.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Оценка качества (Skinmorph)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${scoreSlider.roundToInt()}/10",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = AmberReview
                        )
                    }

                    Slider(
                        value = scoreSlider,
                        onValueChange = { scoreSlider = it },
                        valueRange = 1f..10f,
                        steps = 8,
                        colors = SliderDefaults.colors(
                            thumbColor = AmberReview,
                            activeTrackColor = AmberReview,
                            inactiveTrackColor = ObsidianSurfaceElevated
                        )
                    )

                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("Почему такая оценка / чего не хватает") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3
                    )

                    Button(
                        onClick = {
                            onSaveSkinmorph(project.id, scoreSlider.roundToInt(), noteInput)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("save_skinmorph_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberReview,
                            contentColor = ObsidianCanvas
                        ),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text("Сохранить оценку ${scoreSlider.roundToInt()}/10", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Add task CTA for this project
        item(key = "add_project_task_row") {
            OutlinedButton(
                onClick = { onCreateTaskForProject(project.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("detail_add_task_button"),
                border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.55f)),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = EmeraldLive,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Поставить задачу по проекту «${project.name}»",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldLive
                )
            }
        }

        // Section 1: Сейчас в работе
        item(key = "sec_active") {
            SectionHeader(
                title = "Сейчас в работе",
                badgeText = "${summary.activeIssues.size}",
                badgeColor = CyanFlow
            )
        }
        if (summary.activeIssues.isEmpty()) {
            item(key = "empty_active") {
                EmptySectionHint("Нет активных задач — запусти задачу из очереди ниже")
            }
        } else {
            items(summary.activeIssues, key = { "active_${it.id}" }) { issue ->
                ProjectIssueCard(
                    issue = issue,
                    onApprove = onApproveIssue,
                    onRework = onRequestRework,
                    onUpdateStatus = onUpdateIssueStatus
                )
            }
        }

        // Section 2: Нужно сделать
        item(key = "sec_next") {
            SectionHeader(
                title = "Нужно сделать",
                badgeText = "${summary.nextIssues.size}",
                badgeColor = AmberReview
            )
        }
        if (summary.nextIssues.isEmpty()) {
            item(key = "empty_next") {
                EmptySectionHint("Очередь пуста")
            }
        } else {
            items(summary.nextIssues, key = { "next_${it.id}" }) { issue ->
                ProjectIssueCard(
                    issue = issue,
                    onApprove = onApproveIssue,
                    onRework = onRequestRework,
                    onUpdateStatus = onUpdateIssueStatus
                )
            }
        }

        // Section 3: Сделано
        item(key = "sec_done") {
            SectionHeader(
                title = "Сделано",
                badgeText = "${summary.doneIssues.size}",
                badgeColor = EmeraldLive
            )
        }
        if (summary.doneIssues.isEmpty()) {
            item(key = "empty_done") {
                EmptySectionHint("Пока нет завершённых задач")
            }
        } else {
            items(summary.doneIssues, key = { "done_${it.id}" }) { issue ->
                ProjectIssueCard(
                    issue = issue,
                    onApprove = onApproveIssue,
                    onRework = onRequestRework,
                    onUpdateStatus = onUpdateIssueStatus
                )
            }
        }
    }
}

@Composable
private fun EmptySectionHint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = InkMuted,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Composable
private fun ProjectIssueCard(
    issue: IssueEntity,
    onApprove: (String) -> Unit,
    onRework: (IssueEntity) -> Unit,
    onUpdateStatus: (String, IssueStatus) -> Unit
) {
    val status = IssueStatus.fromRaw(issue.status)
    val (dot, bg, fg) = issueStatusColors(status)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ObsidianSurface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, ObsidianBorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${issue.id} • ${agentDisplayName(issue.assigneeAgentId)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanFlow
                )
                StatusPill(
                    text = status.label,
                    dotColor = dot,
                    containerColor = bg,
                    contentColor = fg
                )
            }

            Text(
                text = issue.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (issue.description.isNotBlank()) {
                Text(
                    text = issue.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (issue.reviewComment.isNotBlank()) {
                Text(
                    text = issue.reviewComment,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (status == IssueStatus.BLOCKED) CrimsonAlert else AmberReview
                )
            }

            when (status) {
                IssueStatus.IN_REVIEW -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onApprove(issue.id) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldLive,
                                contentColor = ObsidianCanvas
                            ),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Принять", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { onRework(issue) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            border = BorderStroke(1.dp, AmberReview.copy(alpha = 0.5f)),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text("Доработка", style = MaterialTheme.typography.labelLarge, color = AmberReview)
                        }
                    }
                }

                IssueStatus.TODO, IssueStatus.BACKLOG -> {
                    OutlinedButton(
                        onClick = { onUpdateStatus(issue.id, IssueStatus.IN_PROGRESS) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        border = BorderStroke(1.dp, CyanFlow.copy(alpha = 0.5f)),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text("Запустить в работу", style = MaterialTheme.typography.labelLarge, color = CyanFlow)
                    }
                }

                IssueStatus.IN_PROGRESS -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onUpdateStatus(issue.id, IssueStatus.IN_REVIEW) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            border = BorderStroke(1.dp, AmberReview.copy(alpha = 0.5f)),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text("Отправить на QA", style = MaterialTheme.typography.labelLarge, color = AmberReview)
                        }
                        OutlinedButton(
                            onClick = { onUpdateStatus(issue.id, IssueStatus.BLOCKED) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.45f)),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text("Блокер", style = MaterialTheme.typography.labelLarge, color = CrimsonAlert)
                        }
                    }
                }

                IssueStatus.BLOCKED -> {
                    Button(
                        onClick = { onUpdateStatus(issue.id, IssueStatus.IN_PROGRESS) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanFlow,
                            contentColor = ObsidianCanvas
                        ),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text("Снять блокер", style = MaterialTheme.typography.labelLarge)
                    }
                }

                else -> Unit
            }
        }
    }
}

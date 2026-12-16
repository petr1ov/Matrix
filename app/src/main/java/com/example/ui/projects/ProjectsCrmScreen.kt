package com.example.ui.projects

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CrmStage
import com.example.ui.CrmFilter
import com.example.ui.FirstovUiState
import com.example.ui.ProjectSummaryUi
import com.example.ui.components.StatusPill
import com.example.ui.components.agentDisplayName
import com.example.ui.components.crmStageColors
import com.example.ui.components.formatRubles
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.AmberReview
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
import com.example.ui.theme.VioletPrime

@Composable
fun ProjectsCrmScreen(
    uiState: FirstovUiState,
    onSelectFilter: (CrmFilter) -> Unit,
    onOpenProject: (String) -> Unit,
    onToggleFocus: (String) -> Unit,
    onOpenCreateProject: () -> Unit,
    modifier: Modifier = Modifier
) {
    val leadCount = uiState.projects.count { CrmStage.fromRaw(it.project.crmStage) == CrmStage.LEAD }
    val devCount = uiState.projects.count { CrmStage.fromRaw(it.project.crmStage) == CrmStage.IN_DEV }
    val liveCount = uiState.projects.count { CrmStage.fromRaw(it.project.crmStage) == CrmStage.LIVE }
    val flagshipCount = uiState.projects.count {
        CrmStage.fromRaw(it.project.crmStage) == CrmStage.FLAGSHIP || it.project.isFlagship
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "crm_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Проекты и CRM",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Воронка клиентов • Сделано / Сейчас / Дальше",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(
                    onClick = onOpenCreateProject,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("add_project_button"),
                    border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.5f)),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = EmeraldLive,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.action_new_project),
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldLive
                    )
                }
            }
        }

        item(key = "crm_funnel_summary") {
            CrmFunnelStrip(
                totalRub = uiState.totalPipelineRub,
                leadCount = leadCount,
                devCount = devCount,
                liveCount = liveCount,
                flagshipCount = flagshipCount
            )
        }

        item(key = "crm_filters") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val counts = mapOf(
                    CrmFilter.ALL to uiState.projects.size,
                    CrmFilter.LEAD to leadCount,
                    CrmFilter.IN_DEV to devCount,
                    CrmFilter.LIVE to liveCount,
                    CrmFilter.FLAGSHIP to flagshipCount
                )
                CrmFilter.entries.forEach { filter ->
                    val selected = uiState.selectedCrmFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectFilter(filter) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("crm_filter_${filter.name.lowercase()}"),
                        label = {
                            Text(
                                text = "${filter.label} (${counts[filter] ?: 0})",
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanContainer,
                            selectedLabelColor = CyanOnContainer
                        )
                    )
                }
            }
        }

        if (uiState.filteredProjects.isEmpty()) {
            item(key = "empty_projects") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = ObsidianSurface,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, ObsidianBorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "В этом этапе пока нет проектов",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Добавь новый проект или смени фильтр воронки",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.filteredProjects, key = { it.project.id }) { summary ->
                ProjectThreeTimeCard(
                    summary = summary,
                    onClick = { onOpenProject(summary.project.id) },
                    onToggleFocus = { onToggleFocus(summary.project.id) }
                )
            }
        }
    }
}

@Composable
private fun CrmFunnelStrip(
    totalRub: Int,
    leadCount: Int,
    devCount: Int,
    liveCount: Int,
    flagshipCount: Int
) {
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
                Text(
                    text = "ПОРТФЕЛЬ КЛИЕНТОВ (ESPOCRM)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatRubles(totalRub),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = EmeraldLive
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FunnelStepPill("Лид/КП", leadCount, AmberReview, Modifier.weight(1f))
                FunnelStepPill("В работе", devCount, CyanFlow, Modifier.weight(1f))
                FunnelStepPill("На проде", liveCount, EmeraldLive, Modifier.weight(1f))
                FunnelStepPill("Флагман", flagshipCount, VioletPrime, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FunnelStepPill(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.10f),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProjectThreeTimeCard(
    summary: ProjectSummaryUi,
    onClick: () -> Unit,
    onToggleFocus: () -> Unit
) {
    val context = LocalContext.current
    val project = summary.project
    val stage = CrmStage.fromRaw(project.crmStage)
    val (stageDot, stageBg, stageFg) = crmStageColors(stage)
    val percent = (summary.progressFraction * 100).toInt()

    val borderColor = if (project.isFocusOfDay) {
        AmberReview.copy(alpha = 0.55f)
    } else {
        ObsidianBorder
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("project_card_${project.id}")
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        color = ObsidianSurface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            // Header: Title + Client + Focus Toggle + Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (project.isFocusOfDay) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = AmberReview,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = project.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "${project.clientName} • ${project.niche}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = AmberContainer,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AmberReview.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = "${project.skinmorphScore}/10",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberOnContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleFocus,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("focus_toggle_${project.id}")
                    ) {
                        Icon(
                            imageVector = if (project.isFocusOfDay) {
                                Icons.Rounded.LocalFireDepartment
                            } else {
                                Icons.Rounded.PushPin
                            },
                            contentDescription = stringResource(R.string.cd_focus_toggle),
                            tint = if (project.isFocusOfDay) AmberReview else InkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Stage + Deal Value + Progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = stage.label,
                    dotColor = stageDot,
                    containerColor = stageBg,
                    contentColor = stageFg
                )
                Text(
                    text = "${formatRubles(project.dealAmountRub)} • $percent%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LinearProgressIndicator(
                progress = { summary.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = stageDot,
                trackColor = ObsidianSurfaceElevated
            )

            // 3-Time Summary Matrix: Сделано / Сейчас / Дальше
            Surface(
                color = ObsidianCanvas.copy(alpha = 0.85f),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, ObsidianBorderSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    ThreeTimeRow(
                        icon = Icons.Rounded.CheckCircle,
                        tint = EmeraldLive,
                        label = "Сделано (${summary.doneIssues.size})",
                        text = summary.doneIssues.firstOrNull()?.title ?: "Пока нет закрытых задач"
                    )
                    val activeTask = summary.activeIssues.firstOrNull()
                    ThreeTimeRow(
                        icon = Icons.Rounded.Schedule,
                        tint = CyanFlow,
                        label = "Сейчас (${summary.activeIssues.size})",
                        text = if (activeTask != null) {
                            "${activeTask.title} • ${agentDisplayName(activeTask.assigneeAgentId)}"
                        } else {
                            "Нет активной задачи"
                        }
                    )
                    ThreeTimeRow(
                        icon = Icons.Rounded.RadioButtonUnchecked,
                        tint = InkMuted,
                        label = "Дальше (${summary.nextIssues.size})",
                        text = summary.nextIssues.firstOrNull()?.title ?: "Очередь пуста"
                    )
                }
            }

            // Footer: Live Domain + Open Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (project.domainUrl.isNotBlank()) {
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(project.domainUrl))
                                    )
                                }
                            },
                        color = ObsidianSurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ObsidianBorderSubtle)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = stringResource(R.string.cd_open_domain),
                                tint = CyanFlow,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = project.domainUrl.removePrefix("https://"),
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanOnContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    Text(
                        text = project.telegramBot,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Управлять",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldLive
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = EmeraldLive,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ThreeTimeRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String,
    text: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            modifier = Modifier.width(86.dp),
            maxLines = 1
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

package com.example.ui.hq

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ActivityLogEntity
import com.example.data.local.AgentEntity
import com.example.data.local.IssueEntity
import com.example.data.model.AgentStatus
import com.example.data.model.IssueStatus
import com.example.ui.DecisionItem
import com.example.ui.FirstovUiState
import com.example.ui.components.KpiBentoTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.agentDisplayName
import com.example.ui.components.agentStatusColors
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.AmberReview
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonOnContainer
import com.example.ui.theme.CyanFlow
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.EmeraldOnContainer
import com.example.ui.theme.InkMuted
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianBorderSubtle
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.VioletPrime
import java.util.Locale

@Composable
fun HqAgentScreen(
    uiState: FirstovUiState,
    onOpenSyncDialog: () -> Unit,
    onInspectAgent: (String) -> Unit,
    onApproveIssue: (String) -> Unit,
    onRequestRework: (IssueEntity) -> Unit,
    onUnblockIssue: (String) -> Unit,
    onQuickRestartAgent: (AgentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "hq_hero") {
            HqHeroHeader(
                uiState = uiState,
                onOpenSyncDialog = onOpenSyncDialog
            )
        }

        item(key = "decisions_header") {
            SectionHeader(
                title = stringResource(R.string.section_decisions),
                badgeText = if (uiState.decisions.isEmpty()) "0" else "${uiState.decisions.size}",
                badgeColor = if (uiState.decisions.isEmpty()) EmeraldLive else AmberReview,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        if (uiState.decisions.isEmpty()) {
            item(key = "all_clear") {
                AllClearBanner(modifier = Modifier.padding(horizontal = 16.dp))
            }
        } else {
            items(uiState.decisions, key = { it.key }) { item ->
                DecisionCard(
                    decision = item,
                    onApprove = onApproveIssue,
                    onRework = onRequestRework,
                    onUnblock = onUnblockIssue,
                    onRestartAgent = onQuickRestartAgent,
                    onInspectAgent = onInspectAgent,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        item(key = "agent_map_header") {
            SectionHeader(
                title = stringResource(R.string.section_agent_map),
                badgeText = "${uiState.activeAgentsCount}/${uiState.agents.size} активны",
                badgeColor = CyanFlow,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        item(key = "agent_topology") {
            AgentPipelineTopologyCard(
                agents = uiState.agents,
                issues = uiState.issues,
                onAgentClick = onInspectAgent,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        item(key = "live_feed_header") {
            SectionHeader(
                title = stringResource(R.string.section_live_feed),
                badgeText = "LIVE",
                badgeColor = EmeraldLive,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        items(uiState.activityLogs.take(8), key = { "log_${it.id}" }) { log ->
            ActivityLogRow(
                log = log,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun HqHeroHeader(
    uiState: FirstovUiState,
    onOpenSyncDialog: () -> Unit
) {
    val isConnected = uiState.paperclipConfig?.isConnected == true
    val avgScoreFormatted = String.format(Locale.US, "%.1f", uiState.avgSkinmorph)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hq_backdrop_1797256666613),
            contentDescription = stringResource(R.string.cd_hq_backdrop),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianCanvas.copy(alpha = 0.58f),
                            ObsidianCanvas.copy(alpha = 0.88f),
                            ObsidianCanvas
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "FIRSTOV HQ",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Пульт управления агентами и конвейером",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    modifier = Modifier
                        .testTag("paperclip_sync_button")
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenSyncDialog),
                    color = if (isConnected) EmeraldContainer else ObsidianSurfaceElevated.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isConnected) EmeraldLive.copy(alpha = 0.5f) else ObsidianBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isConnected) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                            contentDescription = stringResource(R.string.cd_sync_paperclip),
                            tint = if (isConnected) EmeraldLive else CyanFlow,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isConnected) "Paperclip OK" else "Paperclip",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isConnected) EmeraldOnContainer else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiBentoTile(
                    label = "Агенты",
                    value = "${uiState.activeAgentsCount}/${uiState.agents.size}",
                    accent = EmeraldLive,
                    modifier = Modifier.weight(1f)
                )
                KpiBentoTile(
                    label = "В потоке",
                    value = "${uiState.activeIssuesCount}",
                    accent = CyanFlow,
                    modifier = Modifier.weight(1f)
                )
                KpiBentoTile(
                    label = "На проде",
                    value = "${uiState.liveProjectsCount}",
                    accent = VioletPrime,
                    modifier = Modifier.weight(1f)
                )
                KpiBentoTile(
                    label = "Skinmorph",
                    value = "$avgScoreFormatted",
                    accent = AmberReview,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AllClearBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = EmeraldContainer.copy(alpha = 0.65f),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = EmeraldLive,
                modifier = Modifier.size(28.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.all_clear_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldOnContainer
                )
                Text(
                    text = stringResource(R.string.all_clear_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DecisionCard(
    decision: DecisionItem,
    onApprove: (String) -> Unit,
    onRework: (IssueEntity) -> Unit,
    onUnblock: (String) -> Unit,
    onRestartAgent: (AgentEntity) -> Unit,
    onInspectAgent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = when (decision) {
        is DecisionItem.StuckAgent -> CrimsonAlert
        is DecisionItem.ReviewIssue -> AmberReview
        is DecisionItem.BlockedIssue -> CrimsonAlert
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ObsidianSurface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (decision) {
                is DecisionItem.StuckAgent -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = "ЗАВИС • ${decision.agent.elapsedMinutes} МИН",
                            dotColor = CrimsonAlert,
                            containerColor = CrimsonContainer,
                            contentColor = CrimsonOnContainer
                        )
                        Text(
                            text = decision.agent.engineModel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "${decision.agent.name}: модель не отвечает",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = decision.agent.currentTaskSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onRestartAgent(decision.agent) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("restart_agent_${decision.agent.id}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CrimsonAlert,
                                contentColor = Color.White
                            ),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Fallback-модель", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { onInspectAgent(decision.agent.id) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            border = BorderStroke(1.dp, ObsidianBorder),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text("Выбрать", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                is DecisionItem.ReviewIssue -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = "IN REVIEW • ${decision.issue.id}",
                            dotColor = AmberReview,
                            containerColor = AmberContainer,
                            contentColor = AmberOnContainer
                        )
                        Text(
                            text = decision.projectName,
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanFlow
                        )
                    }
                    Text(
                        text = decision.issue.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    AnimatedVisibility(visible = decision.issue.reviewComment.isNotBlank()) {
                        Text(
                            text = decision.issue.reviewComment,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onApprove(decision.issue.id) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("approve_issue_${decision.issue.id}"),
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
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_approve),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        OutlinedButton(
                            onClick = { onRework(decision.issue) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("rework_issue_${decision.issue.id}"),
                            border = BorderStroke(1.dp, AmberReview.copy(alpha = 0.5f)),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = null,
                                tint = AmberReview,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_rework),
                                style = MaterialTheme.typography.labelLarge,
                                color = AmberOnContainer
                            )
                        }
                    }
                }

                is DecisionItem.BlockedIssue -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = "БЛОКЕР • ${decision.issue.id}",
                            dotColor = CrimsonAlert,
                            containerColor = CrimsonContainer,
                            contentColor = CrimsonOnContainer
                        )
                        Text(
                            text = decision.projectName,
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanFlow
                        )
                    }
                    Text(
                        text = decision.issue.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = decision.issue.reviewComment.ifBlank { decision.issue.description },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { onUnblock(decision.issue.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("unblock_issue_${decision.issue.id}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanFlow,
                            contentColor = ObsidianCanvas
                        ),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_unblock),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AgentPipelineTopologyCard(
    agents: List<AgentEntity>,
    issues: List<IssueEntity>,
    onAgentClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val agentMap = agents.associateBy { it.id }
    val activeIssuesByAgent = issues.filter {
        val st = IssueStatus.fromRaw(it.status)
        st != IssueStatus.DONE && st != IssueStatus.CANCELLED
    }.groupBy { it.assigneeAgentId }

    val transition = rememberInfiniteTransition(label = "pipeline_flow")
    val pulseProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_progress"
    )

    val architectStuck = agentMap["architect"]?.let {
        AgentStatus.fromRaw(it.status) == AgentStatus.STUCK || !it.heartbeatOk
    } == true

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ObsidianSurface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Animated telemetry pipes connecting the 3 pipeline tiers
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

                val neoPos = Offset(w * 0.27f, h * 0.17f)
                val trinityPos = Offset(w * 0.73f, h * 0.17f)
                val morpheusPos = Offset(w * 0.50f, h * 0.45f)
                val architectPos = Offset(w * 0.27f, h * 0.72f)
                val qaPos = Offset(w * 0.73f, h * 0.72f)
                val smithPos = Offset(w * 0.27f, h * 0.92f)
                val pythiaPos = Offset(w * 0.73f, h * 0.92f)

                fun drawLink(start: Offset, end: Offset, color: Color, animated: Boolean) {
                    drawLine(
                        color = color.copy(alpha = 0.28f),
                        start = start,
                        end = end,
                        strokeWidth = 3f,
                        cap = StrokeCap.Round,
                        pathEffect = if (animated) null else dashEffect
                    )
                    if (animated) {
                        val dotX = start.x + (end.x - start.x) * pulseProgress
                        val dotY = start.y + (end.y - start.y) * pulseProgress
                        drawCircle(
                            color = color.copy(alpha = 0.35f),
                            radius = 9f,
                            center = Offset(dotX, dotY)
                        )
                        drawCircle(
                            color = color,
                            radius = 4.5f,
                            center = Offset(dotX, dotY)
                        )
                    }
                }

                // Acquisition -> Commercial -> Prime Hub
                drawLink(neoPos, trinityPos, CyanFlow, animated = true)
                drawLink(trinityPos, morpheusPos, VioletPrime, animated = true)
                // Prime -> Architect -> QA
                drawLink(
                    morpheusPos,
                    architectPos,
                    if (architectStuck) CrimsonAlert else EmeraldLive,
                    animated = !architectStuck
                )
                drawLink(architectPos, qaPos, EmeraldLive, animated = true)
                // Support wings
                drawLink(morpheusPos, smithPos, InkMuted, animated = false)
                drawLink(morpheusPos, pythiaPos, InkMuted, animated = false)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ЛИДЫ → ПРОДАЖИ → ШТАБ → КОД → QA",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Нажми на узел",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanFlow
                    )
                }

                // Tier 1: Neo -> Trinity
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    agentMap["neo"]?.let { agent ->
                        AgentNodeTile(
                            agent = agent,
                            taskCount = activeIssuesByAgent[agent.id]?.size ?: 0,
                            accentOverride = CyanFlow,
                            onClick = { onAgentClick(agent.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    agentMap["trinity"]?.let { agent ->
                        AgentNodeTile(
                            agent = agent,
                            taskCount = activeIssuesByAgent[agent.id]?.size ?: 0,
                            accentOverride = CyanFlow,
                            onClick = { onAgentClick(agent.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Tier 2: Morpheus (Central Orchestrator Hub)
                agentMap["morpheus"]?.let { morpheus ->
                    AgentNodeTile(
                        agent = morpheus,
                        taskCount = activeIssuesByAgent[morpheus.id]?.size ?: 0,
                        accentOverride = VioletPrime,
                        isHeroNode = true,
                        onClick = { onAgentClick(morpheus.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Tier 3: Architect -> QA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    agentMap["architect"]?.let { agent ->
                        AgentNodeTile(
                            agent = agent,
                            taskCount = activeIssuesByAgent[agent.id]?.size ?: 0,
                            accentOverride = if (architectStuck) CrimsonAlert else EmeraldLive,
                            onClick = { onAgentClick(agent.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    agentMap["qa"]?.let { agent ->
                        AgentNodeTile(
                            agent = agent,
                            taskCount = activeIssuesByAgent[agent.id]?.size ?: 0,
                            accentOverride = AmberReview,
                            onClick = { onAgentClick(agent.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Tier 4: Support Wings (Smith + Pythia)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    agentMap["smith"]?.let { agent ->
                        CompactSupportAgentTile(
                            agent = agent,
                            taskCount = activeIssuesByAgent[agent.id]?.size ?: 0,
                            onClick = { onAgentClick(agent.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    agentMap["pythia"]?.let { agent ->
                        CompactSupportAgentTile(
                            agent = agent,
                            taskCount = activeIssuesByAgent[agent.id]?.size ?: 0,
                            onClick = { onAgentClick(agent.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AgentNodeTile(
    agent: AgentEntity,
    taskCount: Int,
    accentOverride: Color,
    isHeroNode: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = AgentStatus.fromRaw(agent.status)
    val (statusDot, _) = agentStatusColors(status)
    val borderColor = when {
        status == AgentStatus.STUCK || status == AgentStatus.ERROR -> CrimsonAlert.copy(alpha = 0.7f)
        isHeroNode -> VioletPrime.copy(alpha = 0.55f)
        else -> ObsidianBorder
    }

    Surface(
        modifier = modifier
            .testTag("agent_node_${agent.id}")
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        color = if (isHeroNode) ObsidianSurfaceElevated else ObsidianCanvas.copy(alpha = 0.92f),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(statusDot)
                    )
                    Text(
                        text = agent.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    color = accentOverride.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "$taskCount зад.",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentOverride,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = agent.roleTitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = agent.currentTaskSummary,
                style = MaterialTheme.typography.bodySmall,
                color = if (status == AgentStatus.STUCK) CrimsonOnContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = if (isHeroNode) 2 else 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = agent.engineModel,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (agent.elapsedMinutes > 0) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${agent.elapsedMinutes}м",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (status == AgentStatus.STUCK) CrimsonAlert else statusDot
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactSupportAgentTile(
    agent: AgentEntity,
    taskCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = AgentStatus.fromRaw(agent.status)
    val (dot, _) = agentStatusColors(status)
    Surface(
        modifier = modifier
            .testTag("agent_node_${agent.id}")
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick),
        color = ObsidianCanvas.copy(alpha = 0.8f),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, ObsidianBorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dot)
                )
                Column {
                    Text(
                        text = agent.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    Text(
                        text = agent.roleTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = "$taskCount",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActivityLogRow(
    log: ActivityLogEntity,
    modifier: Modifier = Modifier
) {
    val badgeColor = when (log.statusTag) {
        "done", "working" -> EmeraldLive
        "in_review", "priority" -> AmberReview
        "stuck", "blocked" -> CrimsonAlert
        "crm", "lead" -> VioletPrime
        else -> CyanFlow
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ObsidianSurface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, ObsidianBorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(badgeColor)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = agentDisplayName(log.fromAgentId),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = badgeColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = agentDisplayName(log.toAgentId),
                            style = MaterialTheme.typography.labelMedium,
                            color = badgeColor
                        )
                    }
                    Text(
                        text = formatRelativeTime(log.timestampMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted
                    )
                }
                Text(
                    text = log.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

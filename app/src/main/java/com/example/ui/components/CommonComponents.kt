package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AgentStatus
import com.example.data.model.CrmStage
import com.example.data.model.IssueStatus
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.AmberReview
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonOnContainer
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanFlow
import com.example.ui.theme.CyanOnContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.EmeraldOnContainer
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianBorderSubtle
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.VioletContainer
import com.example.ui.theme.VioletOnContainer
import com.example.ui.theme.VioletPrime
import java.text.NumberFormat
import java.util.Locale

fun agentStatusColors(status: AgentStatus): Pair<Color, Color> = when (status) {
    AgentStatus.WORKING -> EmeraldLive to EmeraldContainer
    AgentStatus.IDLE -> InkMuted to ObsidianSurfaceElevated
    AgentStatus.STUCK -> AmberReview to AmberContainer
    AgentStatus.ERROR -> CrimsonAlert to CrimsonContainer
}

fun issueStatusColors(status: IssueStatus): Triple<Color, Color, Color> = when (status) {
    IssueStatus.DONE -> Triple(EmeraldLive, EmeraldContainer, EmeraldOnContainer)
    IssueStatus.IN_PROGRESS -> Triple(CyanFlow, CyanContainer, CyanOnContainer)
    IssueStatus.IN_REVIEW -> Triple(AmberReview, AmberContainer, AmberOnContainer)
    IssueStatus.BLOCKED -> Triple(CrimsonAlert, CrimsonContainer, CrimsonOnContainer)
    IssueStatus.TODO -> Triple(VioletPrime, VioletContainer, VioletOnContainer)
    IssueStatus.BACKLOG, IssueStatus.CANCELLED -> Triple(InkMuted, ObsidianSurfaceElevated, InkSecondary)
}

fun crmStageColors(stage: CrmStage): Triple<Color, Color, Color> = when (stage) {
    CrmStage.LIVE -> Triple(EmeraldLive, EmeraldContainer, EmeraldOnContainer)
    CrmStage.IN_DEV -> Triple(CyanFlow, CyanContainer, CyanOnContainer)
    CrmStage.LEAD -> Triple(AmberReview, AmberContainer, AmberOnContainer)
    CrmStage.FLAGSHIP -> Triple(VioletPrime, VioletContainer, VioletOnContainer)
}

fun agentDisplayName(id: String): String = when (id.lowercase(Locale.ROOT)) {
    "morpheus" -> "Морфеус"
    "architect" -> "Архитектор"
    "neo" -> "Нео"
    "trinity" -> "Тринити"
    "qa" -> "QA"
    "smith" -> "Смит"
    "pythia" -> "Пифия"
    else -> id
}

fun formatRubles(amount: Int): String {
    if (amount <= 0) return "Внутренний"
    val formatted = NumberFormat.getIntegerInstance(Locale("ru", "RU")).format(amount)
    return "$formatted ₽"
}

fun formatRelativeTime(timestampMillis: Long): String {
    val diffMinutes = ((System.currentTimeMillis() - timestampMillis) / 60_000L).coerceAtLeast(0L)
    return when {
        diffMinutes < 1L -> "только что"
        diffMinutes < 60L -> "$diffMinutes мин"
        diffMinutes < 1440L -> "${diffMinutes / 60L} ч"
        else -> "${diffMinutes / 1440L} д"
    }
}

@Composable
fun StatusPill(
    text: String,
    dotColor: Color,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun KpiBentoTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, ObsidianBorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    badgeText: String? = null,
    badgeColor: Color = CyanFlow,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (!badgeText.isNullOrBlank()) {
            Surface(
                color = badgeColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.35f))
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelMedium,
                    color = badgeColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

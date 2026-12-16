package com.example.ui.dialogs

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AgentEntity
import com.example.data.local.IssueEntity
import com.example.data.local.PaperclipConfigEntity
import com.example.data.local.ProjectEntity
import com.example.data.model.CrmStage
import com.example.data.model.IssuePriority
import com.example.ui.theme.AmberReview
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanFlow
import com.example.ui.theme.CyanOnContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.ObsidianSurface

@Composable
fun CreateTaskDialog(
    projects: List<ProjectEntity>,
    agents: List<AgentEntity>,
    initialProjectId: String?,
    initialAgentId: String?,
    onDismiss: () -> Unit,
    onConfirm: (projectId: String, title: String, description: String, agentId: String, priority: IssuePriority) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedProjectId by remember {
        mutableStateOf(initialProjectId ?: projects.firstOrNull()?.id ?: "konturstroy")
    }
    var selectedAgentId by remember {
        mutableStateOf(initialAgentId ?: "morpheus")
    }
    var selectedPriority by remember { mutableStateOf(IssuePriority.HIGH) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = { Text("Новая задача в Paperclip", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Что сделать") },
                    placeholder = { Text("Например: настроить экспорт PDF") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Краткий бриф / критерий приёмки") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Проект", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    projects.forEach { proj ->
                        FilterChip(
                            selected = selectedProjectId == proj.id,
                            onClick = { selectedProjectId = proj.id },
                            label = { Text(proj.name, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanContainer,
                                selectedLabelColor = CyanOnContainer
                            )
                        )
                    }
                }

                Text("Исполнитель", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    agents.forEach { agent ->
                        FilterChip(
                            selected = selectedAgentId == agent.id,
                            onClick = { selectedAgentId = agent.id },
                            label = { Text(agent.name, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanContainer,
                                selectedLabelColor = CyanOnContainer
                            )
                        )
                    }
                }

                Text("Приоритет", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IssuePriority.entries.forEach { prio ->
                        FilterChip(
                            selected = selectedPriority == prio,
                            onClick = { selectedPriority = prio },
                            label = { Text(prio.label, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(selectedProjectId, title, description, selectedAgentId, selectedPriority)
                        onDismiss()
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_create_task_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldLive,
                    contentColor = ObsidianCanvas
                )
            ) {
                Text("Поставить", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Отмена")
            }
        }
    )
}

@Composable
fun ReworkCommentDialog(
    issue: IssueEntity,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = { Text("На доработку (${issue.id})", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = issue.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Комментарий для Архитектора") },
                    placeholder = { Text("Что нужно поправить перед приёмкой?") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rework_comment_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(comment)
                    onDismiss()
                },
                modifier = Modifier.heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberReview,
                    contentColor = ObsidianCanvas
                )
            ) {
                Text("Вернуть в todo")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Отмена")
            }
        }
    )
}

@Composable
fun CreateProjectDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, clientName: String, niche: String, stage: CrmStage, domain: String, dealRub: Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var clientName by remember { mutableStateOf("") }
    var niche by remember { mutableStateOf("") }
    var domain by remember { mutableStateOf("") }
    var dealText by remember { mutableStateOf("") }
    var selectedStage by remember { mutableStateOf(CrmStage.LEAD) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = { Text("Новый проект / Клиент", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Название проекта") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("project_name_input")
                )
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it },
                    label = { Text("Клиент") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = niche,
                    onValueChange = { niche = it },
                    label = { Text("Ниша / продукт") },
                    placeholder = { Text("Например: Логистика • Telegram-бот") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dealText,
                    onValueChange = { dealText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Бюджет (₽)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = domain,
                    onValueChange = { domain = it },
                    label = { Text("Домен (опционально)") },
                    placeholder = { Text("https://project.petrfirstov.ru") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Этап воронки", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CrmStage.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStage == st,
                            onClick = { selectedStage = st },
                            label = { Text(st.label, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(
                            name,
                            clientName,
                            niche,
                            selectedStage,
                            domain,
                            dealText.toIntOrNull() ?: 0
                        )
                        onDismiss()
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_create_project_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldLive,
                    contentColor = ObsidianCanvas
                )
            ) {
                Text("Создать")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Отмена")
            }
        }
    )
}

@Composable
fun PaperclipSyncDialog(
    config: PaperclipConfigEntity?,
    isSyncing: Boolean,
    onDismiss: () -> Unit,
    onSync: (baseUrl: String, token: String) -> Unit
) {
    var url by remember(config?.baseUrl) {
        mutableStateOf(config?.baseUrl ?: "https://api.157-228-157-79.sslip.io/")
    }
    var token by remember(config?.apiToken) {
        mutableStateOf(config?.apiToken ?: "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = { Text("Подключение Paperclip API", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = config?.lastSyncMessage
                        ?: "Укажи публичный адрес Paperclip (например, https://api.157-228-157-79.sslip.io/) для синхронизации задач и статусов агентов.",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (config?.isConnected == true) EmeraldLive else CyanFlow
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Paperclip Base URL") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("paperclip_url_input")
                )
                OutlinedTextField(
                    value = token,
                    onValueChange = { token = it },
                    label = { Text("Bearer Token (обязательно)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Эндпоинты: /api/companies, /api/companies/:id/agents, /api/companies/:id/issues, /api/companies/:id/activity. При отсутствии сети панель работает с локальным кэшем Room.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSync(url, token) },
                enabled = !isSyncing && url.isNotBlank(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_paperclip_sync_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanFlow,
                    contentColor = ObsidianCanvas
                )
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = ObsidianCanvas
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Синхронизировать")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Закрыть")
            }
        }
    )
}

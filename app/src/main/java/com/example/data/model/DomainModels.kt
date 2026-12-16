package com.example.data.model

enum class AgentStatus(val label: String) {
    WORKING("Работает"),
    IDLE("Ожидает"),
    STUCK("Завис"),
    ERROR("Сбой");

    companion object {
        fun fromRaw(raw: String): AgentStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: IDLE
    }
}

enum class IssueStatus(val apiValue: String, val label: String) {
    BACKLOG("backlog", "Бэклог"),
    TODO("todo", "К выполнению"),
    IN_PROGRESS("in_progress", "В работе"),
    IN_REVIEW("in_review", "На приёмке"),
    BLOCKED("blocked", "Блокер"),
    DONE("done", "Готово"),
    CANCELLED("cancelled", "Отменено");

    companion object {
        fun fromRaw(raw: String): IssueStatus =
            entries.firstOrNull {
                it.apiValue.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true)
            } ?: TODO
    }
}

enum class IssuePriority(val label: String, val weight: Int) {
    CRITICAL("Срочно", 3),
    HIGH("Высокий", 2),
    MEDIUM("Обычный", 1);

    companion object {
        fun fromRaw(raw: String): IssuePriority =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MEDIUM
    }
}

enum class CrmStage(val label: String) {
    LEAD("Лид / КП"),
    IN_DEV("В разработке"),
    LIVE("На проде"),
    FLAGSHIP("Флагман");

    companion object {
        fun fromRaw(raw: String): CrmStage =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: IN_DEV
    }
}

val AvailableCodeModels = listOf(
    "deepseek-v4.1-flash-free",
    "deepseek-r1-pro-fallback",
    "qwen3-coder-32b",
    "claude-sonnet-4 (limit)",
    "gemini-2.5-pro (limit)"
)

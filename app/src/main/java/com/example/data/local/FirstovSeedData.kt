package com.example.data.local

import com.example.data.model.AgentStatus
import com.example.data.model.CrmStage
import com.example.data.model.IssuePriority
import com.example.data.model.IssueStatus

object FirstovSeedData {

    fun defaultAgents(): List<AgentEntity> = listOf(
        AgentEntity(
            id = "neo",
            name = "Нео",
            roleTitle = "Маркетинг / Лиды",
            telegramHandle = "@Neo_marketing_robot",
            engineModel = "Apify + TG/VK/MAX",
            status = AgentStatus.WORKING.name,
            currentTaskSummary = "Парсинг тёплых лидов по стройке и недвижке",
            elapsedMinutes = 11,
            heartbeatOk = true,
            pipelineOrder = 1
        ),
        AgentEntity(
            id = "trinity",
            name = "Тринити",
            roleTitle = "Продажи / EspoCRM",
            telegramHandle = "crm.petrfirstov.ru",
            engineModel = "EspoCRM + КП",
            status = AgentStatus.WORKING.name,
            currentTaskSummary = "КП для Андрея (РОП) и Сергея (коучинг)",
            elapsedMinutes = 6,
            heartbeatOk = true,
            pipelineOrder = 2
        ),
        AgentEntity(
            id = "morpheus",
            name = "Морфеус",
            roleTitle = "Prime / CEO Оркестратор",
            telegramHandle = "@firstov_ai_bot",
            engineModel = "Hermes Prime",
            status = AgentStatus.WORKING.name,
            currentTaskSummary = "Контроль пайплайна КонтурСтрой и очереди Paperclip",
            elapsedMinutes = 4,
            heartbeatOk = true,
            pipelineOrder = 3
        ),
        AgentEntity(
            id = "architect",
            name = "Архитектор",
            roleTitle = "CTO / Код и Деплой",
            telegramHandle = "@Architect_cto_agent",
            engineModel = "deepseek-v4.1-flash-free",
            status = AgentStatus.STUCK.name,
            currentTaskSummary = "Завис heartbeat-run: интеграция карточек объектов КонтурСтрой",
            elapsedMinutes = 47,
            heartbeatOk = false,
            pipelineOrder = 4
        ),
        AgentEntity(
            id = "qa",
            name = "QA-Агент",
            roleTitle = "Проверка / Приёмка",
            telegramHandle = "OpenBot / CI",
            engineModel = "Playwright + Checklist",
            status = AgentStatus.WORKING.name,
            currentTaskSummary = "Smoke-тест модуля застройщиков 2ГИС (42 компании)",
            elapsedMinutes = 9,
            heartbeatOk = true,
            pipelineOrder = 5
        ),
        AgentEntity(
            id = "smith",
            name = "Смит",
            roleTitle = "Личный ассистент",
            telegramHandle = "Hermes Smith",
            engineModel = "Hermes Assistant",
            status = AgentStatus.IDLE.name,
            currentTaskSummary = "Ожидает поручений и напоминаний Петра",
            elapsedMinutes = 0,
            heartbeatOk = true,
            pipelineOrder = 6
        ),
        AgentEntity(
            id = "pythia",
            name = "Пифия",
            roleTitle = "Аналитика / Отчёты",
            telegramHandle = "Hermes Pythia",
            engineModel = "Analytics Engine",
            status = AgentStatus.IDLE.name,
            currentTaskSummary = "Еженедельная сводка воронки готова к просмотру",
            elapsedMinutes = 0,
            heartbeatOk = true,
            pipelineOrder = 7
        )
    )

    fun defaultProjects(now: Long): List<ProjectEntity> = listOf(
        ProjectEntity(
            id = "konturstroy",
            name = "КонтурСтрой",
            clientName = "Евгений",
            niche = "Стройка • CRM + ERP",
            crmStage = CrmStage.IN_DEV.name,
            domainUrl = "https://stroyka.petrfirstov.ru",
            telegramBot = "Hermes: Евгений",
            dealAmountRub = 240_000,
            skinmorphScore = 8,
            skinmorphNote = "Модуль застройщиков 2ГИС (42 компании) готов, ждём приёмку и Google Drive OAuth",
            isFocusOfDay = true,
            isFlagship = false,
            updatedAtMillis = now - 60_000L
        ),
        ProjectEntity(
            id = "rentflow",
            name = "RentFlow",
            clientName = "Валерий",
            niche = "Недвижимость • Авито/Циан",
            crmStage = CrmStage.LIVE.name,
            domainUrl = "https://crm.petrfirstov.ru",
            telegramBot = "Hermes: Валерий",
            dealAmountRub = 120_000,
            skinmorphScore = 9,
            skinmorphNote = "Лидогенерация стабильно работает, можно добавить фильтр дублей",
            isFocusOfDay = false,
            isFlagship = false,
            updatedAtMillis = now - 300_000L
        ),
        ProjectEntity(
            id = "autopost",
            name = "Автопостинг TG",
            clientName = "Игорь",
            niche = "Авто • WeChat → Канал",
            crmStage = CrmStage.LIVE.name,
            domainUrl = "https://crm.petrfirstov.ru",
            telegramBot = "Hermes: Игорь",
            dealAmountRub = 85_000,
            skinmorphScore = 8,
            skinmorphNote = "Посты выходят по расписанию, нужна статистика охватов",
            isFocusOfDay = false,
            isFlagship = false,
            updatedAtMillis = now - 600_000L
        ),
        ProjectEntity(
            id = "fabrika",
            name = "Фабрика здоровья",
            clientName = "Медцентр",
            niche = "Медицина • Каталог и запись",
            crmStage = CrmStage.LIVE.name,
            domainUrl = "https://crm.petrfirstov.ru",
            telegramBot = "@Fabrika_Health_info_bot",
            dealAmountRub = 150_000,
            skinmorphScore = 9,
            skinmorphNote = "Демо-сценарии, каталог врачей и запись работают чисто",
            isFocusOfDay = false,
            isFlagship = false,
            updatedAtMillis = now - 900_000L
        ),
        ProjectEntity(
            id = "rop_tools",
            name = "Инструменты РОП",
            clientName = "Андрей",
            niche = "Продажи • Контроль РОП",
            crmStage = CrmStage.LEAD.name,
            domainUrl = "",
            telegramBot = "EspoCRM: сделка",
            dealAmountRub = 180_000,
            skinmorphScore = 6,
            skinmorphNote = "Согласуем бриф и КП, ждём финальный список метрик от Андрея",
            isFocusOfDay = false,
            isFlagship = false,
            updatedAtMillis = now - 1_200_000L
        ),
        ProjectEntity(
            id = "team_coach",
            name = "Коучинг команды",
            clientName = "Сергей",
            niche = "Эффективность • AI-пуш",
            crmStage = CrmStage.LEAD.name,
            domainUrl = "",
            telegramBot = "EspoCRM: сделка",
            dealAmountRub = 110_000,
            skinmorphScore = 5,
            skinmorphNote = "Тринити готовит КП на standalone aiogram-бота",
            isFocusOfDay = false,
            isFlagship = false,
            updatedAtMillis = now - 1_500_000L
        ),
        ProjectEntity(
            id = "matrix_hq",
            name = "Matrix HQ",
            clientName = "FIRSTOV AI",
            niche = "Флагман • Factory Floor",
            crmStage = CrmStage.FLAGSHIP.name,
            domainUrl = "https://matrix.petrfirstov.ru",
            telegramBot = "@firstov_ai_bot",
            dealAmountRub = 0,
            skinmorphScore = 7,
            skinmorphNote = "Переводим оркестрацию на единую шину Paperclip + watchdog",
            isFocusOfDay = true,
            isFlagship = true,
            updatedAtMillis = now - 180_000L
        ),
        ProjectEntity(
            id = "ai_tutor",
            name = "AI Tutor Engine",
            clientName = "FIRSTOV AI",
            niche = "Флагман • Multi-tenant EdTech",
            crmStage = CrmStage.FLAGSHIP.name,
            domainUrl = "https://prive-club.online",
            telegramBot = "/opt/firstov-tutor",
            dealAmountRub = 0,
            skinmorphScore = 7,
            skinmorphNote = "Базовый multi-tenant движок собран, допиливаем биллинг тенантов",
            isFocusOfDay = false,
            isFlagship = true,
            updatedAtMillis = now - 2_000_000L
        )
    )

    fun defaultIssues(now: Long): List<IssueEntity> = listOf(
        // КонтурСтрой
        IssueEntity(
            id = "PC-101",
            projectId = "konturstroy",
            title = "Парсер застройщиков 2ГИС (42 компании)",
            description = "Загрузить карточки, контакты и объекты 42 застройщиков в КонтурСтрой",
            assigneeAgentId = "qa",
            status = IssueStatus.IN_REVIEW.apiValue,
            priority = IssuePriority.CRITICAL.name,
            reviewComment = "QA: HTTP 200 на stroyka.petrfirstov.ru, все 42 компании отображаются в таблице",
            updatedAtMillis = now - 300_000L
        ),
        IssueEntity(
            id = "PC-102",
            projectId = "konturstroy",
            title = "Интеграция карточек объектов и смет",
            description = "Связка объекта подрядчика со сметой и статусами этапов в React+TS",
            assigneeAgentId = "architect",
            status = IssueStatus.IN_PROGRESS.apiValue,
            priority = IssuePriority.HIGH.name,
            reviewComment = "",
            updatedAtMillis = now - 120_000L
        ),
        IssueEntity(
            id = "PC-103",
            projectId = "konturstroy",
            title = "OAuth Google Drive для Евгения (Composio)",
            description = "Требуется подтверждение OAuth-токена клиента в отдельном изолированном контуре",
            assigneeAgentId = "morpheus",
            status = IssueStatus.BLOCKED.apiValue,
            priority = IssuePriority.HIGH.name,
            reviewComment = "Ждём подтверждение Google-аккаунта клиента Евгения",
            updatedAtMillis = now - 540_000L
        ),
        IssueEntity(
            id = "PC-104",
            projectId = "konturstroy",
            title = "Базовый каркас React+TS и деплой nginx SSL",
            description = "Репозиторий petr1ov/crm-erp развёрнут на stroyka.petrfirstov.ru",
            assigneeAgentId = "architect",
            status = IssueStatus.DONE.apiValue,
            priority = IssuePriority.HIGH.name,
            reviewComment = "PASS — QA подтверждён",
            updatedAtMillis = now - 86_400_000L
        ),
        IssueEntity(
            id = "PC-105",
            projectId = "konturstroy",
            title = "Экспорт смет в PDF и отправка в Telegram",
            description = "Автоматическая генерация коммерческого расчёта по объекту",
            assigneeAgentId = "architect",
            status = IssueStatus.TODO.apiValue,
            priority = IssuePriority.MEDIUM.name,
            reviewComment = "",
            updatedAtMillis = now - 7_200_000L
        ),

        // RentFlow
        IssueEntity(
            id = "PC-106",
            projectId = "rentflow",
            title = "Мониторинг объявлений Авито и Циан (Apify)",
            description = "Ежечасный сбор горячих объектов аренды для Валерия",
            assigneeAgentId = "neo",
            status = IssueStatus.DONE.apiValue,
            priority = IssuePriority.HIGH.name,
            reviewComment = "Стабильно работает на проде",
            updatedAtMillis = now - 172_800_000L
        ),
        IssueEntity(
            id = "PC-107",
            projectId = "rentflow",
            title = "Фильтр дублей и антиспам по риэлторам",
            description = "Отсеивать повторные объявления с разных номеров",
            assigneeAgentId = "qa",
            status = IssueStatus.IN_REVIEW.apiValue,
            priority = IssuePriority.HIGH.name,
            reviewComment = "QA: тест на 250 объявлениях прошёл, отсеяно 34% дублей",
            updatedAtMillis = now - 420_000L
        ),
        IssueEntity(
            id = "PC-108",
            projectId = "rentflow",
            title = "Ежедневная сводка лидов в EspoCRM",
            description = "Автосоздание карточек лидов в воронке Валерия",
            assigneeAgentId = "trinity",
            status = IssueStatus.TODO.apiValue,
            priority = IssuePriority.MEDIUM.name,
            reviewComment = "",
            updatedAtMillis = now - 14_400_000L
        ),

        // Автопостинг TG
        IssueEntity(
            id = "PC-109",
            projectId = "autopost",
            title = "Конвейер WeChat → перевод → Telegram-канал",
            description = "Автоматическая публикация лотов авто с фото и расчётом цены",
            assigneeAgentId = "architect",
            status = IssueStatus.DONE.apiValue,
            priority = IssuePriority.HIGH.name,
            reviewComment = "Работает на проде",
            updatedAtMillis = now - 259_200_000L
        ),
        IssueEntity(
            id = "PC-110",
            projectId = "autopost",
            title = "Аналитика кликов и заявок по постам",
            description = "Сбор метрик конверсии в заявку по маркам авто",
            assigneeAgentId = "pythia",
            status = IssueStatus.TODO.apiValue,
            priority = IssuePriority.MEDIUM.name,
            reviewComment = "",
            updatedAtMillis = now - 28_800_000L
        ),

        // Фабрика здоровья
        IssueEntity(
            id = "PC-111",
            projectId = "fabrika",
            title = "Каталог врачей и онлайн-запись в боте",
            description = "@Fabrika_Health_info_bot — полный цикл записи",
            assigneeAgentId = "architect",
            status = IssueStatus.DONE.apiValue,
            priority = IssuePriority.HIGH.name,
            reviewComment = "Принято клиентом",
            updatedAtMillis = now - 200_000_000L
        ),
        IssueEntity(
            id = "PC-112",
            projectId = "fabrika",
            title = "Контент-план прогрева на месяц",
            description = "Сетка публикаций и напоминаний пациентам",
            assigneeAgentId = "neo",
            status = IssueStatus.IN_PROGRESS.apiValue,
            priority = IssuePriority.MEDIUM.name,
            reviewComment = "",
            updatedAtMillis = now - 3_600_000L
        ),

        // Инструменты РОП
        IssueEntity(
            id = "PC-113",
            projectId = "rop_tools",
            title = "КП и технический бриф для Андрея",
            description = "Согласовать интеграцию звонков и KPI-дашборда РОП",
            assigneeAgentId = "trinity",
            status = IssueStatus.IN_PROGRESS.apiValue,
            priority = IssuePriority.HIGH.name,
            reviewComment = "",
            updatedAtMillis = now - 1_800_000L
        ),
        IssueEntity(
            id = "PC-114",
            projectId = "rop_tools",
            title = "Прототип транскрибации звонков менеджеров",
            description = "Разбор скрипта продаж и скоринг диалогов",
            assigneeAgentId = "architect",
            status = IssueStatus.BACKLOG.apiValue,
            priority = IssuePriority.MEDIUM.name,
            reviewComment = "",
            updatedAtMillis = now - 50_000_000L
        ),

        // Коучинг команды
        IssueEntity(
            id = "PC-115",
            projectId = "team_coach",
            title = "Расчёт сметы и КП для Сергея",
            description = "Подготовка предложения на standalone aiogram-бот",
            assigneeAgentId = "trinity",
            status = IssueStatus.TODO.apiValue,
            priority = IssuePriority.MEDIUM.name,
            reviewComment = "",
            updatedAtMillis = now - 10_000_000L
        ),

        // Matrix HQ
        IssueEntity(
            id = "PC-116",
            projectId = "matrix_hq",
            title = "Watchdog зависших heartbeat-runs + fallback моделей",
            description = "Автопроверка OpenCode каждые 5 минут и переключение без ручного SQL",
            assigneeAgentId = "morpheus",
            status = IssueStatus.IN_PROGRESS.apiValue,
            priority = IssuePriority.CRITICAL.name,
            reviewComment = "",
            updatedAtMillis = now - 240_000L
        ),
        IssueEntity(
            id = "PC-117",
            projectId = "matrix_hq",
            title = "Изоляция проектов вне /root и разделение .env",
            description = "Перенос профилей под непривилегированного пользователя",
            assigneeAgentId = "architect",
            status = IssueStatus.TODO.apiValue,
            priority = IssuePriority.CRITICAL.name,
            reviewComment = "",
            updatedAtMillis = now - 900_000L
        ),
        IssueEntity(
            id = "PC-118",
            projectId = "matrix_hq",
            title = "Базовый Factory Floor на matrix.petrfirstov.ru",
            description = "Визуализация конвейера и API Paperclip",
            assigneeAgentId = "architect",
            status = IssueStatus.DONE.apiValue,
            priority = IssuePriority.HIGH.name,
            reviewComment = "Развёрнуто",
            updatedAtMillis = now - 300_000_000L
        ),

        // AI Tutor Engine
        IssueEntity(
            id = "PC-119",
            projectId = "ai_tutor",
            title = "Multi-tenant ядро тьютора (/opt/firstov-tutor)",
            description = "Разделение баз знаний по организациям",
            assigneeAgentId = "architect",
            status = IssueStatus.DONE.apiValue,
            priority = IssuePriority.HIGH.name,
            reviewComment = "Готово",
            updatedAtMillis = now - 250_000_000L
        ),
        IssueEntity(
            id = "PC-120",
            projectId = "ai_tutor",
            title = "Лимиты токенов и панель учеников",
            description = "Контроль прогресса и расходов на каждого клиента",
            assigneeAgentId = "architect",
            status = IssueStatus.TODO.apiValue,
            priority = IssuePriority.MEDIUM.name,
            reviewComment = "",
            updatedAtMillis = now - 40_000_000L
        )
    )

    fun defaultActivityLogs(now: Long): List<ActivityLogEntity> = listOf(
        ActivityLogEntity(
            fromAgentId = "architect",
            toAgentId = "qa",
            projectId = "konturstroy",
            summary = "PC-101 передан на приёмку: 42 застройщика из 2ГИС загружены",
            statusTag = "in_review",
            timestampMillis = now - 300_000L
        ),
        ActivityLogEntity(
            fromAgentId = "morpheus",
            toAgentId = "architect",
            projectId = "konturstroy",
            summary = "PC-102: heartbeat-run без ответа 47 мин (deepseek-v4.1-flash-free)",
            statusTag = "stuck",
            timestampMillis = now - 600_000L
        ),
        ActivityLogEntity(
            fromAgentId = "architect",
            toAgentId = "qa",
            projectId = "rentflow",
            summary = "PC-107 фильтр дублей Авито/Циан готов к подтверждению",
            statusTag = "in_review",
            timestampMillis = now - 1_200_000L
        ),
        ActivityLogEntity(
            fromAgentId = "neo",
            toAgentId = "trinity",
            projectId = "rop_tools",
            summary = "Передан тёплый лид (Андрей, РОП) → создан черновик КП в EspoCRM",
            statusTag = "lead",
            timestampMillis = now - 2_400_000L
        ),
        ActivityLogEntity(
            fromAgentId = "morpheus",
            toAgentId = "morpheus",
            projectId = "matrix_hq",
            summary = "Запущен эпик модернизации: Watchdog + изоляция секретов",
            statusTag = "in_progress",
            timestampMillis = now - 3_600_000L
        )
    )

    fun defaultConfig(): PaperclipConfigEntity = PaperclipConfigEntity(
        id = 1,
        baseUrl = "https://lab.petrfirstov.ru/",
        apiToken = "",
        isConnected = false,
        lastSyncMillis = 0L,
        lastSyncMessage = "Локальный снимок FIRSTOV AI • Нажми для подключения Paperclip API"
    )
}

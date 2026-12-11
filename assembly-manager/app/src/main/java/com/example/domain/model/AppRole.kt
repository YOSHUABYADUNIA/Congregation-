package com.example.domain.model

import com.example.i18n.AppLanguage

enum class AppRole(
    val id: String,
    val labelFr: String,
    val labelEn: String,
    val labelSw: String,
    val isPlatformScope: Boolean = false,
) {
    CENTRAL_ADMIN(
        id = "CENTRAL_ADMIN",
        labelFr = "Administrateur central",
        labelEn = "Central Administrator",
        labelSw = "Msimamizi Mkuu",
        isPlatformScope = true,
    ),
    LOCAL_ADMIN(
        id = "LOCAL_ADMIN",
        labelFr = "Administrateur local",
        labelEn = "Local Administrator",
        labelSw = "Msimamizi wa Kutaniko",
    ),
    COBE(
        id = "COBE",
        labelFr = "Président du collège (COBE)",
        labelEn = "Coordinator (COBE)",
        labelSw = "Mwenyekiti wa Wazee",
    ),
    SECRETARY(
        id = "SECRETARY",
        labelFr = "Secrétaire",
        labelEn = "Secretary",
        labelSw = "Katibu",
    ),
    VCM_COORDINATOR(
        id = "VCM_COORDINATOR",
        labelFr = "Responsable VCM",
        labelEn = "CLM Coordinator",
        labelSw = "Mratibu wa Mkutano",
    ),
    SERVICE_OVERSEER(
        id = "SERVICE_OVERSEER",
        labelFr = "Surveillant de service",
        labelEn = "Service Overseer",
        labelSw = "Mwangalizi wa Utumishi",
    ),
    GROUP_OVERSEER(
        id = "GROUP_OVERSEER",
        labelFr = "Responsable de groupe",
        labelEn = "Group Overseer",
        labelSw = "Mwangalizi wa Kikundi",
    ),
    PUBLISHER(
        id = "PUBLISHER",
        labelFr = "Proclamateur",
        labelEn = "Publisher",
        labelSw = "Mhubiri",
    ),
    AUTHORIZED_USER(
        id = "AUTHORIZED_USER",
        labelFr = "Utilisateur autorisé",
        labelEn = "Authorized User",
        labelSw = "Mtumiaji Aliyeidhinishwa",
    );

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.FR -> labelFr
        AppLanguage.EN -> labelEn
        AppLanguage.SW -> labelSw
    }

    companion object {
        fun fromId(id: String): AppRole = entries.firstOrNull { it.id == id } ?: PUBLISHER
    }
}

enum class AppModule(val key: String) {
    DASHBOARD("dashboard"),
    CONGREGATIONS("congregations"),
    COBE("cobe"),
    VCM("vcm"),
    SECRETARIAT("secretariat"),
    SERVICE("service"),
    TERRITORIES("territories"),
    CALENDAR("calendar"),
    TASKS("tasks"),
    NOTIFICATIONS("notifications"),
    DOCUMENTS("documents"),
    ACCOUNT_SYNC("account_sync"),
}

enum class Permission {
    MANAGE_PLATFORM_CONGREGATIONS,
    MANAGE_LOCAL_USERS_ROLES,
    VIEW_COBE_CONFIDENTIAL,
    WRITE_COBE_CONFIDENTIAL,
    VIEW_VCM,
    WRITE_VCM,
    VIEW_PUBLISHERS_ALL,
    WRITE_PUBLISHERS,
    SUBMIT_OWN_REPORT,
    LOCK_MONTHLY_REPORTS,
    REOPEN_LOCKED_REPORTS,
    MANAGE_SERVICE_GROUPS,
    MANAGE_TERRITORIES,
    VIEW_CALENDAR,
    WRITE_CALENDAR,
    MANAGE_TASKS,
    VIEW_AUDIT_LOGS,
    EXPORT_DOCUMENTS,
}

object RolePermissionMatrix {
    private val rolePermissions: Map<AppRole, Set<Permission>> = mapOf(
        // Central Admin has ZERO automatic access to local confidential records (COBE, publishers, reports)
        AppRole.CENTRAL_ADMIN to setOf(
            Permission.MANAGE_PLATFORM_CONGREGATIONS,
            Permission.VIEW_AUDIT_LOGS,
        ),
        AppRole.LOCAL_ADMIN to setOf(
            Permission.MANAGE_LOCAL_USERS_ROLES,
            Permission.VIEW_VCM,
            Permission.VIEW_CALENDAR,
            Permission.WRITE_CALENDAR,
            Permission.MANAGE_TASKS,
            Permission.VIEW_AUDIT_LOGS,
            Permission.EXPORT_DOCUMENTS,
        ),
        AppRole.COBE to setOf(
            Permission.VIEW_COBE_CONFIDENTIAL,
            Permission.WRITE_COBE_CONFIDENTIAL,
            Permission.VIEW_VCM,
            Permission.WRITE_VCM,
            Permission.VIEW_PUBLISHERS_ALL,
            Permission.VIEW_CALENDAR,
            Permission.WRITE_CALENDAR,
            Permission.MANAGE_TASKS,
            Permission.VIEW_AUDIT_LOGS,
            Permission.EXPORT_DOCUMENTS,
        ),
        AppRole.SECRETARY to setOf(
            Permission.VIEW_PUBLISHERS_ALL,
            Permission.WRITE_PUBLISHERS,
            Permission.LOCK_MONTHLY_REPORTS,
            Permission.REOPEN_LOCKED_REPORTS,
            Permission.VIEW_CALENDAR,
            Permission.WRITE_CALENDAR,
            Permission.MANAGE_TASKS,
            Permission.VIEW_AUDIT_LOGS,
            Permission.EXPORT_DOCUMENTS,
        ),
        AppRole.VCM_COORDINATOR to setOf(
            Permission.VIEW_VCM,
            Permission.WRITE_VCM,
            Permission.VIEW_PUBLISHERS_ALL,
            Permission.VIEW_CALENDAR,
            Permission.WRITE_CALENDAR,
            Permission.MANAGE_TASKS,
            Permission.EXPORT_DOCUMENTS,
        ),
        AppRole.SERVICE_OVERSEER to setOf(
            Permission.VIEW_PUBLISHERS_ALL,
            Permission.MANAGE_SERVICE_GROUPS,
            Permission.MANAGE_TERRITORIES,
            Permission.VIEW_CALENDAR,
            Permission.WRITE_CALENDAR,
            Permission.MANAGE_TASKS,
            Permission.EXPORT_DOCUMENTS,
        ),
        AppRole.GROUP_OVERSEER to setOf(
            Permission.VIEW_PUBLISHERS_ALL,
            Permission.MANAGE_SERVICE_GROUPS,
            Permission.MANAGE_TERRITORIES,
            Permission.SUBMIT_OWN_REPORT,
            Permission.VIEW_CALENDAR,
            Permission.MANAGE_TASKS,
        ),
        AppRole.PUBLISHER to setOf(
            Permission.VIEW_VCM,
            Permission.SUBMIT_OWN_REPORT,
            Permission.VIEW_CALENDAR,
            Permission.MANAGE_TASKS,
        ),
        AppRole.AUTHORIZED_USER to setOf(
            Permission.VIEW_CALENDAR,
        ),
    )

    fun hasPermission(role: AppRole, permission: Permission): Boolean =
        rolePermissions[role]?.contains(permission) == true

    fun visibleModules(role: AppRole, enabledModulesCsv: Set<String>): List<AppModule> {
        val allowedByRole = when (role) {
            AppRole.CENTRAL_ADMIN -> listOf(
                AppModule.DASHBOARD,
                AppModule.CONGREGATIONS,
                AppModule.NOTIFICATIONS,
                AppModule.ACCOUNT_SYNC,
            )
            AppRole.LOCAL_ADMIN -> listOf(
                AppModule.DASHBOARD,
                AppModule.CONGREGATIONS,
                AppModule.VCM,
                AppModule.CALENDAR,
                AppModule.TASKS,
                AppModule.NOTIFICATIONS,
                AppModule.DOCUMENTS,
                AppModule.ACCOUNT_SYNC,
            )
            AppRole.COBE -> listOf(
                AppModule.DASHBOARD,
                AppModule.COBE,
                AppModule.VCM,
                AppModule.SECRETARIAT,
                AppModule.CALENDAR,
                AppModule.TASKS,
                AppModule.NOTIFICATIONS,
                AppModule.DOCUMENTS,
                AppModule.ACCOUNT_SYNC,
            )
            AppRole.SECRETARY -> listOf(
                AppModule.DASHBOARD,
                AppModule.SECRETARIAT,
                AppModule.CALENDAR,
                AppModule.TASKS,
                AppModule.NOTIFICATIONS,
                AppModule.DOCUMENTS,
                AppModule.ACCOUNT_SYNC,
            )
            AppRole.VCM_COORDINATOR -> listOf(
                AppModule.DASHBOARD,
                AppModule.VCM,
                AppModule.CALENDAR,
                AppModule.TASKS,
                AppModule.NOTIFICATIONS,
                AppModule.DOCUMENTS,
                AppModule.ACCOUNT_SYNC,
            )
            AppRole.SERVICE_OVERSEER -> listOf(
                AppModule.DASHBOARD,
                AppModule.SERVICE,
                AppModule.TERRITORIES,
                AppModule.CALENDAR,
                AppModule.TASKS,
                AppModule.NOTIFICATIONS,
                AppModule.DOCUMENTS,
                AppModule.ACCOUNT_SYNC,
            )
            AppRole.GROUP_OVERSEER -> listOf(
                AppModule.DASHBOARD,
                AppModule.SERVICE,
                AppModule.TERRITORIES,
                AppModule.SECRETARIAT,
                AppModule.CALENDAR,
                AppModule.TASKS,
                AppModule.NOTIFICATIONS,
                AppModule.ACCOUNT_SYNC,
            )
            AppRole.PUBLISHER -> listOf(
                AppModule.DASHBOARD,
                AppModule.VCM,
                AppModule.SECRETARIAT,
                AppModule.TERRITORIES,
                AppModule.CALENDAR,
                AppModule.TASKS,
                AppModule.NOTIFICATIONS,
                AppModule.ACCOUNT_SYNC,
            )
            AppRole.AUTHORIZED_USER -> listOf(
                AppModule.DASHBOARD,
                AppModule.CALENDAR,
                AppModule.NOTIFICATIONS,
                AppModule.ACCOUNT_SYNC,
            )
        }
        return allowedByRole.filter { module ->
            module == AppModule.DASHBOARD ||
                module == AppModule.CONGREGATIONS ||
                module == AppModule.ACCOUNT_SYNC ||
                enabledModulesCsv.contains(module.key)
        }
    }
}

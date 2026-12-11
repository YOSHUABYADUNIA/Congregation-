package com.example.data.local

import com.example.domain.model.AppRole

object DemoDataSeeder {
    const val CONG_1_ID = "cong-horizon-nord"
    const val CONG_2_ID = "cong-lumiere-sud"

    suspend fun seedIfEmpty(dao: AssemblyDao) {
        if (dao.countCongregations() > 0) return

        val allModules = "dashboard,cobe,vcm,secretariat,service,territories,calendar,tasks,notifications,documents"
        dao.upsertCongregations(
            listOf(
                CongregationEntity(
                    id = CONG_1_ID,
                    code = "CD-KIN-042",
                    name = "Horizon Nord (Démo)",
                    city = "Kinshasa",
                    country = "RD Congo",
                    address = "Avenue des Acacias 14",
                    status = "active",
                    enabledModulesCsv = allModules,
                ),
                CongregationEntity(
                    id = CONG_2_ID,
                    code = "FR-LYN-018",
                    name = "Lumière Sud (Démo)",
                    city = "Lyon",
                    country = "France",
                    address = "Rue de la République 28",
                    status = "active",
                    enabledModulesCsv = allModules,
                ),
            )
        )

        dao.upsertMemberships(
            listOf(
                MembershipEntity("mem-1", CONG_1_ID, "demo-user", "jean.mukendi@demo.local", "Jean Mukendi", AppRole.COBE.id, "active"),
                MembershipEntity("mem-2", CONG_1_ID, "u-2", "paul.kabila@demo.local", "Paul Kabila", AppRole.SECRETARY.id, "active"),
                MembershipEntity("mem-3", CONG_1_ID, "u-3", "marc.ilunga@demo.local", "Marc Ilunga", AppRole.VCM_COORDINATOR.id, "active"),
                MembershipEntity("mem-4", CONG_1_ID, "u-4", "david.tshisekedi@demo.local", "David Tshibangu", AppRole.SERVICE_OVERSEER.id, "active"),
                MembershipEntity("mem-5", CONG_1_ID, "u-5", "sarah.mBUYI@demo.local", "Sarah Mbuyi", AppRole.PUBLISHER.id, "active"),
                MembershipEntity("mem-6", CONG_2_ID, "demo-user", "claire.moreau@demo.local", "Claire Moreau", AppRole.LOCAL_ADMIN.id, "active"),
                MembershipEntity("mem-7", CONG_2_ID, "u-6", "luc.bernard@demo.local", "Luc Bernard", AppRole.SECRETARY.id, "active"),
            )
        )

        dao.upsertServiceGroups(
            listOf(
                ServiceGroupEntity("grp-1", CONG_1_ID, "Groupe 1 — Centre", "David Tshibangu", "Samuel Kasongo", "Salle du Royaume", "2026-12-12"),
                ServiceGroupEntity("grp-2", CONG_1_ID, "Groupe 2 — Est", "André Kabongo", "Pierre Ntumba", "Domicile Kabongo", "2026-12-19"),
                ServiceGroupEntity("grp-3", CONG_2_ID, "Groupe A — Confluence", "Luc Bernard", "Thomas Petit", "Salle Confluence", "2026-12-14"),
            )
        )

        dao.upsertPublishers(
            listOf(
                PublisherEntity("pub-1", CONG_1_ID, "Jean Mukendi", "M", "publisher", "elder", "grp-1", "+24381000101", "jean.m@demo.local"),
                PublisherEntity("pub-2", CONG_1_ID, "Paul Kabila", "M", "regular_pioneer", "elder", "grp-1", "+24381000102", "paul.k@demo.local"),
                PublisherEntity("pub-3", CONG_1_ID, "Marc Ilunga", "M", "publisher", "ministerial_servant", "grp-1", "+24381000103", "marc.i@demo.local"),
                PublisherEntity("pub-4", CONG_1_ID, "David Tshibangu", "M", "publisher", "elder", "grp-1", "+24381000104", "david.t@demo.local"),
                PublisherEntity("pub-5", CONG_1_ID, "Sarah Mbuyi", "F", "regular_pioneer", "none", "grp-2", "+24381000105", "sarah.m@demo.local"),
                PublisherEntity("pub-6", CONG_1_ID, "Esther Kalala", "F", "auxiliary_pioneer", "none", "grp-2", "+24381000106", "esther.k@demo.local"),
                PublisherEntity("pub-7", CONG_1_ID, "Samuel Kasongo", "M", "publisher", "ministerial_servant", "grp-1", "+24381000107", "samuel.k@demo.local"),
                PublisherEntity("pub-8", CONG_2_ID, "Luc Bernard", "M", "publisher", "elder", "grp-3", "+3361000201", "luc.b@demo.local"),
                PublisherEntity("pub-9", CONG_2_ID, "Marie Laurent", "F", "regular_pioneer", "none", "grp-3", "+3361000202", "marie.l@demo.local"),
            )
        )

        dao.upsertServiceReports(
            listOf(
                ServiceReportEntity("rep-1", CONG_1_ID, "pub-2", "Paul Kabila", "2026-11", true, 52.0, 4, "Pionnier permanent"),
                ServiceReportEntity("rep-2", CONG_1_ID, "pub-5", "Sarah Mbuyi", "2026-11", true, 50.5, 3, "Pionnier permanent"),
                ServiceReportEntity("rep-3", CONG_1_ID, "pub-6", "Esther Kalala", "2026-11", true, 30.0, 2, "Pionnier auxiliaire"),
                ServiceReportEntity("rep-4", CONG_1_ID, "pub-1", "Jean Mukendi", "2026-11", true, null, 2, "Proclamateur actif"),
                ServiceReportEntity("rep-5", CONG_2_ID, "pub-9", "Marie Laurent", "2026-11", true, 51.0, 3, "Pionnier permanent"),
            )
        )

        dao.upsertWeeklyPrograms(
            listOf(
                WeeklyProgramEntity("prog-1", CONG_1_ID, "Semaine du 7 Décembre 2026", "Psaumes 119:1-40", "Jean Mukendi", "Paul Kabila", "David Tshibangu", true),
                WeeklyProgramEntity("prog-2", CONG_2_ID, "Semaine du 7 Décembre 2026", "Psaumes 119:1-40", "Luc Bernard", "Thomas Petit", "Luc Bernard", true),
            )
        )

        dao.upsertVcmAssignments(
            listOf(
                VcmAssignmentEntity("vcm-1", CONG_1_ID, "prog-1", "Joyaux", "Discours : Fidélité et persévérance", 10, "Jean Mukendi", "", "Paul Kabila", true, "confirmed"),
                VcmAssignmentEntity("vcm-2", CONG_1_ID, "prog-1", "Joyaux", "Lecture de la Bible", 4, "Samuel Kasongo", "", "Marc Ilunga", true, "confirmed"),
                VcmAssignmentEntity("vcm-3", CONG_1_ID, "prog-1", "Ministère", "Premier contact (Vidéo & dialogue)", 3, "Sarah Mbuyi", "Esther Kalala", "", false, "pending"),
                VcmAssignmentEntity("vcm-4", CONG_1_ID, "prog-1", "Vie chrétienne", "Besoins locaux et organisation", 15, "Marc Ilunga", "", "David Tshibangu", true, "confirmed"),
                VcmAssignmentEntity("vcm-5", CONG_2_ID, "prog-2", "Joyaux", "Discours d'ouverture", 10, "Luc Bernard", "", "", true, "confirmed"),
            )
        )

        dao.upsertCobeAgendas(
            listOf(
                CobeAgendaEntity(
                    id = "cobe-ag-1",
                    congregationId = CONG_1_ID,
                    title = "Réunion trimestrielle du collège",
                    meetingDate = "2026-12-10",
                    topics = "• Visite du surveillant de circonscription\n• Besoins des groupes de service\n• Entretien de la salle",
                    chairPerson = "Jean Mukendi",
                    openingPrayer = "Paul Kabila",
                    closingPrayer = "David Tshibangu",
                    visitingSpeaker = "Daniel Kalonji (Congr. Ouest)",
                    publicTalkTitle = "Bâtir une foi solide face aux épreuves",
                    isConfidential = true,
                ),
            )
        )

        dao.upsertCobeDecisions(
            listOf(
                CobeDecisionEntity("dec-1", CONG_1_ID, "Planifier la visite des groupes 1 et 2 avant fin décembre", "David Tshibangu", "2026-12-20", "in_progress", true),
                CobeDecisionEntity("dec-2", CONG_1_ID, "Vérifier l'équipement audio et la ventilation de la salle", "Marc Ilunga", "2026-12-12", "todo", true),
            )
        )

        dao.upsertTerritories(
            listOf(
                TerritoryEntity("ter-1", CONG_1_ID, "T-101", "Quartier Gombe — Secteur Nord", "assigned", "Groupe 1 — Centre", "2026-11-15", "2026-08-20", -4.306, 15.302, 65),
                TerritoryEntity("ter-2", CONG_1_ID, "T-102", "Avenue Kasa-Vubu — Bloc B", "available", null, null, "2026-10-30", -4.325, 15.311, 100),
                TerritoryEntity("ter-3", CONG_1_ID, "T-103", "Zone Limete Industrielle", "completed", "Groupe 2 — Est", "2026-09-01", "2026-11-28", -4.342, 15.334, 100),
                TerritoryEntity("ter-4", CONG_2_ID, "LY-01", "Presqu'île — Secteur Ainay", "assigned", "Groupe A — Confluence", "2026-11-10", "2026-07-12", 45.752, 4.826, 45),
            )
        )

        dao.upsertCalendarEvents(
            listOf(
                CalendarEventEntity("cal-1", CONG_1_ID, "Réunion Vie et Ministère", "vcm", "2026-12-09", "18:00", "Salle du Royaume"),
                CalendarEventEntity("cal-2", CONG_1_ID, "Discours public : Daniel Kalonji", "public_talk", "2026-12-13", "09:30", "Salle du Royaume"),
                CalendarEventEntity("cal-3", CONG_1_ID, "Visite Groupe 1 — Centre", "group_visit", "2026-12-12", "15:00", "Salle du Royaume"),
                CalendarEventEntity("cal-4", CONG_1_ID, "Clôture rapports de novembre", "task_deadline", "2026-12-05", "20:00", "Secrétariat"),
                CalendarEventEntity("cal-5", CONG_2_ID, "Réunion hebdomadaire", "vcm", "2026-12-10", "19:30", "Salle Confluence"),
            )
        )

        dao.upsertTasks(
            listOf(
                TaskEntity("tsk-1", CONG_1_ID, "Collecter les rapports manquants de novembre", "Contacter les responsables de groupe", "Paul Kabila", "2026-12-01", "2026-12-05", "high", "in_progress", "3 rapports restants à confirmer."),
                TaskEntity("tsk-2", CONG_1_ID, "Préparer les fiches VCM de décembre", "Confirmer les remplaçants pour la semaine du 14", "Marc Ilunga", "2026-12-02", "2026-12-07", "medium", "todo", ""),
                TaskEntity("tsk-3", CONG_2_ID, "Mettre à jour les limites du territoire LY-01", "Vérifier les nouveaux immeubles", "Luc Bernard", "2026-12-01", "2026-12-15", "low", "todo", ""),
            )
        )

        dao.upsertNotifications(
            listOf(
                NotificationEntity("not-1", CONG_1_ID, "assignment", "Nouvelle attribution VCM", "Discours : Fidélité et persévérance (7 déc.)", false),
                NotificationEntity("not-2", CONG_1_ID, "deadline", "Échéance proche", "Clôture mensuelle des rapports prévue le 5 décembre.", false),
                NotificationEntity("not-3", CONG_1_ID, "meeting", "Réunion du collège (COBE)", "Ordre du jour disponible pour la réunion du 10 décembre.", true),
            )
        )

        dao.upsertDocuments(
            listOf(
                DocumentEntity("doc-1", CONG_1_ID, "Programme VCM — Décembre 2026", "VCM", "PDF", false),
                DocumentEntity("doc-2", CONG_1_ID, "Synthèse Secrétariat — Novembre 2026", "Secrétariat", "CSV", true),
                DocumentEntity("doc-3", CONG_1_ID, "Registre des territoires T-101 à T-103", "Territoires", "PDF", false),
            )
        )

        dao.upsertSupportRequests(
            listOf(
                SupportRequestEntity("sup-1", "CD-KIN-042", "Demande d'activation du module Territoires", "resolved"),
                SupportRequestEntity("sup-2", "FR-LYN-018", "Question sur l'import initial des proclamateurs", "open"),
            )
        )

        dao.insertAuditLog(
            AuditLogEntity(
                id = "aud-1",
                congregationId = CONG_1_ID,
                actorName = "Système Démo",
                actorRole = AppRole.LOCAL_ADMIN.id,
                action = "INIT_DEMO_SPACE",
                entityType = "congregation",
                justification = "Initialisation de l'espace de démonstration local",
            )
        )
    }
}

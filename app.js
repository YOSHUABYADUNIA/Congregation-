(() => {
  "use strict";

  const LANGUAGE_KEY = "assembly-manager-language";
  const REPOSITORY_URL = "https://github.com/YOSHUABYADUNIA/Congregation-";
  const roles = [
    "CENTRAL_ADMIN", "LOCAL_ADMIN", "COBE", "SECRETARY", "VCM_COORDINATOR",
    "SERVICE_OVERSEER", "GROUP_OVERSEER", "PUBLISHER", "AUTHORIZED_USER",
  ];
  const copy = {
    fr: {
      workspace: "ESPACE ACTIF", breadcrumb: "Espace de travail", cloudMode: "Connecté à Supabase",
      loginTitle: "Connexion sécurisée", loginDescription: "Connectez-vous avec le compte qui vous a été attribué par votre administrateur.",
      password: "Mot de passe", signIn: "Se connecter", signOut: "Se déconnecter", accountEmail: "Compte",
      noMembership: "Ce compte n’est associé à aucune congrégation active. Contactez votre administrateur.",
      activeRole: "Rôle attribué", configurationError: "La connexion Supabase n’est pas configurée.",
      loading: "Chargement de votre espace…",
      localMode: "Mode local", demoTitle: "Espace de démonstration",
      demoNotice: " — données fictives conservées uniquement dans ce navigateur. N’y saisissez aucune information réelle ou confidentielle.",
      dashboard: "Tableau de bord", congregations: "Congrégations", cobe: "Collège (COBE)",
      vcm: "Programme VCM", secretariat: "Secrétariat", service: "Groupes de service",
      territories: "Territoires", calendar: "Calendrier", tasks: "Tâches",
      notifications: "Notifications", documents: "Documents", account_sync: "Compte et données",
      navGroup: "GESTION", supportGroup: "OUTILS", welcome: "Bonjour",
      dashboardDescription: "Voici ce qui se passe dans votre espace aujourd’hui.",
      publishers: "Proclamateurs", events: "Événements à venir", pendingAssignments: "Attributions à confirmer",
      activeCongregations: "Actives",
      activeTasks: "Tâches en cours", monthlyReports: "Rapports reçus", openDecisions: "Décisions ouvertes",
      meetings: "À venir", tasksTitle: "Tâches prioritaires", shortcuts: "Accès rapide",
      schedule: "Calendrier prochain", recentNotifications: "Notifications récentes",
      recent: "Voir tout", noUpcoming: "Aucun événement à venir.", noTasks: "Aucune tâche à afficher.",
      add: "Ajouter", export: "Exporter CSV", search: "Rechercher…", name: "Nom",
      role: "Fonction", group: "Groupe", email: "E-mail", status: "Statut",
      date: "Date", time: "Heure", location: "Lieu", title: "Titre", details: "Détails",
      due: "Échéance", assignee: "Responsable", priority: "Priorité", category: "Catégorie",
      assignment: "Attribution", part: "Partie", participant: "Participant", validated: "Validation",
      responsible: "Attribué à", code: "Code", zone: "Zone", lastVisited: "Dernière visite",
      agenda: "Ordre du jour", decisions: "Décisions suivies", confidential: "Contenu confidentiel de démonstration",
      safeNotice: "Accès de démonstration uniquement. Aucun secret ou dossier réel ne doit être saisi ici.",
      monthly: "Rapports mensuels", reportsSubmitted: "Rapports reçus", hours: "Heures",
      studies: "Études", comment: "Commentaire", addPublisher: "Ajouter un proclamateur",
      addEvent: "Ajouter un événement", addTask: "Ajouter une tâche", addDecision: "Ajouter une décision",
      addAgenda: "Ajouter un point", addAssignment: "Ajouter une attribution", addTerritory: "Ajouter un territoire",
      addGroup: "Ajouter un groupe", addReport: "Ajouter un rapport", addCongregation: "Créer une congrégation", member: "Proclamateur",
      confirm: "Confirmer", reopen: "À reprendre", markDone: "Terminer", markRead: "Marquer comme lu",
      available: "Disponible", assigned: "Attribué", completed: "Terminé", todo: "À faire",
      inProgress: "En cours", high: "Haute", medium: "Moyenne", low: "Basse", open: "Ouvert",
      noResults: "Aucun résultat.", save: "Enregistrer", cancel: "Annuler", close: "Fermer",
      delete: "Supprimer", settings: "Préférences", language: "Langue", demoRole: "Rôle de démonstration",
      congregation: "Congrégation", dataTools: "Données sur cet appareil", backup: "Télécharger une sauvegarde JSON",
      reset: "Réinitialiser les données de démonstration", resetConfirm: "Réinitialiser les données locales de démonstration ? Cette action est irréversible.",
      offline: "Mode hors ligne disponible après le premier chargement.",
      localStorage: "Les données sont enregistrées dans le navigateur, sur cet appareil uniquement.",
      notSecurity: "Les rôles de cette démonstration ne protègent pas les données. N’utilisez pas de données réelles ou confidentielles.",
      centralPrivacy: "Le rôle administrateur central n’affiche pas les données locales des congrégations.",
      congregationsCount: "Congrégations actives", codeTable: "Code", city: "Ville", country: "Pays",
      module: "Module", actions: "Actions", yes: "Oui", no: "Non",
      accountMessage: "Aucune connexion Supabase n’est configurée dans cette version Web.",
      recordAdded: "Élément ajouté.", recordUpdated: "Mise à jour enregistrée.",
      recordDeleted: "Élément supprimé.", saved: "Sauvegarde téléchargée.",
      resetDone: "Données de démonstration réinitialisées.", readOnly: "Cette section est en lecture seule pour ce rôle.",
      androidNote: "Télécharger l’application Android", source: "Code source sur GitHub",
      roleLabels: ["Administrateur central", "Administrateur local", "Président du collège (COBE)", "Secrétaire", "Responsable VCM", "Surveillant de service", "Responsable de groupe", "Proclamateur", "Utilisateur autorisé"],
      demoRoleLabels: ["Admin central", "Admin local", "COBE", "Secrétaire", "Responsable VCM", "Surveillant service", "Responsable groupe", "Proclamateur", "Utilisateur autorisé"],
      days: ["dim.", "lun.", "mar.", "mer.", "jeu.", "ven.", "sam."],
    },
    en: {
      workspace: "ACTIVE SPACE", breadcrumb: "Workspace", cloudMode: "Connected to Supabase",
      loginTitle: "Secure sign in", loginDescription: "Sign in with the account provided by your administrator.",
      password: "Password", signIn: "Sign in", signOut: "Sign out", accountEmail: "Account",
      noMembership: "This account is not associated with an active congregation. Contact your administrator.",
      activeRole: "Assigned role", configurationError: "Supabase is not configured.",
      loading: "Loading your workspace…",
      localMode: "Local mode", demoTitle: "Demo workspace",
      demoNotice: " — fictional data stored only in this browser. Do not enter real or confidential information.",
      dashboard: "Dashboard", congregations: "Congregations", cobe: "Elders (COBE)",
      vcm: "Meeting program", secretariat: "Secretariat", service: "Service groups",
      territories: "Territories", calendar: "Calendar", tasks: "Tasks",
      notifications: "Notifications", documents: "Documents", account_sync: "Account and data",
      navGroup: "MANAGEMENT", supportGroup: "TOOLS", welcome: "Welcome",
      dashboardDescription: "Here is what is happening in your space today.",
      publishers: "Publishers", events: "Upcoming events", pendingAssignments: "Assignments to confirm",
      activeCongregations: "Active",
      activeTasks: "Active tasks", monthlyReports: "Reports received", openDecisions: "Open decisions",
      meetings: "Upcoming", tasksTitle: "Priority tasks", shortcuts: "Quick access",
      schedule: "Upcoming calendar", recentNotifications: "Recent notifications",
      recent: "View all", noUpcoming: "No upcoming events.", noTasks: "No tasks to show.",
      add: "Add", export: "Export CSV", search: "Search…", name: "Name",
      role: "Role", group: "Group", email: "Email", status: "Status",
      date: "Date", time: "Time", location: "Location", title: "Title", details: "Details",
      due: "Due date", assignee: "Assigned to", priority: "Priority", category: "Category",
      assignment: "Assignment", part: "Part", participant: "Participant", validated: "Validation",
      responsible: "Assigned to", code: "Code", zone: "Area", lastVisited: "Last visited",
      agenda: "Meeting agenda", decisions: "Tracked decisions", confidential: "Confidential demo content",
      safeNotice: "Demo access only. Do not enter secrets or real records here.",
      monthly: "Monthly reports", reportsSubmitted: "Reports received", hours: "Hours",
      studies: "Studies", comment: "Comment", addPublisher: "Add publisher",
      addEvent: "Add event", addTask: "Add task", addDecision: "Add decision",
      addAgenda: "Add agenda item", addAssignment: "Add assignment", addTerritory: "Add territory",
      addGroup: "Add group", addReport: "Add report", addCongregation: "Create congregation", member: "Publisher",
      confirm: "Confirm", reopen: "Reopen", markDone: "Complete", markRead: "Mark as read",
      available: "Available", assigned: "Assigned", completed: "Completed", todo: "To do",
      inProgress: "In progress", high: "High", medium: "Medium", low: "Low", open: "Open",
      noResults: "No results.", save: "Save", cancel: "Cancel", close: "Close",
      delete: "Delete", settings: "Preferences", language: "Language", demoRole: "Demo role",
      congregation: "Congregation", dataTools: "Data on this device", backup: "Download JSON backup",
      reset: "Reset demo data", resetConfirm: "Reset local demo data? This cannot be undone.",
      offline: "Offline mode is available after the first load.",
      localStorage: "Data is stored in this browser, on this device only.",
      notSecurity: "Demo roles do not protect data. Do not use real or confidential data.",
      centralPrivacy: "The central administrator role does not display local congregation records.",
      congregationsCount: "Active congregations", codeTable: "Code", city: "City", country: "Country",
      module: "Module", actions: "Actions", yes: "Yes", no: "No",
      accountMessage: "No Supabase connection is configured in this Web version.",
      recordAdded: "Item added.", recordUpdated: "Changes saved.",
      recordDeleted: "Item deleted.", saved: "Backup downloaded.",
      resetDone: "Demo data reset.", readOnly: "This section is read-only for this role.",
      androidNote: "Download the Android app", source: "Source code on GitHub",
      roleLabels: ["Central administrator", "Local administrator", "Coordinator (COBE)", "Secretary", "Meeting coordinator", "Service overseer", "Group overseer", "Publisher", "Authorized user"],
      demoRoleLabels: ["Central admin", "Local admin", "COBE", "Secretary", "Meeting coordinator", "Service overseer", "Group overseer", "Publisher", "Authorized user"],
      days: ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"],
    },
    sw: {
      workspace: "ENEO INAYOTUMIKA", breadcrumb: "Eneo la kazi", cloudMode: "Imeunganishwa na Supabase",
      loginTitle: "Ingia kwa usalama", loginDescription: "Tumia akaunti uliyopewa na msimamizi wako.",
      password: "Nenosiri", signIn: "Ingia", signOut: "Ondoka", accountEmail: "Akaunti",
      noMembership: "Akaunti hii haijaunganishwa na kutaniko linalotumika. Wasiliana na msimamizi wako.",
      activeRole: "Jukumu ulilopewa", configurationError: "Supabase haijawekwa.",
      loading: "Inapakia eneo lako…",
      localMode: "Hali ya ndani", demoTitle: "Eneo la majaribio",
      demoNotice: " — data ya mfano imehifadhiwa katika kivinjari hiki tu. Usiweke taarifa halisi au za siri.",
      dashboard: "Dashibodi", congregations: "Makutaniko", cobe: "Baraza (COBE)",
      vcm: "Programu ya mkutano", secretariat: "Uk sekretari", service: "Vikundi vya huduma",
      territories: "Maeneo", calendar: "Kalenda", tasks: "Kazi",
      notifications: "Arifa", documents: "Nyaraka", account_sync: "Akaunti na data",
      navGroup: "USIMAMIZI", supportGroup: "VIFAA", welcome: "Karibu",
      dashboardDescription: "Haya ndiyo yanayoendelea katika eneo lako leo.",
      publishers: "Wahubiri", events: "Matukio yajayo", pendingAssignments: "Sehemu za kuthibitisha",
      activeCongregations: "Yanayotumika",
      activeTasks: "Kazi zinazoendelea", monthlyReports: "Ripoti zilizopokewa", openDecisions: "Maamuzi wazi",
      meetings: "Yajayo", tasksTitle: "Kazi muhimu", shortcuts: "Ufikiaji wa haraka",
      schedule: "Kalenda ijayo", recentNotifications: "Arifa za hivi karibuni",
      recent: "Tazama zote", noUpcoming: "Hakuna tukio lijalo.", noTasks: "Hakuna kazi za kuonyesha.",
      add: "Ongeza", export: "Hamisha CSV", search: "Tafuta…", name: "Jina",
      role: "Jukumu", group: "Kikundi", email: "Barua pepe", status: "Hali",
      date: "Tarehe", time: "Saa", location: "Mahali", title: "Kichwa", details: "Maelezo",
      due: "Mwisho", assignee: "Mhusika", priority: "Kipaumbele", category: "Aina",
      assignment: "Sehemu", part: "Sehemu", participant: "Mshiriki", validated: "Uthibitisho",
      responsible: "Amepewa", code: "Msimbo", zone: "Eneo", lastVisited: "Ziara ya mwisho",
      agenda: "Ajenda", decisions: "Maamuzi yanayofuatiliwa", confidential: "Maudhui ya siri ya majaribio",
      safeNotice: "Ufikiaji wa majaribio tu. Usiweke siri au rekodi halisi hapa.",
      monthly: "Ripoti za mwezi", reportsSubmitted: "Ripoti zilizopokewa", hours: "Saa",
      studies: "Masomo", comment: "Maoni", addPublisher: "Ongeza mhubiri",
      addEvent: "Ongeza tukio", addTask: "Ongeza kazi", addDecision: "Ongeza uamuzi",
      addAgenda: "Ongeza ajenda", addAssignment: "Ongeza sehemu", addTerritory: "Ongeza eneo",
      addGroup: "Ongeza kikundi", addReport: "Ongeza ripoti", addCongregation: "Unda kutaniko", member: "Mhubiri",
      confirm: "Thibitisha", reopen: "Fungua tena", markDone: "Kamilisha", markRead: "Weka kuwa imesomwa",
      available: "Inapatikana", assigned: "Imepangiwa", completed: "Imekamilika", todo: "Kufanya",
      inProgress: "Inaendelea", high: "Juu", medium: "Kati", low: "Chini", open: "Wazi",
      noResults: "Hakuna matokeo.", save: "Hifadhi", cancel: "Ghairi", close: "Funga",
      delete: "Futa", settings: "Mapendeleo", language: "Lugha", demoRole: "Jukumu la majaribio",
      congregation: "Kutaniko", dataTools: "Data kwenye kifaa hiki", backup: "Pakua nakala ya JSON",
      reset: "Weka upya data ya majaribio", resetConfirm: "Weka upya data ya majaribio? Haiwezi kutenduliwa.",
      offline: "Hali ya nje ya mtandao inapatikana baada ya kupakia mara ya kwanza.",
      localStorage: "Data imehifadhiwa kwenye kivinjari hiki na kifaa hiki tu.",
      notSecurity: "Majukumu ya majaribio hayalindi data. Usitumie data halisi au ya siri.",
      centralPrivacy: "Msimamizi mkuu haonyeshi rekodi za ndani za makutaniko.",
      congregationsCount: "Makutaniko yanayotumika", codeTable: "Msimbo", city: "Jiji", country: "Nchi",
      module: "Sehemu", actions: "Vitendo", yes: "Ndiyo", no: "Hapana",
      accountMessage: "Muunganisho wa Supabase haujawekwa katika toleo hili la Wavuti.",
      recordAdded: "Kipengee kimeongezwa.", recordUpdated: "Mabadiliko yamehifadhiwa.",
      recordDeleted: "Kipengee kimefutwa.", saved: "Nakala imepakuliwa.",
      resetDone: "Data ya majaribio imewekwa upya.", readOnly: "Sehemu hii inasomwa tu kwa jukumu hili.",
      androidNote: "Pakua programu ya Android", source: "Msimbo kwenye GitHub",
      roleLabels: ["Msimamizi mkuu", "Msimamizi wa kutaniko", "Mwenyekiti wa Wazee", "Katibu", "Mratibu wa mkutano", "Mwangalizi wa huduma", "Mwangalizi wa kikundi", "Mhubiri", "Mtumiaji aliyeidhinishwa"],
      demoRoleLabels: ["Msimamizi mkuu", "Msimamizi wa eneo", "COBE", "Katibu", "Mratibu wa mkutano", "Mwangalizi wa huduma", "Mwangalizi wa kikundi", "Mhubiri", "Mtumiaji aliyeidhinishwa"],
      days: ["Jumap.", "Jumatatu", "Jumanne", "Jumatano", "Alhamisi", "Ijumaa", "Jumamosi"],
    },
  };

  const moduleIcons = {
    dashboard: "⌂", congregations: "▦", cobe: "◈", vcm: "▤", secretariat: "☷",
    service: "♧", territories: "⌖", calendar: "▦", tasks: "✓", notifications: "♧",
    documents: "▧", account_sync: "⚙",
  };
  const roleModules = {
    CENTRAL_ADMIN: ["dashboard", "congregations", "notifications", "account_sync"],
    LOCAL_ADMIN: ["dashboard", "congregations", "vcm", "calendar", "tasks", "notifications", "documents", "account_sync"],
    COBE: ["dashboard", "cobe", "vcm", "secretariat", "calendar", "tasks", "notifications", "documents", "account_sync"],
    SECRETARY: ["dashboard", "secretariat", "calendar", "tasks", "notifications", "documents", "account_sync"],
    VCM_COORDINATOR: ["dashboard", "vcm", "calendar", "tasks", "notifications", "documents", "account_sync"],
    SERVICE_OVERSEER: ["dashboard", "service", "territories", "calendar", "tasks", "notifications", "documents", "account_sync"],
    GROUP_OVERSEER: ["dashboard", "service", "territories", "secretariat", "calendar", "tasks", "notifications", "account_sync"],
    PUBLISHER: ["dashboard", "vcm", "secretariat", "territories", "calendar", "tasks", "notifications", "account_sync"],
    AUTHORIZED_USER: ["dashboard", "calendar", "notifications", "account_sync"],
  };

  const demo = () => ({
    version: 1,
    role: "COBE",
    language: "fr",
    congregationId: "cong-horizon-nord",
    congregations: [
      { id: "cong-horizon-nord", name: "Horizon Nord (Démo)", code: "CD-KIN-042", city: "Kinshasa", country: "RD Congo" },
      { id: "cong-lumiere-sud", name: "Lumière Sud (Démo)", code: "FR-LYN-018", city: "Lyon", country: "France" },
    ],
    publishers: [
      { id: "pub-1", congregationId: "cong-horizon-nord", name: "Jean Mukendi", role: "Ancien", group: "Groupe 1 — Centre", email: "jean.m@demo.local" },
      { id: "pub-2", congregationId: "cong-horizon-nord", name: "Paul Kabila", role: "Pionnier permanent", group: "Groupe 1 — Centre", email: "paul.k@demo.local" },
      { id: "pub-3", congregationId: "cong-horizon-nord", name: "Marc Ilunga", role: "Assistant", group: "Groupe 1 — Centre", email: "marc.i@demo.local" },
      { id: "pub-4", congregationId: "cong-horizon-nord", name: "Sarah Mbuyi", role: "Pionnière permanente", group: "Groupe 2 — Est", email: "sarah.m@demo.local" },
      { id: "pub-5", congregationId: "cong-horizon-nord", name: "Esther Kalala", role: "Pionnière auxiliaire", group: "Groupe 2 — Est", email: "esther.k@demo.local" },
      { id: "pub-6", congregationId: "cong-horizon-nord", name: "Samuel Kasongo", role: "Assistant", group: "Groupe 1 — Centre", email: "samuel.k@demo.local" },
      { id: "pub-7", congregationId: "cong-lumiere-sud", name: "Luc Bernard", role: "Ancien", group: "Groupe A — Confluence", email: "luc.b@demo.local" },
      { id: "pub-8", congregationId: "cong-lumiere-sud", name: "Marie Laurent", role: "Pionnière permanente", group: "Groupe A — Confluence", email: "marie.l@demo.local" },
    ],
    reports: [
      { id: "rep-1", congregationId: "cong-horizon-nord", name: "Paul Kabila", month: "2026-11", hours: "52", studies: "4", comment: "Pionnier permanent" },
      { id: "rep-2", congregationId: "cong-horizon-nord", name: "Sarah Mbuyi", month: "2026-11", hours: "50.5", studies: "3", comment: "Pionnière permanente" },
      { id: "rep-3", congregationId: "cong-horizon-nord", name: "Esther Kalala", month: "2026-11", hours: "30", studies: "2", comment: "Pionnière auxiliaire" },
      { id: "rep-4", congregationId: "cong-horizon-nord", name: "Jean Mukendi", month: "2026-11", hours: "", studies: "2", comment: "Proclamateur actif" },
    ],
    assignments: [
      { id: "vcm-1", congregationId: "cong-horizon-nord", part: "Discours : Fidélité et persévérance", category: "Joyaux", date: "2026-12-07", participant: "Jean Mukendi", validated: true },
      { id: "vcm-2", congregationId: "cong-horizon-nord", part: "Lecture de la Bible", category: "Joyaux", date: "2026-12-07", participant: "Samuel Kasongo", validated: true },
      { id: "vcm-3", congregationId: "cong-horizon-nord", part: "Premier contact (vidéo et dialogue)", category: "Ministère", date: "2026-12-07", participant: "Sarah Mbuyi", validated: false },
      { id: "vcm-4", congregationId: "cong-horizon-nord", part: "Besoins locaux et organisation", category: "Vie chrétienne", date: "2026-12-07", participant: "Marc Ilunga", validated: true },
    ],
    agenda: [
      { id: "ag-1", congregationId: "cong-horizon-nord", title: "Réunion trimestrielle du collège", date: "2026-12-10", details: "Visite du surveillant de circonscription\nBesoins des groupes de service\nEntretien de la salle" },
    ],
    decisions: [
      { id: "dec-1", congregationId: "cong-horizon-nord", title: "Planifier la visite des groupes 1 et 2", owner: "David Tshibangu", due: "2026-12-20", status: "inProgress" },
      { id: "dec-2", congregationId: "cong-horizon-nord", title: "Vérifier l’équipement audio de la salle", owner: "Marc Ilunga", due: "2026-12-12", status: "todo" },
    ],
    groups: [
      { id: "grp-1", congregationId: "cong-horizon-nord", name: "Groupe 1 — Centre", overseer: "David Tshibangu", meetingPlace: "Salle du Royaume" },
      { id: "grp-2", congregationId: "cong-horizon-nord", name: "Groupe 2 — Est", overseer: "André Kabongo", meetingPlace: "Domicile Kabongo" },
      { id: "grp-3", congregationId: "cong-lumiere-sud", name: "Groupe A — Confluence", overseer: "Luc Bernard", meetingPlace: "Salle Confluence" },
    ],
    territories: [
      { id: "ter-1", congregationId: "cong-horizon-nord", code: "T-101", name: "Quartier Gombe — Secteur Nord", status: "assigned", group: "Groupe 1 — Centre", lastVisited: "2026-11-15" },
      { id: "ter-2", congregationId: "cong-horizon-nord", code: "T-102", name: "Avenue Kasa-Vubu — Bloc B", status: "available", group: "", lastVisited: "2026-10-30" },
      { id: "ter-3", congregationId: "cong-horizon-nord", code: "T-103", name: "Zone Limete Industrielle", status: "completed", group: "Groupe 2 — Est", lastVisited: "2026-11-28" },
      { id: "ter-4", congregationId: "cong-lumiere-sud", code: "LY-01", name: "Presqu’île — Secteur Ainay", status: "assigned", group: "Groupe A — Confluence", lastVisited: "2026-11-10" },
    ],
    events: [
      { id: "cal-1", congregationId: "cong-horizon-nord", title: "Réunion Vie et Ministère", date: "2026-12-09", time: "18:00", location: "Salle du Royaume", category: "Réunion" },
      { id: "cal-2", congregationId: "cong-horizon-nord", title: "Discours public : Daniel Kalonji", date: "2026-12-13", time: "09:30", location: "Salle du Royaume", category: "Discours" },
      { id: "cal-3", congregationId: "cong-horizon-nord", title: "Visite du groupe 1 — Centre", date: "2026-12-12", time: "15:00", location: "Salle du Royaume", category: "Visite" },
    ],
    tasks: [
      { id: "tsk-1", congregationId: "cong-horizon-nord", title: "Collecter les rapports manquants de novembre", details: "Contacter les responsables de groupe", assignee: "Paul Kabila", due: "2026-12-05", priority: "high", status: "inProgress" },
      { id: "tsk-2", congregationId: "cong-horizon-nord", title: "Préparer les fiches VCM de décembre", details: "Confirmer les remplaçants pour la semaine du 14", assignee: "Marc Ilunga", due: "2026-12-07", priority: "medium", status: "todo" },
    ],
    notifications: [
      { id: "not-1", congregationId: "cong-horizon-nord", title: "Nouvelle attribution VCM", details: "Discours : Fidélité et persévérance (7 déc.)", read: false },
      { id: "not-2", congregationId: "cong-horizon-nord", title: "Échéance proche", details: "Clôture mensuelle des rapports prévue le 5 décembre.", read: false },
      { id: "not-3", congregationId: "cong-horizon-nord", title: "Réunion du collège (COBE)", details: "Ordre du jour disponible pour le 10 décembre.", read: true },
    ],
    documents: [
      { id: "doc-1", congregationId: "cong-horizon-nord", title: "Programme VCM — Décembre 2026", category: "VCM", format: "CSV" },
      { id: "doc-2", congregationId: "cong-horizon-nord", title: "Synthèse Secrétariat — Novembre 2026", category: "Secrétariat", format: "CSV" },
      { id: "doc-3", congregationId: "cong-horizon-nord", title: "Registre des territoires T-101 à T-103", category: "Territoires", format: "CSV" },
    ],
  });

  const savedLanguage = (() => {
    try {
      const value = localStorage.getItem(LANGUAGE_KEY);
      return ["fr", "en", "sw"].includes(value) ? value : "fr";
    } catch (error) {
      console.error("Could not read the language preference.", error);
      return "fr";
    }
  })();
  let state = {
    version: 1,
    role: null,
    assignedRoles: [],
    language: savedLanguage,
    congregationId: null,
    congregations: [],
    publishers: [],
    reports: [],
    assignments: [],
    agenda: [],
    decisions: [],
    groups: [],
    territories: [],
    events: [],
    tasks: [],
    notifications: [],
    documents: [],
    profile: null,
    userId: null,
  };
  let authUser = null;
  let supabaseClient = null;
  let currentPage = "dashboard";
  let searchTerm = "";
  const content = document.querySelector("#page-content");
  const modalLayer = document.querySelector("#modal-layer");
  const appShell = document.querySelector("#app-shell");
  const authPanel = document.querySelector("#auth-panel");
  const $ = (selector, root = document) => root.querySelector(selector);
  const $$ = (selector, root = document) => [...root.querySelectorAll(selector)];
  const t = (key) => (copy[state.language] || copy.fr)[key] || copy.fr[key] || key;
  const lang = () => copy[state.language] || copy.fr;
  const esc = (value) => String(value ?? "").replace(/[&<>"']/g, (char) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
  })[char]);
  const isCentral = () => state.role === "CENTRAL_ADMIN";
  const activeCongregation = () => state.congregations.find((item) => item.id === state.congregationId) || state.congregations[0];
  const demoUserName = () => state.profile?.full_name || authUser?.email || "";
  const records = (key) => {
    if (isCentral()) return [];
    const scoped = (state[key] || []).filter((item) => item.congregationId === state.congregationId);
    if (key === "reports" && ["PUBLISHER", "GROUP_OVERSEER"].includes(state.role)) {
      return scoped.filter((item) => item.publisherUserId === state.userId);
    }
    return scoped;
  };
  function canEdit(collection) {
    const editableRoles = {
      congregations: ["CENTRAL_ADMIN"],
      agenda: ["COBE"],
      decisions: ["COBE"],
      assignments: ["COBE", "VCM_COORDINATOR"],
      publishers: ["SECRETARY", "LOCAL_ADMIN"],
      reports: ["SECRETARY", "PUBLISHER", "GROUP_OVERSEER"],
      groups: ["SERVICE_OVERSEER", "SECRETARY", "LOCAL_ADMIN"],
      territories: ["SERVICE_OVERSEER", "GROUP_OVERSEER", "SECRETARY"],
      events: ["LOCAL_ADMIN", "COBE", "SECRETARY", "VCM_COORDINATOR", "SERVICE_OVERSEER"],
      tasks: ["LOCAL_ADMIN", "COBE", "SECRETARY", "VCM_COORDINATOR", "SERVICE_OVERSEER", "GROUP_OVERSEER", "PUBLISHER", "AUTHORIZED_USER"],
    };
    return (editableRoles[collection] || []).includes(state.role);
  }
  const canDelete = (collection) => canEdit(collection)
    && ["agenda", "decisions", "assignments", "groups", "territories", "events", "tasks"].includes(collection);
  const availablePages = () => roleModules[state.role] || roleModules.PUBLISHER;
  const hasPage = (page) => availablePages().includes(page);
  const roleLabel = (role = state.role, index = false) => {
    const position = roles.indexOf(role);
    return (index ? lang().demoRoleLabels : lang().roleLabels)[Math.max(position, 0)] || role;
  };
  const currentDate = () => {
    const now = new Date();
    const pad = (value) => String(value).padStart(2, "0");
    return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`;
  };
  const shortDate = (date) => {
    if (!date) return "—";
    const parsed = new Date(`${date}T12:00:00`);
    if (Number.isNaN(parsed.getTime())) return esc(date);
    return new Intl.DateTimeFormat(state.language === "fr" ? "fr-FR" : state.language === "sw" ? "sw" : "en-US", { day: "numeric", month: "short" }).format(parsed);
  };
  const monthDay = (date) => date ? new Date(`${date}T12:00:00`).getDate() : "—";
  const monthName = (date) => date ? new Intl.DateTimeFormat(state.language === "fr" ? "fr-FR" : state.language === "sw" ? "sw" : "en-US", { month: "short" }).format(new Date(`${date}T12:00:00`)).replace(".", "") : "";

  function persist() {
    try {
      localStorage.setItem(LANGUAGE_KEY, state.language);
      return true;
    } catch (error) {
      console.error("Could not save the language preference.", error);
      return false;
    }
  }

  function toast(message) {
    const node = document.createElement("div");
    node.className = "toast";
    node.textContent = message;
    $("#toast-region").append(node);
    window.setTimeout(() => node.remove(), 3200);
  }

  function showLogin(errorMessage = "", showForm = true) {
    appShell.hidden = true;
    authPanel.hidden = false;
    authPanel.innerHTML = `
      <section class="auth-card">
        <div class="brand-mark" aria-hidden="true">A</div>
        <h1>Assembly Manager</h1>
        <p>${esc(t("loginDescription"))}</p>
        ${errorMessage ? `<p class="auth-error" role="alert">${esc(errorMessage)}</p>` : ""}
        ${showForm ? `<form id="login-form">
          <label>${esc(t("email"))}<input name="email" type="email" autocomplete="username" required></label>
          <label>${esc(t("password"))}<input name="password" type="password" autocomplete="current-password" required></label>
          <button class="btn btn-primary" type="submit">${esc(t("signIn"))}</button>
        </form>` : ""}
      </section>`;
  }

  function requireData(result) {
    if (result.error) throw result.error;
    return result.data;
  }

  async function fetchRows(table, congregationId) {
    let request = supabaseClient.from(table).select("*");
    if (congregationId) request = request.eq("congregation_id", congregationId);
    return requireData(await request) || [];
  }

  async function loadCloudWorkspace(user, requestedCongregationId = null) {
    const profileResult = await supabaseClient
      .from("profiles")
      .select("*")
      .eq("id", user.id)
      .maybeSingle();
    let profile = requireData(profileResult);
    if (!profile) {
      profile = requireData(await supabaseClient.from("profiles").upsert({
        id: user.id,
        email: user.email,
        full_name: user.user_metadata?.full_name || user.email?.split("@")[0] || "Utilisateur",
      }).select("*").single());
    }

    const [adminResult, membershipResult] = await Promise.all([
      supabaseClient.from("platform_admins").select("id")
        .eq("user_id", user.id).eq("is_active", true).maybeSingle(),
      supabaseClient.from("congregation_memberships").select("congregation_id")
        .eq("user_id", user.id).eq("status", "active"),
    ]);
    const platformAdmin = requireData(adminResult);
    const memberships = requireData(membershipResult) || [];
    const congregationIds = memberships.map((membership) => membership.congregation_id);
    if (!platformAdmin && congregationIds.length === 0) throw new Error(t("noMembership"));

    const congregationRequest = supabaseClient.from("congregations").select("*");
    const congregationsResult = platformAdmin
      ? await congregationRequest
      : await congregationRequest.in("id", congregationIds);
    const congregations = requireData(congregationsResult) || [];

    const selectedCongregationId = platformAdmin
      ? null
      : congregationIds.includes(requestedCongregationId)
        ? requestedCongregationId
        : congregationIds[0];
    let role = "CENTRAL_ADMIN";
    let userRoles = [];
    let assignedRoles = ["CENTRAL_ADMIN"];
    if (!platformAdmin) {
      const rolesResult = await supabaseClient.from("user_roles")
        .select("congregation_id, role_id")
        .eq("user_id", user.id)
        .eq("congregation_id", selectedCongregationId);
      userRoles = requireData(rolesResult) || [];
      assignedRoles = userRoles.map((item) => item.role_id)
        .filter((item) => roles.includes(item) && item !== "CENTRAL_ADMIN");
      const availableRoles = assignedRoles;
      role = availableRoles[0];
      if (!role) throw new Error(t("noMembership"));
    }

    const tenantId = platformAdmin ? null : selectedCongregationId;
    const [
      agendas, decisions, programs, assignments, publishers, reports,
      groups, territories, events, tasks, notifications, documents,
    ] = await Promise.all([
      fetchRows("meeting_agendas", tenantId),
      fetchRows("meeting_decisions", tenantId),
      fetchRows("weekly_programs", tenantId),
      fetchRows("meeting_assignments", tenantId),
      fetchRows("publishers", tenantId),
      fetchRows("service_reports", tenantId),
      fetchRows("service_groups", tenantId),
      fetchRows("territories", tenantId),
      fetchRows("calendar_events", tenantId),
      fetchRows("tasks", tenantId),
      fetchRows("notifications", tenantId),
      fetchRows("documents", tenantId),
    ]);

    const groupsById = new Map(groups.map((item) => [item.id, item.name]));
    const publishersById = new Map(publishers.map((item) => [item.id, item]));
    const programsById = new Map(programs.map((item) => [item.id, item]));
    state = {
      version: 1,
      role,
      assignedRoles,
      language: ["fr", "en", "sw"].includes(profile.preferred_language)
        ? profile.preferred_language : savedLanguage,
      congregationId: selectedCongregationId || congregations[0]?.id || null,
      congregations: congregations.map((item) => ({
        id: item.id, name: item.name, code: item.code, city: item.city || "", country: item.country || "",
      })),
      publishers: publishers.map((item) => ({
        id: item.id, congregationId: item.congregation_id, userId: item.user_id,
        name: item.full_name, role: item.service_status, group: groupsById.get(item.group_id) || "",
        groupId: item.group_id, email: item.email || "", phone: item.phone || "",
      })),
      reports: reports.map((item) => ({
        id: item.id, congregationId: item.congregation_id, publisherId: item.publisher_id,
        publisherUserId: publishersById.get(item.publisher_id)?.user_id,
        name: publishersById.get(item.publisher_id)?.full_name || "",
        month: item.report_month, hours: item.hours ?? "", studies: item.bible_studies,
        comment: item.remarks || "", participated: item.participated,
      })),
      assignments: assignments.map((item) => ({
        id: item.id, congregationId: item.congregation_id, programId: item.program_id,
        part: item.part_title, category: item.section, date: programsById.get(item.program_id)?.week_start || "",
        participant: item.assignee_name, validated: item.human_validated,
      })),
      agenda: agendas.map((item) => ({
        id: item.id, congregationId: item.congregation_id, title: item.title,
        date: item.meeting_date, details: Array.isArray(item.topics) ? item.topics.join("\n") : "",
      })),
      decisions: decisions.map((item) => ({
        id: item.id, congregationId: item.congregation_id, title: item.summary,
        owner: item.responsible_name, due: item.due_date || "",
        status: item.status === "in_progress" ? "inProgress" : item.status,
      })),
      groups: groups.map((item) => ({
        id: item.id, congregationId: item.congregation_id, name: item.name,
        overseer: item.overseer_name, meetingPlace: item.meeting_location || "",
      })),
      territories: territories.map((item) => ({
        id: item.id, congregationId: item.congregation_id, code: item.territory_code,
        name: item.description, status: item.status, group: groupsById.get(item.assigned_group_id) || "",
        groupId: item.assigned_group_id, lastVisited: item.last_completed_date || "",
      })),
      events: events.map((item) => {
        const startsAt = new Date(item.starts_at);
        const pad = (value) => String(value).padStart(2, "0");
        return {
          id: item.id, congregationId: item.congregation_id, title: item.title,
          date: Number.isNaN(startsAt.getTime()) ? "" : `${startsAt.getFullYear()}-${pad(startsAt.getMonth() + 1)}-${pad(startsAt.getDate())}`,
          time: Number.isNaN(startsAt.getTime()) ? "" : `${pad(startsAt.getHours())}:${pad(startsAt.getMinutes())}`,
          location: item.location || "", category: item.category,
        };
      }),
      tasks: tasks.map((item) => ({
        id: item.id, congregationId: item.congregation_id, title: item.title,
        details: item.description || "", assignee: item.assignee_name,
        due: item.due_date || "", priority: item.priority,
        status: item.status === "in_progress" ? "inProgress" : item.status,
      })),
      notifications: notifications.map((item) => ({
        id: item.id, congregationId: item.congregation_id, title: item.title,
        details: item.body, read: item.is_read, userId: item.user_id,
      })),
      documents: documents.map((item) => ({
        id: item.id, congregationId: item.congregation_id, title: item.title,
        category: item.category, format: item.mime_type,
      })),
      profile,
      userId: user.id,
    };
    authUser = user;
    authPanel.hidden = true;
    appShell.hidden = false;
    currentPage = "dashboard";
    render();
  }

  async function startCloudApp() {
    if (!window.supabase?.createClient
      || !window.NEXT_PUBLIC_SUPABASE_URL
      || !window.NEXT_PUBLIC_SUPABASE_ANON_KEY) {
      showLogin(t("configurationError"), false);
      return;
    }
    supabaseClient = window.supabase.createClient(
      window.NEXT_PUBLIC_SUPABASE_URL,
      window.NEXT_PUBLIC_SUPABASE_ANON_KEY,
    );
    const { data, error } = await supabaseClient.auth.getSession();
    if (error) throw error;
    if (data.session?.user) {
      try {
        await loadCloudWorkspace(data.session.user);
      } catch (loadError) {
        await supabaseClient.auth.signOut();
        showLogin(loadError.message);
        return;
      }
    } else {
      showLogin();
    }
    supabaseClient.auth.onAuthStateChange((event) => {
      if (event === "SIGNED_OUT") {
        authUser = null;
        appShell.hidden = true;
        showLogin();
      }
    });
  }

  function pageTitle(page) {
    return t(page);
  }

  function renderNavigation() {
    const nav = $("#navigation");
    const pages = availablePages();
    nav.innerHTML = `<p class="nav-section">${esc(t("navGroup"))}</p><div class="nav-list">${
      pages.filter((page) => !["documents", "account_sync"].includes(page)).map((page) => `<button class="nav-link ${currentPage === page ? "active" : ""}" type="button" data-page="${page}"><span class="nav-icon" aria-hidden="true">${moduleIcons[page] || "•"}</span><span>${esc(pageTitle(page))}</span></button>`).join("")
    }</div><p class="nav-section">${esc(t("supportGroup"))}</p><div class="nav-list">${
      ["documents", "account_sync"].filter((page) => pages.includes(page)).map((page) => `<button class="nav-link ${currentPage === page ? "active" : ""}" type="button" data-page="${page}"><span class="nav-icon" aria-hidden="true">${moduleIcons[page]}</span><span>${esc(pageTitle(page))}</span></button>`).join("")
    }</div>`;
    const congregationSelect = $("#congregation-select");
    congregationSelect.innerHTML = state.congregations.map((item) => `<option value="${esc(item.id)}" ${item.id === state.congregationId ? "selected" : ""}>${esc(item.name)}</option>`).join("");
    congregationSelect.disabled = isCentral();
    const userName = demoUserName() || state.profile?.email || authUser?.email || "";
    $("#profile-button").innerHTML = `<span class="avatar">${esc(userName.split(" ").map((word) => word[0]).join("").slice(0, 2))}</span><span class="profile-copy"><strong>${esc(userName)}</strong><small>${esc(roleLabel(state.role))}</small></span><span aria-hidden="true">⌄</span>`;
    $("#page-title").textContent = pageTitle(currentPage);
    $("#notification-dot").hidden = !records("notifications").some((item) => !item.read);
    document.documentElement.lang = state.language;
  }

  function pageHeading(title, subtitle, action = "") {
    return `<div class="page-heading"><div><h1>${esc(title)}</h1><p>${esc(subtitle)}</p></div><div class="heading-actions">${action}</div></div>`;
  }

  function button(label, action, primary = false, extra = "") {
    return `<button class="btn ${primary ? "btn-primary" : ""}" type="button" data-action="${esc(action)}" ${extra}>${label}</button>`;
  }

  function stat(label, value, icon, note = "") {
    return `<article class="stat-card"><div class="stat-top"><span>${esc(label)}</span><span class="stat-icon">${icon}</span></div><div class="stat-value">${esc(value)}</div><div class="stat-note">${esc(note)}</div></article>`;
  }

  function eventMarkup(event) {
    return `<div class="event-item"><div class="event-date"><strong>${esc(monthDay(event.date))}</strong><small>${esc(monthName(event.date))}</small></div><div class="event-details"><strong>${esc(event.title)}</strong><small>${esc(shortDate(event.date))} · ${esc(event.time || "—")} · ${esc(event.location || "—")}</small></div></div>`;
  }

  function taskMarkup(task) {
    return `<div class="task-row"><input class="task-check" type="checkbox" data-action="toggle-task" data-id="${esc(task.id)}" ${task.status === "done" ? "checked" : ""} aria-label="${esc(t("markDone"))}: ${esc(task.title)}"><div class="item-copy"><strong>${esc(task.title)}</strong><small>${esc(task.assignee || "—")} · ${esc(t("due"))}: ${esc(shortDate(task.due))}</small></div><span class="task-status ${task.status === "done" ? "status-done" : task.priority === "high" ? "status-open" : "status-pending"}">${esc(task.status === "done" ? t("completed") : t(task.priority) || task.priority)}</span></div>`;
  }

  function renderDashboard() {
    const allEvents = records("events").sort((a, b) => a.date.localeCompare(b.date));
    const tasks = records("tasks").filter((item) => item.status !== "done");
    const assignments = records("assignments");
    const reports = records("reports");
    const topEvents = isCentral() ? [] : allEvents.filter((event) => event.date >= currentDate()).slice(0, 3);
    const modules = availablePages().filter((page) => !["dashboard", "account_sync"].includes(page));
    const cards = isCentral()
      ? `${stat(t("congregationsCount"), state.congregations.length, "▦")}${stat(t("activeCongregations"), state.congregations.length, "✓")}`
      : `${stat(t("publishers"), records("publishers").length, "♧", activeCongregation()?.name || "")}${stat(t("events"), allEvents.length, "▦", t("meetings"))}${stat(t("pendingAssignments"), assignments.filter((item) => !item.validated).length, "▤")}${stat(t("activeTasks"), tasks.length, "✓")}`;
    return `${pageHeading(`${t("welcome")}, ${demoUserName()}`, t("dashboardDescription"))}
      ${isCentral() ? `<div class="info-panel">${esc(t("centralPrivacy"))}</div>` : ""}
      <div class="stat-grid">${cards}</div>
      <div class="dashboard-grid">
        <section class="panel"><div class="panel-heading"><h2>${esc(t("schedule"))}</h2><button type="button" data-page="calendar">${esc(t("recent"))} →</button></div>${topEvents.length ? topEvents.map(eventMarkup).join("") : `<div class="empty-state">${esc(t("noUpcoming"))}</div>`}</section>
        <section class="panel"><div class="panel-heading"><h2>${esc(t("tasksTitle"))}</h2><button type="button" data-page="tasks">${esc(t("recent"))} →</button></div>${isCentral() ? `<div class="empty-state">${esc(t("centralPrivacy"))}</div>` : tasks.length ? tasks.slice(0, 4).map(taskMarkup).join("") : `<div class="empty-state">${esc(t("noTasks"))}</div>`}</section>
      </div>
      <section class="section-spacer"><div class="panel-heading"><h2>${esc(t("shortcuts"))}</h2></div><div class="quick-grid">${modules.map((page) => `<button class="quick-card" type="button" data-page="${page}"><span aria-hidden="true">${moduleIcons[page]}</span><span>${esc(pageTitle(page))}</span></button>`).join("")}</div></section>
      `;
  }

  function filterRows(items, keys) {
    if (!searchTerm) return items;
    const needle = searchTerm.toLocaleLowerCase();
    return items.filter((item) => keys.some((key) => String(item[key] ?? "").toLocaleLowerCase().includes(needle)));
  }

  function tablePage(title, subtitle, actionLabel, actionName, columns, rows, rowKeys = [], emptyLabel = t("noResults")) {
    const filtered = filterRows(rows, rowKeys);
    const collection = columns[0]?.collection;
    return `${pageHeading(title, subtitle, `${button(esc(t("export")), "export-current")}${actionLabel && canEdit(collection) ? button(`＋ ${esc(actionLabel)}`, actionName, true) : ""}`)}
      <section class="table-panel"><div class="table-toolbar"><span class="status-pill status-available">${esc(filtered.length)} · ${esc(title)}</span><input class="search-input" type="search" data-search placeholder="${esc(t("search"))}" value="${esc(searchTerm)}" aria-label="${esc(t("search"))}"></div>
      ${filtered.length ? `<div class="table-wrap"><table><thead><tr>${columns.map((col) => `<th>${esc(col.label)}</th>`).join("")}${canDelete(collection) ? `<th>${esc(t("actions"))}</th>` : ""}</tr></thead><tbody>${filtered.map((row) => `<tr>${columns.map((col) => `<td>${col.render ? col.render(row) : esc(row[col.key])}</td>`).join("")}${canDelete(collection) ? `<td><div class="table-actions"><button class="btn btn-small btn-danger" type="button" data-action="delete-record" data-collection="${esc(collection || "")}" data-id="${esc(row.id)}">${esc(t("delete"))}</button></div></td>` : ""}</tr>`).join("")}</tbody></table></div>` : `<div class="empty-state">${esc(emptyLabel)}</div>`}
      </section>`;
  }

  function renderCongregations() {
    const rows = state.congregations;
    return tablePage(t("congregations"), "Vue d’ensemble des espaces de démonstration.",
      t("addCongregation"), "add-congregation", [
      { label: t("congregation"), key: "name", collection: "congregations" },
      { label: t("codeTable"), key: "code" }, { label: t("city"), key: "city" },
      { label: t("country"), key: "country" },
    ], rows, ["name", "code", "city", "country"]);
  }

  function renderCobe() {
    const agenda = records("agenda");
    const decisions = records("decisions");
    const actions = canEdit("agenda") ? `${button(`＋ ${esc(t("addAgenda"))}`, "add-agenda", true)}${button(`＋ ${esc(t("addDecision"))}`, "add-decision")}` : "";
    return `${pageHeading(t("cobe"), "Ordre du jour et suivi des décisions du collège.", actions)}
      <div class="info-panel confidential-note"><strong>${esc(t("confidential"))}.</strong> ${esc(t("safeNotice"))}</div>
      <div class="two-column section-spacer">
        <section class="panel"><div class="panel-heading"><h2>${esc(t("agenda"))}</h2></div>${agenda.length ? agenda.map((item) => `<article class="agenda-item"><div class="event-date"><strong>${esc(monthDay(item.date))}</strong><small>${esc(monthName(item.date))}</small></div><div class="item-copy"><strong>${esc(item.title)}</strong><small>${esc(shortDate(item.date))}<br>${esc(item.details).replace(/\n/g, "<br>")}</small></div></article>`).join("") : `<div class="empty-state">${esc(t("noResults"))}</div>`}</section>
        <section class="panel"><div class="panel-heading"><h2>${esc(t("decisions"))}</h2></div>${decisions.map((item) => `<div class="decision-item"><div class="item-copy"><strong>${esc(item.title)}</strong><small>${esc(item.owner)} · ${esc(t("due"))}: ${esc(shortDate(item.due))}</small></div>${canEdit("decisions") ? `<button class="btn btn-small" type="button" data-action="toggle-decision" data-id="${esc(item.id)}">${esc(item.status === "done" ? t("completed") : item.status === "inProgress" ? t("inProgress") : t("markDone"))}</button>` : ""}</div>`).join("")}</section>
      </div>`;
  }

  function renderVcm() {
    const rows = records("assignments");
    const cols = [
      { label: t("date"), key: "date", collection: "assignments", render: (row) => esc(shortDate(row.date)) },
      { label: t("category"), key: "category" },
      { label: t("part"), key: "part" },
      { label: t("participant"), key: "participant" },
      { label: t("validated"), key: "validated", render: (row) => `<span class="status-pill ${row.validated ? "status-done" : "status-pending"}">${esc(row.validated ? t("yes") : t("no"))}</span>${!row.validated && canEdit("assignments") ? ` <button class="btn btn-small" type="button" data-action="validate-assignment" data-id="${esc(row.id)}">${esc(t("confirm"))}</button>` : ""}` },
    ];
    const result = tablePage(t("vcm"), "Programme hebdomadaire et validation humaine des attributions.", t("addAssignment"), "add-assignment", cols, rows, ["part", "category", "participant"]);
    return result.replace(/<\/td><\/tr>/g, `</td></tr>`).replace("</section>", `${rows.some((row) => !row.validated) ? `<div class="info-panel">${esc("Une validation humaine est requise avant publication du programme.")}</div>` : ""}</section>`);
  }

  function renderSecretariat() {
    const isLimitedReportViewer = ["PUBLISHER", "GROUP_OVERSEER"].includes(state.role);
    const members = records("publishers");
    const reports = records("reports");
    const memberCols = [
      { label: t("name"), key: "name", collection: "publishers" },
      { label: t("role"), key: "role" }, { label: t("group"), key: "group" }, { label: t("email"), key: "email" },
    ];
    const reportCols = [
      { label: t("member"), key: "name", collection: "reports" },
      { label: t("monthly"), key: "month" }, { label: t("hours"), key: "hours" },
      { label: t("studies"), key: "studies" },
    ];
    const memberPage = isLimitedReportViewer ? `<div class="info-panel">${esc("Votre rôle ne donne accès qu’à votre propre rapport mensuel.")}</div>` : tablePage(t("publishers"), "Registre local de démonstration.", t("addPublisher"), "add-publisher", memberCols, members, ["name", "role", "group", "email"]);
    return `    ${pageHeading(t("secretariat"), "Registre des proclamateurs et synthèse des rapports mensuels.")}
      ${memberPage}
      <div class="section-spacer">${tablePage(t("monthly"), "Données fictives — période de novembre 2026.", t("addReport"), "add-report", reportCols, reports, ["name", "month", "comment"])}</div>`;
  }

  function renderService() {
    const groups = records("groups");
    const cols = [
      { label: t("name"), key: "name", collection: "groups" },
      { label: t("responsible"), key: "overseer" }, { label: t("location"), key: "meetingPlace" },
    ];
    return `${tablePage(t("service"), "Groupes de service et lieux de rendez-vous.", t("addGroup"), "add-group", cols, groups, ["name", "overseer", "meetingPlace"])}`;
  }

  function renderTerritories() {
    const items = records("territories");
    const cards = items.map((item) => `<article class="territory-card"><div class="panel-heading"><span class="status-pill status-${esc(item.status)}">${esc(t(item.status) || item.status)}</span><strong>${esc(item.code)}</strong></div><h3>${esc(item.name)}</h3><p>${esc(item.group || t("available"))} · ${esc(t("lastVisited"))}: ${esc(shortDate(item.lastVisited))}</p><div class="progress-track"><span style="width:${item.status === "completed" ? 100 : item.status === "assigned" ? 60 : 8}%"></span></div></article>`).join("");
    return `${pageHeading(t("territories"), "Suivi de démonstration sans données personnelles de carte.", canEdit("territories") ? button(`＋ ${esc(t("addTerritory"))}`, "add-territory", true) : "")}
      <div class="territory-grid">${cards || `<div class="empty-state">${esc(t("noResults"))}</div>`}</div>
      <div class="info-panel">Les coordonnées précises et données personnelles ne sont pas incluses. <a href="https://www.openstreetmap.org/" target="_blank" rel="noreferrer">Ouvrir OpenStreetMap ↗</a></div>`;
  }

  function renderCalendar() {
    const rows = records("events").sort((a, b) => a.date.localeCompare(b.date));
    const cols = [
      { label: t("date"), key: "date", collection: "events", render: (row) => esc(shortDate(row.date)) },
      { label: t("time"), key: "time" }, { label: t("title"), key: "title" },
      { label: t("category"), key: "category" }, { label: t("location"), key: "location" },
    ];
    return tablePage(t("calendar"), "Événements et rendez-vous de la congrégation.", t("addEvent"), "add-event", cols, rows, ["title", "category", "location", "date"]);
  }

  function renderTasks() {
    const rows = records("tasks");
    const cols = [
      { label: t("title"), key: "title", collection: "tasks" },
      { label: t("assignee"), key: "assignee" },
      { label: t("due"), key: "due", render: (row) => esc(shortDate(row.due)) },
      { label: t("priority"), key: "priority", render: (row) => esc(t(row.priority) || row.priority) },
      { label: t("status"), key: "status", render: (row) => `<span class="status-pill ${row.status === "done" ? "status-done" : row.status === "inProgress" ? "status-open" : "status-pending"}">${esc(t(row.status) || row.status)}</span>` },
    ];
    return tablePage(t("tasks"), "Répartir et suivre les tâches de démonstration.", t("addTask"), "add-task", cols, rows, ["title", "assignee", "details"]);
  }

  function renderNotifications() {
    const items = records("notifications");
    return `${pageHeading(t("notifications"), "Alertes et rappels locaux.", "")}
      <section class="panel">${items.length ? items.map((item) => `<article class="notification-item"><span class="stat-icon">${item.read ? "✓" : "!"}</span><div class="item-copy"><strong>${esc(item.title)}</strong><small>${esc(item.details)}</small></div>${!item.read && item.userId === state.userId ? button(esc(t("markRead")), "mark-read", false, `data-id="${esc(item.id)}"`) : ""}</article>`).join("") : `<div class="empty-state">${esc(t("noResults"))}</div>`}</section>`;
  }

  function renderDocuments() {
    const items = records("documents");
    const cols = [
      { label: t("title"), key: "title", collection: "documents" },
      { label: t("category"), key: "category" }, { label: "Format", key: "format" },
    ];
    return `${tablePage(t("documents"), "Documents enregistrés dans l’espace de la congrégation.", "", "", cols, items, ["title", "category"])}`;
  }

  function renderAccount() {
    return `${pageHeading(t("account_sync"), "Préférences de l’espace et outils locaux.", "")}
      <div class="two-column">
        <section class="settings-card panel"><div class="panel-heading"><h2>${esc(t("settings"))}</h2></div>
          <div class="module-list">
            <label class="module-row"><span><strong>${esc(t("language"))}</strong><small>Français · English · Kiswahili</small></span><select id="language-select" class="search-input" aria-label="${esc(t("language"))}"><option value="fr" ${state.language === "fr" ? "selected" : ""}>Français</option><option value="en" ${state.language === "en" ? "selected" : ""}>English</option><option value="sw" ${state.language === "sw" ? "selected" : ""}>Kiswahili</option></select></label>
            <div class="module-row"><span><strong>${esc(t("accountEmail"))}</strong><small>${esc(authUser?.email || "")}</small></span><span class="status-pill status-available">${esc(t("cloudMode"))}</span></div>
            <div class="module-row"><span><strong>${esc(t("activeRole"))}</strong><small>${esc(isCentral() ? "Administration centrale" : activeCongregation()?.name || "")}</small></span>
              ${state.assignedRoles.length > 1
                ? `<select id="role-select" class="search-input" aria-label="${esc(t("activeRole"))}">${state.assignedRoles.map((role) => `<option value="${esc(role)}" ${state.role === role ? "selected" : ""}>${esc(roleLabel(role))}</option>`).join("")}</select>`
                : `<span>${esc(roleLabel())}</span>`}
            </div>
          </div>
          <div class="info-panel">Les données affichées sont chargées depuis Supabase. L’accès aux lignes est contrôlé par les politiques RLS du projet.</div>
          <button class="btn btn-danger" type="button" data-action="sign-out">${esc(t("signOut"))}</button>
        </section>
        <section class="settings-card panel"><div class="panel-heading"><h2>${esc(t("congregation"))}</h2></div>
          <p>${esc(activeCongregation()?.name || "Administration centrale")}</p>
          <p class="info-panel">Les comptes sont créés et rattachés à une congrégation par un administrateur. L’inscription publique est désactivée.</p>
          <p class="info-panel"><a href="${REPOSITORY_URL}">${esc(t("source"))}</a></p>
        </section>
      </div>`;
  }

  function render() {
    if (!hasPage(currentPage)) currentPage = "dashboard";
    renderNavigation();
    const renderers = {
      dashboard: renderDashboard, congregations: renderCongregations, cobe: renderCobe,
      vcm: renderVcm, secretariat: renderSecretariat, service: renderService,
      territories: renderTerritories, calendar: renderCalendar, tasks: renderTasks,
      notifications: renderNotifications, documents: renderDocuments, account_sync: renderAccount,
    };
    content.innerHTML = (renderers[currentPage] || renderDashboard)();
  }

  function field(name, label, type = "text", options = {}) {
    const full = options.full ? " full" : "";
    let control;
    if (type === "select") {
      control = `<select name="${esc(name)}" ${options.required ? "required" : ""}>${(options.options || []).map(([value, text]) => `<option value="${esc(value)}">${esc(text)}</option>`).join("")}</select>`;
    } else if (type === "textarea") {
      control = `<textarea name="${esc(name)}" ${options.required ? "required" : ""} placeholder="${esc(options.placeholder || "")}"></textarea>`;
    } else {
      control = `<input name="${esc(name)}" type="${esc(type)}" ${options.required ? "required" : ""} ${options.value ? `value="${esc(options.value)}"` : ""} ${options.min !== undefined ? `min="${esc(options.min)}"` : ""} ${options.step ? `step="${esc(options.step)}"` : ""} placeholder="${esc(options.placeholder || "")}">`;
    }
    return `<div class="form-field${full ? " full" : ""}"><label>${esc(label)}</label>${control}</div>`;
  }

  function openForm(kind) {
    const fields = {
      "add-congregation": { title: t("addCongregation"), collection: "congregations", prefix: "cong", fields: [
        ["name", t("name"), "text", { required: true }],
        ["code", t("code"), "text", { required: true }],
        ["city", t("city"), "text"], ["country", t("country"), "text"],
      ] },
      "add-publisher": { title: t("addPublisher"), collection: "publishers", prefix: "pub", fields: [
        ["name", t("name"), "text", { required: true }],
        ["role", t("role"), "select", { options: [
          ["publisher", "publisher"], ["auxiliary_pioneer", "auxiliary_pioneer"],
          ["regular_pioneer", "regular_pioneer"], ["special_pioneer", "special_pioneer"],
        ] }],
        ["groupId", t("group"), "select", { options: [["", "—"], ...records("groups").map((item) => [item.id, item.name])] }],
        ["email", t("email"), "email"], ["phone", "Téléphone", "tel"],
      ] },
      "add-event": { title: t("addEvent"), collection: "events", prefix: "cal", fields: [
        ["title", t("title"), "text", { required: true }], ["date", t("date"), "date", { required: true, value: currentDate() }],
        ["time", t("time"), "time"], ["location", t("location"), "text"],
        ["category", t("category"), "select", { options: [
          ["meeting", "meeting"], ["vcm", "vcm"], ["public_talk", "public_talk"],
          ["group_visit", "group_visit"], ["task_deadline", "task_deadline"], ["other", "other"],
        ] }],
      ] },
      "add-task": { title: t("addTask"), collection: "tasks", prefix: "tsk", fields: [
        ["title", t("title"), "text", { required: true, full: true }], ["details", t("details"), "textarea", { full: true }],
        ["assignee", t("assignee"), "text", { required: true }], ["due", t("due"), "date", { value: currentDate() }],
        ["priority", t("priority"), "select", { options: [["low", t("low")], ["medium", t("medium")], ["high", t("high")]] }],
      ] },
      "add-decision": { title: t("addDecision"), collection: "decisions", prefix: "dec", fields: [
        ["title", t("title"), "text", { required: true, full: true }], ["owner", t("assignee"), "text", { required: true }],
        ["due", t("due"), "date", { value: currentDate() }],
      ] },
      "add-agenda": { title: t("addAgenda"), collection: "agenda", prefix: "ag", fields: [
        ["title", t("title"), "text", { required: true }], ["date", t("date"), "date", { required: true, value: currentDate() }],
        ["details", t("details"), "textarea", { full: true }],
      ] },
      "add-assignment": { title: t("addAssignment"), collection: "assignments", prefix: "vcm", fields: [
        ["part", t("part"), "text", { required: true, full: true }], ["category", t("category"), "text", { required: true }],
        ["participant", t("participant"), "text", { required: true }], ["date", t("date"), "date", { required: true, value: currentDate() }],
      ] },
      "add-territory": { title: t("addTerritory"), collection: "territories", prefix: "ter", fields: [
        ["code", t("code"), "text", { required: true }], ["name", t("zone"), "text", { required: true }],
        ["groupId", t("group"), "select", { options: [["", "—"], ...records("groups").map((item) => [item.id, item.name])] }],
        ["lastVisited", t("lastVisited"), "date"],
      ] },
      "add-group": { title: t("addGroup"), collection: "groups", prefix: "grp", fields: [
        ["name", t("name"), "text", { required: true }], ["overseer", t("responsible"), "text", { required: true }],
        ["meetingPlace", t("location"), "text"],
      ] },
      "add-report": { title: t("addReport"), collection: "reports", prefix: "rep", fields: [
        ["publisherId", t("member"), "select", {
          required: true,
          options: records("publishers").map((item) => [item.id, item.name]),
        }],
        ["month", t("monthly"), "month", { required: true }],
        ["hours", t("hours"), "number", { min: 0, step: "0.5" }], ["studies", t("studies"), "number", { min: 0 }],
        ["comment", t("comment"), "textarea", { full: true }],
      ] },
    }[kind];
    if (!fields) return;
    modalLayer.hidden = false;
    modalLayer.innerHTML = `<form class="modal" id="record-form" data-collection="${fields.collection}" data-prefix="${fields.prefix}">
      <div class="modal-header"><div><h2>${esc(fields.title)}</h2><p>${esc(activeCongregation()?.name || "")}</p></div><button class="icon-button" type="button" data-action="close-modal" aria-label="${esc(t("close"))}">×</button></div>
      <div class="form-grid">${fields.fields.map((item) => field(item[0], item[1], item[2], item[3] || {})).join("")}</div>
      <div class="modal-actions"><button class="btn" type="button" data-action="close-modal">${esc(t("cancel"))}</button><button class="btn btn-primary" type="submit">${esc(t("save"))}</button></div>
    </form>`;
    $("input, select, textarea", modalLayer)?.focus();
  }

  function closeModal() {
    modalLayer.hidden = true;
    modalLayer.innerHTML = "";
  }

  function collectionForPage() {
    return {
      dashboard: "tasks", congregations: "congregations", cobe: "decisions", vcm: "assignments",
      secretariat: "publishers", service: "groups", territories: "territories", calendar: "events",
      tasks: "tasks", notifications: "notifications", documents: "documents",
    }[currentPage];
  }

  function csvCell(value) {
    return `"${String(value ?? "").replace(/"/g, '""')}"`;
  }

  function download(name, contentType, content) {
    const url = URL.createObjectURL(new Blob([content], { type: contentType }));
    const link = document.createElement("a");
    link.href = url;
    link.download = name;
    link.click();
    window.setTimeout(() => URL.revokeObjectURL(url), 1000);
  }

  function exportCollection() {
    const key = collectionForPage();
    if (!key) return;
    const items = records(key);
    if (!items.length) return toast(t("noResults"));
    const headers = [...new Set(items.flatMap((item) => Object.keys(item).filter((fieldName) => fieldName !== "id" && fieldName !== "congregationId")))];
    const csv = [headers.map(csvCell).join(","), ...items.map((item) => headers.map((header) => csvCell(item[header])).join(","))].join("\r\n");
    download(`assembly-manager-${key}.csv`, "text/csv;charset=utf-8", `\uFEFF${csv}`);
  }

  async function saveRecord(collection, data) {
    const congregation_id = state.congregationId;
    let table;
    let payload;
    switch (collection) {
      case "congregations":
        if (!isCentral()) throw new Error(t("readOnly"));
        table = "congregations";
        payload = {
          name: data.name.trim(), code: data.code.trim(),
          city: data.city.trim() || null, country: data.country.trim() || null,
        };
        break;
      case "publishers":
        table = "publishers";
        payload = {
          congregation_id, full_name: data.name.trim(), service_status: data.role,
          group_id: data.groupId || null, email: data.email || null, phone: data.phone || null,
        };
        break;
      case "events":
        table = "calendar_events";
        payload = {
          congregation_id, title: data.title.trim(), category: data.category,
          starts_at: new Date(`${data.date}T${data.time || "00:00"}`).toISOString(),
          location: data.location || null,
        };
        break;
      case "tasks":
        table = "tasks";
        payload = {
          congregation_id, title: data.title.trim(), description: data.details || null,
          assignee_name: data.assignee.trim(), due_date: data.due || null,
          priority: data.priority, status: "todo",
        };
        break;
      case "decisions":
        table = "meeting_decisions";
        payload = {
          congregation_id, summary: data.title.trim(), responsible_name: data.owner.trim(),
          due_date: data.due || null, is_confidential: true,
        };
        break;
      case "agenda":
        table = "meeting_agendas";
        payload = {
          congregation_id, title: data.title.trim(), meeting_date: data.date,
          topics: (data.details || "").split("\n").map((topic) => topic.trim()).filter(Boolean),
          is_confidential: true, created_by: state.userId,
        };
        break;
      case "assignments": {
        const weekStart = data.date;
        const { data: program, error: programError } = await supabaseClient
          .from("weekly_programs")
          .upsert({
            congregation_id, week_start: weekStart, week_label: `Semaine du ${weekStart}`,
          }, { onConflict: "congregation_id,week_start" })
          .select("id").single();
        if (programError) throw programError;
        table = "meeting_assignments";
        payload = {
          congregation_id, program_id: program.id, section: data.category.trim(),
          part_title: data.part.trim(), assignee_name: data.participant.trim(),
          human_validated: false, status: "pending",
        };
        break;
      }
      case "territories":
        table = "territories";
        payload = {
          congregation_id, territory_code: data.code.trim(), description: data.name.trim(),
          assigned_group_id: data.groupId || null, last_completed_date: data.lastVisited || null,
          status: data.groupId ? "assigned" : "available",
        };
        break;
      case "groups":
        table = "service_groups";
        payload = {
          congregation_id, name: data.name.trim(), overseer_name: data.overseer.trim(),
          meeting_location: data.meetingPlace || null,
        };
        break;
      case "reports":
        table = "service_reports";
        payload = {
          congregation_id, publisher_id: data.publisherId, report_month: data.month,
          participated: true, hours: data.hours === "" ? null : Number(data.hours),
          bible_studies: data.studies === "" ? 0 : Number.parseInt(data.studies, 10),
          remarks: data.comment || null,
        };
        break;
      default:
        throw new Error("Cette opération n’est pas prise en charge.");
    }
    const { error } = await supabaseClient.from(table).insert(payload);
    if (error) throw error;
  }

  async function applyAction(action, target) {
    const recordId = target.dataset.id;
    if (action === "close-modal") return closeModal();
    if (action === "export-current") return exportCollection();
    if (action === "sign-out") {
      const { error } = await supabaseClient.auth.signOut();
      if (error) throw error;
      return;
    }
    const updateRecord = async (table, fields) => {
      const { data, error } = await supabaseClient.from(table).update(fields)
        .eq("id", recordId).select("id").maybeSingle();
      if (error) throw error;
      if (!data) throw new Error("La modification a été refusée par les règles d’accès Supabase.");
      await loadCloudWorkspace(authUser, state.congregationId);
      toast(t("recordUpdated"));
    };
    if (action === "toggle-task") {
      if (!canEdit("tasks")) return toast(t("readOnly"));
      const task = state.tasks.find((item) => item.id === recordId);
      if (task) return updateRecord("tasks", { status: task.status === "done" ? "todo" : "done" });
    }
    if (action === "toggle-decision") {
      if (!canEdit("decisions")) return toast(t("readOnly"));
      const decision = state.decisions.find((item) => item.id === recordId);
      if (decision) return updateRecord("meeting_decisions", { status: decision.status === "done" ? "todo" : "done" });
    }
    if (action === "validate-assignment") {
      if (!canEdit("assignments")) return toast(t("readOnly"));
      return updateRecord("meeting_assignments", { human_validated: true, status: "confirmed" });
    }
    if (action === "mark-read") {
      return updateRecord("notifications", { is_read: true });
    }
    if (action === "delete-record") {
      const collection = target.dataset.collection;
      if (!canDelete(collection)) return toast(t("readOnly"));
      const table = {
        publishers: "publishers", reports: "service_reports", assignments: "meeting_assignments",
        agenda: "meeting_agendas", decisions: "meeting_decisions", groups: "service_groups",
        territories: "territories", events: "calendar_events", tasks: "tasks",
      }[collection];
      if (!table) throw new Error("Cette suppression n’est pas prise en charge.");
      const { data, error } = await supabaseClient.from(table).delete()
        .eq("id", recordId).select("id").maybeSingle();
      if (error) throw error;
      if (!data) throw new Error("La suppression a été refusée par les règles d’accès Supabase.");
      await loadCloudWorkspace(authUser, state.congregationId);
      return toast(t("recordDeleted"));
    }
    if (action.startsWith("add-")) return openForm(action);
  }

  function handleAction(action, target) {
    Promise.resolve(applyAction(action, target)).catch((error) => {
      console.error("Supabase action failed.", error);
      toast(error.message || "Impossible d’enregistrer la modification dans Supabase.");
    });
  }

  document.addEventListener("click", (event) => {
    const pageLink = event.target.closest("[data-page]");
    if (pageLink) {
      const page = pageLink.dataset.page;
      if (hasPage(page)) {
        currentPage = page;
        searchTerm = "";
        render();
        $("#sidebar").classList.remove("open");
      } else {
        toast(t("readOnly"));
      }
      return;
    }
    const actionTarget = event.target.closest("[data-action]");
    if (actionTarget) {
      if (actionTarget.dataset.action === "toggle-task") return;
      return handleAction(actionTarget.dataset.action, actionTarget);
    }
  });

  document.addEventListener("change", async (event) => {
    if (event.target.id === "congregation-select") {
      try {
        await loadCloudWorkspace(authUser, event.target.value);
      } catch (error) {
        console.error("Could not switch congregation.", error);
        toast(error.message || "Impossible de charger cette congrégation.");
        render();
      }
    } else if (event.target.id === "language-select") {
      const previousLanguage = state.language;
      state.language = event.target.value;
      persist();
      try {
        const { error } = await supabaseClient.from("profiles")
          .update({ preferred_language: state.language }).eq("id", state.userId);
        if (error) throw error;
      } catch (error) {
        state.language = previousLanguage;
        toast(error.message || "Impossible d’enregistrer la langue.");
      }
      render();
    } else if (event.target.id === "role-select" && state.assignedRoles.includes(event.target.value)) {
      state.role = event.target.value;
      currentPage = "dashboard";
      render();
    } else if (event.target.matches('[data-action="toggle-task"]')) {
      handleAction("toggle-task", event.target);
    }
  });

  document.addEventListener("input", (event) => {
    if (event.target.matches("[data-search]")) {
      const position = event.target.selectionStart;
      searchTerm = event.target.value;
      render();
      const next = $("[data-search]");
      next?.focus();
      next?.setSelectionRange(position, position);
    }
  });

  document.addEventListener("submit", async (event) => {
    if (event.target.id === "login-form") {
      event.preventDefault();
      const formData = new FormData(event.target);
      const submit = $("button[type='submit']", event.target);
      submit.disabled = true;
      try {
        const { data, error } = await supabaseClient.auth.signInWithPassword({
          email: formData.get("email"),
          password: formData.get("password"),
        });
        if (error) throw error;
        await loadCloudWorkspace(data.user);
      } catch (error) {
        await supabaseClient.auth.signOut();
        showLogin(error.message || "Connexion impossible.");
      }
      return;
    }
    if (event.target.id !== "record-form") return;
    event.preventDefault();
    const form = event.target;
    const collection = form.dataset.collection;
    const data = Object.fromEntries(new FormData(form).entries());
    const submit = $("button[type='submit']", form);
    submit.disabled = true;
    try {
      await saveRecord(collection, data);
      closeModal();
      await loadCloudWorkspace(authUser, state.congregationId);
      toast(t("recordAdded"));
    } catch (error) {
      console.error("Supabase insert failed.", error);
      toast(error.message || "Impossible d’enregistrer dans Supabase.");
      submit.disabled = false;
    }
  });

  $("#profile-button").addEventListener("click", () => {
    currentPage = "account_sync";
    render();
  });
  $("#notifications-button").addEventListener("click", () => {
    if (hasPage("notifications")) {
      currentPage = "notifications";
      render();
    } else toast(t("readOnly"));
  });
  $("#mobile-menu").addEventListener("click", () => $("#sidebar").classList.toggle("open"));
  modalLayer.addEventListener("click", (event) => {
    if (event.target === modalLayer) closeModal();
  });
  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape" && !modalLayer.hidden) closeModal();
  });

  startCloudApp().catch((error) => {
    console.error("Could not initialize Supabase.", error);
    showLogin(error.message || "Connexion Supabase impossible.");
  });
})();

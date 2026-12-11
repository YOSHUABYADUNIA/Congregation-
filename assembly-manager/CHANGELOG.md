# Journal des corrections — Assembly Manager

## Build vérifié

- **`./gradlew :app:assembleDebug` : BUILD SUCCESSFUL** (JDK 17, Android SDK 36,
  Build-Tools 36.0.0, Gradle 9.3.1). APK debug produit :
  `app/build/outputs/apk/debug/app-debug.apk` (21 Mo, `versionName 1.0`,
  `minSdk 24` / `targetSdk 36`, activité `com.example.MainActivity`).
- AGP 9.1.1 intègre le support Kotlin nativement ; le plugin `org.jetbrains.kotlin.android`
  n'est **pas** appliqué (AGP 9 le rejette s'il est déclaré). Le plugin Compose (`kotlin-compose`)
  et KSP pour Room restent les seuls plugins de compilation actifs.
- `compileSdk = 36` (la DSL `minorApiLevel = 1` exige une extension SDK optionnelle absente
  en ligne de commande ; sans effet sur cette application).
- Deux avertissements d'icônes obsolètes corrigés : `EventNote` et `OpenInNew` passés en
  versions `Icons.AutoMirrored.Outlined.*`.

## Configuration et dépendances

- **Catalogue Gradle assaini** : suppression des entrées et dépendances inutilisées
  (Firebase, appareil photo, Coil, Retrofit, credentials, codegen Moshi KSP). Le processeur
  KSP de Room reste le seul processeur d'annotation actif.
- `google-services` : la stratégie `WARN` + `missing.passthrough=true` conserve un build
  fonctionnel sans `google-services.json` local (aucun service Firebase utilisé par l'app).
- Règles ProGuard documentées pour Room et Moshi ; la minification `release` reste désactivée.

## Correctifs fonctionnels

- **Dates dynamiques** : suppression des dates codées en dur (`2026-12-02`, …) dans les
  flux utilisateur. Nouveau helper `util/DateUtils.kt` (compatible `minSdk 24`, sans
  désugardage `java.time`) : date de début des tâches, affectation/retour des territoires,
  rendez-vous COBE, événements de calendrier, échéances de tâches, période courante du
  secrétariat et trois derniers mois des filtres.
- **Permissions d'export renforcées** : les boutons PDF/Whatsapp du module VCM ne sont
  affichés qu'avec la permission `EXPORT_DOCUMENTS` ; `registerExportedDocument` vérifie
  désormais cette permission côté référentiel.
- **Robustesse des exports** : les partages PDF/CSV sont enveloppés dans `runCatching` avec
  message d'erreur affiché au lieu d'interrompre la coroutine.
- **Client HTTP** : `HttpLoggingInterceptor` au niveau `BASIC` (journaux sans corps ni jetons).
- **Base Supabase** : migration `003` ajoutant la table `support_requests` avec politiques
  RLS, et politiques lecture/écriture pour `documents` (membres actifs / rôles de staff).

## Internationalisation et interface

- Badge d'état de connexion traduit en français, anglais et kiswahili (3 nouvelles clés dans
  les trois blocs de `AppStrings.kt`).
- Filtres de mois du secrétariat calculés dynamiquement à partir des rapports disponibles.

## Qualité et présentation

- `README.md` refondu : présentation réelle, architecture, configuration Supabase, commandes
  de build, mode démonstration et tests.
- `metadata.json` aligné sur les capacités réelles (référence Gemini obsolète retirée).
- `.gitignore` racine et module complétés (clés de signature, sorties de build, secrets).
- Tests unitaires complétés : codes de langues `FR/EN/SW` et repli sur le français ; formats
  et fenêtres de dates `DateUtils`.
- Suppression des ressources et commentaires de modèle inutilisés (palette de couleurs
  template, blocs de dépendances commentés, règles de backup décoratives nettoyées).

## Périmètre conservé (architecture d'origine)

- Persistance hors ligne Room + DataStore ; file de synchronisation différée vers Supabase ;
  matrice de permissions par rôle avec isolation stricte de l'administrateur central vis-à-vis
  des dossiers locaux confidentiels ; exports PDF et CSV ; interface trilingue.

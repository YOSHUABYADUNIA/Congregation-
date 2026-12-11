# Assembly Manager

Application Android (Kotlin / Jetpack Compose) de gestion administrative multi-congrégations,
fonctionnant **d'abord hors ligne** : toutes les données vivent localement dans Room, la
synchronisation Supabase est différée et ne s'exécute que lorsqu'une session cloud valide est
active.

> Outil logiciel indépendant de gestion administrative. Non affilié à l'organisation des
> Témoins de Jéhovah et non officiel.

## Fonctionnalités

- **Authentification souple** : mode démonstration multi-rôles local, connexion e-mail/mot de
  passe Supabase, lien OAuth Google.
- **Rôles et permissions fins** : administrateur central, administrateur local, COBE, secrétaire,
  coordinateur VCM, surveillant de service, surveillant de groupe, proclamateur, utilisateur autorisé.
  L'administrateur central n'a **jamais** accès aux dossiers confidentiels locaux.
- **Module COBE confidentiel** : ordres du jour, décisions suivies (à faire / en cours / terminé).
- **VCM** : programmes hebdomadaires, attributions avec suggestion anti-répétition, validation
  humaine obligatoire, export PDF et partage WhatsApp.
- **Secrétariat** : registre des proclamateurs, rapports mensuels verrouillables avec réouverture
  tracée dans l'audit, export fiche S-21 (PDF) et synthèse CSV/Excel.
- **Service & territoires** : groupes de service, territoires avec carte schématique sans données
  personnelles, ouverture directe dans OpenStreetMap.
- **Calendrier & tâches**, notifications, journaux d'audit de sécurité et file de synchronisation.
- **Interface trilingue** : français, anglais, kiswahili.
- **Exports** : PDF (VCM, S-21) et CSV (rapports) partagés via les applications du système.

## Architecture

```
app/src/main/java/com/example/
├── data/
│   ├── local/        # Room : entités, DAO, base, préférences DataStore, jeu de données démo
│   ├── remote/       # Client Supabase (OkHttp + Moshi), configuration par variables d'environnement
│   ├── repository/  # Règles métier, vérification des permissions, file de sync, audit
│   └── export/       # Génération PDF et CSV, partage via FileProvider
├── domain/model/     # Rôles, matrice de permissions, modèles de domaine
├── i18n/             # Chaînes FR / EN / SW
├── ui/
│   ├── screens/      # Écrans Compose (login, tableau de bord, COBE, VCM, secrétariat, ...)
│   ├── components/  # Composants partagés (cartes, pastilles, bannières)
│   └── theme/       # Palette, typographie, formes
└── util/             # Utilitaires de dates compatibles minSdk 24
```

- **Persistance locale** : Room (`assembly_manager_offline.db`) + DataStore pour les préférences.
- **Synchronisation** : chaque mutation empile une opération dans `sync_operations` ; `processSyncQueue`
  pousse les enregistrements vers Supabase et ne marque `SYNCED` qu'après une réponse HTTP 2xx.
- **Sécurité serveur** : politiques RLS dans `supabase/migrations/` isolant les données par congrégation.

## Prérequis

- Android Studio (version récente) ou Android SDK 36 avec JDK 17+.
- Gradle 9.x (le wrapper `gradlew` fourni télécharge la version requise).

## Configuration

1. Copier `.env.example` en `.env` à la racine du projet. Les valeurs du projet Supabase sont déjà
   renseignées dans `.env.example` :

   ```sh
   cp .env.example .env
   ```

   La clé publishable est une clé client publique. Ne placez jamais une clé `service_role` dans
   l'application cliente.
2. Le plugin Secrets Gradle injecte ces valeurs dans `BuildConfig` ; aucune `google-services.json`
   n'est requise (le projet fonctionne en mode local sans services Google).
3. Appliquer les migrations SQL de `supabase/migrations/` dans le projet Supabase.

## Build et exécution

```bash
./gradlew assembleDebug        # APK de développement : app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # Tests unitaires (domaine, permissions, chaînes, dates)
./gradlew :app:lintDebug       # Analyse statique
```

Prérequis : JDK 17+, Android SDK 36, Build-Tools 36.0.0. En CLI, si `debug.keystore` est
absent, générer la clé de debug :

```bash
keytool -genkeypair -keystore debug.keystore -storepass android -keypass android \
  -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=Android Debug,O=AssemblyManager,C=US"
```

Puis installer l'APK sur un émulateur ou un appareil (`adb install app/build/outputs/apk/debug/app-debug.apk`).
Le bouton **« Ouvrir l'espace de démonstration »** permet d'explorer chaque rôle sans serveur :
les données sont fictives et stockées localement.

> Ce projet a été compilé avec succès en ligne de commande (`assembleDebug`) ; l'application
> ne dépend d'aucun `google-services.json` ni service Firebase pour fonctionner en mode local.

## Tests

- `AssemblyDomainUnitTest` : matrice de permissions (isolation COBE / central admin), chaînes
  trilingues, détection de configuration Supabase, ordre des suggestions VCM.
- `ExampleRobolectricTest` : ressources de l'application sous Robolectric.

## Notes de conception

- Dates saisies (tâches, visites, rendez-vous) sont calculées dynamiquement (`util/DateUtils`),
  compatibles `minSdk 24` sans désugardage `java.time`.
- Les exports confidentiels (S-21) sont enregistrés avec le drapeau confidentiel et tracés dans l'audit.
- Le fichier `app/proguard-rules.pro` peut être complété pour une compilation `release` obfusquée.

## Structure du dépôt

```
├── app/                     # Module Android
├── gradle/                  # Catalogue de versions (libs.versions.toml) + wrapper
├── supabase/migrations/     # Schéma PostgreSQL et politiques RLS
├── .env.example             # Modèle de configuration Supabase
└── build.gradle.kts         # Configuration Gradle racine
```

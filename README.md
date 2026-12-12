# Assembly Manager

Assembly Manager est une application Web de gestion de congrégation connectée directement à
Supabase. Les utilisateurs se connectent avec un compte provisionné par un administrateur; il
n'existe pas d'inscription publique. Les lectures et écritures sont exécutées avec la session
authentifiée de l'utilisateur et protégées par les politiques Row Level Security (RLS).

## Déploiement Web

Le site statique est hébergé sur Vercel à la racine du dépôt. Configurer le projet Vercel avec
**Root Directory** `.` et **Output Directory** `.`; aucune étape de build n'est requise. Chaque
commit déployé sur la branche de production met à jour le site.

Le client utilise les paramètres publics de `supabase-config.js` (URL du projet et clé
publishable). Cette clé est destinée au navigateur; ne mettez jamais une clé `service_role` dans
le dépôt ou dans l'application.

## Préparer Supabase

1. Dans l'éditeur SQL Supabase, exécuter dans l'ordre les fichiers
   `assembly-manager/supabase/migrations/001_initial_schema.sql` à `004_web_client_roles.sql`.
2. Activer la connexion e-mail/mot de passe dans **Authentication → Providers**. Dans
   **Authentication → URL Configuration**, définir **Site URL** sur l'origine HTTPS du site en
   production (et non `http://localhost:3000`) et ajouter cette origine aux **Redirect URLs**.
   Les invitations envoyées depuis le tableau de bord Supabase utilisent cette URL par défaut;
   corriger le **Site URL** empêche donc les liens d'invitation de renvoyer vers localhost.
3. Créer/inviter les comptes depuis le tableau de bord Supabase. Le déclencheur crée leur profil;
   ajouter ensuite une ligne active à `congregation_memberships` et leur rôle à `user_roles`.
   Pour l'administrateur central, ajouter plutôt une entrée active à `platform_admins`.
4. Les IDs de rôle disponibles sont `CENTRAL_ADMIN`, `LOCAL_ADMIN`, `COBE`, `SECRETARY`,
   `VCM_COORDINATOR`, `SERVICE_OVERSEER`, `GROUP_OVERSEER`, `PUBLISHER` et `AUTHORIZED_USER`.
   Pour permettre à un proclamateur de transmettre son rapport, relier aussi son profil à sa
   fiche `publishers.user_id`.

Les enregistrements métiers (programmes, rapports, proclamateurs, tâches, événements, territoires
et autres) sont lus depuis et écrits directement dans les tables correspondantes de Supabase. Les
données de l'application ne sont pas conservées dans le stockage local du navigateur.

## Application Android

Le projet Kotlin/Jetpack Compose reste dans `assembly-manager/`. Son APK de développement est
publié par GitHub Actions lors de la création d'un tag `v*`; il est indépendant du déploiement Web.

> Outil logiciel indépendant de gestion administrative. Non affilié à une organisation religieuse
> et non officiel.

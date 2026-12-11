# Assembly Manager

Assembly Manager comprend une application Android native dans `assembly-manager/` et une
application Web progressive (PWA) à la racine du dépôt. La PWA est un client de démonstration
autonome : ses données restent dans le stockage local du navigateur et sont disponibles hors
ligne après le premier chargement.

## Déployer la version Web sur Vercel

1. Importer `YOSHUABYADUNIA/Congregation-` dans Vercel.
2. Choisir la branche `main` (ou la branche de travail voulue) et régler **Root Directory** sur
   `.` / la racine du dépôt — ne pas choisir `assembly-manager/`, qui contient le projet Android.
3. Choisir **Other** comme framework preset, laisser la commande de build vide et définir
   **Output Directory** sur `.`.
4. Déployer. Vercel sert directement `index.html`, `styles.css`, `app.js`, le manifeste et le
   service worker; aucun build Node ou Gradle n'est nécessaire.

Les nouveaux commits sur la branche de production déclenchent ensuite un déploiement Vercel.

## Version Web

- Interface adaptative en français, anglais et kiswahili.
- Tableau de bord et modules de démonstration pour COBE, VCM, secrétariat, service, territoires,
  calendrier, tâches, notifications, documents et synchronisation.
- Données de démonstration modifiables, conservées sur l'appareil; export CSV et sauvegarde JSON.
- Installation comme PWA et shell de l'application mis en cache pour le mode hors ligne.
- Paramètres client Supabase accessibles à la PWA via `window.NEXT_PUBLIC_SUPABASE_URL` et
  `window.NEXT_PUBLIC_SUPABASE_ANON_KEY`, chargés depuis `supabase-config.js`.

**Important :** la PWA n'utilise pas encore Supabase pour l'authentification ou la synchronisation;
ses données restent locales. Les rôles et restrictions visibles dans l'interface ne constituent
pas une sécurité serveur; toutes les données du navigateur peuvent être inspectées par son
utilisateur. La clé `anon`/publishable est publique et peut être incluse côté client, mais ne
commettez jamais une clé `service_role`. N'y stockez pas de données personnelles, confidentielles
ou de production avant d'ajouter une authentification, une autorisation serveur et un stockage
protégé. Les règles RLS existantes dans `assembly-manager/supabase/` ne protègent pas les données
locales de cette PWA.

## Application Android

Le projet Kotlin/Jetpack Compose reste dans `assembly-manager/`. Vercel ne compile pas cette
application Android; son APK est publié par le workflow GitHub Actions lors de la création d'un tag
`v*`.

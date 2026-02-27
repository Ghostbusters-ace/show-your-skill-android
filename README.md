# ShowYourSkill

Application **Android** écrite en **Kotlin / Jetpack Compose (Material 3)** pour **publier** et **découvrir** des offres de compétences, avec **authentification Firebase**, **Firestore**, et **notifications push** livrées via **OneSignal** (FCM v1).

---

## ✨ Fonctionnalités

- **Authentification** : inscription / connexion (Email + Mot de passe via Firebase Auth).
- **Offres** :
  - création d’une offre (titre, description, tags, photos ultérieurement),
  - recherche plein‑texte simple,
  - affichage en **grille 2 colonnes**.
- **Notifications push** :
  - **Android 8+** : `NotificationChannel` **`offers_general`**,
  - **Android 13+** : permission runtime `POST_NOTIFICATIONS`,
  - **OneSignal** configuré côté Android (FCM v1) + association **External User ID = UID Firebase** pour un **ciblage par utilisateur**.
- **UI/UX** :
  - **TopBar centrée** avec nom de l’appli en **dégradé** (Primary → Secondary),
  - **TopBar visible uniquement quand l’utilisateur est connecté** (pas sur Login/Register),
  - **FAB** (publier une offre) **uniquement** sur l’écran Home.
- **Automatisation (optionnelle)** :
  - workflow **Firestore → OneSignal** (Zapier/Make/Webhooks) à la validation d’une offre,
  - **déduplication** via **Storage by Zapier** (clé `offer_{id} = sent`).

---

## 🏗️ Architecture

```text
MainActivity
└─ ShowYourSkillApp()        // Thème + création repos + AuthViewModel
   └─ AppRoot(...)           // Scaffold global : TopBar/FAB conditionnels + NavHost interne
      └─ AppNavHost(...)     // Déclare les routes (auth/*, home, offer/add, ...)
         ├─ LoginScreen          (sans Scaffold)
         ├─ RegisterScreen       (sans Scaffold)
         ├─ HomeScreen           (sans Scaffold ; contenu + grille)
         └─ AddOfferScreen       (sans Scaffold)
```

## Navigation

- **Routes** :
  - `auth/login` (écran de connexion, **sans** TopBar),
  - `auth/register` (écran d’inscription, **sans** TopBar),
  - `home` (TopBar **+** FAB),
  - `offer/add` (TopBar visible).
- **Redirection automatique** selon l’état d’auth :
  - non connecté → `auth/login`,
  - connecté     → `home`.

### ViewModels & Repositories

- `AuthViewModel`
  - `currentUser: StateFlow<FirebaseUser?>`
  - `form: StateFlow<AuthFormState>`
  - `signIn()` / `signUp()` / `signOut()`
- `OfferListViewModel`
  - `query: StateFlow<String>`
  - `filtered: StateFlow<List<Offer>>`
- Repos Fire* :
  - `FirebaseAuthRepository`, `FirestoreUserRepository`
  - `FirestoreOfferRepository`, `FirestoreChatRepository` (future messagerie)

### Thème / UI

- `Color.kt` : couleurs (Brand, Surfaces, OnSurface…)
- `Theme.kt` : **Material 3** (dark/light), couleurs depuis `Color.kt`
- Titre **dégradé** : `primary → secondary` (fallback : `primary`)

---

## 🗂️ Arborescence (extrait)

```
app/
├─ java/com/example/showyourskill/
│   ├─ MainActivity.kt
│   ├─ ShowYourSkillApp.kt
│   ├─ navigation/
│   │   └─ AppNavHost.kt
│   ├─ ui/
│   │   ├─ auth/
│   │   │   ├─ LoginScreen.kt
│   │   │   └─ RegisterScreen.kt
│   │   ├─ screens/
│   │   │   ├─ HomeScreen.kt
│   │   │   └─ AddOfferScreen.kt
│   │   ├─ theme/
│   │   │   ├─ Color.kt
│   │   │   └─ Theme.kt
│   │   └─ widgets/
│   │       └─ AppTopBar.kt
│   ├─ data/repository/
│   │   ├─ FirebaseAuthRepository.kt
│   │   ├─ FirestoreOfferRepository.kt
│   │   ├─ FirestoreUserRepository.kt
│   │   └─ FirestoreChatRepository.kt
│   ├─ model/
│   │   └─ Offer.kt
│   └─ viewmodel/
│       ├─ AuthViewModel.kt
│       └─ OfferListViewModel.kt
└─ res/
```

---

## 🔧 Pré‑requis

- **Android Studio** (Koala+ conseillé), Kotlin/Gradle à jour
- **Min SDK** Android 23+ (31+ recommandé)
- **Firebase Project** :
  - Auth **Email/Password** activée,
  - Firestore (mode Native),
  - `app/google-services.json` ajouté.
- **OneSignal** :
  - App créée, **App ID**,
  - Plateforme **Android (FCM v1)** **configurée** (upload **Service Account JSON**),
  - (Optionnel) REST API Key si utilisation d’API/Webhooks côté automation.

---

## ⚙️ Configuration (résumé)

### `MainActivity`
- Configuration **OSMDroid** (UA)
- **NotificationChannel** `offers_general` (Android 8+)
- **Permission** `POST_NOTIFICATIONS` (Android 13+)
- **OneSignal.initWithContext(...)** + **OneSignal.login(uid)** si déjà connecté
- **FCM token** → `users/{uid}.fcmToken` (merge)

### `AppRoot`
- `LaunchedEffect(currentUser)` :
  - `OneSignal.login(uid)` à la connexion,
  - `OneSignal.logout()` à la déconnexion.
- `Scaffold` global :
  - **TopBar** uniquement si connecté et route **≠** `auth/*`
  - **FAB** uniquement sur route `home`
- Navigation auto selon `isLoggedIn`.

---

## ▶️ Lancer

1. Place `google-services.json` dans `app/`.
2. Configure **OneSignal** (Android/FCM v1) et récupère **App ID** (renseigne‑le à l’initialisation).
3. Build & Run sur un **device réel** (Google Play Services activés).
4. À la première ouverture :
   - Android 13+ → accepte la permission **notifications**,
   - un canal **`offers_general`** est créé (Android 8+).

---

## 🗄️ Données Firestore (exemple)

### Collection `offers/{offerId}`

```json
{
  "ownerId": "V6H4E0qkUyTQwdLy4z44SR0Dhy63",
  "title": "Guitare",
  "description": "Je cherche des cours de guitare",
  "tags": ["musique", "instrument"],
  "photoUrls": ["https://…"],
  "location": null,
  "status": "pending",
  "createdAt": "Timestamp"
}
```

> **Validation** : passer `status = "approved"` (via console/admin) déclenche votre automation (si configurée).

***

## 🔔 Notifications

*   **Côté app** :
    *   `OneSignal.login(uid)` au login (et au démarrage si déjà connecté),
    *   **Android 8+** : chaque notification doit appartenir à un **channel** → `offers_general`,
    *   **Android 13+** : demander `POST_NOTIFICATIONS` à l’exécution.
*   **Côté OneSignal** :
    *   Configurer **Android/FCM v1** (Service Account JSON),
    *   Ciblage recommandé **par External ID** = UID Firebase (associé par `OneSignal.login(uid)`).
*   **Côté automation** (optionnel) :
    *   Zapier/Make : **Trigger** Firestore → **Webhook** OneSignal “Create Message”
    *   Déduplication : **Storage by Zapier** (`Get → Filter → Set offer_{id} = sent`)

**Payload type (Webhook OneSignal) :**

```json
{
  "app_id": "YOUR_ONESIGNAL_APP_ID",
  "include_aliases": { "external_id": ["{{ownerId}}"] },
  "target_channel": "push",
  "headings": { "fr": "Offre validée ✔" },
  "contents": { "fr": "« {{title}} » est en ligne." },
  "data": { "offerId": "{{id}}" }
}
```

***

## 🔐 Règles Firestore (dev)

> **Uniquement pour développement** (resserrer en production).

```js
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    match /offers/{id} {
      allow read: if true;
      allow create, update, delete:
        if request.auth != null
        && request.auth.uid == request.resource.data.ownerId;
    }

    match /users/{uid} {
      allow read: if request.auth != null;
      allow create, update:
        if request.auth != null && request.auth.uid == uid;
    }
  }
}
```

***

## 🧪 Dépannage

*   **Pas de push reçue** :
    *   OneSignal **FCM v1** pas configuré,
    *   `OneSignal.login(uid)` jamais appelé,
    *   test sur **émulateur sans Play Services** → préférer un **device réel**.
*   **Rien ne s’affiche** :
    *   Android 13+ : permission notifications refusée,
    *   Android 8+ : channel **manquant** (`offers_general`).
*   **Zapier “requires an index (400)”** :
    *   Créer l’**index composite** proposé par le lien d’erreur (ex. `status + createdAt`, et + `notifiedApproved` si filtré).
*   **Dédup** :
    *   Si vous n’écrivez pas `notifiedApproved` en base, utilisez **Storage by Zapier** (`offer_{id} = sent`).

***

## 🧭 Roadmap

*   Détails d’une offre (`offer/{id}`) + CTA contact
*   Chat (`chat/{otherUid}`)
*   Profils (`users/{uid}`) & réputation
*   Upload multi‑photos (Firebase Storage)
*   Filtres par tags, tri, pagination Firestore
*   Tests UI/Unit (Compose, Turbine)

***

## 🤝 Contribution

1.  Fork & branche (`feat/...`, `fix/...`),
2.  PRs petites et ciblées,
3.  Respect du style Kotlin/Compose M3,
4.  **Ne pas** embarquer de clés secrètes en clair (REST API keys, etc.).

***

## 📄 Licence

MIT (ou celle de votre préférence).

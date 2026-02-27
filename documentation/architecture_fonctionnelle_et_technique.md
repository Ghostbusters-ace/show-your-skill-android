# Architecture Fonctionnelle et Technique

**Auteur:** MALIVERT Judin

**Client:** Société Carlet

**Projet:** ShowYourSkill

**Version:** 1.0

**Date:** 27/05/2024

---

## Table des matières

1.  [Vision d’ensemble](#1-vision-densemble)
2.  [Architecture fonctionnelle – Focus Création et Consultation d'Offre](#2-architecture-fonctionnelle--focus-création-et-consultation-doffre)
3.  [Architecture technique – Principes Android Natif (MVVM)](#3-architecture-technique--principes-android-natif-mvvm)
4.  [Spécificités d’implémentation – Kotlin/Compose](#4-spécificités-dimplémentation--kotlincompose)
5.  [Critères d’acceptation](#5-critères-dacceptation)
6.  [Extensions possibles (hors périmètre)](#6-extensions-possibles-hors-périmètre)

---

## 1. Vision d’ensemble

Ce document décrit l’architecture de l’application **ShowYourSkill**. L'application mobile, développée nativement en **Kotlin** avec **Jetpack Compose**, communique via des API REST et des SDK avec un écosystème de services backend.

### 1.1. Flux global (Patron MVVM)

*   **View (Composables)** : Affiche l'état de l'UI et capture les interactions utilisateur.
*   **ViewModel** : Contient la logique de présentation, gère l'état de l'UI (via `StateFlow`) et communique avec les Repositories.
*   **Model (Repository & Data Sources)** : Le Repository orchestre les sources de données (locales/distantes).
*   **Flux de données** : (Interaction UI) → ViewModel → Repository → Data Source (API) → (Retour de données) → Repository → ViewModel (Mise à jour de l'état) → Rafraîchissement de l'UI (Recomposition).

## 2. Architecture fonctionnelle – Focus Création et Consultation d'Offre

La fonctionnalité centrale est de permettre à un utilisateur de proposer ses services/compétences et d'en découvrir d'autres.

### 2.1. Écrans et composants

*   **Écran 1 – Authentification**
*   **Écran 2 – Flux principal**
*   **Écran 3 – Détail de l'offre**
*   **Écran 4 – Création/Édition d'offre**

### 2.2. Règles de gestion

*   **RG-1** – Seuls les utilisateurs authentifiés peuvent créer, modifier ou supprimer une offre.
*   **RG-2** – La création d'une offre est conditionnée à la présence d'un titre, d'une description et d'une localisation.
*   **RG-3** – Les images sont liées à l'offre via leur URL stockée dans Firestore.
*   **RG-4** – Les règles de sécurité Firestore garantissent qu'un utilisateur ne peut modifier que ses propres offres.

## 3. Architecture technique – Principes Android Natif (MVVM)

L'architecture est organisée en couches claires, suivant le patron recommandé par Google, MVVM (Model-View-ViewModel).

```mermaid
graph TD
    subgraph "UI Layer"
        direction LR
        V[View / Composables]
        VM[ViewModel]
    end

    subgraph "Data Layer"
        direction LR
        Repo[Repository]
        subgraph "Data Sources"
            DS_Remote["Remote<br>(Firestore, Cloudinary)"]
            DS_Local["Local<br>(Cache éventuel)"]
        end
    end

    User[Utilisateur] --> V
    V ->> VM: Appelle les fonctions (ex: onSaveClick())
    VM -->> V: Expose l'état de l'UI (StateFlow)
    VM ->> Repo: Demande les données (ex: createOffer())
    Repo ->> DS_Remote
    Repo ->> DS_Local
    DS_Remote -->> Repo
    DS_Local -->> Repo
```

*   **View (UI Layer)** : Composables Jetpack Compose qui observent un `StateFlow` exposé par le ViewModel. La View est passive et ne fait que remonter les interactions de l'utilisateur (clics, saisies) au ViewModel.

*   **ViewModel (UI Layer)** : Expose l'état de l'UI et gère les événements utilisateurs. Il ne connaît pas la View. Il fait appel au Repository pour obtenir ou modifier les données. Il utilise les coroutines Kotlin pour les opérations asynchrones.

*   **Repository (Data Layer)** : C'est le seul point d'accès aux données pour le reste de l'application (Single Source of Truth). Il contient la logique métier et orchestre les différentes sources de données (distantes ou locales).

*   **Data Sources (Data Layer)** : Classes responsables de la communication avec une source de données spécifique : API réseau (Firestore, Cloudinary), base de données locale (Room), etc.

### 3.1. Modèle de données (Kotlin Data Class)

```kotlin
// Modèle de données dans Firestore
data class Offer(
    val id: String? = null,
    val title: String = "",
    val description: String = "",
    val userId: String = "",
    val imageUrl: String = "",       // URL de l'image sur Cloudinary
    val location: GeoPoint? = null   // GeoPoint Firestore
)
```

### 3.2. Protocoles et SDK

*   **Firebase Firestore** : Utilisé via le SDK `firebase-firestore-ktx` pour les opérations CRUD sur la collection `offers`.
*   **Cloudinary** : Utilisé via le SDK `cloudinary-android` pour le téléversement d'images. Le SDK gère l'authentification et les requêtes.
*   **OneSignal** : Le SDK `OneSignal` est initialisé au démarrage pour enregistrer l'appareil et recevoir les notifications push via FCM.

### 3.3. Gestion d’état et expérience utilisateur

L'état de l'UI est géré de manière réactive via un `StateFlow` dans le ViewModel. Le Composable observe ce flux avec `collectAsStateWithLifecycle()` et se recompose automatiquement à chaque changement, garantissant une UI toujours à jour.

### 3.4. Résilience réseau

*   **Firestore** : Le SDK gère nativement la persistance hors ligne, permettant une consultation basique même sans connexion.
*   **Opérations API** : Les appels réseau (ex: upload Cloudinary) sont effectués dans des blocs `try-catch` au sein des Repositories. Les exceptions sont mappées en un état d'erreur dans l'UI State pour informer l'utilisateur via des messages clairs (SnackBar, etc.).

## 4. Spécificités d’implémentation – Kotlin/Compose

*   **Packages Clés** : `firebase-auth-ktx`, `firebase-firestore-ktx`, `cloudinary-android`, `onesignal`, `org.osmdroid:osmdroid-android`, `io.coil-kt:coil-compose`, `lifecycle-viewmodel-compose`, `navigation-compose`.
*   **Injection de Dépendances** : L'utilisation d'un framework comme Hilt est recommandée.

## 5. Critères d’acceptation

*   **CA-1** – La création d'une offre sauvegarde bien les données sur Firestore et l'image sur Cloudinary.
*   **CA-2** – Le flux principal charge et affiche correctement les offres.
*   **CA-3** – Un utilisateur ne peut pas modifier l'offre d'un autre.
*   **CA-4** – Le détail d'une offre affiche une carte OSM centrée.
*   **CA-5** – L'application gère l'absence de réseau.

## 6. Extensions possibles (hors périmètre)

*   **Messagerie instantanée** : Pour permettre aux utilisateurs de discuter directement au sujet d'une offre.
*   **Système d'évaluation et de notation** : Pour construire la confiance au sein de la communauté.
*   **Filtres de recherche avancés** : Par catégorie de service, par note, par distance.
*   **Profils utilisateurs enrichis** : Avec un historique des offres publiées et des avis reçus.

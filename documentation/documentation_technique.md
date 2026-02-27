# Documentation Technique - Application ShowYourSkill (Android Natif)

**Auteur:** MALIVERT Judin

**Client:** Société Carlet

**Projet:** ShowYourSkill

**Version:** 1.0

**Date:** 27/05/2024

---

## 1. Introduction

Cette documentation technique décrit l'implémentation native Android de l'application **ShowYourSkill**. Elle s'adresse à un public technique et présente l'architecture logicielle (MVVM), des extraits de code significatifs en Kotlin, et les principes de fonctionnement internes de l'application.

## 2. Architecture technique générale

L'application Android repose sur l'architecture **MVVM (Model-View-ViewModel)**, recommandée par Google, pour séparer clairement les responsabilités (View, ViewModel, Repository).

## 3. Flux de Données : Consultation des Offres (Lecture)

Le flux de lecture des données est au cœur de l'application. Il est entièrement réactif et basé sur les `Flow` de Kotlin.

### 3.1. `OfferRepository.kt` (Observation)

Le Repository expose une fonction `observeAll()` qui retourne un `Flow<List<Offer>>`. Ce flux est directement branché sur la collection Firestore et émet une nouvelle liste d'offres à chaque modification dans la base de données.

```kotlin
// Fichier: /data/repository/FirestoreOfferRepository.kt
override fun observeAll(): Flow<List<Offer>> = callbackFlow {
    val reg = offers()
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .addSnapshotListener { snap, err ->
            // ... gère les erreurs et transforme les documents en List<Offer>
            trySend(list).isSuccess
        }
    awaitClose { reg.remove() } // Ferme l'écouteur à la fin du Flow
}
```

### 3.2. `OfferListViewModel.kt`

Ce ViewModel consomme le flux du Repository et le combine avec un flux de recherche (`_query`) pour produire la liste filtrée finale à afficher dans l'UI.

```kotlin
// Fichier: /viewmodel/OfferListViewModel.kt
class OfferListViewModel(repo: OfferRepository) : ViewModel() {

    private val allOffers: Flow<List<Offer>> = repo.observeAll()
    private val _query = MutableStateFlow("")

    // Combine le flux des offres et le flux de la recherche
    val filtered: StateFlow<List<Offer>> =
        combine(allOffers, _query) { offers, q ->
            if (q.trim().isEmpty()) offers
            else {
                // ... logique de filtrage
            }
        }.stateIn(viewModelScope, /* ... */, emptyList())
}
```

## 4. Flux de Données : Création d'une Offre (Écriture)

Le processus de création d'offre est géré par une série de composants dédiés, suivant une stratégie robuste pour garantir l'intégrité des données.

### 4.1. `OfferRepository.kt` (Création)

Pour la création, le Repository expose plusieurs méthodes qui sont orchestrées par le ViewModel.

```kotlin
// Fichier: /data/repository/FirestoreOfferRepository.kt

// 1. Crée le document dans Firestore avec des champs vides et retourne son ID
override suspend fun createAndReturnId(/*...*/) : String { /*...*/ }

// 2. Uploade l'image sur Cloudinary
override suspend fun uploadOfferImageAndGetUrl(/*...*/) : String { /*...*/ }

// 3. Ajoute l'URL de l'image au tableau dans le document Firestore
override suspend fun attachPhotoUrl(/*...*/) { /*...*/ }
```

### 4.2. `AddOfferViewModel.kt`

Ce ViewModel orchestre la création d'une offre en plusieurs étapes, en dialoguant avec le `OfferRepository`.

```kotlin
// Fichier: /viewmodel/AddOfferViewModel.kt
class AddOfferViewModel(private val repo: OfferRepository, /*...*/) : ViewModel() {

    fun submit() {
        viewModelScope.launch {
            // ...
            try {
                // Étape 1: Créer le document dans Firestore et obtenir l'ID
                val offerId = repo.createAndReturnId(...)

                // Étape 2: Pour chaque photo, l'uploader et attacher son URL
                for (uri in s.localPhotos) {
                    val url = repo.uploadOfferImageAndGetUrl(offerId, uri)
                    repo.attachPhotoUrl(offerId, url)
                }

                _ui.update { it.copy(loading = false, done = true) }
            } catch (e: Exception) { /*...*/ }
        }
    }
}
```

### 4.3. `AddOfferScreen.kt`

Cet écran est un formulaire dont l'état est entièrement géré par le `AddOfferViewModel`. Il est responsable de l'affichage du formulaire et de la remontée des actions utilisateur au ViewModel.

## 5. Schéma logique de fonctionnement : Création d'une Offre

Le flux de données pour créer une offre est le suivant :

1.  **Utilisateur** → Interagit avec le formulaire sur `AddOfferScreen` et clique sur "Soumettre".
2.  **View** → Appelle la méthode `submit()` du `AddOfferViewModel`.
3.  **ViewModel** → Met à jour son état UI (`loading = true`) et lance une coroutine.
4.  **ViewModel** → Appelle `repo.createAndReturnId(...)`.
5.  **Repository** → Crée un document dans Firestore avec une liste `photoUrls` vide et retourne l'ID du document.
6.  **ViewModel** → Reçoit l'ID de l'offre.
7.  **ViewModel** → Commence une boucle sur les URIs des photos locales.
8.  (Dans la boucle) **ViewModel** → Appelle `repo.uploadOfferImageAndGetUrl(offerId, uri)`.
9.  (Dans la boucle) **Repository** → Uploade l'image sur Cloudinary et retourne l'URL publique.
10. (Dans la boucle) **ViewModel** → Appelle `repo.attachPhotoUrl(offerId, url)`.
11. (Dans la boucle) **Repository** → Met à jour le document Firestore en ajoutant l'URL à la liste `photoUrls`.
12. **ViewModel** (après la boucle) → Met à jour son état UI (`loading = false`, `done = true`).
13. **View** → Se recompose pour afficher un message de succès et naviguer vers un autre écran.

## 6. Diagramme de Séquence : Création d'une Offre

```mermaid
sequenceDiagram
    participant UI as (View)
    participant ViewModel as (AddOfferViewModel)
    participant Repository as (OfferRepository)
    participant Firebase
    participant Cloudinary

    UI->>ViewModel: L'utilisateur clique sur "Soumettre" (submit())
    ViewModel->>Repository: createAndReturnId(...)
    Repository->>Firebase: add(data) : Crée le document d'offre
    Firebase-->>Repository: offerId
    Repository-->>ViewModel: offerId

    loop Pour chaque photo
        ViewModel->>Repository: uploadOfferImageAndGetUrl(offerId, uri)
        Repository->>Cloudinary: upload(image)
        Cloudinary-->>Repository: imageUrl
        Repository-->>ViewModel: imageUrl

        ViewModel->>Repository: attachPhotoUrl(offerId, imageUrl)
        Repository->>Firebase: update(offerId, {photoUrls: ...}) : Ajoute l'URL au tableau
    end

    ViewModel->>UI: Met à jour StateFlow (done = true)
    Note right of UI: L'UI se recompose pour afficher<br/>l'état de succès et naviguer.
```

## 7. Conclusion

Ce projet démontre l'efficacité de la stack Android native moderne pour construire des applications connectées. En combinant **Jetpack Compose**, l'architecture **MVVM**, et une stratégie de persistance robuste avec **Firebase** et **Cloudinary**, **ShowYourSkill** offre une solution performante et maintenable.

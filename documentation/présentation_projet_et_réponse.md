# Présentation du Projet ShowYourSkill et Réponse au Besoin

**Auteur:** MALIVERT Judin

**Client:** Société Carlet

**Projet:** ShowYourSkill

**Version:** 1.1

**Date:** 27/05/2024

---

## 1. Introduction

Ce document présente le projet **ShowYourSkill**, une application mobile conçue pour dynamiser l'échange de services et de compétences au niveau local. Il expose l'opportunité de marché, la solution proposée, et la manière dont son architecture technique et fonctionnelle répond aux besoins des utilisateurs modernes.

## 2. L'Opportunité : Valoriser les Compétences Locales

Le marché du service à la personne est en pleine expansion. Cependant, il manque souvent une plateforme simple et locale qui permette de connecter directement l'offre et la demande. Le besoin principal identifié est donc une solution :
*   **Locale** : pour trouver des prestataires dans son quartier et favoriser les circuits courts.
*   **Simple** : pour publier une offre ou trouver une compétence en quelques clics.
*   **Directe** : pour mettre en relation les gens sans intermédiaire complexe.

## 3. Notre Solution : ShowYourSkill

**ShowYourSkill** est une application mobile native Android conçue pour répondre précisément à ces défis. Elle transforme le smartphone de l'utilisateur en une véritable place de marché locale pour les services et les compétences.

### Proposition de Valeur

La force de **ShowYourSkill** réside dans sa capacité à offrir une **visibilité immédiate et géolocalisée**, ainsi qu'une **communication fluide**.

L'application permet de :
*   **Monétiser ses compétences** en touchant une audience locale ciblée.
*   **Trouver facilement de l'aide** pour des besoins spécifiques.
*   **Créer du lien social** en facilitant des échanges directs et sécurisés via une messagerie intégrée.

## 4. Réponse Technique et Fonctionnelle

L'architecture de **ShowYourSkill** a été pensée pour être robuste et évolutive, tout en garantissant une expérience utilisateur complète.

### Piliers Fonctionnels

L'application s'articule autour de plusieurs fonctionnalités clés :

*   **Un système d'offres complet :** L'utilisateur a le contrôle total sur ses publications, de la création à la modification (CRUD), en passant par l'ajout de photos et la définition précise de la localisation.
*   **Un profil utilisateur personnalisable :** Chaque utilisateur dispose d'un profil avec un nom et une photo qu'il peut modifier, ce qui permet de construire son identité numérique et de renforcer la confiance au sein de la communauté.
*   **Une messagerie intégrée :** La plateforme ne se contente pas de lister des offres. Elle intègre une messagerie privée qui permet aux utilisateurs d'entamer une discussion, de poser des questions et de s'organiser directement et simplement.
*   **Une forte dimension locale :** Grâce à l'intégration de cartes (OpenStreetMap) et à la recherche par lieu, l'application met l'accent sur la proximité et les échanges locaux.

### Écosystème de Services Cloud

```mermaid
graph TD
    subgraph "Backend Services"
        Firebase["Firebase<br>(Auth, Firestore, Chat)"]
        Cloudinary["Cloudinary<br>(Stockage Images)"]
        OneSignal["OneSignal<br>(Notifications)"]
    end

    subgraph "Frontend"
        App["Application Android<br>(Kotlin & Jetpack Compose)"]
    end

    User[Utilisateur] <--> App
    App <--> Firebase
    App <--> Cloudinary
    App <--> OneSignal
```

*   **Plateforme Applicative :** Le développement natif en **Kotlin** avec **Jetpack Compose** assure une expérience utilisateur fluide et performante, parfaitement intégrée à l'écosystème Android.

## 5. Conclusion

**ShowYourSkill** est une plateforme complète qui apporte une valeur ajoutée tangible à la communauté locale. En combinant une interface intuitive, des fonctionnalités de communication directe et une architecture technique moderne, le projet répond à un besoin clair du marché en proposant un outil puissant et accessible.

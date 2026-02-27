# Documentation Fonctionnelle - Application ShowYourSkill

**Auteur:** MALIVERT Judin

**Client:** Société Carlet

**Projet:** ShowYourSkill

**Version:** 1.1

**Date:** 27/05/2024

---

## Introduction

Cette documentation décrit le fonctionnement de l'application **ShowYourSkill** du point de vue de l'utilisateur. Elle présente le parcours, les écrans et les interactions fonctionnelles.

## 1. Vue d’ensemble fonctionnelle

L'application permet de créer, gérer, consulter et discuter autour d'offres de services et de compétences locales.

## 2. Diagramme des Cas d'Utilisation

```mermaid
graph TD
    subgraph "Gestion des Offres"
        UC1[Créer une offre]
        UC2[Modifier son offre]
        UC3[Consulter les offres]
    end
    subgraph "Interactions"
        UC4[Contacter un prestataire]
        UC5[Discuter par messagerie]
    end
    subgraph "Gestion du Compte"
        UC6[S'authentifier]
        UC7[Modifier son profil]
    end

    User[Utilisateur] --> UC1
    User --> UC2
    User --> UC3
    User --> UC4
    User --> UC5
    User --> UC6
    User --> UC7
```

## 3. Parcours utilisateur global

1.  **Connexion** ou **création de compte**.
2.  Consultation du **flux principal des offres**.
3.  Sélection d'une offre pour en voir les **détails**.
4.  Depuis le détail, possibilité de **contacter** le prestataire pour initier une discussion.
5.  Accès à la **liste des conversations** pour suivre les échanges.
6.  Accès à son **profil** pour modifier ses informations personnelles.

## 4. Écran de connexion (Login)

*   **Champs :** Adresse e-mail, Mot de passe.
*   **Actions :**
    *   Bouton "Se connecter".
    *   Lien pour basculer vers la création de compte.

![Écran de connexion](./assets/connexion.png)

## 5. Écran principal (Flux d'offres)

Une fois connecté, l'utilisateur arrive sur cet écran qui liste les dernières offres publiées. C'est la page d'accueil de l'application.

*   **Contenu :** Affiche une liste de cartes, chacune représentant une offre avec son titre, une photo principale et sa localisation.
*   **Actions :**
    *   Appuyer sur une offre pour voir ses détails.
    *   Un bouton flottant "+" permet de démarrer la création d'une nouvelle offre.

![Flux d'offres](./assets/flux_offres.png)

## 6. Écran de détail d'une offre

Cet écran affiche toutes les informations sur une offre et constitue le point de départ pour l'interaction.

*   **Contenu :** Titre, galerie de photos, description, tags, et carte de localisation.
*   **Actions principales :**
    *   **Bouton "Contacter" :** Initie une conversation avec le propriétaire de l'offre. Ce bouton est désactivé si vous êtes le propriétaire.
    *   **Bouton "Modifier" :** N'est visible que si vous êtes le propriétaire de l'offre. Il mène au formulaire d'édition.

![Détail d'une offre](./assets/detail_offre.png)

## 7. Écran de création/modification d'offre

C'est ici que l'utilisateur peut créer ou éditer une offre.

*   **Fonctionnalités disponibles (champs de formulaire) :**
    *   Saisie du **titre**.
    *   Saisie de la **description**.
    *   Ajout de **tags** (mots-clés séparés par des virgules).
    *   **Sélecteur de photos** (via la galerie ou l'appareil photo).
    *   **Champ de localisation** (permet de rechercher une ville ou d'utiliser la position GPS actuelle).
    *   Prévisualisation de la localisation sur une mini-carte.
*   **Action :** Un bouton "Publier" valide le formulaire et publie l'offre.

![Écran de création d'offre](./assets/creation_offre.png)

## 8. Écran de Profil

Cet écran permet à l'utilisateur de gérer ses informations personnelles.

*   **Fonctionnalités :**
    *   Visualiser son nom et sa photo de profil actuels.
    *   Appuyer sur sa photo pour en sélectionner une nouvelle (galerie/appareil photo).
    *   Appuyer sur son nom pour le modifier.

![Écran de profil](./assets/profil.png)

## 9. Écrans de Messagerie

La messagerie permet aux utilisateurs de communiquer directement.

*   **Liste des conversations :** Affiche un aperçu de toutes les discussions en cours.
*   **Écran de chat :** Affiche l'historique des messages avec un utilisateur et permet d'en envoyer de nouveaux.

![Écran de chat](./assets/chat.png)

## 10. Gestion des erreurs

Des messages clairs informent l'utilisateur en cas de problème (connexion, formulaire incomplet, etc.).

## 11. Règles fonctionnelles

*   **RF1** – Un utilisateur doit être authentifié pour créer une offre ou contacter un autre utilisateur.
*   **RF2** – Un utilisateur ne peut modifier que ses propres offres et son propre profil.

## 12. Évolutions possibles

*   **Amélioration de la messagerie** : Ajout d'une liste centrale des conversations, statuts "lu"/"non lu", notifications en temps réel.
*   **Système de notation** : Permettre aux clients de noter les prestations.
*   **Filtres de recherche avancés** : Par catégorie, par note, par distance.
*   **Modération par un administrateur** : Panneau de contrôle pour valider les annonces.

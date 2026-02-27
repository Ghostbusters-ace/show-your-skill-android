# Cahier des charges détaillé

**Client:** Société Carlet

**Projet:** ShowYourSkill

**Auteur:** MALIVERT Judin

**Version:** 1.0

**Date:** 27/05/2024

---

## Table des matières

1.  [Contexte et objectifs du projet](#1-contexte-et-objectifs-du-projet)
2.  [Périmètre du projet](#2-périmètre-du-projet)
3.  [Utilisateurs cibles](#3-utilisateurs-cibles)
4.  [Exigences fonctionnelles](#4-exigences-fonctionnelles)
5.  [Exigences non fonctionnelles](#5-exigences-non-fonctionnelles)
6.  [Contraintes techniques](#6-contraintes-techniques)
7.  [Environnement technique](#7-environnement-technique)
8.  [Sécurité et confidentialité](#8-sécurité-et-confidentialité)
9.  [Livrables attendus](#9-livrables-attendus)
10. [Critères de réussite](#10-critères-de-réussite)
11. [Conclusion](#11-conclusion)

---

## Cahier des charges détaillé

Le présent cahier des charges décrit de manière détaillée les exigences fonctionnelles, techniques et organisationnelles pour la création de l'application **ShowYourSkill**. Ce document sert de contrat et de référence pour toutes les parties prenantes du projet.

### 1. Contexte et objectifs du projet

Le projet **ShowYourSkill** consiste à développer une application mobile native Android. 
L'objectif est de créer une plateforme permettant aux utilisateurs de publier et de découvrir des 
"offres". Ces offres peuvent concerner des services, des compétences.
L'application vise à faciliter la mise en relation locale entre des voisins ou des personnes proches,
en s'appuyant sur une interface moderne, une gestion de la localisation et un écosystème de services cloud robustes (Firebase, Cloudinary, OneSignal).

#### 1.1. Analyse Fonctionnelle du Besoin (Diagramme "Bête à cornes")

Pour synthétiser le besoin fondamental de l'utilisateur, le diagramme suivant est établi :

*   **À qui le produit rend-il service ?**
    *   Aux **Utilisateurs** (fournisseurs de services/compétences et clients potentiels).

*   **Sur quoi le produit agit-il ?**
    *   Sur les **offres de services et de compétences** publiées sur la plateforme.

*   **Dans quel but ?**
    *   Pour permettre de **publier et découvrir des offres localement** afin de mettre en relation des personnes.

### 2. Périmètre du projet

Le périmètre du projet pour cette première version inclut :
*   L'authentification sécurisée des utilisateurs via Firebase Authentication.
*   La gestion complète des offres (création, lecture, mise à jour, suppression - CRUD).
*   L'ajout de photos aux offres (stockées sur Cloudinary), soit depuis la galerie, soit en utilisant l'appareil photo.
*   La géolocalisation des offres, avec recherche par lieu et utilisation de la position de l'appareil.
*   La visualisation des offres sur une carte (via OpenStreetMap).
*   Les notifications push via OneSignal pour informer les utilisateurs.

Le projet exclut volontairement des fonctionnalités avancées pour cette itération, comme un système de paiement intégré, une messagerie instantanée complexe ou des algorithmes de recommandation avancés, afin de se concentrer sur le cœur de l'offre.

### 3. Utilisateurs cibles

L'application s'adresse principalement à deux types d'utilisateurs :
*   **Fournisseurs :** Particuliers, artisans, ou auto-entrepreneurs souhaitant proposer leurs services et leurs compétences.
*   **Clients :** Particuliers ou entreprises à la recherche de services ou de compétences spécifiques, notamment à proximité.

### 4. Exigences fonctionnelles

*   **Authentification utilisateur** : Connexion/inscription via email/mot de passe gérée par Firebase.
*   **Gestion des offres (CRUD)** : Les utilisateurs authentifiés peuvent créer, modifier et supprimer leurs propres offres.
*   **Création d'une offre** : Une offre doit contenir un titre, une description, des tags, une ou plusieurs photos et une localisation.
*   **Gestion des photos** : Possibilité de prendre une photo ou d'en sélectionner plusieurs depuis la galerie du téléphone pour les téléverser sur Cloudinary.
*   **Gestion de la localisation** :
    *   Rechercher un lieu (ville) par texte pour associer une localisation à l'offre.
    *   Utiliser la position GPS actuelle de l'appareil pour définir la localisation.
    *   Prévisualiser la localisation sur une carte OSM.
*   **Notifications** : Recevoir des notifications push lors d'événements pertinents (par exemple, validation d'une offre).
*   **Consultation des offres** : Les utilisateurs peuvent parcourir et consulter les offres publiées par d'autres.

### 5. Exigences non fonctionnelles

*   **Performance et réactivité** : L'interface, développée en Jetpack Compose, doit être fluide et réactive.
*   **Fiabilité** : La communication avec les backends (Firebase, Cloudinary) doit être stable. L'application doit gérer les états (chargement, erreur, succès) de manière claire pour l'utilisateur.
*   **Maintenabilité** : Le code doit suivre une architecture claire (MVVM) et des bonnes pratiques pour faciliter les évolutions et la maintenance.
*   **Sécurité** : L'authentification doit être sécurisée et les accès à la base de données Firestore protégés par des règles de sécurité (Security Rules).
*   **Ergonomie** : L'interface doit être moderne, intuitive et conforme aux guides de conception Material Design 3.

### 6. Contraintes techniques

*   Développement natif pour **Android** avec le langage **Kotlin**.
*   Utilisation de **Jetpack Compose** pour l'interface utilisateur.
*   Nécessite une connexion Internet pour interagir avec les services cloud (Firebase, Cloudinary, OneSignal).
*   Nécessite les autorisations de l'utilisateur pour l'accès à la caméra et à la localisation (fine et grossière) pour bénéficier de toutes les fonctionnalités.

### 7. Environnement technique

*   **IDE** : Android Studio
*   **Langage** : Kotlin
*   **Boîte à outils UI** : Jetpack Compose
*   **Services Backend** :
    *   **Firebase** : Authentification, base de données (Firestore), Analytics, FCM.
    *   **Cloudinary** : Stockage et gestion des images.
    *   **OneSignal** : Envoi de notifications push.
    *   **Zapier** : Automatisation de workflows (ex: validation).
*   **APIs tierces** :
    *   `org.osmdroid:osmdroid-android` pour l'intégration des cartes OpenStreetMap.
    *   `io.coil-kt:coil-compose` pour le chargement d'images.
*   **Plateforme cible** : Android

### 8. Sécurité et confidentialité

L'application utilisera Firebase Authentication pour sécuriser l'accès. Les règles de sécurité de Firestore garantiront que les utilisateurs ne peuvent modifier que leurs propres offres. L'application demandera explicitement les permissions nécessaires (caméra, localisation) et n'utilisera ces données que dans le cadre des fonctionnalités décrites.

### 9. Livrables attendus

1.  Cahier des charges détaillé
2.  Présentation du projet et réponse au besoin
3.  Architecture fonctionnelle et technique
4.  Documentation technique
5.  Documentation fonctionnelle
6.  Politique de confidentialité
7.  Cahier de recette
8.  Rapport d'activité
9.  Guide d'utilisation
10. Conditions Générales d'Utilisation (CGU)
11. Mentions légales

### 10. Critères de réussite

Le projet est considéré comme un succès si l'application est fonctionnelle, stable, et respecte l'ensemble des exigences décrites dans ce document. La fiabilité des interactions avec Firebase, Cloudinary et OneSignal, ainsi que la fluidité de l'expérience utilisateur, sont des critères essentiels.

### 11. Conclusion

Ce cahier des charges constitue le document de référence pour le développement du projet **ShowYourSkill**. Il assure une compréhension commune des objectifs et des exigences et servira de base pour la validation du produit final.

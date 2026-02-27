# Cahier de Recette - Application ShowYourSkill

---

## Bilan de la Recette

| | Statut |
| :--- | :--- |
| **Version :** | 1.0 |
| **Environnement :** | Android |
| **Langage :** | Kotlin |
| **Résultat d'ensemble :** | Succès |
| **KO (non bloquant) :** | 0 |
| **Non exécuté :** | 2 |
| **Validation :** | Recette terminée |

## Plan de Test

### 1. Authentification

| Scénario | Résultat attendu | Résultat obtenu | Remarques | Statut | Priorité |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **AUTH-01 :** Connexion avec des identifiants valides. | L'utilisateur est connecté et redirigé vers l'écran du flux d'offres. | Conforme | Géré par Firebase Auth. | **OK** | **Haute** |
| **AUTH-02 :** Connexion avec un mot de passe erroné. | Un message d'erreur clair est affiché. | Conforme | Géré par Firebase Auth. | **OK** | **Haute** |
| **AUTH-03 :** Connexion avec un email inconnu. | Un message d'erreur clair est affiché. | Conforme | Géré par Firebase Auth. | **OK** | **Moyenne** |
| **AUTH-04 :** Déconnexion. | L'utilisateur est déconnecté et redirigé vers l'écran de connexion. | Conforme | | **OK** | **Haute** |
| **AUTH-05 :** Création d'un nouveau compte. | L'utilisateur peut créer un compte qui est ensuite utilisable pour la connexion. | Conforme | Géré par Firebase Auth. | **OK** | **Haute** |
| **AUTH-06 :** Tentative de connexion avec des champs vides. | Un message d'erreur clair est affiché pour chaque champ manquant. | Conforme | Message d'erreur fonctionnel. | **OK** | **Moyenne** |

### 2. UI - UX (Navigation et Affichage)

| Scénario | Résultat attendu | Résultat obtenu | Remarques | Statut | Priorité |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **UI-01 :** Affichage du flux d'offres après connexion. | La liste des offres s'affiche. | Conforme | | **OK** | **Haute** |
| **UI-02 :** Navigation vers le détail d'une offre. | Au clic sur une carte d'offre, l'écran de détail de cette offre s'affiche. | Conforme | | **OK** | **Haute** |
| **UI-03 :** Affichage des données dans le détail de l'offre. | L'écran affiche titre, description, photos, carte OSM. | Conforme | | **OK** | **Haute** |
| **UI-04 :** Navigation vers l'écran de création d'offre. | Le clic sur le bouton flottant "+" redirige vers le formulaire de création. | Conforme | | **OK** | **Haute** |

### 3. Gestion des Offres (CRUD)

| Scénario | Résultat attendu | Résultat obtenu | Remarques | Statut | Priorité |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **OFFER-01 :** Création d'une offre valide. | L'offre est créée, l'image est sur Cloudinary, les données sur Firestore. L'offre apparaît dans le flux. | Conforme | | **OK** | **Haute** |
| **OFFER-02 :** Tentative de création avec champ obligatoire manquant. | Le formulaire est refusé et un message d'erreur indique quels champs sont requis (ex: titre). | Conforme | La validation des champs est fonctionnelle. | **OK** | **Haute** |
| **OFFER-03 :** Ajout d'une photo depuis la galerie. | L'utilisateur peut choisir une image, qui s'affiche en prévisualisation dans le formulaire. | Conforme | | **OK** | **Haute** |
| **OFFER-04 :** Prise de photo avec l'appareil. | L'appareil photo s'ouvre. Après capture, l'image s'affiche en prévisualisation dans le formulaire. | Conforme | | **OK** | **Moyenne** |
| **OFFER-05 :** Définir la localisation via recherche de ville. | L'utilisateur tape un nom de ville, valide, et la mini-carte se met à jour avec la position trouvée. | Conforme | | **OK** | **Haute** |
| **OFFER-06 :** Définir la localisation via GPS. | En cliquant sur "Utiliser ma position", la mini-carte se met à jour avec la position actuelle de l'appareil. | Conforme | | **OK** | **Haute** |
| **OFFER-07 :** Modification d'une de ses offres. | L'utilisateur peut ouvrir une de ses offres et la modifier. Les changements sont sauvegardés. | Conforme | La fonctionnalité est implémentée. | **OK** | **Moyenne** |

### 4. Gestion du Profil

| Scénario | Résultat attendu | Résultat obtenu | Remarques | Statut | Priorité |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **PROFILE-01 :** Modification du nom d'utilisateur. | L'utilisateur peut modifier son nom. Le changement est visible sur son profil. | Conforme | | **OK** | **Moyenne** |
| **PROFILE-02 :** Modification de la photo de profil. | L'utilisateur peut choisir une nouvelle photo (galerie/appareil photo) qui remplace l'ancienne. | Conforme | | **OK** | **Moyenne** |

### 5. Messagerie

| Scénario | Résultat attendu | Résultat obtenu | Remarques | Statut | Priorité |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **CHAT-01 :** Initier une conversation. | Le clic sur "Contacter" depuis une offre ouvre un écran de chat avec le propriétaire. | Conforme | | **OK** | **Haute** |
| **CHAT-02 :** Envoyer un message. | Le message est envoyé et apparaît dans la conversation. | Conforme | | **OK** | **Haute** |
| **CHAT-03 :** Accéder à la liste des conversations. | Un écran liste toutes les conversations en cours de l'utilisateur. | Conforme | | **OK** | **Moyenne** |

### 6. Sécurité

| Scénario | Résultat attendu | Résultat obtenu | Remarques | Statut | Priorité |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **SEC-01 :** Un utilisateur ne peut pas modifier/supprimer l'offre d'un autre. | Les boutons de modification/suppression ne sont pas visibles sur l'offre d'un autre utilisateur. | Conforme | La logique de l'UI et les règles Firestore fonctionnent. | **OK** | **Haute** |
| **SEC-02 :** Accès à la création d'offre sans être connecté. | L'utilisateur est systématiquement redirigé vers la page de connexion s'il tente d'accéder à cet écran. | Conforme | | **OK** | **Haute** |

### 7. Gestion des Erreurs

| Scénario | Résultat attendu | Résultat obtenu | Remarques | Statut | Priorité |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **ERR-01 :** Lancement de l'application sans connexion Internet. | Un message d'erreur clair est affiché, indiquant le problème de réseau. | À définir | | Non exécuté | **Moyenne** |
| **ERR-02 :** Perte de connexion pendant la création d'une offre. | L'action de sauvegarde échoue et un message d'erreur clair informe l'utilisateur. | À définir | | Non exécuté | **Haute** |
| **ERR-03 :** Recherche d'une ville inexistante. | Un message d'erreur "Ville non trouvée" est affiché. | Conforme | Un message d'erreur est bien affiché. | **OK** | **Moyenne** |

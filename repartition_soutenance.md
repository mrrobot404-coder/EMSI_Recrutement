# Préparation Soutenance : Répartition du Code

Voici une proposition de répartition des fichiers et des concepts à maîtriser pour votre soutenance de demain.

---

## 👥 Binôme 1 : L'Espace Recruteur
**Responsabilité :** Expliquer comment une entreprise poste une offre et gère ses recrutements.

### 📂 Fichiers Clés à Maîtriser
1.  **`RecruiterHomeActivity.java`**
    *   *Concept :* Le tableau de bord principal. Expliquer les intentions (Intents) vers les autres pages.
2.  **`CreateOfferActivity.java`**
    *   *Concept :* Formulaire de création.
    *   *Point technique :* Montrer comment l'objet `Offer` est créé avec `isValidated = false` par défaut (attente admin).
3.  **`ManageOffersActivity.java`**
    *   *Concept :* Liste des offres créées par *ce* recruteur.
    *   *Point technique :* Utilisation de `OfferDao.getOffersByRecruiter(recruiterId)`.
4.  **`ApplicationsReceivedActivity.java`**
    *   *Concept :* Réception des CVs.
    *   *Point technique :* Expliquer le filtre : on ne voit que les applications où `isAdminValidated = true`.

### 🗄️ Base de Données (Partie Recruteur)
*   **Entity : `Offer.java`** (Champs: titre, salaire, description...).
*   **DAO : `OfferDao.java`** (Requêtes SQL pour insérer et lire les offres).

### ❓ Questions probables du jury
*   *"Comment le recruteur sait si son offre est en ligne ?"* -> Il attend la validation.
*   *"Comment assurez-vous que le recruteur X ne voit pas les offres du recruteur Y ?"* -> Filtrage par `recruiterId`.

---

## 👥 Binôme 2 : Espace Candidat & Administration (Sécurité)
**Responsabilité :** Expliquer le parcours étudiant et le rôle crucial de l'Admin (le "double verrou").

### 📂 Fichiers Clés à Maîtriser (Candidat)
1.  **`CandidateHomeActivity.java`** & **`OfferListActivity.java`**
    *   *Concept :* Affichage des offres.
    *   *Point technique :* `OfferDao.getAllOffers()` ne retourne que celles où `isValidated = true`.
2.  **`OfferDetailActivity.java`** (Très important !)
    *   *Concept :* C'est là qu'on postule.
    *   *Point technique :* Expliquer la `showApplicationDialog()` (Popup) et la création de l'`Application` avec `isAdminValidated = false`.

### 📂 Fichiers Clés à Maîtriser (Admin)
1.  **`AdminHomeActivity.java`**
    *   *Concept :* Le centre de contrôle.
2.  **`AdminPendingOffersActivity.java`**
    *   *Action :* Passer `isValidated` de `false` à `true`.
3.  **`AdminPendingApplicationsActivity.java`**
    *   *Action :* Passer `isAdminValidated` de `false` à `true` (Le "passerelle" vers le recruteur).
4.  **`RegisterActivity.java`**
    *   *Point technique :* Montrer la **Regex Email** et la validation de la **matricule**.

### 🗄️ Base de Données (Partie Candidat/Admin)
*   **Entity : `User.java`** (Champs: Matricule, ID Partenaire).
*   **Entity : `Application.java`** (Champs: CV, Lettre, status de validation).

### ❓ Questions probables du jury
*   *"Pourquoi cette double validation ?"* -> Pour éviter les fausses offres et les CVs poubelles.
*   *"Est-ce que l'admin a accès à tout ?"* -> Oui, grâce à la "backdoor" (`admin@emsi.ma`).

---

## 🚀 Conseil Général pour les 4
Soyez prêts à montrer le **Flux complet** en direct :
1.  (Binôme 1) créée l'offre.
2.  (Binôme 2) valide l'offre en Admin.
3.  (Binôme 2) postule en Candidat.
4.  (Binôme 2) valide la candidature en Admin.
5.  (Binôme 1) consulte le CV reçu.

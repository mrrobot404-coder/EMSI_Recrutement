# EMSI Recrutement - Manuel d'Utilisation

## Description du Projet
**EMSI Recrutement** est une application mobile Android conçue pour faciliter la mise en relation entre les étudiants de l'EMSI et les entreprises partenaires. Elle centralise les offres de stage et d'emploi tout en assurant un contrôle qualité rigoureux grâce à un système de **double validation administrative**.

### Fonctionnalités Clés
*   **Authentification Sécurisée** : Inscription et connexion pour Candidats (Étudiants) et Recruteurs.
*   **Validation des Comptes** : Chaque nouveau compte (hors Admin) doit être validé par l'Administrateur avant de pouvoir se connecter.
*   **Validation des Offres** : Les offres postées par les recruteurs sont invisibles aux candidats tant qu'elles ne sont pas validées par l'Admin.
*   **Validation des Candidatures** : Les candidatures (CV + Lettre) sont invisibles aux recruteurs tant qu'elles ne sont pas validées par l'Admin.

---

## Workflows (Guide d'Utilisation)

### 1. Rôle : Administrateur (Le Superviseur)
L'administrateur est le garant de la qualité et de la sécurité de la plateforme.

**Accès Admin (Backdoor) :**
*   **Email** : `admin@emsi.ma`
*   **Mot de passe** : `admin`

**Workflow Admin :**
1.  **Valider les Utilisateurs** :
    *   Allez dans "Valider les Utilisateurs".
    *   Voyez la liste des nouveaux inscrits (Candidats avec ID Étudiant, Recruteurs avec ID Partenaire).
    *   Cliquez sur **VALIDER** pour activer leur compte.
2.  **Valider les Offres** :
    *   Allez dans "Valider les Offres".
    *   Voyez les offres postées par les recruteurs.
    *   Cliquez sur l'offre pour voir les détails, puis **VALIDER** pour la rendre visible aux étudiants.
3.  **Valider les Candidatures** :
    *   Allez dans "Valider les Candidatures".
    *   Voyez qui a postulé à quoi, avec le **CV** et la **Lettre de Motivation**.
    *   Cliquez sur **VALIDER** pour transmettre la candidature au recruteur concerné.

---

### 2. Rôle : Recruteur (L'Entreprise)
Le recruteur cherche des talents pami les étudiants de l'EMSI.

**Comptes Partenaires Pré-configurés (Accès immédiat) :**
*   **OCP Group** : ID `PARTNER_001` ou Email `recrute@ocp.ma` / Pass `ocp123`
*   **Capgemini** : ID `PARTNER_002` ou Email `jobs@capgemini.com` / Pass `cap123`
*   **Atos** : ID `PARTNER_003` ou Email `careers@atos.net` / Pass `atos123`

**Workflow Recruteur :**
1.  **Connexion** : Connectez-vous avec l'un des **ID Partenaires** ou **Emails** ci-dessus.
2.  **Créer une Offre** :
    *   Allez dans "Créer une offre".
    *   Remplissez les détails (Titre, Description, Salaire, Ville).
    *   Cliquez sur "Publier". L'offre passe en statut **"En Attente de Validation"**.
3.  **Consulter les Candidatures** :
    *   Allez dans "Candidatures Reçues".
    *   Vous ne verrez **que les candidatures validées** par l'Admin (filtrées pour éviter le spam).
    *   Vous pouvez contacter les candidats retenus (via les infos fournies).

---

### 3. Rôle : Candidat (L'Étudiant)
L'étudiant cherche un stage ou un emploi.

**Workflow Candidat :**
1.  **Inscription** : Créez un compte "Candidat" avec votre ID Étudiant (Matricule). (Attendez la validation Admin).
2.  **Connexion** : Une fois validé, connectez-vous.
3.  **Rechercher une Offre** :
    *   Allez dans "Rechercher des Offres".
    *   Vous verrez la liste des offres **déjà validées** par l'Admin.
    *   Cliquez sur une offre pour voir les détails.
4.  **Postuler** :
    *   Cliquez sur "POSTULER MAINTENANT".
    *   Une fenêtre s'ouvre : Collez votre **CV** (texte) et rédigez votre **Lettre de Motivation**.
    *   Cliquez sur "Envoyer". Votre candidature passe en statut **"En Attente de Validation"**.
5.  **Suivi** :
    *   Allez dans "Mes Candidatures" pour voir l'historique de vos postulats et leur statut.

---

## Note Technique pour l'Installation
Ce fichier `.apk` est une version Debug signée automatiquement.
1.  Transférez le fichier sur votre téléphone Android.
2.  Ouvrez-le via votre gestionnaire de fichiers.
3.  Autorisez l'installation depuis cette source si demandé.
4.  Lancez "EMSI Recrutement".

**Développé par :** [Votre Nom]
**Encadré par :** Prof. Zakia Eluahhabi

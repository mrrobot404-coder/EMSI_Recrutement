# Rapport Académique : Application Mobile "EMSI Recrutement"

**Matière :** Développement Mobile Android
**Encadrante :** Professeure Zakia Eluahhabi
* * *

## Résumé
Ce projet consiste en la conception et le développement d'une application mobile Android native intitulée « EMSI Recrutement ». L'objectif principal est de créer une plateforme centralisée facilitant la mise en relation entre les étudiants de l'EMSI et les entreprises partenaires. L'application intègre un système robuste d'authentification multi-rôles (Candidat, Recruteur, Administrateur) et un flux de validation rigoureux : les inscriptions, les offres d'emploi et les candidatures sont soumises à une validation administrative. Techniquement, le projet repose sur le langage Java, l'architecture MVVM simplifiée, et la persistance des données via Room Database (SQLite).

## Abstract
This project involves the design and development of a native Android mobile application named "EMSI Recruitment". The primary objective is to create a centralized platform facilitating connections between EMSI students and partner companies. The application integrates a robust multi-role authentication system (Candidate, Recruiter, Administrator) and a rigorous validation workflow: registrations, job offers, and applications are subject to administrative approval. Technically, the project is built using Java, a simplified MVVM architecture, and data persistence via Room Database (SQLite).

## Remerciements
Nous tenons à exprimer notre profonde gratitude à notre professeure et encadrante, **Professeure Zakia Eluahhabi**, pour sa pédagogie, ses conseils avisés et son accompagnement tout au long de ce projet. Ses enseignements en développement mobile ont été fondamentaux pour la réalisation de cette application.

Nous remercions également l'École Marocaine des Sciences de l'Ingénieur (EMSI) pour nous offrir un environnement d'apprentissage stimulant et les outils nécessaires à notre formation.

* * *

## Introduction
Le marché de l'emploi pour les jeunes diplômés et stagiaires nécessite des outils adaptés et réactifs. Dans le contexte de l'EMSI, il est crucial de disposer d'un canal direct permettant aux entreprises partenaires de proposer des opportunités aux étudiants. Ce rapport présente le développement de l'application "EMSI Recrutement", une solution mobile répondant à ce besoin. Nous détaillerons le contexte, la conception technique, l'implémentation des fonctionnalités clés comme la double validation, et les résultats obtenus.

* * *

## I. Projet

### 1. Contexte du projet
Les étudiants de l'EMSI sont constamment à la recherche de stages et d'emplois, tandis que les entreprises partenaires cherchent des profils qualifiés. Actuellement, ces échanges se font souvent par des canaux dispersés (emails, affichages physiques). L'application "EMSI Recrutement" vise à digitaliser et sécuriser ce processus en offrant une interface mobile intuitive.

### 2. Objectifs du projet
Les objectifs principaux sont :
*   **Centralisation** : Regrouper toutes les offres de stage et d'emploi.
*   **Sécurité & Modération** : Assurer que seuls les étudiants et partenaires vérifiés accèdent à la plateforme (Validation Admin des comptes).
*   **Qualité des Contenus** : Valider chaque offre et chaque candidature avant publication/transmission pour éviter les spams ou contenus inappropriés.
*   **Expérience Utilisateur** : Offrir des parcours distincts et adaptés pour les Candidats et les Recruteurs.

### 3. Méthodologie du travail
Nous avons adopté une méthode de développement agile/itérative :
1.  **Analyse des besoins** : Définition des acteurs (Candidat, Recruteur, Admin) et des cas d'utilisation.
2.  **Conception** : Modélisation de la base de données (Entités User, Offer, Application) et des interfaces (XML).
3.  **Implémentation** : Développement incrémental (Authentification -> Gestion des Offres -> Système de Validation).
4.  **Tests** : Vérification des flux et correction de bugs (ex: gestion de la persistance des données).

* * *

## II. Conception du projet

### 1. Architecture du système
L'application suit une architecture Android classique structurée autour de composants clés :
*   **Activités (Activities)** : Gèrent l'interface utilisateur et la navigation (ex: `PromoteUserActivity`, `OfferDetailActivity`).
*   **DAO (Data Access Objects)** : Interface d'accès aux données (`UserDao`, `OfferDao`, `ApplicationDao`).
*   **Entités (Entities)** : Représentation des tables (`User`, `Offer`, `Application`).
*   **Base de Données (Room)** : `AppDatabase` agissant comme une couche d'abstraction au-dessus de SQLite.

### 2. Conception de EMSI Recrutement (Diagrammes UML)

#### Diagramme de Cas d'Utilisation
*(Insérez ici une capture de votre diagramme de cas d'utilisation)*
Les principaux cas d'utilisation sont :
*   **Candidat** : S'inscrire, Se connecter, Consulter les offres, Postuler (avec CV/Lettre).
*   **Recruteur** : S'inscrire, Se connecter, Publier une offre, Consulter les candidatures reçues.
*   **Admin** : Valider les inscriptions, Valider les offres, Valider les candidatures.

#### Diagramme de Séquence (Mermaid)
Ce diagramme détaille le flux de validation complet (l'Admin intervenant à deux reprises).

```mermaid
sequenceDiagram
    participant R as Recruteur
    participant A as Admin
    participant C as Candidat
    participant App as Application Mobile
    participant BD as Base de Données

    Note over R, BD: Phase 1 : Publication d'Offre
    R->>App: Poster une Offre
    App->>BD: Enregistrer Offre (isValidated = false)
    App-->>R: "Offre en attente de validation"

    A->>App: Voir Offres en Attente
    App->>BD: Get Pending Offers
    BD-->>App: Liste Offres
    A->>App: Valider Offre
    App->>BD: Update Offre (isValidated = true)

    Note over R, BD: Phase 2 : Candidature
    C->>App: Rechercher Offres
    App->>BD: Get Offers (isValidated = true)
    App-->>C: Affiche Offres Validées

    C->>App: Postuler (CV + Lettre)
    App->>BD: Save Application (isAdminValidated = false)
    App-->>C: "Candidature en attente de validation"

    Note over R, BD: Phase 3 : Validation Candidature
    A->>App: Voir Candidatures en Attente
    App->>BD: Get Pending Applications
    BD-->>App: Liste Candidatures (avec CV/Lettre)
    A->>App: Valider Candidature
    App->>BD: Update Application (isAdminValidated = true)

    Note over R, BD: Phase 4 : Réception
    R->>App: Voir Candidatures Reçues
    App->>BD: Get Applications (isAdminValidated = true)
    BD-->>App: Liste Candidatures Validées
    App-->>R: Affiche CV et Lettre du Candidat
```

#### Diagramme de Classe (Mermaid)
Voici la structure des données implémentée :

```mermaid
classDiagram
    class User {
        +int id
        +String name
        +String email
        +String password
        +String role
        +String studentId
        +String partnerId
        +boolean isValidated
    }
    class Offer {
        +int id
        +String title
        +String description
        +int recruiterId
        +boolean isValidated
    }
    class Application {
        +int id
        +int candidateId
        +int offerId
        +String cv
        +String motivationLetter
        +boolean isAdminValidated
    }

    User "1" --> "*" Offer : Creates
    User "1" --> "*" Application : Submits
    Offer "1" --> "*" Application : Receives
```

* * *

## III. Résultats (Images de l'application)

Cette section présente les interfaces finales de l'application.

*(Espace réservé pour vos captures d'écran)*

### 1. Authentification & Inscription
*(Insérez ici : Écran de Login et Écran d'Inscription)*
> L'utilisateur choisit son rôle. Si c'est un étudiant, il fournit son ID étudiant. Le compte est créé en statut "Non validé".

### 2. Espace Administrateur
*(Insérez ici : Dashboard Admin et Liste des Validations)*
> L'administrateur valide les nouveaux comptes, les nouvelles offres et les candidatures en attente.

### 3. Espace Recruteur
*(Insérez ici : Création d'une offre et Liste des candidatures)*
> Le recruteur poste une offre. Elle n'apparaît aux candidats qu'après validation. Il ne reçoit les candidatures qu'après validation de l'admin.

### 4. Espace Candidat
*(Insérez ici : Détail d'une offre et Popup de candidature)*
> Le candidat consulte les offres validées. En postulant, une fenêtre lui demande de saisir son CV et sa Lettre de Motivation.

* * *

## Conclusion
Le projet "EMSI Recrutement" a permis de développer une solution complète et fonctionnelle répondant aux besoins de gestion des stages et emplois au sein de l'école. L'intégration de Room Database assure une persistance fiable, et le système de double validation (Offres et Candidatures) garantit une haute qualité des échanges sur la plateforme. Ce projet a été l'occasion de mettre en pratique les concepts avancés du développement Android (RecyclerView, Intents, Room, Dialogs) et de comprendre l'importance d'une architecture backend (même locale) rigoureuse.

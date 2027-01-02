
# SmartHR AI

![Java](https://img.shields.io/badge/Java-21+-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-6DB33F)
![Spring AI](https://img.shields.io/badge/Spring%20AI-2.1.1-6DB33F)
![Angular](https://img.shields.io/badge/Angular-22-DD0031)
![MariaDB](https://img.shields.io/badge/MariaDB-10.4.32-003545)
![Gemini](https://img.shields.io/badge/Google-Gemini-4285F4)
![Ollama](https://img.shields.io/badge/Ollama-Embeddings-black)
![MCP](https://img.shields.io/badge/Protocol-MCP-blue)
![Agentic RAG](https://img.shields.io/badge/AI-Agentic%20RAG-purple)

## Présentation

SmartHR AI est un assistant intelligent de gestion des ressources humaines basé sur une architecture microservices, combinant intelligence artificielle générative, Agentic RAG et Model Context Protocol (MCP).

L'application permet aux utilisateurs d'interroger les données des collaborateurs, de consulter les politiques internes de l'entreprise et de gérer les employés et les départements depuis une interface web Angular.

Ce projet a été réalisé dans un cadre académique afin de mettre en pratique Spring Boot, Spring AI, les architectures microservices et les systèmes d'intelligence artificielle agentique.

## Objectifs

- Automatiser l'accès aux informations RH.
- Faciliter la consultation des documents internes.
- Connecter un agent IA à plusieurs sources de données via MCP.
- Combiner des données structurées et non structurées.
- Maintenir le contexte des conversations.
- Proposer une interface web intuitive pour la gestion RH.

## Fonctionnalités principales

### Assistant conversationnel IA

- Questions en langage naturel.
- Génération de réponses avec Google Gemini.
- Sélection dynamique des outils MCP.
- Recherche des informations des collaborateurs.
- Consultation des politiques internes.
- Réponses combinant données RH et documents.
- Citation des sources documentaires.
- Historique des discussions.
- Mémoire conversationnelle.
- Isolation des conversations par UUID.
- Refus des questions hors du domaine RH.
- Affichage des réponses au format Markdown.

### Gestion des collaborateurs

- Afficher les collaborateurs.
- Rechercher un collaborateur.
- Ajouter un collaborateur.
- Modifier ses informations.
- Supprimer un collaborateur.
- Associer un collaborateur à un département.

### Gestion des départements

- Afficher les départements.
- Rechercher un département.
- Ajouter un département.
- Modifier un département.
- Supprimer un département.
- Protéger les départements contenant des collaborateurs contre la suppression.

## Architecture globale

L'application repose sur trois microservices Spring Boot indépendants et un frontend Angular.

```mermaid
flowchart TD
    U[Utilisateur] --> F[Angular Frontend : 4200]

    F -->|REST API Chat| A[HR Agent Service : 8080]
    F -->|REST API CRUD| D[HR Data Service : 9090]

    A --> C[ChatClient]
    A --> M[ChatMemory]
    C <-->|LLM et Tool Calling| G[Google Gemini]

    A <-->|MCP Streamable HTTP| D
    A <-->|MCP Streamable HTTP| K[HR Knowledge Service : 9091]

    D --> J[Spring Data JPA / Hibernate]
    J --> DB[(MariaDB : 3306)]

    K --> R[RAG Service]
    R --> V[(SimpleVectorStore)]
    R --> O[Ollama : 11434]
    L[DocumentLoader] --> O
    L --> V
    DOC[Documents RH TXT] --> L
```

### Description des modules

| Module | Port | Responsabilité |
|---|---:|---|
| hr-frontend | 4200 | Interface Angular, chat IA et CRUD |
| hr-agent-service | 8080 | Agent IA, Gemini, ChatMemory et MCP Client |
| hr-data-service | 9090 | Gestion des données RH, REST API et MCP Server |
| hr-knowledge-service | 9091 | Recherche documentaire, embeddings et MCP Server |
| MariaDB | 3306 | Stockage des données relationnelles |
| Ollama | 11434 | Génération locale des embeddings |

## Stack technologique

### Backend

- Java 21+ (développement avec JDK 25)
- Spring Boot 4.2.1
- Spring AI 2.1.1
- Spring Web MVC
- Spring Data JPA
- Hibernate
- Jakarta Validation
- Lombok
- Maven
- REST API

### Intelligence artificielle

- Google Gemini
- Spring AI ChatClient
- ChatMemory
- MessageChatMemoryAdvisor
- Model Context Protocol (MCP)
- Agentic RAG
- Ollama
- nomic-embed-text
- SimpleVectorStore
- Recherche par similarité vectorielle

### Frontend

- Angular 22
- TypeScript
- HTML5
- SCSS
- Angular Signals
- ngx-markdown
- Marked
- Lucide Icons

### Base de données

- MariaDB 10.4.32
- XAMPP
- phpMyAdmin
- JDBC

### Outils de développement

- IntelliJ IDEA
- Postman
- MCP Inspector
- Git
- GitHub

## Architecture des microservices

### 1. HR Data Service

Ce microservice assure la gestion des données structurées de l'entreprise.

Il utilise Spring Data JPA et Hibernate pour communiquer avec MariaDB.

Principales responsabilités :

- Gestion des collaborateurs.
- Gestion des départements.
- Validation des données.
- Exposition des API REST.
- Exposition des outils MCP.
- Initialisation automatique des données de démonstration.

#### Modèle de données

```mermaid
erDiagram
    DEPARTMENT ||--o{ EMPLOYEE : contains

    DEPARTMENT {
        Long id PK
        String name
        String description
    }

    EMPLOYEE {
        Long id PK
        String firstName
        String lastName
        String email
        String position
        BigDecimal salary
        Integer leaveBalance
        Long department_id FK
    }
```

La base de démonstration contient initialement :

- 12 collaborateurs fictifs.
- 4 départements : IT, HR, Finance et Marketing.

Les salaires sont exprimés en dinars tunisiens (TND).

### 2. HR Knowledge Service

Ce microservice assure la recherche dans les documents internes de l'entreprise.

Il utilise Ollama pour générer les embeddings et SimpleVectorStore pour stocker les représentations vectorielles.

#### Documents intégrés

| Document | Contenu |
|---|---|
| politique_conges.txt | Congés annuels, maladie et demandes de congés |
| guide_teletravail.txt | Conditions et règles du télétravail |
| politique_formation.txt | Budget et procédures de formation |
| reglement_interieur.txt | Horaires, comportement et règles internes |

#### Pipeline RAG

```mermaid
flowchart TD
    A[Documents RH TXT] --> B[DocumentLoader]
    B --> C[Chunking par section]
    C --> D[Embeddings Ollama]
    D --> E[(SimpleVectorStore)]

    Q[Question utilisateur] --> F[Embedding de la question]
    F --> G[Recherche par similarité]
    E --> G
    G --> H[Passages pertinents]
    H --> I[Passages et sources]
    I --> J[Agent IA via MCP]
```

#### Configuration RAG

| Paramètre | Valeur |
|---|---|
| Nombre de documents | 4 |
| Nombre de chunks initial | 26 |
| Modèle d'embeddings | nomic-embed-text |
| Dimension des embeddings | 768 |
| Vector Store | SimpleVectorStore |
| Top K | 5 |
| Seuil de similarité | 0.7 |
| Métadonnées | source, chunk_index |

Les documents sont chargés et indexés au démarrage du microservice.

Le modèle conversationnel est désactivé dans ce service, qui se concentre uniquement sur la recherche documentaire.

### 3. HR Agent Service

Ce microservice représente le point central de l'intelligence artificielle.

Il utilise Google Gemini et Spring AI pour comprendre les questions, sélectionner les outils MCP et générer les réponses.

Principales responsabilités :

- Analyse des questions.
- Sélection dynamique des outils.
- Orchestration des deux serveurs MCP.
- Génération des réponses.
- Gestion de la mémoire conversationnelle.
- Application du System Prompt.
- Refus des questions hors domaine.

L'agent ne communique pas directement avec la base de données ni avec le VectorStore.

Il accède aux informations via les outils MCP.

#### Configuration de l'agent

| Paramètre | Valeur |
|---|---|
| LLM | gemini-3.5-flash-lite |
| Température | 0.2 |
| ChatMemory | MessageWindowChatMemory |
| Fenêtre mémoire | 20 messages |
| MCP Client | SYNC |
| Transport MCP | Streamable HTTP |
| Timeout MCP | 30 secondes |

## Model Context Protocol (MCP)

MCP permet de connecter l'agent IA à des outils externes de manière standardisée.

SmartHR AI utilise deux serveurs MCP et un client MCP.

### Outils MCP du HR Data Service

| Outil | Description |
|---|---|
| getAllDepartments | Récupérer tous les départements |
| getDepartmentById | Récupérer un département par identifiant |
| getAllEmployees | Récupérer tous les collaborateurs |
| getEmployeeById | Récupérer un collaborateur par identifiant |
| getEmployeesByDepartmentName | Rechercher les collaborateurs d'un département |
| searchEmployees | Rechercher un collaborateur par prénom |

### Outil MCP du HR Knowledge Service

| Outil | Description |
|---|---|
| searchKnowledgeBase | Rechercher les passages pertinents dans les documents RH |

Les deux serveurs exposent leurs outils via les endpoints :

- http://localhost:9090/mcp
- http://localhost:9091/mcp

Les outils MCP sont utilisés pour la consultation des données. Les opérations de modification passent par les API REST.

## Fonctionnement de l'Agentic RAG

Contrairement à un RAG classique, l'agent sélectionne dynamiquement les sources d'information nécessaires à la question.

```mermaid
flowchart TD
    A[Question utilisateur] --> B[Agent IA]
    B --> C{Type de question}

    C -->|Salutation| D[Réponse directe]
    C -->|Données RH| E[HR Data MCP]
    C -->|Politique RH| F[HR Knowledge MCP]
    C -->|Question combinée| G[Utiliser les deux serveurs MCP]
    C -->|Hors domaine| H[Refus]

    G --> E
    G --> F

    E --> I[Informations structurées]
    F --> J[Passages documentaires]

    I --> K[Gemini]
    J --> K

    K --> L[Réponse contextualisée avec sources si nécessaire]
```

### Exemples de questions

| Type | Exemple |
|---|---|
| Salutation | Bonjour |
| Données structurées | Qui travaille au département IT ? |
| Recherche documentaire | Quelles sont les règles du télétravail ? |
| Agentic RAG | Combien de jours de congés reste-t-il à Ahmed et comment peut-il les demander ? |
| Mémoire conversationnelle | Quel est son salaire ? |
| Hors domaine | Quelle est la capitale du Japon ? |

## Mémoire conversationnelle

SmartHR AI utilise MessageWindowChatMemory pour conserver le contexte des échanges.

Chaque discussion possède un identifiant unique `conversationId`.

```mermaid
sequenceDiagram
    participant U as Utilisateur
    participant F as Angular
    participant A as Agent IA
    participant M as ChatMemory
    participant T as MCP Data

    U->>F: Qui est Ahmed Ben Ali ?
    F->>A: Message + conversationId
    A->>M: Charger le contexte
    A->>T: searchEmployees
    T-->>A: Informations Ahmed
    A->>M: Enregistrer les messages
    A-->>F: Réponse

    U->>F: Combien de jours de congés lui reste-t-il ?
    F->>A: Message + même conversationId
    A->>M: Récupérer le contexte
    A->>T: Récupérer les données d'Ahmed
    T-->>A: leaveBalance = 18
    A-->>F: 18 jours de congés
```

La mémoire sert à comprendre le contexte, tandis que les outils MCP permettent de récupérer les informations actualisées.

Une nouvelle discussion génère un nouvel UUID afin de séparer les conversations.

## API REST

### Conversation

| Méthode | Endpoint | Description |
|---|---|---|
| POST | /api/chat | Envoyer un message à l'assistant |

### Collaborateurs

| Méthode | Endpoint | Description |
|---|---|---|
| GET | /api/employees | Lister les collaborateurs |
| GET | /api/employees/{id} | Récupérer un collaborateur |
| POST | /api/employees | Ajouter un collaborateur |
| PUT | /api/employees/{id} | Modifier un collaborateur |
| DELETE | /api/employees/{id} | Supprimer un collaborateur |
| GET | /api/employees/department/{departmentId} | Filtrer par département |
| GET | /api/employees/by-department?name=IT | Filtrer par nom du département |
| GET | /api/employees/search?firstName=Ahmed | Rechercher par prénom |

### Départements

| Méthode | Endpoint | Description |
|---|---|---|
| GET | /api/departments | Lister les départements |
| GET | /api/departments/{id} | Récupérer un département |
| POST | /api/departments | Ajouter un département |
| PUT | /api/departments/{id} | Modifier un département |
| DELETE | /api/departments/{id} | Supprimer un département |

### Exemple de requête Chat

```json
{
  "message": "Qui est Ahmed Ben Ali ?",
  "conversationId": "demo-001"
}
```

Exemple de réponse :

```json
{
  "response": "Ahmed Ben Ali est Software Engineer au département IT.",
  "conversationId": "demo-001"
}
```

## Structure du projet

```text
SmartHR-AI/
│
├── hr-data-service/
│   ├── src/main/java/
│   │   └── com/smarthr/hrdataservice/
│   │       ├── config/
│   │       ├── controller/
│   │       ├── dto/
│   │       ├── entity/
│   │       ├── mapper/
│   │       ├── mcp/
│   │       ├── repository/
│   │       └── service/
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
│
├── hr-knowledge-service/
│   ├── src/main/java/
│   │   └── com/smarthr/hrknowledgeservice/
│   │       ├── config/
│   │       ├── mcp/
│   │       └── service/
│   ├── src/main/resources/
│   │   ├── documents/
│   │   └── application.properties
│   └── pom.xml
│
├── hr-agent-service/
│   ├── src/main/java/
│   │   └── com/smarthr/hragentservice/
│   │       ├── config/
│   │       ├── controller/
│   │       ├── dto/
│   │       └── service/
│   ├── src/main/resources/
│   │   ├── prompts/
│   │   └── application.properties
│   └── pom.xml
│
├── hr-frontend/
│   ├── src/
│   │   ├── app/
│   │   ├── main.ts
│   │   └── styles.scss
│   ├── public/
│   ├── angular.json
│   ├── package.json
│   ├── package-lock.json
│   └── proxy.json
│
├── .gitignore
└── README.md
```

## Installation et démarrage

### Prérequis

- JDK 21 ou supérieur.
- Node.js compatible avec Angular 22.
- npm.
- MariaDB ou XAMPP.
- Ollama.
- Git.
- Clé API Google Gemini.

Chaque microservice Java possède son Maven Wrapper.

### 1. Cloner le projet

Clonez le dépôt depuis GitHub, puis ouvrez le dossier SmartHR-AI.

### 2. Configurer MariaDB

Démarrez MariaDB sur le port 3306.

Créez la base de données :

```sql
CREATE DATABASE IF NOT EXISTS smarthr_db
CHARACTER SET utf8mb4;
```

Hibernate crée les tables automatiquement au démarrage.

Les données fictives sont initialisées lorsque les tables sont vides.

### 3. Configurer Ollama

Installez Ollama, puis téléchargez le modèle d'embeddings :

```powershell
ollama pull nomic-embed-text
```

Vérifiez les modèles disponibles :

```powershell
ollama list
```

Si Ollama n'est pas déjà en cours d'exécution :

```powershell
ollama serve
```

### 4. Variables d'environnement

| Variable | Description | Valeur locale par défaut |
|---|---|---|
| GEMINI_API_KEY | Clé API Gemini | Obligatoire |
| DB_URL | URL JDBC MariaDB | jdbc:mariadb://localhost:3306/smarthr_db |
| DB_USERNAME | Utilisateur MariaDB | root |
| DB_PASSWORD | Mot de passe MariaDB | Vide |
| OLLAMA_BASE_URL | Adresse Ollama | http://localhost:11434 |

La clé Gemini doit être définie dans une variable d'environnement et ne doit jamais être enregistrée dans le dépôt Git.

Les identifiants MariaDB par défaut sont destinés uniquement à un environnement local de démonstration.

### 5. Démarrer les microservices

Ouvrez quatre terminaux PowerShell depuis la racine du projet.

#### Terminal 1 : HR Data Service

```powershell
Set-Location hr-data-service

$env:DB_USERNAME = "root"
$env:DB_PASSWORD = ""

.\mvnw.cmd spring-boot:run
```

#### Terminal 2 : HR Knowledge Service

```powershell
Set-Location hr-knowledge-service

.\mvnw.cmd spring-boot:run
```

Attendez la fin de l'indexation des documents.

#### Terminal 3 : HR Agent Service

Attendez que les deux serveurs MCP soient opérationnels.

```powershell
Set-Location hr-agent-service

$env:GEMINI_API_KEY = "<YOUR_GEMINI_API_KEY>"

.\mvnw.cmd spring-boot:run
```

#### Terminal 4 : Angular Frontend

```powershell
Set-Location hr-frontend

npm ci
npm start
```

Ouvrez ensuite :

http://localhost:4200

## Tester l'API de conversation

Depuis PowerShell :

```powershell
$body = @{
    message = "Quelles sont les règles du télétravail ?"
    conversationId = "demo-001"
} | ConvertTo-Json

Invoke-RestMethod `
    -Uri "http://localhost:8080/api/chat" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body
```

Pour poursuivre la même conversation, réutilisez le même identifiant.

## Tester les serveurs MCP

Lancez MCP Inspector :

```powershell
npx @modelcontextprotocol/inspector
```

Configurez les serveurs :

| Serveur | Transport | URL |
|---|---|---|
| hr-data-service | Streamable HTTP | http://localhost:9090/mcp |
| hr-knowledge-service | Streamable HTTP | http://localhost:9091/mcp |

Sélectionnez un outil et exécutez une requête de test.

## Tests et validation

Les fonctionnalités ont été testées manuellement avec Postman, MCP Inspector et l'interface Angular.

| Fonctionnalité | Résultat |
|---|---|
| API REST collaborateurs | Validée |
| API REST départements | Validée |
| Découverte des 7 outils MCP | Validée |
| Exécution des outils MCP | Validée |
| Recherche documentaire | Validée |
| Agentic RAG | Validé sur les scénarios testés |
| Mémoire conversationnelle | Validée |
| Isolation des conversations | Validée sur le scénario testé |
| Refus des questions hors domaine | Validé |
| Citation des sources | Validée |
| CRUD Angular collaborateurs | Validé |
| CRUD Angular départements | Validé |
| Affichage Markdown | Validé |

### Exemples de résultats

| Question | Résultat obtenu |
|---|---|
| Combien de jours de congés reste-t-il à Ahmed ? | 18 jours |
| Quel est son salaire ? | 3 500 TND |
| Combien de jours de télétravail sont autorisés ? | 2 jours par semaine |
| Quel est le budget annuel de formation ? | 1 500 TND |
| Combien de jours de congés annuels sont autorisés ? | 30 jours ouvrables |
| Comment demander un congé ? | Demande au moins 7 jours avant et validation du responsable |

Ces résultats correspondent aux données fictives et aux politiques internes de démonstration.

## Captures d'écran

<!--
Ajouter ici les captures d'écran du projet :

- Interface principale de l'assistant IA.
- Recherche documentaire RAG.
- Question combinée Agentic RAG.
- Gestion des collaborateurs.
- Gestion des départements.
-->

## Sécurité et confidentialité

Les mesures suivantes ont été mises en place :

- Externalisation de la clé API Gemini.
- Configuration de variables d'environnement.
- Exclusion des fichiers sensibles via .gitignore.
- Validation des données côté backend.
- Réduction des logs contenant des données sensibles.
- Isolation des conversations par UUID.
- Règles de confidentialité dans le System Prompt.
- Séparation entre les outils MCP de consultation et les opérations CRUD.

L'application utilise uniquement des données RH fictives.

Elle constitue un prototype académique et ne doit pas être utilisée avec des données RH réelles sans mécanismes supplémentaires d'authentification, d'autorisation et de protection des données.

Les règles du System Prompt ne remplacent pas les contrôles de sécurité applicatifs.

## Limites actuelles

- Mémoire conversationnelle stockée en mémoire vive.
- VectorStore non persistant.
- Réindexation des documents au démarrage.
- Dépendance à la disponibilité de l'API Gemini.
- Possibilité d'erreurs ou d'hallucinations du LLM.
- Absence d'authentification et de contrôle d'accès complet.
- Utilisation de MariaDB via XAMPP comme alternative locale à MySQL.
- Tests principalement manuels.

## Perspectives d'amélioration

- Intégration de Spring Security et OAuth2.
- Gestion des rôles et des permissions.
- Persistance de l'historique des conversations.
- Utilisation de PostgreSQL avec pgvector ou Qdrant.
- Amélioration du chunking et du reranking.
- Support des documents PDF.
- Évaluation automatique des réponses RAG.
- Monitoring et observabilité des microservices.
- Tests unitaires et tests d'intégration automatisés.
- Conteneurisation avec Docker et Docker Compose.
- Pipeline CI/CD avec GitHub Actions.

## Auteur

**Mariem Jouili**

Étudiante en 5ème année d'ingénierie informatique,
spécialité Data Science.

École Polytechnique de Sousse.

Domaines d'intérêt :

- Intelligence artificielle
- Data Science
- Machine Learning
- Agentic AI
- Développement Full Stack
- Architectures microservices

## Contexte académique

Projet académique consacré à Spring Boot, Spring AI,
Model Context Protocol (MCP), RAG et Agentic RAG.

Année universitaire 2026-2027.

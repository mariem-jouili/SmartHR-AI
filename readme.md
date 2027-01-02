# SmartHR-AI

SmartHR-AI est un assistant RH conversationnel. Il utilise Gemini pour répondre aux questions sur les employés, les départements et les règles internes de l’entreprise. Les documents fournis couvrent les congés, le télétravail, la formation et le règlement intérieur.

## Architecture

| Module | Port local | Rôle |
| --- | --- | --- |
| `hr-frontend` | 4200 | Interface Angular 22 qui transmet les messages à l’agent |
| `hr-agent-service` | 8080 | API Spring Boot qui interroge Gemini et appelle les outils MCP |
| `hr-data-service` | 9090 | Accès aux employés et départements dans MariaDB |
| `hr-knowledge-service` | 9091 | Recherche dans les documents RH avec les représentations vectorielles produites par Ollama |

Les services de données et de recherche exposent chacun un serveur MCP sur `/mcp`. Les documents sources se trouvent dans [le dossier documents](hr-knowledge-service/src/main/resources/documents/).

## Démarrage local

Installez un JDK 21, Node.js compatible avec Angular 22, npm, MariaDB et Ollama. Préparez une clé API Gemini. Chaque service Java inclut le wrapper Maven.

### 1. Préparer MariaDB et Ollama

Démarrez MariaDB sur le port `3306`, puis exécutez cette commande dans un client SQL avec un compte autorisé à créer la base.

```sql
CREATE DATABASE IF NOT EXISTS smarthr_db CHARACTER SET utf8mb4;
```

Le compte utilisé par le service de données doit pouvoir créer et mettre à jour les tables de cette base.

Démarrez Ollama sur le port `11434`, puis téléchargez le modèle de recherche dans PowerShell.

```powershell
ollama pull nomic-embed-text
```

### 2. Lancer les services

Ouvrez quatre terminaux PowerShell à la racine du dépôt, un par module. Remplacez les valeurs entre chevrons par vos identifiants locaux. Laissez chaque processus en cours d’exécution.

**Terminal 1 — Données RH**

```powershell
Set-Location hr-data-service
$env:SPRING_DATASOURCE_USERNAME = "<utilisateur MariaDB>"
$env:SPRING_DATASOURCE_PASSWORD = "<mot de passe MariaDB>"
.\mvnw.cmd spring-boot:run
```

**Terminal 2 — Documents RH**

```powershell
Set-Location hr-knowledge-service
.\mvnw.cmd spring-boot:run
```

**Terminal 3 — Agent**

Attendez que les deux serveurs MCP soient prêts avant de démarrer l’agent.

```powershell
Set-Location hr-agent-service
$env:GEMINI_API_KEY = "<clé API Gemini>"
.\mvnw.cmd spring-boot:run
```

**Terminal 4 — Interface web**

```powershell
Set-Location hr-frontend
npm ci
npm start
```

Ouvrez [http://localhost:4200](http://localhost:4200) et essayez « Quelles sont les règles du télétravail ? ».

## Tester l’API de conversation

Dans un autre terminal PowerShell, envoyez un message à `POST /api/chat`.

```powershell
$body = @{ message = "Comment demander une formation ?" } | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/chat" -Method Post -ContentType "application/json" -Body $body
```

Pour poursuivre la conversation, ajoutez au prochain message le champ `conversationId` renvoyé par l’API. Un message vide entraîne une erreur HTTP 400.

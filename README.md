# Banking Microservices Platform — POC ENSET

> Projet pédagogique réalisé à partir du sujet **Examen Systèmes Distribués Agentiques** (ENSET, Pr. Mohamed YOUSSFI).  
> Périmètre : gestion des bénéficiaires, virements, CQRS, Event Sourcing, Axon Server, MCP, Spring Cloud, React, Docker et CI.

## 1. Objectif et périmètre

Cette preuve de concept met à disposition une application bancaire web permettant de :
- créer et consulter des bénéficiaires ;
- créer des virements et faire évoluer leur état ;
- consulter les données métier par un assistant exposant des outils MCP en lecture seule ;
- accéder aux services à travers une API Gateway et une découverte Eureka.

Les règles explicitement demandées dans l'énoncé sont intégrées :
- le RIB d'un bénéficiaire est validé par une méthode privée simulant un service REST externe ;
- le montant d'un virement doit être **strictement supérieur à 100 DH** ;
- le compte source doit être considéré comme suffisamment approvisionné par une méthode privée simulée ;
- les états sont `PENDING`, `EXECUTED`, `REJECTED` et `CANCELED` ;
- depuis `PENDING`, les transitions autorisées sont `EXECUTED`, `REJECTED` et `CANCELED`. Un état terminal ne peut pas être modifié.

## 2. Architecture

```mermaid
flowchart TB
  UI[React Web UI] --> GW[Spring Cloud Gateway :8080]
  GW --> BS[Beneficiary Service :8081]
  GW --> TS[Transfer Service :8082]
  GW --> CB[Chatbot / MCP :8083]
  BS --> AX[Axon Server :8124]
  TS --> AX
  BS -. registration .-> EU[Eureka :8761]
  TS -. registration .-> EU
  CB -. registration .-> EU
  GW -. discovery .-> EU
  CFG[Spring Cloud Config :8888] -. central config .-> BS
  CFG -. central config .-> TS
  CFG -. central config .-> GW
```

### Modules Maven

| Module | Responsabilité | Port |
|---|---|---:|
| `beneficiary-service` | Commandes, agrégat, événements et projection des bénéficiaires | 8081 |
| `transfer-service` | Commandes, agrégat, événements et projection des virements | 8082 |
| `chatbot-service` | Endpoint JSON-RPC/MCP et outils de consultation | 8083 |
| `gateway-service` | Routage HTTP réactif et découverte des services | 8080 |
| `discovery-service` | Registre Eureka | 8761 |
| `config-service` | Configuration centralisée Spring Cloud Config | 8888 |
| `frontend` | Interface React + Vite | 5173 |

Axon Server est utilisé comme Event Store et bus de messages (ports 8124 et 8024). Les projections de lecture du POC sont conservées en mémoire pour rendre la démonstration autonome ; H2 est configuré comme base locale de chaque service et peut accueillir des projections persistantes dans une évolution.

## 3. CQRS et Event Sourcing

### CQRS

Le modèle de commande et le modèle de lecture sont séparés :
- **Write side** : contrôleurs → `CommandGateway` → commandes → agrégats Axon.
- **Read side** : événements → projections (`BeneficiaryProjection`, `TransferProjection`) → requêtes via `QueryGateway`.

Les routes `GET` ne lisent pas l'état interne des agrégats. Elles interrogent les projections.

### Event Sourcing

Les agrégats ne sont pas enregistrés comme un simple état courant. Les changements métier produisent des événements :
- `BeneficiaryCreatedEvent`
- `TransferCreatedEvent`
- `TransferStatusChangedEvent`

Les gestionnaires `@EventSourcingHandler` reconstruisent l'état de l'agrégat à partir de l'historique d'événements. Axon Server conserve les événements.

### Cycle de création d'un bénéficiaire

```mermaid
sequenceDiagram
  participant UI as React
  participant GW as Gateway
  participant API as Beneficiary Service
  participant A as Axon Aggregate
  participant ES as Axon Server
  participant P as Projection
  UI->>GW: POST /api/beneficiaries
  GW->>API: requête HTTP
  API->>A: CreateBeneficiaryCommand
  A->>A: règles + validation RIB simulée
  A->>ES: BeneficiaryCreatedEvent
  ES-->>P: événement
  API-->>UI: 201 Created
  P->>P: mise à jour vue de lecture
```

### Règle de validation du RIB

La méthode privée `validRib` du `BeneficiaryAggregate` accepte pour ce POC un RIB composé de 24 chiffres. C'est une simulation technique, pas une validation bancaire officielle. Dans un vrai système, il faudrait appeler le service de référence de la banque et vérifier les règles nationales et interbancaires.

## 4. Règles métier des virements

| Règle | Implémentation |
|---|---|
| Montant > 100 DH | Contrôle dans le constructeur de `TransferAggregate` |
| Solde suffisant | Méthode privée `hasSufficientBalance` simulant la vérification |
| Type | `NORMAL` ou `INSTANT` |
| État initial | `PENDING` |
| Transitions | `PENDING → EXECUTED / REJECTED / CANCELED` |
| États terminaux | Aucune transition ultérieure autorisée |

La simulation de solde considère le compte valide si le RIB contient 24 chiffres et si le montant ne dépasse pas 10 000 DH. Cette limite représente un solde fictif de démonstration : elle ne constitue pas une vérification réelle du compte.

## 5. Assistant conversationnel et MCP

Le module `chatbot-service` expose `POST /mcp` et implémente les échanges JSON-RPC 2.0 suivants :
- `initialize` : informations et capacités du serveur ;
- `tools/list` : publication des outils disponibles ;
- `tools/call` : exécution d'un outil.

Outils publiés :
- `list_beneficiaries` : lecture de `GET /api/beneficiaries` ;
- `list_transfers` : lecture de `GET /api/transfers`.

Exemple de requête pour découvrir les outils :

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":1,"method":"tools/list","params":{}}'
```

Exemple d'appel d'outil :

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"list_beneficiaries","arguments":{}}}'
```

**Note de conformité MCP :** ce module est un adaptateur JSON-RPC/MCP minimal de démonstration pour le sujet. Pour une intégration stricte avec un client MCP de production, compléter le transport MCP Streamable HTTP (gestion de session, négociation de version, notifications et schémas complets) ou utiliser le SDK officiel MCP Java. Le chatbot de ce POC expose des outils de lecture, conformément à la consigne de connexion à la partie lecture des services métier.

## 6. Démarrage rapide

### Prérequis

- Java 21
- Maven 3.9+
- Docker Desktop avec Docker Compose
- Node.js 20+ et npm (uniquement pour lancer le frontend hors Docker)

Vérifier les versions :

```bash
java -version
mvn -version
docker --version
docker compose version
node --version
npm --version
```

### Lancer toute la plateforme avec Docker Compose

Depuis la racine du dépôt :

```bash
docker compose up --build
```

Services disponibles :
- Frontend : http://localhost:5173
- API Gateway : http://localhost:8080
- Eureka : http://localhost:8761
- Axon Dashboard : http://localhost:8024
- Config Server : http://localhost:8888
- Health beneficiary : http://localhost:8081/actuator/health
- Health transfer : http://localhost:8082/actuator/health

Arrêter les conteneurs :

```bash
docker compose down
```

Supprimer aussi les volumes Axon (⚠️ supprime l'historique d'événements) :

```bash
docker compose down -v
```

### Compilation locale du backend

```bash
mvn clean package
```

Lancement individuel (dans des terminaux séparés) :

```bash
mvn -pl discovery-service spring-boot:run
mvn -pl config-service spring-boot:run
mvn -pl beneficiary-service spring-boot:run
mvn -pl transfer-service spring-boot:run
mvn -pl chatbot-service spring-boot:run
mvn -pl gateway-service spring-boot:run
```

Pour un lancement local avec Axon, démarrer d'abord Axon Server :

```bash
docker run --rm -p 8024:8024 -p 8124:8124 axoniq/axonserver:latest
```

## 7. Tester les API

Toutes les routes métier peuvent être appelées via la Gateway (`localhost:8080`).

### Créer un bénéficiaire

```bash
curl -X POST http://localhost:8080/api/beneficiaries \
  -H "Content-Type: application/json" \
  -d '{
    "firstName":"Sara",
    "lastName":"Amrani",
    "rib":"123456789012345678901234",
    "personType":"PHYSICAL"
  }'
```

Réponse attendue : `201 Created` avec l'identifiant généré. La projection est alimentée de manière asynchrone ; patienter brièvement avant la lecture.

### Lister les bénéficiaires

```bash
curl http://localhost:8080/api/beneficiaries
```

### Créer un virement

Remplacer `BENEFICIARY_ID` par l'identifiant retourné à la création du bénéficiaire :

```bash
curl -X POST http://localhost:8080/api/transfers \
  -H "Content-Type: application/json" \
  -d '{
    "beneficiaryId":"BENEFICIARY_ID",
    "debitAccountRib":"123456789012345678901234",
    "amount":250,
    "description":"Facture",
    "type":"NORMAL"
  }'
```

### Mettre à jour l'état

```bash
curl -X PATCH http://localhost:8080/api/transfers/TRANSFER_ID/status \
  -H "Content-Type: application/json" \
  -d '{"status":"EXECUTED"}'
```

### Cas de tests fonctionnels à effectuer

| Test | Entrée | Résultat attendu |
|---|---|---|
| Bénéficiaire valide | RIB de 24 chiffres | Création acceptée |
| RIB invalide | RIB alphanumérique ou longueur incorrecte | Commande rejetée |
| Type personne invalide | `OTHER` | Commande rejetée |
| Montant égal à 100 | `100` | Commande rejetée |
| Montant supérieur à 100 | `250` | Création acceptée si solde simulé suffisant |
| Solde insuffisant | montant supérieur à 10 000 DH | Commande rejetée |
| Transition autorisée | `PENDING → EXECUTED` | Acceptée |
| Transition interdite | `EXECUTED → CANCELED` | Rejetée |

Pour le rapport d'examen, réaliser des captures d'écran de ces scénarios et consigner le statut HTTP, le résultat obtenu et la règle vérifiée. Les captures ne sont pas préfabriquées : elles doivent montrer les tests réellement exécutés sur votre environnement.

## 8. Sécurité — proposition d'évolution

La sécurité est un volet demandé dans le sujet. Dans cette version, le dépôt documente l'architecture cible et les recommandations, mais n'active pas encore un serveur d'identité complet ni les filtres JWT. Pour un déploiement réaliste :

1. Authentification OAuth2/OIDC avec Keycloak ou un fournisseur bancaire.
2. JWT signé et vérifié par la Gateway et les services.
3. Autorisations RBAC : `CUSTOMER`, `AGENT`, `ADMIN`.
4. Un client ne peut consulter que ses propres comptes, bénéficiaires et virements.
5. TLS entre les services ; mTLS pour les communications internes sensibles.
6. Secrets hors Git (Docker secrets / Vault / variables d'environnement).
7. Validation stricte des entrées, limitation de débit, CORS explicite et journalisation d'audit.
8. Idempotence des commandes de virement, contrôle anti-rejeu et traçabilité des événements.

**Important :** les endpoints du POC sont ouverts pour faciliter l'évaluation locale. Ne pas exposer cette version sur Internet ni l'utiliser avec de vrais comptes ou de vrais fonds.

## 9. DevOps et GitHub

Le workflow `.github/workflows/ci.yml` :
- installe Java 21 ;
- compile et vérifie les modules Maven ;
- installe Node 20 ;
- construit le frontend.

Pour initialiser le dépôt demandé dans l'examen :

```bash
git init
git add .
git commit -m "chore: initialize banking microservices platform"
git branch -M main
git remote add origin https://github.com/USERNAME/nom-prenom-examen-sd-enset.git
git push -u origin main
```

Pour respecter la consigne des commits réguliers, faire des commits cohérents au fur et à mesure de votre travail, environ toutes les 15 minutes pendant l'épreuve. Ne pas fabriquer ni antidater des commits.

## 10. Arborescence

```text
banking-microservices-platform/
├── beneficiary-service/
├── transfer-service/
├── chatbot-service/
├── gateway-service/
├── discovery-service/
├── config-service/
├── frontend/
├── .github/workflows/ci.yml
├── docker-compose.yml
├── pom.xml
└── README.md
```


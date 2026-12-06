# Messagerie instantanée sécurisée

Application web de messagerie instantanée développée avec **Spring Boot 4**, **Spring Security**, **JWT**, **WebSocket**, **JPA/Hibernate** et **PostgreSQL**.

L’application permet à plusieurs utilisateurs de créer un compte, de s’authentifier, de consulter leur historique et d’échanger des messages en temps réel depuis un ordinateur ou un appareil mobile.

## Fonctionnalités

- création de compte avec validation des données ;
- hachage des mots de passe avec BCrypt ;
- authentification stateless avec JWT ;
- protection des endpoints REST ;
- connexion WebSocket authentifiée ;
- échange de messages en temps réel ;
- persistance des messages dans PostgreSQL ;
- récupération de l’historique d’une conversation ;
- gestion des utilisateurs en ligne et hors ligne ;
- conservation des messages envoyés à un destinataire hors ligne ;
- accusés de réception `ENVOYE`, `LIVRE` et `LU` ;
- interface web responsive pour ordinateur et mobile ;
- fonctionnement sur deux appareils connectés au même réseau local ;
- réponses d’erreur REST et WebSocket structurées.

## Démonstration du fonctionnement

Cycle d’un message :

```text
Client expéditeur
      |
      | WebSocket : destinataireId + contenu
      v
Serveur Spring Boot
      |
      | 1. Identifie l’expéditeur depuis la session JWT
      | 2. Valide les données
      | 3. Enregistre le message dans PostgreSQL
      | 4. Recherche la session du destinataire
      v
Client destinataire
```

États possibles :

| Statut | Signification |
|---|---|
| `ENVOYE` | Le serveur a enregistré le message, mais le destinataire est hors ligne. |
| `LIVRE` | Le message a été transmis à la session WebSocket du destinataire. |
| `LU` | Le destinataire a ouvert la conversation. |

## Technologies utilisées

### Backend

- Java 21
- Spring Boot 4
- Spring Web MVC
- Spring Data JPA
- Spring Security
- Spring WebSocket
- Bean Validation
- JJWT
- Jackson 3
- Maven

### Base de données

- PostgreSQL
- Hibernate ORM

### Frontend

- HTML5
- CSS3 responsive
- JavaScript natif
- Fetch API
- WebSocket API

## Architecture

```text
Navigateur ordinateur ou mobile
          |
          | HTTP REST + JWT
          | WebSocket + JWT
          v
Application Spring Boot
  ├── controller     Endpoints REST
  ├── service        Logique métier
  ├── repository     Accès PostgreSQL
  ├── entity         Modèle JPA
  ├── dto            Entrées et sorties
  ├── security       JWT et Spring Security
  ├── websocket      Sessions et temps réel
  └── exception      Gestion centralisée des erreurs
          |
          | JPA / Hibernate
          v
PostgreSQL
```

Le client utilise REST pour les opérations ponctuelles et WebSocket pour les événements temps réel.

| Fonction | Protocole |
|---|---|
| Inscription | REST |
| Connexion et obtention du JWT | REST |
| Liste des utilisateurs | REST |
| Historique d’une conversation | REST |
| Nouveau message | WebSocket |
| Présence en ligne/hors ligne | WebSocket |
| Accusés de livraison et de lecture | WebSocket |

## Structure du projet

```text
src/
├── main/
│   ├── java/com/example/messagerie/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   │   └── websocket/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   ├── security/
│   │   ├── service/
│   │   └── websocket/
│   └── resources/
│       ├── static/
│       │   ├── css/
│       │   ├── js/
│       │   └── index.html
│       └── application.properties
└── test/
```

## Prérequis

Avant de lancer le projet, installer :

- JDK 21 ;
- PostgreSQL ;
- Maven, ou utiliser le Maven Wrapper fourni par le projet ;
- un navigateur web récent.

Pour une démonstration sur deux appareils, les deux appareils doivent être connectés au même réseau local.

## Installation

### 1. Cloner le dépôt

```bash
git clone https://github.com/VOTRE_COMPTE/messagerie-instantanee.git
cd messagerie-instantanee
```

Remplacer `VOTRE_COMPTE` par le nom du compte GitHub hébergeant le dépôt.

### 2. Créer la base PostgreSQL

Depuis pgAdmin ou l’outil SQL de PostgreSQL, exécuter :

```sql
CREATE DATABASE messagerie_db;
```

La configuration par défaut utilise l’utilisateur PostgreSQL `postgres`. Il est également possible de créer un utilisateur dédié :

```sql
CREATE USER messagerie_user WITH PASSWORD 'mot_de_passe_local';
GRANT ALL PRIVILEGES ON DATABASE messagerie_db TO messagerie_user;
```

Après connexion à `messagerie_db`, accorder les droits nécessaires sur le schéma :

```sql
GRANT ALL ON SCHEMA public TO messagerie_user;
```

### 3. Configurer les variables d’environnement

Le projet attend les variables suivantes :

| Variable | Obligatoire | Exemple | Description |
|---|---:|---|---|
| `DB_URL` | Non | `jdbc:postgresql://localhost:5432/messagerie_db` | URL JDBC de PostgreSQL. |
| `DB_USERNAME` | Non | `postgres` | Utilisateur PostgreSQL. |
| `DB_PASSWORD` | Oui | valeur locale | Mot de passe PostgreSQL. |
| `JWT_SECRET` | Oui | secret Base64 de 32 octets | Clé privée de signature des JWT. |
| `JWT_EXPIRATION_MS` | Non | `3600000` | Durée de validité d’un JWT en millisecondes. |
| `SERVER_PORT` | Non | `8080` | Port HTTP du serveur. |
| `DDL_AUTO` | Non | `update` | Stratégie Hibernate pour le schéma. |
| `SHOW_SQL` | Non | `false` | Affichage des requêtes SQL. |

Exemple de configuration dans Eclipse ou Spring Tool Suite :

1. ouvrir **Run Configurations** ;
2. sélectionner l’application Spring Boot ;
3. ouvrir l’onglet **Environment** ;
4. ajouter `DB_PASSWORD` et `JWT_SECRET` ;
5. appliquer puis lancer l’application.

Le secret JWT doit être une valeur aléatoire Base64 correspondant à au moins 32 octets. Il ne doit jamais être envoyé au client, ajouté au dépôt Git ou écrit dans les logs.

### 4. Vérifier `application.properties`

Configuration recommandée :

```properties
spring.application.name=messagerie

server.address=0.0.0.0
server.port=${SERVER_PORT:8080}

spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/messagerie_db}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=${DDL_AUTO:update}
spring.jpa.show-sql=${SHOW_SQL:false}
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.open-in-view=false

app.jwt.secret=${JWT_SECRET}
app.jwt.expiration-ms=${JWT_EXPIRATION_MS:3600000}
```

### 5. Lancer l’application

Avec le Maven Wrapper :

```bash
./mvnw spring-boot:run
```

Sous Windows :

```powershell
.\mvnw.cmd spring-boot:run
```

Il est également possible de lancer la classe principale directement depuis Eclipse, Spring Tool Suite ou IntelliJ IDEA.

### 6. Ouvrir l’interface

Sur la machine serveur :

```text
http://localhost:8080
```

Pour vérifier l’état du serveur :

```text
http://localhost:8080/api/health
```

Réponse attendue :

```json
{
  "status": "UP"
}
```

## Utilisation sur deux appareils

1. lancer Spring Boot sur l’ordinateur serveur ;
2. relever l’adresse IPv4 locale de cet ordinateur, par exemple `192.168.1.42` ;
3. autoriser Java sur les réseaux privés dans le pare-feu ;
4. connecter les deux appareils au même réseau ;
5. ouvrir l’application depuis le second appareil :

```text
http://192.168.1.42:8080
```

Ne pas utiliser `localhost` sur le second appareil, car cette adresse désignerait le second appareil lui-même.

Le frontend dérive automatiquement l’adresse WebSocket de `window.location.host`. Aucune adresse IP ne doit donc être codée en dur dans `app.js`.

## API REST

### Routes publiques

| Méthode | Route | Description |
|---|---|---|
| `GET` | `/api/health` | Vérifie que le serveur fonctionne. |
| `POST` | `/api/comptes` | Crée un compte. |
| `POST` | `/api/auth/login` | Authentifie l’utilisateur et retourne un JWT. |

### Routes protégées

| Méthode | Route | Description |
|---|---|---|
| `GET` | `/api/utilisateurs` | Retourne les utilisateurs et leur présence. |
| `GET` | `/api/messages/{interlocuteurId}` | Retourne la conversation de l’utilisateur authentifié avec un interlocuteur. |

Pour appeler une route protégée :

```http
Authorization: Bearer VOTRE_JWT
```

### Création d’un compte

```http
POST /api/comptes
Content-Type: application/json
```

```json
{
  "username": "alex",
  "motDePasse": "Alex123!"
}
```

Réponse attendue : `201 Created`.

```json
{
  "id": 1,
  "username": "alex",
  "dateCreation": "2026-12-06T10:00:00",
  "connecte": false
}
```

### Connexion

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "username": "alex",
  "motDePasse": "Alex123!"
}
```

Exemple de réponse :

```json
{
  "utilisateurId": 1,
  "username": "alex",
  "token": "eyJ...",
  "type": "Bearer",
  "expirationMs": 3600000
}
```

### Liste des utilisateurs

```http
GET /api/utilisateurs
Authorization: Bearer VOTRE_JWT
```

Exemple :

```json
[
  {
    "id": 2,
    "username": "jean",
    "dateCreation": "2026-12-06T10:05:00",
    "connecte": true
  }
]
```

### Historique d’une conversation

```http
GET /api/messages/2
Authorization: Bearer VOTRE_JWT
```

L’identité principale provient du JWT. Le client ne fournit jamais un `utilisateurConnecteId` dans l’URL.

## Protocole WebSocket

### Connexion

```text
ws://localhost:8080/ws/messages?token=VOTRE_JWT
```

Sur le réseau local :

```text
ws://ADRESSE_IP_DU_SERVEUR:8080/ws/messages?token=VOTRE_JWT
```

Le serveur refuse le handshake si le JWT est absent, modifié ou expiré.

> Pour une application exposée publiquement, utiliser HTTPS/WSS et préférer un mécanisme évitant de placer durablement un JWT dans une URL ou des logs d’infrastructure.

### Nouveau message

Message envoyé par le client :

```json
{
  "type": "MESSAGE",
  "destinataireId": 2,
  "contenu": "Bonjour Jean"
}
```

Le client n’envoie pas l’identifiant de l’expéditeur. Le serveur l’obtient depuis la session WebSocket authentifiée.

Message reçu par le destinataire :

```json
{
  "type": "MESSAGE",
  "messageId": 15,
  "expediteurId": 1,
  "expediteurUsername": "alex",
  "destinataireId": 2,
  "destinataireUsername": "jean",
  "contenu": "Bonjour Jean",
  "dateEnvoi": "2026-12-06T10:30:00",
  "statut": "LIVRE"
}
```

### Présence

```json
{
  "type": "PRESENCE",
  "utilisateurId": 2,
  "username": "jean",
  "connecte": true
}
```

### Confirmation de lecture

Le destinataire ouvre la conversation :

```json
{
  "type": "MESSAGE_LU",
  "expediteurId": 1
}
```

Notification retournée :

```json
{
  "type": "MESSAGE_LU",
  "lecteurId": 2,
  "expediteurId": 1,
  "messageIds": [15],
  "dateLecture": "2026-12-06T10:31:00"
}
```

### Erreur WebSocket

```json
{
  "type": "ERREUR",
  "code": "CONTENU_VIDE",
  "message": "Le contenu du message est obligatoire",
  "timestamp": "2026-12-06T10:32:00"
}
```

## Sécurité

Les mesures suivantes sont appliquées :

- mots de passe hachés avec BCrypt ;
- authentification JWT stateless ;
- signature et expiration des JWT vérifiées ;
- routes REST sensibles protégées ;
- handshake WebSocket validé par JWT ;
- expéditeur déterminé côté serveur ;
- date des messages générée côté serveur ;
- persistance avant tentative de livraison ;
- DTO utilisés à la place des entités JPA ;
- erreurs internes non exposées au client ;
- secrets fournis par variables d’environnement ;
- contenus des messages affichés avec `textContent` dans le navigateur ;
- taille des messages limitée à 2 000 caractères.

Le JWT est signé, mais son contenu n’est pas chiffré. Aucun mot de passe, hash BCrypt ou secret ne doit être placé dans son payload.

## Codes HTTP principaux

| Code | Signification dans le projet |
|---:|---|
| `200` | Lecture ou connexion réussie. |
| `201` | Compte créé. |
| `400` | Données invalides. |
| `401` | Authentification absente, invalide ou expirée. |
| `404` | Utilisateur ou ressource introuvable. |
| `409` | Nom d’utilisateur déjà utilisé. |
| `500` | Erreur interne non prévue. |

## Tests recommandés

### REST

- création d’un compte valide ;
- refus d’un username existant ;
- validation des champs ;
- connexion valide et invalide ;
- refus d’une route protégée sans JWT ;
- refus d’un JWT modifié ou expiré ;
- liste des utilisateurs ;
- historique limité aux conversations de l’utilisateur authentifié.

### WebSocket

- refus d’une connexion sans JWT ;
- refus d’un JWT falsifié ;
- distinction entre deux utilisateurs ;
- message avec destinataire connecté ;
- message avec destinataire hors ligne ;
- présence en ligne et hors ligne ;
- contenu vide ou trop long ;
- destinataire inexistant ;
- accusés `LIVRE` et `LU` ;
- reconnexion d’un même utilisateur.

### Bout en bout

1. ouvrir Alex sur un premier appareil ;
2. ouvrir Jean sur un second appareil ;
3. vérifier les présences ;
4. envoyer Alex vers Jean puis Jean vers Alex ;
5. vérifier les statuts de livraison et de lecture ;
6. déconnecter Jean ;
7. envoyer un message hors ligne ;
8. reconnecter Jean et vérifier l’historique ;
9. redémarrer le serveur et vérifier la persistance.

## Scénario de démonstration

1. démarrer PostgreSQL puis Spring Boot ;
2. afficher `/api/health` ;
3. créer ou utiliser deux comptes ;
4. connecter Alex sur l’ordinateur ;
5. connecter Jean sur le téléphone ou un second ordinateur ;
6. montrer les indicateurs de présence ;
7. envoyer un message et montrer la réception immédiate ;
8. ouvrir la conversation et montrer le passage à `LU` ;
9. déconnecter Jean ;
10. envoyer un message et montrer le statut `ENVOYE` ;
11. reconnecter Jean et afficher le message dans l’historique ;
12. redémarrer le serveur et démontrer la persistance PostgreSQL.

## Dépannage

### L’application ne démarre pas

Vérifier :

- que PostgreSQL est démarré ;
- que `messagerie_db` existe ;
- que `DB_PASSWORD` est défini ;
- que `JWT_SECRET` est défini ;
- que le port 8080 n’est pas déjà utilisé.

### Erreur `WeakKeyException`

Le secret JWT est trop court. Utiliser une valeur Base64 générée à partir d’au moins 32 octets aléatoires.

### Réponse `401 Unauthorized`

Vérifier :

- le préfixe exact `Bearer ` ;
- l’expiration du JWT ;
- l’absence de modification du token ;
- l’utilisation du token correspondant à l’utilisateur connecté.

### Le second appareil n’accède pas à l’application

Vérifier :

- `server.address=0.0.0.0` ;
- l’adresse IPv4 du serveur ;
- le port `8080` dans l’URL ;
- que Java est autorisé dans le pare-feu privé ;
- que les deux appareils sont sur le même réseau ;
- que le réseau n’active pas l’isolation des clients ;
- que les origines WebSocket autorisent l’adresse utilisée.

### Le message hors ligne n’arrive pas en temps réel

C’est le comportement attendu : le message est conservé dans PostgreSQL avec le statut `ENVOYE`, puis récupéré dans l’historique à la reconnexion du destinataire.

## Limites et améliorations possibles

- déployer l’application derrière HTTPS/WSS ;
- utiliser Flyway ou Liquibase pour les migrations ;
- ajouter la pagination de l’historique ;
- ajouter la recherche d’utilisateurs ;
- prendre en charge plusieurs sessions simultanées par utilisateur ;
- ajouter les conversations de groupe ;
- ajouter les pièces jointes ;
- ajouter la réinitialisation du mot de passe ;
- ajouter un mécanisme de rafraîchissement JWT ;
- ajouter des tests d’intégration avec Testcontainers ;
- documenter l’API avec OpenAPI/Swagger ;
- conteneuriser l’application et PostgreSQL avec Docker Compose.

## Données sensibles et Git

Ne jamais versionner :

- `.env` ;
- le mot de passe PostgreSQL ;
- la vraie valeur de `JWT_SECRET` ;
- un Personal Access Token GitHub ;
- des JWT de test ;
- des logs contenant des données privées.

Le dépôt peut fournir un fichier `.env.example` contenant uniquement des valeurs fictives.

## Auteur

**Juvénis KABORE**  
Projet de messagerie instantanée réalisé avec Spring Boot, PostgreSQL, JWT et WebSocket.

# Tests WebSocket dans Postman

La collection REST Postman utilise le format standard Collection v2.1. Les connexions WebSocket se créent séparément dans Postman.

## 1. Obtenir les JWT

Exécuter la requête `Connexion et stockage automatique du JWT` pour Alex, puis se connecter une seconde fois avec Jean afin de copier son token.

## 2. Ouvrir deux requêtes WebSocket

- Alex : `ws://localhost:8080/ws/messages?token=JWT_ALEX`
- Jean : `ws://localhost:8080/ws/messages?token=JWT_JEAN`

Sur un autre appareil, remplacer `localhost` par l'adresse IPv4 du serveur.

## 3. Nouveau message

Depuis Alex :

```json
{
  "type": "MESSAGE",
  "destinataireId": 2,
  "contenu": "Bonjour Jean"
}
```

Attendus :

- Jean reçoit `MESSAGE` ;
- Alex reçoit `MESSAGE_ENVOYE` ;
- le statut vaut `LIVRE` si Jean est connecté ;
- le statut reste `ENVOYE` si Jean est hors ligne.

## 4. Lecture

Depuis Jean :

```json
{
  "type": "MESSAGE_LU",
  "expediteurId": 1
}
```

Alex et Jean doivent recevoir l'événement `MESSAGE_LU` avec les identifiants des messages modifiés.

## 5. Erreurs à tester

### Contenu vide

```json
{
  "type": "MESSAGE",
  "destinataireId": 2,
  "contenu": "   "
}
```

### Destinataire inexistant

```json
{
  "type": "MESSAGE",
  "destinataireId": 999999,
  "contenu": "Test"
}
```

### Type inconnu

```json
{
  "type": "INCONNU"
}
```

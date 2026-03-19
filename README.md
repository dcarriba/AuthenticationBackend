# Authentication Backend Project

Projet pour le cours de "Introduction to Software Architecture" du Master 1 Informatique de l'Université Côte d'Azur

## Auteurs

- DITER Justin
- DI PLACIDO Bence
- CARRIBA NOSRATI Daniel

## Dépendances

- Docker est requis

## Structure du projet

Le projet est organisé en plusieurs microservices :

- `auth` : gestion de l'authentification
- `notification` : envoi de notifications (mail via MailHog en local)
- `analytics` : traitement analytique
- `service-a` : service A
- `service-b` : service B
- `nginx` : point d'entrée HTTP
- `rabbitmq` : broker de messages
- `mailhog` : SMTP de test et interface web pour visualiser les mails
- `postgres` : base de données relationnelle (données persistées via volume Docker)
- `adminer` : interface web de gestion de la base de données

## Compilation et exécution du projet

Pour construire les images et lancer l'ensemble des conteneurs Docker du projet, utilisez la commande suivante :

  ```bash
  docker compose --project-name software_archi_gr7 up -d --build
  ```

## Arrêt du projet

Pour arrêter et supprimer les conteneurs du projet :

```bash
docker compose --project-name software_archi_gr7 down
```
Pour arrêter sans supprimer les conteneurs :
```bash
docker compose --project-name software_archi_gr7 stop
```
Pour redémarrer après un stop :
```bash
docker compose --project-name software_archi_gr7 start
```
## Services accessibles

Après démarrage, les services suivants sont accessibles :

- Swagger pour l'API de Auth :
http://localhost:8080/swagger-ui/index.html#/
- RabbitMQ Management UI : http://localhost:15672 (identifiants :admin / admin)
- MailHog UI : http://localhost:8025
- Adminer (base de données) : http://localhost:8888 (Système : PostgreSQL, Serveur : postgres, Utilisateur : admin, Mot de passe : admin, Base de données : authdb)

## Utilisation

Un compte administrateur est créé automatiquement au démarrage :
- username : admin / password : admin

Flux d'inscription et vérification d'e-mail

1. Inscription — POST /auth/register avec { "username", "email","password" }
Le compte est créé avec verified=false et un e-mail de vérification est envoyé via MailHog.
2. Vérification de l'e-mail — Consulter MailHog (http://localhost:8025), ouvrir le mail et cliquer sur le lien, ou appeler manuellement : GET /auth/verify?tokenId=...&t=...
3. Connexion — POST /auth/login avec { "username", "password" } → retourne un token valable 24h.

### Routes disponibles

- Routes d'authentification : /auth/*

  Retrouvez plus d'information concernant l'API de Auth sur http://localhost:8080/swagger-ui/index.html#/

- Accès au service A : /a/ (nécessite un header Authorization: Bearer <token> valide)
```bash
curl -s http://localhost:8090/a/ \
-H "Authorization: Bearer <token>"
```

- Accès au service B : /b/ (nécessite un header Authorization: Bearer <token> valide)

```bash
curl -s http://localhost:8090/b/ \
-H "Authorization: Bearer <token>"
```

Si le token est un token de connexion valide alors A/B répondent "hello A/B" respectivement.


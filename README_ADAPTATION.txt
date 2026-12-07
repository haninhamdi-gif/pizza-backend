PIZZA PETE'S — Backend Spring Boot adapté au frontend Ezer

Base : version interne du ZIP avec JWT. Aucun fichier React modifié.
Modifications : AuthController (password ou motDePasse), InscriptionController
(alias password, adresse et ville), Utilisateur (adresse et ville facultatives),
Pizza (alias JSON name, basePrice, country, category), application.properties
(secrets externalisés). Les anciens noms JSON restent disponibles.

Démarrage Windows PowerShell, depuis ce dossier :
  $env:DB_PASSWORD = Read-Host "Mot de passe PostgreSQL"
  $bytes = New-Object byte[] 32
  $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
  $rng.GetBytes($bytes)
  $env:JWT_SECRET = [Convert]::ToBase64String($bytes)
  .\mvnw.cmd spring-boot:run

PostgreSQL doit être démarré sur localhost:5433, base pizzapetes, utilisateur postgres.
Hibernate ddl-auto=update ajoute les colonnes adresse et ville. Sauvegarder la BD avant migration.
Le JWT généré avec une nouvelle clé invalide les anciens jetons ; garder une clé stable pour un usage durable.
Ne pas publier les secrets sur GitHub.

Frontend Ezer inchangé : lancer npm install puis npm run dev -- --port 5173 --strictPort.
Login POST /api/auth/login accepte {email,password} et renvoie token, nom, email, role, message.
Register POST /api/auth/register accepte nom,email,password (ou motDePasse), confirmation, adresse,ville.
La confirmation reste obligatoire pour respecter le besoin de validation.
GET /api/pizzas renvoie les noms originaux et leurs alias React. La base doit contenir des pizzas.

LIMITES : Register.jsx ne transmet actuellement aucune requête et Menu.jsx utilise un tableau statique.
Ces deux fonctionnalités ne peuvent pas être connectées par un changement backend seul.
Login.jsx ne conserve pas le JWT ; cela nécessite également une modification frontend si souhaité.
Aucun test d'intégration PostgreSQL exécuté dans cet environnement.

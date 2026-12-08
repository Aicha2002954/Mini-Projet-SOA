# Mini-Projet SOA – Architecture Microservices
Ce projet consiste à développer une application de gestion des filières et des étudiants basée sur une architecture Microservices.
Il met en pratique la sécurisation des API avec JWT/RSA et la communication asynchrone avec Apache Kafka.
## Architecture:
Le projet est composé de trois microservices :

- Auth Service (Port 9000) : authentification et génération des tokens JWT.

- Filière Service (Port 8081) : gestion des filières et publication des événements Kafka.

- Étudiant Service (Port 8082) : gestion des étudiants et consommation des événements Kafka
## Technologies utilisées


- Java 21

- Spring Boot

- Spring Security

- JWT / RSA

- Apache Kafka

- MySQL

- Maven

- IntelliJ IDEA

- Postman

- Git / GitHub
## Fonctionnement

- Authentification avec JWT et signature RSA.

- Protection des API selon les rôles ADMIN et USER.

- Publication des événements CREATED, UPDATED et DELETED par le service Filière.

- Consommation des événements par le service Étudiant pour synchroniser les informations des filières.

- Chaque service métier possède sa propre base de données MySQL.
## Installation et exécution

### 1. Prérequis

- Java JDK 21

- MySQL Server

- Apache Kafka

- Git

- IntelliJ IDEA (recommandé)

### 2. Cloner le projet
"git clone https://github.com/Aicha2002954/Mini-Projet-SOA.git
cd Mini-Projet-SOA"
### 3. Configurer les bases de données

Créer les deux bases de données dans MySQL :

### CREATE DATABASE db_filieres;
### CREATE DATABASE db_etudiants;

Vérifier les paramètres de connexion dans les fichiers application.properties.

Remarque : le service Auth utilise des utilisateurs stockés en mémoire.

### Démarrer Apache Kafka (Windows)

**1. Accéder au dossier Kafka :**

```bash
cd C:\kafka
```

**2. Initialiser Kafka (une seule fois) :**

```bash
.\bin\windows\kafka-storage.bat random-uuid
```

Copier le Cluster ID obtenu, puis formater le stockage :

```bash
.\bin\windows\kafka-storage.bat format -t CLUSTER_ID -c .\config\kraft\server.properties
```

**3. Démarrer le serveur Kafka :**

```bash
.\bin\windows\kafka-server-start.bat .\config\kraft\server.properties
```

**4. Créer le topic :**

```bash
.\bin\windows\kafka-topics.bat --create --topic faculte.filieres.v1 --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
```

### 5. Lancer les microservices

Ouvrir un terminal pour chaque service :

###  Auth Service :

 `cd auth-service`
 `mvnw.cmd spring-boot:run`

### Filière Service :

`cd filiere-service`
`mvnw.cmd spring-boot:run`

### Étudiant Service :

`cd etudiant-service`
 `mvnw.cmd spring-boot:run`

Attendre le démarrage complet de chaque service.

### 6. Tester les API

Utiliser Postman pour tester les endpoints :

| Microservice | Port | Rôle |
|---|---|---|
| Auth Service | 9000 | Authentification JWT |
| Filière Service | 8081 | Gestion des filières |
| Étudiant Service | 8082 | Gestion des étudiants |

Commencer par l'authentification, récupérer un Access Token et l'utiliser comme Bearer Token pour accéder aux API protégées.
## Auteur

Aicha Fraoua
Master DevOps & Cloud Computing
Faculté Polydisciplinaire de Larache
Université Abdelmalek Essaâdi
Année universitaire : 2026–2027

## Dépôt GitHub

Mini-Projet-SOA

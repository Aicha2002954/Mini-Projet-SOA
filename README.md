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

# 1. Prérequis

- Java JDK 21

- MySQL Server

- Apache Kafka

- Git

- IntelliJ IDEA (recommandé)

# 2. Cloner le projet
"git clone https://github.com/Aicha2002954/Mini-Projet-SOA.git
cd Mini-Projet-SOA"

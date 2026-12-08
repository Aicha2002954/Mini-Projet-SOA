# Mini-Projet SOA – Architecture Microservices
Ce projet consiste à développer une application de gestion des filières et des étudiants basée sur une architecture Microservices.
Il met en pratique la sécurisation des API avec JWT/RSA et la communication asynchrone avec Apache Kafka.
## Architecture:
Le projet est composé de trois microservices :

- Auth Service (Port 9000) : authentification et génération des tokens JWT.

- Filière Service (Port 8081) : gestion des filières et publication des événements Kafka.

- Étudiant Service (Port 8082) : gestion des étudiants et consommation des événements Kafka

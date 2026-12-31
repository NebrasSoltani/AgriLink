# AgriLink — Plateforme de Distribution Agricole

[![Angular](https://img.shields.io/badge/Frontend-Angular%2021-DD0031?style=flat&logo=angular)](https://angular.dev/)
[![Spring Boot](https://img.shields.io/badge/Backend-Spring%20Boot-6DB33F?style=flat&logo=springboot)](https://spring.io/projects/spring-boot)
[![NestJS](https://img.shields.io/badge/MS7-NestJS%2012-E0234E?style=flat&logo=nestjs)](https://nestjs.com/)
[![Keycloak](https://img.shields.io/badge/Auth-Keycloak%2026-4D4D4D?style=flat&logo=keycloak)](https://www.keycloak.org/)
[![RabbitMQ](https://img.shields.io/badge/Messaging-RabbitMQ%204-FF6600?style=flat&logo=rabbitmq)](https://www.rabbitmq.com/)
[![Docker](https://img.shields.io/badge/Deploy-Docker%20Compose-2496ED?style=flat&logo=docker)](https://www.docker.com/)

**AgriLink** est une plateforme web complète de gestion de la chaîne de distribution agricole reposant sur une **architecture microservices**. Elle met en relation directe les **agriculteurs**, les **coopératives**, les **clients / grossistes**, les **transporteurs** et les **organismes de contrôle qualité**, de la récolte jusqu'à la livraison finale.

---

## Aperçu de la plateforme

### Page d'accueil
![Page d'accueil — Vendez vos récoltes en quelques clics](Documentation/screenshots/hero-marketplace.png)

![Page d'accueil — Produits agricoles frais & traçables](Documentation/screenshots/hero-tracabilite.png)

### Les fonctionnalités de la plateforme
![Fonctionnalités d'AgriLink](Documentation/screenshots/fonctionnalites-plateforme.png)

### Marketplace — Produits du terroir
Catalogue filtrable par catégorie (`Bio / Non Traité`, `Fruits`, `Légumes`, `Herbes Aromatiques`, `Épicerie Fermière`) et par labels qualité, affichant les badges **Bio** et **Contrôlé** ainsi que les offres directes des agriculteurs.

![Marketplace AgriLink](Documentation/screenshots/marketplace-catalogue.png)

### Espace Agriculteur
Tableau de bord dédié aux producteurs : gestion des offres actives sur la marketplace, planification des récoltes, suivi des stocks, création de nouveaux produits et consultation des avis et notes clients.

![Espace Agriculteur](Documentation/screenshots/espace-agriculteur.png)

### Espace Coopérative
Tableau de bord dédié aux coopératives : lancement et suivi des campagnes de collecte, gestion des besoins B2B des commerçants et grossistes, validation des propositions et enregistrement des pesées au dépôt pour garantir la traçabilité.

![Espace Coopérative](Documentation/screenshots/espace-cooperative.png)

---

## Architecture globale

Le backend repose sur **7 microservices métier indépendants**, orchestrés autour d'une infrastructure commune : **API Gateway**, **Eureka Discovery Server**, **Keycloak** (OAuth2/OIDC) et **RabbitMQ**.

```mermaid
flowchart TB
    FE["Frontend (Angular 21)"] --> GW["API Gateway (:9000)"]
    FE -.-> KC["Keycloak (:8081)"]
    GW --> EU["Eureka Discovery (:8761)"]

    GW --> MS1["MS1: user-management-service (:8083)"]
    GW --> MS2["MS2: agricultural-management-service (:8082)"]
    GW --> MS3["MS3: order-service (:8087)"]
    GW --> MS4["MS4: delivery-service (:8084)"]
    GW --> MS5["MS5: cooperative-management-service (:8085)"]
    GW --> MS6["MS6: quality-certification-service (:8086)"]
    GW --> MS7["MS7: customer-relations-service (:3007)"]

    MS1 & MS2 & MS3 & MS4 & MS5 & MS6 <--> MQ["RabbitMQ (:5672)"]
```

### Microservices métier

| N° | Service | Dossier | Technologie | Port | Base de données | Responsabilité |
|---|---|---|---|---|---|---|
| MS1 | **User Management** | `user-management-service` | Spring Boot | `8083` | H2 (fichier) | Inscription, profils, rôles et synchronisation Keycloak. |
| MS2 | **Agricultural Management** | `agricultural-management-service` | Spring Boot | `8082` | H2 (fichier) | Produits agricoles, offres, récoltes, lots et stocks. |
| MS3 | **Order Management** | `order-service` | Spring Boot | `8087` | MySQL 8.4 | Panier, commandes, montants, statuts et réservations de stock. |
| MS4 | **Delivery Management** | `delivery-service` | Spring Boot | `8084` | MySQL 8.4 | Livraisons, affectation des transporteurs et suivi. |
| MS5 | **Cooperative Management** | `cooperative-management-service` | Spring Boot | `8085` | MySQL 8.4 | Coopératives, campagnes de collecte, besoins B2B et pesées au dépôt. |
| MS6 | **Quality & Certification** | `quality-certification-service` | Spring Boot | `8086` | H2 (fichier) | Contrôles qualité, rapports, conformité et certifications. |
| MS7 | **Customer Relations** | `customer-relations-service` | NestJS 12 (Node.js) | `3007` | MongoDB 7 | Avis, notes et réclamations clients. |

### Infrastructure technique

| Composant | Port | Rôle |
|---|---|---|
| **API Gateway** | `9000` | Point d'entrée unique, routage dynamique et validation JWT. |
| **Eureka Discovery Server** | `8761` | Enregistrement et découverte des microservices. |
| **Keycloak 26** | `8081` | Authentification centralisée, gestion du realm `agrilink` et des rôles (RBAC). |
| **RabbitMQ 4** | `5672` / `15672` | Messagerie asynchrone événementielle (interface de gestion sur `:15672`). |
| **Config Server** | `8888` | Centralisation des fichiers de configuration des services. |

---

## Communication inter-services

- **Synchrone (REST)** : vérification et réservation de stock (`MS3 → MS2`), identification des utilisateurs/transporteurs/agriculteurs (`MS3/MS4/MS5/MS7 → MS1`), contrôle d'appartenance et du statut de livraison avant avis (`MS7 → MS3`).
- **Asynchrone (RabbitMQ)** : publication et consommation d'événements métier entre les microservices (ex. `OrderConfirmed` de `MS3` vers `MS4` pour préparer la livraison).

---

## Structure du dépôt

```text
AgriLink-4DAS_I3/
├── Backend/
│   ├── api-gateway/
│   ├── config/
│   ├── config-server/
│   ├── Eureka/
│   ├── keycloak/
│   ├── user-management-service/            # MS1
│   ├── agricultural-management-service/    # MS2
│   ├── order-service/                      # MS3
│   ├── delivery-service/                   # MS4
│   ├── cooperative-management-service/     # MS5
│   ├── quality-certification-service/      # MS6
│   ├── customer-relations-service/         # MS7
│   ├── docker-compose.yml
│   ├── compose.step29b.yml
│   └── README.md
├── Frontend/
│   └── agrilink-frontend/                  # Application Angular 21
├── Documentation/
│   ├── Architecture_globale/
│   ├── Presentation/
│   ├── Rapport/
│   └── screenshots/
├── Infrastructure/
└── README.md
```

---

## Démarrage rapide

### Prérequis
- **Docker** et **Docker Compose**
- **Node.js** et **npm** (pour le développement frontend)
- Fichier `Backend/.env` configuré avec les variables requises (`KEYCLOAK_ADMIN_CLIENT_SECRET`, `MS3_DB_ROOT_PASSWORD`, `MS3_DB_PASSWORD`, `MS3_RABBITMQ_PASSWORD`, etc.)

### 1. Lancer le Backend (Docker Compose)

```bash
cd Backend
docker compose up -d --build
```

Pour inclure la configuration étendue avec MS7 (MongoDB) :

```bash
cd Backend
docker compose -p agrilink29b -f docker-compose.yml -f compose.step29b.yml up -d --build
```

Services principaux accessibles après démarrage :
- API Gateway : `http://localhost:9000`
- Eureka Dashboard : `http://localhost:8761`
- Keycloak : `http://localhost:8081`
- RabbitMQ Management : `http://localhost:15672`

### 2. Lancer le Frontend (Angular)

```bash
cd Frontend/agrilink-frontend
npm install
npm start
```

L'application est disponible sur `http://localhost:4200`.

---

## Documentation complémentaire

- [Documentation du Backend](Backend/README.md)
- [Documentation du Frontend](Frontend/README.md)
- [Architecture globale (PDF)](Documentation/Architecture_globale/architecture_globale.pdf)
- [Rapport final (PDF)](Documentation/Rapport/Rapport_Agrilink_v_final.pdf)
- [Présentation (PPTX)](Documentation/Presentation/Presentation_AgriLink.pptx)

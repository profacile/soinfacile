# SoinFacile

Ancien nom : HealthTracker Pro. Projet de solution pour les maisons médicales, les cabinets pluridisciplinaires et les équipes de soins à domicile.

Le socle existant comprend l’authentification et une première gestion des patients. Le document ci-dessous décrit en partie une architecture cible : rendez-vous complets, coordination des équipes, tournées à domicile et suivi doivent encore être développés et validés. Le produit est en développement.

Les identifiants techniques Java/Maven et les noms de bases restent historiques pour préserver la compatibilité. Le nom produit et le dossier sont désormais SoinFacile et projets/soinfacile.

## Structure générale
```
soinfacile/
├── backend/                    # Spring Boot Application
│   ├── src/main/java/
│   │   └── com/healthtracker/
│   │       ├── HealthTrackerApplication.java
│   │       ├── config/         # Configuration (Security, CORS, etc.)
│   │       ├── controller/     # REST Controllers
│   │       ├── service/        # Business Logic
│   │       ├── repository/     # Data Access Layer
│   │       ├── entity/         # JPA Entities
│   │       ├── dto/            # Data Transfer Objects
│   │       └── exception/      # Exception Handling
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── data.sql           # Initial data
│   └── pom.xml
├── frontend/                   # Angular Application
│   ├── src/
│   │   ├── app/
│   │   │   ├── core/          # Guards, Interceptors, Services
│   │   │   ├── shared/        # Shared Components, Pipes
│   │   │   ├── features/      # Feature Modules
│   │   │   │   ├── auth/
│   │   │   │   ├── patients/
│   │   │   │   ├── appointments/
│   │   │   │   └── dashboard/
│   │   │   └── app.component.ts
│   │   ├── assets/
│   │   └── environments/
│   ├── angular.json
│   └── package.json
├── docker/
│   ├── docker-compose.yml
│   ├── Dockerfile.backend
│   └── Dockerfile.frontend
└── README.md
```

## Architecture technique

### Backend (Spring Boot 3.2+)
- **Framework :** Spring Boot 3.2+ avec Java 21
- **Base de données :** PostgreSQL 16
- **Sécurité :** Spring Security 6 + JWT
- **Documentation :** OpenAPI 3 (Swagger)
- **Tests :** JUnit 5 + Testcontainers

### Frontend (Angular 18+)
- **Framework :** Angular 18+
- **UI Library :** Angular Material 18+
- **State Management :** RxJS + Services
- **HTTP Client :** HttpClientModule
- **Tests :** Jasmine + Karma

### Base de données
```sql
-- Schéma principal
Tables :
- users (id, username, email, password, role)
- patients (id, user_id, first_name, last_name, birth_date, phone)
- medical_records (id, patient_id, doctor_id, diagnosis, notes, created_at)
- appointments (id, patient_id, doctor_id, appointment_date, status, notes)
```

## Fonctionnalités par module

### 1. Authentication Module
- Login/Logout
- JWT Token management
- Role-based access (ADMIN, DOCTOR, PATIENT)
- Route Guards

### 2. Patient Management
- Liste des patients
- Créer/Modifier/Supprimer patient
- Recherche et filtres
- Export données

### 3. Medical Records
- Historique médical par patient
- Ajout de nouveaux dossiers
- Upload de fichiers
- Timeline des consultations

### 4. Appointments
- Calendrier des rendez-vous
- Prise de rendez-vous
- Gestion des créneaux
- Notifications

### 5. Dashboard
- Statistiques générales
- Graphiques (nombre de patients, RDV par mois)
- Alertes et notifications
- Raccourcis actions

## API REST Endpoints

### Authentication
```
POST /api/auth/login
POST /api/auth/refresh
POST /api/auth/logout
```

### Patients
```
GET    /api/patients              # Liste des patients
POST   /api/patients              # Créer un patient
GET    /api/patients/{id}         # Détails d'un patient
PUT    /api/patients/{id}         # Modifier un patient
DELETE /api/patients/{id}         # Supprimer un patient
```

### Medical Records
```
GET  /api/patients/{id}/records   # Dossiers d'un patient
POST /api/patients/{id}/records   # Ajouter un dossier
PUT  /api/records/{id}            # Modifier un dossier
```

### Appointments
```
GET  /api/appointments            # Liste des RDV
POST /api/appointments            # Créer un RDV
PUT  /api/appointments/{id}       # Modifier un RDV
DELETE /api/appointments/{id}     # Annuler un RDV
```

## Technologies et versions

### Backend
- Java 21
- Spring Boot 3.2.1
- Spring Security 6.2
- Spring Data JPA 3.2
- PostgreSQL Driver 42.7.1
- JWT Library (jjwt) 0.12.3
- OpenAPI 3 (springdoc) 2.3.0

### Frontend
- Angular 18+
- Angular Material 18+
- RxJS 7.8+
- Chart.js 4+ (pour les graphiques)
- Angular CDK 18+

### DevOps
- Docker & Docker Compose
- Maven 3.9+ (Backend)
- npm/yarn (Frontend)

## Prérequis d'installation

1. **Java 21** (OpenJDK recommandé)
2. **Node.js 20+** et npm
3. **PostgreSQL 16+**
4. **Docker & Docker Compose**
5. **Git**
6. **IDE :** IntelliJ IDEA ou VS Code

## Prochaines étapes

1. Création de la structure des projets
2. Configuration des dépendances
3. Setup de la base de données
4. Configuration Spring Security
5. Création des entités JPA
Le backend dans `backend/` attend `JWT_SECRET`, `DB_PASSWORD` et `SPRING_SECURITY_USER_PASSWORD`.

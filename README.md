# SoinFacile — PROFACILE SRL

Backend pédagogique Java 25, Spring Boot et Maven Wrapper. Entités JPA, repositories, interfaces de services et implémentations transactionnelles sont corrigés. Les DTO et mappers HTTP sont dans `rest`, les services dans `domain`.

Lire [le guide services, routes et tests du sprint 3](docs/services-sprint-3.md) pour les règles métier, les routes, les prérequis et les limites. [Analyse JPA et UML du sprint 2](docs/sprint-2.md).

```text
domain/model             entités et énumérations JPA
domain/repository        interactions DB Spring Data
domain/service           interfaces métier
domain/service/impl      services transactionnels complets
rest/dto/request         entrées HTTP validées
rest/dto/response        sorties explicites sans entités JPA
rest/mapper              conversions DTO / entité
rest/controller          contrôleurs métier raccordés aux services
bootstrap                démarrage HTTP, JWT et adaptateurs techniques
```

## Vérifier

Installer JDK 25 et définir `JAVA_HOME`, puis :

```powershell
.\mvnw.cmd clean install
```

Tous les tests du socle et des services sont exécutés par défaut. Les anciens `*ExerciceTest` restent des contrats de régression actifs. Sous Linux/macOS : `sh mvnw clean install`.

## Contrôleurs PFD-88 / PFD-89

Les référentiels, la recherche, la validation des prestataires, le planning, les disponibilités et les demandes/décisions HTTP sont raccordés aux services. Voir [routes, exemples et tests](docs/PFD-89-api.md).

## API complète et démonstration locale

Les routes compte/profil, zones, annulation, clôture et métadonnées privées de prescription complètent les contrôleurs de Loïc. Voir [le guide local et les trois comptes](docs/api-rest-local.md) et [la recette HTTP](docs/api-rest-local.http).

Le profil `local` utilise H2 en mémoire, trois comptes fictifs et des JWT temporaires. Hors de ce profil, fournir un émetteur réel via `JWT_ISSUER_URI` et configurer la base : aucun login ni compte de démonstration n'est exposé.

## Préproduction et exploitation

Voir [la configuration de production](docs/production.md) : PostgreSQL/Flyway, identité, secrets, santé, CORS, image et recette. Le mode local reste réservé aux données fictives.

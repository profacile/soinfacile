# Finalisation du sprint JPA — 4 décembre 2026

Tickets : PFD-67, PFD-68, PFD-69 et PFD-70.

Racine Utilisateur avec héritage JOINED, Patient, Administrateur, Prestation, Prescription et repositories complétés. Le travail de Loïc est conservé ; son héritage reçoit désormais l’identifiant commun.

Validation : `mvnw.cmd clean verify`, 24 tests réussis. Les tests existants sont conservés sans changement. Les tests couvrent sauvegarde/relecture Hibernate et recherches Spring Data, relations, compositions/orphelins et démarrage Spring.

La suite consiste à compléter les méthodes de `domain.service.impl`, puis les DTO, mappers et contrôleurs du module `rest` selon [le guide services](services-sprint-3.md). Les autorisations décrites dans les TODO doivent être réellement implémentées avant exposition des endpoints.

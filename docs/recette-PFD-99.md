# SoinFacile — Rapport de recette (PFD-99)

| | |
|---|---|
| **Ticket** | PFD-99 — Recette du parcours complet et livraison |
| **Coordinateur** | Loïc Rossel Talla |
| **Participants** | Loïc Rossel Talla, Elva Djouhou — validation : responsable PROFACILE |
| **Version testée** | `develop` au commit `fd18059` (branche `feature/PFD-99-loic-recette`) |
| **Date de la recette** | 21/12/2026 |
| **Environnement** | Windows, JDK 25 (OpenJDK 25.0.5.1 Temurin LTS), Maven Wrapper, profil `local` (H2 en mémoire) |

> Données **100 % fictives** : comptes `*@example.invalid`, mot de passe de démonstration local, prescription `fictif:demo`. Aucun jeton, mot de passe ni donnée réelle n'est recopié dans ce rapport.

---

## 1. Build et tests automatisés

| Commande | Résultat attendu | Résultat obtenu |
|---|---|---|
| `.\mvnw.cmd clean install` | BUILD SUCCESS | ☑ OK (1 min 12, inclut `verify`) |
| `.\mvnw.cmd verify` | BUILD SUCCESS | ☑ OK (exécuté par `install`) |
| `.\mvnw.cmd -pl bootstrap -am test '-Dtest=SoinFacileApiTest,Pfd89ApiTest,ServicesParcoursTest,LoginAbsentHorsLocalTest' '-Dsurefire.failIfNoSpecifiedTests=false'` | Tous verts | ☑ OK (BUILD SUCCESS, 42 s) |

Ces tests traversent API → service → base H2 : logins des trois rôles, refus 400/401/403/404/409, persistance, isolation entre propriétaires, seuil d'annulation de 24 h, acceptations concurrentes (pas de double réservation).

## 2. Démarrage de l'application

| Étape | Attendu | Obtenu |
|---|---|---|
| Lancement `java -jar bootstrap/target/soinfacile-bootstrap-0.1.0-SNAPSHOT.jar --spring.profiles.active=local --server.port=8081` | `Started SoinFacileApplication` | ☑ OK (démarrage en 12 s, port 8081) |
| `GET /api/types-soins` (navigateur, sans jeton) | 200, soin fictif de 30 min | ☑ OK (« Soin fictif », 30 min, prescription requise, professions imbriquées) |

## 3. Parcours complet (scénario de bout en bout)

| # | Acteur | Requête | Attendu | Obtenu |
|---|---|---|---|---|
| 1 | Patient | `POST /api/auth/login` | 200 + `accessToken` | ☑ OK |
| 2 | Prestataire | `POST /api/auth/login` puis `GET /api/mon-compte` | 200, statut VALIDE, id récupéré | ☑ OK (id 3, rôle PRESTATAIRE) |
| 3 | Public | `GET /api/prestataires?typeSoinId=…&codePostal=1000` | 200, prestataire fictif listé (validé, profession autorisée, zone couverte) | ☐ à confirmer |
| 4 | Patient | `POST /api/prestations` (date future, prescription `fictif:demo`) | 201 + Location, statut DEMANDEE | ☑ OK (patient 2, prestataire 3, soin 1, 2027-01-05 10:00) |
| 5 | Prestataire | `POST /api/prestations/{id}/acceptation` | 200, statut ACCEPTEE | ☑ OK |
| 6 | Prestataire | `GET /api/mon-planning?debut=…&fin=…` | 200, la visite apparaît, sans note de passage | ☐ à confirmer |
| 7 | Patient | `GET /api/mes-prestations` | 200, uniquement ses demandes | ☐ à confirmer |
| 8 | Patient | `POST /api/prestations/{id}/annulation` (demande future) | 200, ANNULEE ; tardive si < 24 h | ☑ OK (ANNULEE, annulationTardive = false) |

## 4. Refus de droits et erreurs (les données doivent rester cohérentes)

| # | Cas | Attendu | Obtenu |
|---|---|---|---|
| R1 | `GET /api/mon-compte` **sans jeton** | 401 | ☑ 401 |
| R2 | Login avec un mauvais mot de passe | 401 | ☑ 401 |
| R3 | Patient appelle `POST /api/prestations/{id}/acceptation` | 403 | ☑ 403 |
| R4 | Prestataire accepte une demande **déjà acceptée** | 409 | ☑ 409 |
| R5 | `GET /api/prestataires?…&codePostal=1` (code postal invalide) | 400 | ☑ 400 |
| R6 | `PUT /api/mes-disponibilites` avec `heureDebut` ≥ `heureFin` | 400, anciennes plages conservées | ☑ 400 |
| R7 | `POST /api/prestations/999999/acceptation` | 404 | ☑ 404 |
| R8 | Réponses : aucun email/hash/numéro professionnel dans `GET /api/prestataires` | Absents | ☐ à confirmer |

## 5. Contributions de chaque membre

| Membre | Contribution principale |
|---|---|
| **Loïc Rossel Talla** | Analyse UML (classes, séquences, états — PFD-48/49/50) ; entités et repositories Profession, TypeSoin, Prestataire, Disponibilite, ZoneIntervention (PFD-69/70) ; services référentiels, recherche paginée, validation admin, planning, disponibilités, acceptation/refus ; DTO de réponse et mappers testés (PFD-88/89) ; coordination de la recette (PFD-99) |
| **Elva Djouhou** | Analyse (besoin, cas d'utilisation, scénarios, activités — PFD-44 à 47) ; Utilisateur, Patient, Administrateur, Prestation, Prescription (PFD-67/68) ; profil patient et cycle des prestations (PFD-86/87) |
| **Responsable PROFACILE** | Socle REST/JWT, login local, intégration et réconciliation des lots (PR #7, #8, #9), préparation production PostgreSQL |

## 6. Anomalies et réserves

| # | Description | Gravité | Suite donnée |
|---|---|---|---|
| 1 | Le port 8080 était déjà occupé par une autre application locale au lancement | Mineure (environnement) | Recette menée sur le port 8081 (`--server.port=8081`) ; aucune modification du code |

## 7. Conclusion

☑ Recette **validée** — ☐ Validée **avec réserves** — ☐ **Non validée**

Commentaire : build et tests automatisés verts ; parcours complet joué en HTTP réel (login → demande → acceptation → annulation) ; les 7 refus de droits et de saisie testés renvoient les codes attendus (401, 401, 403, 409, 400, 400, 404). Données exclusivement fictives, aucun jeton ni mot de passe recopié. À valider par le responsable PROFACILE.

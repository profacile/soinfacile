# PFD-88 / PFD-89 — Référentiels et planning HTTP

La branche `feature-profacile-PFD-89` reprend les quatre commits de Loïc, puis intègre `develop`. Ses DTO de réponse enrichis et ses tests de mappers sont conservés. Les services et repositories réconciliés gardent les validations, les transactions, le verrou du compte prestataire et celui de la prestation de `develop`. La classe `Creneaux` est remplacée par les règles communes `ReglesPlanning`, pour éviter deux versions divergentes.

## Routes livrées

| Route | Acteur | Résultat |
|---|---|---|
| GET /api/professions | Public | Liste |
| POST /api/professions | Administrateur | 201 + Location |
| GET /api/types-soins | Public | Soins avec professions triées |
| POST /api/types-soins | Administrateur | 201 + Location |
| GET /api/prestataires?typeSoinId=1&codePostal=1000&page=0&taille=10 | Public | Prestataires validés et éligibles, pagination en base |
| POST /api/prestataires/{id}/validation | Administrateur | EN_ATTENTE → VALIDE |
| GET /api/mon-planning?debut=2026-12-14&fin=2026-12-18 | Prestataire connecté | Ses visites, sans notes de passage |
| PUT /api/mes-disponibilites | Prestataire connecté | Remplacement atomique des plages |
| POST /api/prestations | Patient connecté | Nouvelle demande, 201 + Location vers sa liste |
| GET /api/mes-prestations | Patient ou prestataire connecté | Ses seules demandes |
| POST /api/prestations/{id}/acceptation | Prestataire destinataire | DEMANDEE → ACCEPTEE |
| POST /api/prestations/{id}/refus | Prestataire destinataire | DEMANDEE → REFUSEE |

Le corps du remplacement est `{"plages":[{"jour":"LUNDI","heureDebut":"09:00","heureFin":"17:00"}]}`. Une liste vide retire les plages si aucune visite acceptée ne devient incompatible ; une liste absente ou contenant une plage invalide est refusée avant modification.

La durée et l'adresse de la demande viennent du soin et du patient en base. Les rôles et propriétaires ne viennent jamais du JSON. Les contrôleurs injectent des interfaces de services et des mappers ; les accès DB sont dans les services via les repositories.

## Réponses de Loïc

`TypeSoinResponse.professions` contient des DTO `{id, libelle}` triés par libellé. `PrestataireResponse` expose `id`, `nom`, `prenom`, `profession` (libellé), `statutCompte`, sans email, mot de passe ni numéro professionnel. Le mapper TypeSoin conserve aussi `toEntity` pour la création administrative. Aucune entité JPA n'est sérialisée, et OSIV reste désactivé.

## Tester

JDK 25, JAVA_HOME défini, Git et Maven Wrapper. À la racine du dépôt :

```powershell
.\mvnw.cmd clean install
.\mvnw.cmd -pl bootstrap -am test '-Dtest=Pfd89ApiTest,ServicesParcoursTest,SocleHttpTest' '-Dsurefire.failIfNoSpecifiedTests=false'
```

`Pfd89ApiTest` traverse les contrôleurs, mappers, services et repositories avec H2 et des JWT réellement signés et décodés. Les clés sont exclusivement dans la configuration de test. Il couvre les succès et les refus 400/401/403/404/409, la persistance, les rôles, les transitions et la confidentialité. `ServicesParcoursTest` garde les vérifications concurrentes du planning.

Pour une recette hors des tests, fournir un émetteur JWT réel via `JWT_ISSUER_URI`, des comptes fictifs existants en base et des jetons dont le subject est leur email. Un [profil local avec trois comptes fictifs](api-rest-local.md) est maintenant disponible pour cette recette. Le fichier `PFD-89-api.http` n'inclut ni jeton ni donnée médicale réelle.

## Suite des autres tâches

Les contrôleurs profil/compte, zones, annulation/clôture et métadonnées de prescription complètent désormais PFD-88/PFD-89 ; voir le guide local pour leurs tests. La prescription utilisée pour créer une demande est une métadonnée fictive `fictif:...`, sans transfert de document réel.

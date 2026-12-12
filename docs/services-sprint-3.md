# SoinFacile — Services corrigés et contrôleurs du sprint 3

## Parcours retenu

`JSON → @Valid Request DTO → Mapper REST → interface Service → ServiceImpl → Repository → base`

Retour : `entité chargée/sauvegardée → Mapper REST → Response DTO → JSON`.

Les entités, repositories et services appartiennent à **domain**. Les DTO, mappers, contrôleurs et erreurs HTTP appartiennent à **rest**. Le câblage Spring Boot, la sécurité JWT et les adaptateurs techniques sont dans **bootstrap**. Aucun DTO/command HTTP dans le domaine. Aucun EntityManager dans les services. Chaque implémentation reçoit ses repositories privés/final par constructeur.

Le mapper copie uniquement les champs de saisie autorisés. Les identifiants de relations sont passés séparément au service, qui charge les vraies références, contrôle l’acteur et fixe états/dates serveur. Il ne fait jamais un `save` aveugle de l’objet du JSON. Le contrôleur injecte une **interface** de service et le mapper, jamais un repository. Pour les actions simples (statut, note, code postal), il transmet des scalaires validés au service.

## Livraison PFD-88 / PFD-89

Les routes des référentiels, de recherche/validation des prestataires, du planning, des disponibilités, de création/liste des demandes et d’acceptation/refus sont désormais livrées sur cette branche. Voir [le contrat actualisé](PFD-89-api.md) pour le périmètre précis, les DTO enrichis de Loïc et les tests. Les autres contrôleurs ci-dessous restent à réaliser.

## Travail livré et travail à faire

Tous les contrats actuels de services sont implémentés. Les contrôleurs déjà présents sont conservés. Les dépendances HTTP/validation, la traduction des exceptions en 400/403/404/409 et le resource server JWT sont câblés. Le travail de développement restant du sprint consiste à brancher les **contrôleurs métier manquants**, puis écrire leurs tests HTTP avec succès, validation, absence de jeton, mauvais acteur et transitions interdites. Aucun contrôleur factice ne renvoie un succès artificiel.

Les routes ci-dessous sont le contrat proposé pour les contrôleurs **à écrire** ; elles ne sont pas toutes disponibles dès maintenant.

| Route | Service appelé | Acteur / réponse |
|---|---|---|
| GET /api/professions ; POST /api/professions | ProfessionService.rechercher / creer | Public / administrateur |
| GET /api/types-soins ; POST /api/types-soins | TypeSoinService.rechercher / creer | Public / administrateur, professionIds chargés par le service |
| GET /api/prestataires?typeSoinId=...&codePostal=...&page=0&taille=10 | PrestataireService.rechercher | Public, filtre et pagination en base |
| GET /api/mon-compte ; GET /api/mon-profil ; PATCH /api/mon-profil | UtilisateurService.consulterCompteConnecte / PatientService.consulterMonProfil / modifierMonProfil | Compte connecté / patient propriétaire |
| GET /api/mon-planning | PrestataireService.consulterMonPlanning | Prestataire concerné ; aucune note clinique dans la liste |
| GET /api/mes-zones ; POST /api/mes-zones ; PUT /api/mes-disponibilites | ZoneInterventionService.rechercherMesZones / ajouterMaZone ; DisponibiliteService.remplacerMesPlages | Prestataire connecté |
| POST /api/prestataires/{id}/validation | AdministrateurService.validerPrestataire | Administrateur, après vérification humaine |
| POST /api/prestations ; GET /api/mes-prestations | PrestationService.demander / rechercherAccessibles | Patient / acteur concerné, jamais patientId libre dans le JSON |
| POST /api/prestations/{id}/acceptation ; POST /api/prestations/{id}/refus | PrestationService.accepter / refuser | Prestataire destinataire |
| POST /api/prestations/{id}/annulation | PrestationService.annuler | Patient propriétaire |
| POST /api/prestations/{id}/cloture | PrestationService.cloturer | Prestataire affecté ; CloturePrestationRequest, réponse privée toClotureResponse |
| GET /api/prestations/{id}/prescription | PrescriptionService.consulterMetadonnees | Patient propriétaire ou prestataire affecté ; PrescriptionMapper sans référence de stockage |

## Règles et limites du parcours

La durée et l’adresse d’une demande proviennent du soin et du patient en base, jamais de valeurs injectées dans le JSON. L’éligibilité exige profession compatible, zone couverte, plage disponible et prestataire VALIDE. L’acceptation verrouille le compte du prestataire avant de relire la visite et son calendrier : deux demandes différentes sur le même créneau ne peuvent pas être acceptées ensemble. Des rendez-vous adjacents sont permis. Les visites acceptées empêchent une modification destructrice des plages.

La prescription est une métadonnée **fictive** dans cette livraison : `referenceStockageProtege` doit avoir la forme `fictif:identifiant`. Aucun véritable document médical, URL publique, téléchargement ou serveur de stockage n’est livré. La réponse de métadonnées omet `cheminChiffre`. Les notes de passage ne figurent pas dans les listes de planning ; elles sont restituées uniquement dans la réponse privée de clôture. Les séries, tarifs et codes de soins V2 ne sont pas inventés par le service.

## Entrées et mappers

| DTO d’entrée | Mapper de ressource |
|---|---|
| `PlageDisponibiliteRequest` | `DisponibiliteMapper` |
| `ModificationPatientRequest` | `PatientMapper` |
| `CreationPrescriptionFictiveRequest` | `PrescriptionMapper` |
| `CreationPrestationRequest` | `PrestationMapper` |
| `CreationTypeSoinRequest` | `TypeSoinMapper` |

Les Response DTO sont dans `rest.dto.response`, avec des champs scalaires, des identifiants de relations et, pour les réponses PFD-88 de Loïc, des DTO de professions imbriqués. Aucune entité JPA ni hash ne doit être sérialisé par un contrôleur. Les mappers ne chargent pas eux-mêmes les relations ; les requêtes des services chargent les collections nécessaires. Ne pas réactiver Open Session in View pour contourner un chargement manquant.

Pour PATCH, null signifie **inchangé**. Formation et Adresse ont des primitives JPA : utiliser `toModifications(request)` puis passer les wrappers facultatifs séparément à la signature du service (`dureeHeures`, ou `surfaceM2`, `nbPieces`, `animaux`). Leurs valeurs absentes ne doivent pas devenir 0/false. Les identifiants, rôles, mots de passe et propriétaires ne font pas partie des modifications publiques.

## Écrire un contrôleur

1. Déclarer `@RestController` et `@RequestMapping`, injecter le service par son interface et son mapper par constructeur.
2. Pour une entrée JSON : `@Valid @RequestBody XxxRequest request`. Valider aussi les listes imbriquées (`@Valid`) et paramètres (`@Positive`, bornes de pagination).
3. Prendre l’email depuis le principal JWT (`Authentication.getName()`, subject configuré comme email), jamais depuis un champ JSON d’acteur. Les services relisent le type du compte en base.
4. Appeler `mapper.toEntity(request)` ou `toModifications(request)`, puis le service avec les identifiants séparés. Exemple conceptuel : `service.creer(mapper.toEntity(request), request.relationId(), authentication.getName())` ; adapter à la signature exacte ci-dessous.
5. Mapper le résultat en Response DTO. Répondre 201 + Location pour une création, 200 pour une lecture/modification/action. Les exceptions métier sont traduites par `ApiExceptionHandler` ; ne pas les avaler dans chaque contrôleur.
6. Ajouter les tests HTTP : entrée invalide → 400, anonyme privé → 401, acteur interdit → 403, absent → 404, conflit → 409, résultat sans entités/secret. Tester aussi le contenu réellement persisté.

## Vérification

Prérequis : Git, JDK 25, `JAVA_HOME` défini, réseau disponible pour la première résolution Maven. Le wrapper fournit Maven.

```powershell
git switch develop
git pull --ff-only origin develop
# Après fusion de cette PR uniquement ; avant, inspecter la branche profacile-correction.
.\mvnw.cmd clean install
.\mvnw.cmd -pl domain test
.\mvnw.cmd -pl rest -am test '-Dtest=*Mapper*Test,ContratsDtoTest,ArchitectureRestTest' '-Dsurefire.failIfNoSpecifiedTests=false'
.\mvnw.cmd -pl bootstrap -am test '-Dtest=ServicesParcoursTest' '-Dsurefire.failIfNoSpecifiedTests=false'
```

Sous Linux/macOS, remplacer `.\mvnw.cmd` par `sh mvnw`. Les options `-D` avec points sont citées pour PowerShell. Les tests de services portent encore certains noms `*ExerciceTest` pour garder la continuité avec les contrats étudiants ; **ils s’exécutent désormais tous par défaut**. Aucun profil n’est nécessaire pour les activer ; `-Pexercices-services` reste compatible.

Les tests utilisent H2 et des données fictives ; cela ne remplace pas une recette sur la base de déploiement. Les tests d’architecture empêchent les accès à la DB depuis les mappers/contrôleurs, les dépendances REST du domaine et les services sans interface. Les nouveaux parcours testent la persistance, les droits et les refus, pas seulement la compilation.

## Lancer l’application hors des tests

Configurer `JWT_ISSUER_URI` vers un émetteur JWT réel accessible (signature, issuer et expiration vérifiés). Le subject du jeton correspond à l’email du compte existant en base. Aucun endpoint de login ni fausse clé de production n’est inventé ici. Les tests ont leur propre configuration, sans connexion à un émetteur réel.

La base H2 par défaut est une démonstration **éphémère** (`create-drop`). Aucun compte de production ou médical réel ne doit y être saisi. Pour une utilisation durable, configurer la base et des migrations avant le déploiement. Le serveur HTTP démarre ; les routes métier ne seront disponibles qu’après ajout de leurs contrôleurs.

## Signatures métier à appeler

### AdministrateurService

```java
Prestataire validerPrestataire(Long id, String emailAuthentifie);
```

### DisponibiliteService

```java
List<Disponibilite> remplacerMesPlages(List<Disponibilite> plages, String emailAuthentifie);
```

### PatientService

```java
Patient consulterMonProfil(String emailAuthentifie);
Patient modifierMonProfil(Patient donnees, String emailAuthentifie);
```

### PrescriptionService

```java
Prescription consulterMetadonnees(Long prestationId, String emailAuthentifie);
```

### PrestataireService

```java
List<Prestataire> rechercher(Long typeSoinId, String codePostal, int page, int taille);
List<Prestation> consulterMonPlanning(LocalDate debut, LocalDate fin, String emailAuthentifie);
```

### PrestationService

```java
Prestation demander(Prestation donnees, Long prestataireId, Long typeSoinId, Prescription prescription, String emailAuthentifie);
List<Prestation> rechercherAccessibles(String emailAuthentifie);
Prestation accepter(Long id, String emailAuthentifie);
Prestation refuser(Long id, String emailAuthentifie);
Prestation annuler(Long id, String emailAuthentifie);
Prestation cloturer(Long id, String notePassage, String emailAuthentifie);
```

### ProfessionService

```java
Profession creer(String libelle, String emailAuthentifie);
```

### TypeSoinService

```java
TypeSoin creer(TypeSoin donnees, Set<Long> professionIds, String emailAuthentifie);
```

### UtilisateurService

```java
Utilisateur consulterCompteConnecte(String emailAuthentifie);
```

### ZoneInterventionService

```java
List<ZoneIntervention> rechercherMesZones(String emailAuthentifie);
ZoneIntervention ajouterMaZone(String codePostal, String emailAuthentifie);
```

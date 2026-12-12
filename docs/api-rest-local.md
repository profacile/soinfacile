# SoinFacile : lancer et tester l'API

## Prérequis et lancement

Installer Git, JDK 25 et définir `JAVA_HOME`. À la racine du dépôt, sous PowerShell 7 :

```powershell
.\mvnw.cmd clean install
$env:SOINFACILE_DEMO_PASSWORD = Read-Host "Mot de passe fictif (12 a 72 octets UTF-8)" -MaskInput
& "$env:JAVA_HOME\bin\java.exe" -jar bootstrap/target/soinfacile-bootstrap-0.1.0-SNAPSHOT.jar --spring.profiles.active=local
```

Le serveur écoute sur `http://127.0.0.1:8080`. Attendre la fin du démarrage et de l'initialisation des comptes avant le login. Les trois comptes utilisent le mot de passe choisi ; aucun secret n'est committé :

| Email | Rôle |
|---|---|
| patient@example.invalid | PATIENT |
| prestataire@example.invalid | PRESTATAIRE |
| admin@example.invalid | ADMINISTRATEUR |

Le mot de passe est stocké avec BCrypt. Les JWT durent 15 minutes et sont signés avec une clé aléatoire en mémoire. H2 et les jetons sont perdus au redémarrage. Ne pas utiliser de données ou de mots de passe réels. Le profil de démonstration est réservé à la machine locale.

Hors du profil `local`, fournir `JWT_ISSUER_URI` et une base adaptée : login et initialisation fictive sont absents. Aucune intégration d'identité externe n'est simulée en production.

## Parcours

1. `GET /api/types-soins` est public. Le soin fictif dure 30 minutes et exige une prescription fictive. Récupérer son id.
2. `POST /api/auth/login` avec `{ "email": "patient@example.invalid", "motDePasse": "..." }` retourne `accessToken`. Utiliser `Authorization: Bearer <accessToken>` ; ne pas partager le jeton.
3. Se connecter également comme prestataire et appeler `GET /api/mon-compte` pour obtenir son id. Il est VALIDE, couvre 1000 et dispose de plages chaque jour. Son numéro FICTIF-LOCAL ne constitue aucune vérification professionnelle réelle.
4. Le patient peut lire/modifier `/api/mon-profil`. Le prestataire gère `/api/mes-zones` et `/api/mes-disponibilites`.
5. Le patient crée une demande future via `POST /api/prestations` (exemple HTTP joint). Durée et adresse sont prises en base, jamais du JSON.
6. Le prestataire affecté accepte via `POST /api/prestations/{id}/acceptation`. Il peut clôturer uniquement lorsque l'heure de début est atteinte, avec `{ "notePassage": "Note strictement fictive" }` sur `/cloture`.
7. Le patient peut annuler une demande future via `/annulation`. Une annulation strictement à moins de 24 heures est tardive ; exactement 24 heures ne l'est pas. Une prestation réalisée ne peut pas être annulée.

`GET /api/mes-prestations` et `/api/mon-planning` ne révèlent aucune note de passage. La réponse privée de clôture et les métadonnées `/api/prestations/{id}/prescription` sont `Cache-Control: no-store`. Seuls le patient propriétaire et le prestataire affecté consultent ces métadonnées ; le rôle administrateur ne donne pas cet accès.

La prescription reste une métadonnée fictive `fictif:demo` : aucun upload ni téléchargement médical réel n'est implémenté. La réponse omet la référence interne de stockage.

## Tests

```powershell
.\mvnw.cmd clean install
.\mvnw.cmd -pl bootstrap -am test '-Dtest=SoinFacileApiTest,Pfd89ApiTest,ServicesParcoursTest,LoginAbsentHorsLocalTest' '-Dsurefire.failIfNoSpecifiedTests=false'
```

Les tests utilisent une horloge injectable pour vérifier la clôture et la limite exacte des 24 heures sans attendre. Le serveur réel utilise l'heure système ; aucune route ne permet de contourner cette règle. Les tests couvrent les trois logins, BCrypt, les claims JWT, les refus 400/401/403/404/409, la persistance et l'isolation entre propriétaires.

Les contrôleurs utilisent les interfaces de services et les mappers REST. Les repositories restent dans les services. Aucun DTO HTTP ni command n'est ajouté au domaine.

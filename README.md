# TP API et outillage — Réseau ferroviaire

Application de gestion d'un réseau ferroviaire composée de trois projets Maven :

| Projet | Rôle |
|---|---|
| `cartographie-lib` | Bibliothèque métier : gares, chemins de fer, voies, aiguillages |
| `gestion-app` | Application Spring Boot de gestion : API REST, H2/JPA, vues Thymeleaf |
| `usager-app` | Application Spring Boot usager : recherche de trajets et réservations |

> **Guide pas à pas très détaillé** (démarrage, clics dans le navigateur, API,
> console H2, scénarios, dépannage) : [`docs/guide-utilisation.md`](docs/guide-utilisation.md).

## Prérequis

- JDK 17 ou supérieur (le JDK 25 d'IntelliJ convient)
- Maven 3.9+
- ou simplement IntelliJ IDEA avec le Maven embarqué

## Compilation

Depuis la racine du dépôt :

```powershell
mvn clean install
```

`cartographie-lib` est installée dans le dépôt Maven local, puis les deux
applications Spring Boot sont compilées et testées.

## Lancer les applications

```powershell
# Terminal 1 : API de gestion
cd gestion-app
mvn spring-boot:run

# Terminal 2 : application usager
cd usager-app
mvn spring-boot:run
```

- Gestion : <http://localhost:8080>
- Usager : <http://localhost:8081>
- Console H2 : <http://localhost:8080/h2> (utilisateur `sa`, sans mot de passe)

## Exemples d'appels

```powershell
# Consulter un train
curl.exe "http://localhost:8080/train/consulter?matricule=1234"

# Créer une gare
curl.exe -X POST "http://localhost:8080/gares" `
  -H "Content-Type: application/json" `
  -d '{"nom":"Laval","nombreQuais":2}'

# Rechercher un trajet entre deux gares du jeu de données
curl.exe "http://localhost:8080/trajets/rechercher?depart=Gare%20C&arrivee=Gare%20B"

# Réserver une place sur la section Gare C -> Gare B du trajet 2
curl.exe -X POST "http://localhost:8080/reservations" `
  -H "Content-Type: application/json" `
  -d '{"usager":"Alice","trajetId":2,"gareDepart":"Gare C","gareArrivee":"Gare B","dateHeure":"2026-12-14T09:00:00","placesFenetre":1,"placesCouloir":0}'

# Vue HTML d'un train
Start-Process "http://localhost:8080/ihm/train?matricule=1234"
```

## Contenu du dépôt

- `docs/guide-utilisation.md` : guide d'utilisation détaillé pas à pas.
- `docs/diagramme-classes.md` : diagramme de classes MVC (Mermaid).
- `docs/scenarios.md` : correspondance avec les scénarios du sujet.
- `gestion-app/src/main/resources/openapi/openapi-spec-ferroviaire.json` :
  spécification OpenAPI de l'API REST.
- `gestion-app/http/api.http` : toutes les requêtes de l'API, prêtes à être
  exécutées d'un clic dans IntelliJ IDEA (triangle vert ▶).

## Jeu de données initial

`gestion-app/src/main/resources/data.sql` crée les données des quatre
scénarios du sujet :

- gares `Le Mans` (1 quai), `Paris` (3 quais), `Gare A`, `Gare B`, `Gare C` ;
- trains `1234` (TER, 160 km/h, sans wagon conformément à l'exemple de
  référence `GET /train/consulter?matricule=1234`), `8921` (TGV, 320 km/h) et
  `TER-001` (TER, 160 km/h) avec trois wagons ;
- trajet `Gare A → Gare B → Gare C` à 08:00 ;
- trajet `Gare C → Gare B → Gare A` à 09:00, utilisé pour les réservations
  par section (Alice sur C→B, Bob sur C→A).

Le scénario 1 de la bibliothèque (une gare à un quai, un chemin à une voie et
un chemin à deux voies) est illustré par la classe
`gestion-app/src/main/java/fr/cours/info/tp/ferroviaire/demo/Scenario1.java`,
exécutable depuis IntelliJ IDEA.

## Tests et vérifications

```powershell
mvn clean install
```

Le build exécute les tests JUnit 5 et Mockito de `cartographie-lib`, de
`gestion-app` (services, scénario 4, contrôleurs REST) et de `usager-app`
(contrôleur usager). La Javadoc de la bibliothèque est générée dans
`cartographie-lib/target/reports/apidocs/index.html`.

Une fois `gestion-app` démarrée, les vérifications manuelles sont :

- API : `GET /train/consulter?matricule=1234` renvoie le train et ses wagons ;
- vue : `GET /ihm/train?matricule=1234` affiche le matricule ;
- console H2 : <http://localhost:8080/h2> montre les tables `gare`, `train`,
  `trajet` et `reservation`.


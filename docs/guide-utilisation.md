# Guide d'utilisation détaillé — TP API et outillage ferroviaire

Ce guide explique **pas à pas**, avec les clics dans le navigateur et les
commandes à copier-coller, comment lancer et utiliser les trois projets :

| Projet | Rôle | Adresse une fois démarré |
|---|---|---|
| `cartographie-lib` | Bibliothèque métier (gares, chemins de fer, voies, aiguillages) | pas d'adresse web |
| `gestion-app` | Application de gestion : API REST, vue HTML, console H2 | <http://localhost:8080> |
| `usager-app` | Application usager : recherche de trajets et réservation | <http://localhost:8081> |

> **Important** : la base de données H2 est en mémoire. Toutes les données
> (gares, trains, trajets, réservations) sont réinitialisées à chaque
> redémarrage de `gestion-app`. C'est normal.

---

## Sommaire

1. [Prérequis](#1-prérequis)
2. [Démarrer les applications](#2-démarrer-les-applications)
3. [Utiliser l'application usager (clics dans le navigateur)](#3-utiliser-lapplication-usager-clics-dans-le-navigateur)
4. [Utiliser l'API REST de gestion](#4-utiliser-lapi-rest-de-gestion)
5. [Consulter la vue HTML d'un train (Thymeleaf)](#5-consulter-la-vue-html-dun-train-thymeleaf)
6. [Explorer la base avec la console H2](#6-explorer-la-base-avec-la-console-h2)
7. [Vérifier les quatre scénarios du sujet](#7-vérifier-les-quatre-scénarios-du-sujet)
8. [Consulter la Javadoc de la bibliothèque](#8-consulter-la-javadoc-de-la-bibliothèque)
9. [Lancer les tests](#9-lancer-les-tests)
10. [Arrêter les applications](#10-arrêter-les-applications)
11. [Dépannage](#11-dépannage)
12. [Où trouver les fichiers](#12-où-trouver-les-fichiers)

---

## 1. Prérequis

- **Windows** avec **IntelliJ IDEA 2026.3** installé (il fournit Java 25 et
  Maven sans installation supplémentaire).
- Un **navigateur web** (Edge, Chrome, Firefox).
- Un **terminal PowerShell** (menu Démarrer → taper `PowerShell` → Entrée).

Les commandes de ce guide utilisent le Java et le Maven embarqués
d'IntelliJ IDEA. Si IntelliJ a été mis à jour, vérifiez les chemins dans le
dossier `C:\Program Files\JetBrains\IntelliJ IDEA 2026.3\`.

---

## 2. Démarrer les applications

Il faut **deux fenêtres PowerShell** (une par application), ou utiliser
IntelliJ IDEA. Dans tous les cas, **`gestion-app` doit être démarrée avant
`usager-app`**.

### Option A — en ligne de commande (recommandé)

#### Étape A1 : compiler et installer les trois projets

Ouvrez un premier PowerShell et copiez-collez ces commandes :

```powershell
$env:JAVA_HOME = 'C:\Program Files\JetBrains\IntelliJ IDEA 2026.3\jbr'
$mvn = 'C:\Program Files\JetBrains\IntelliJ IDEA 2026.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd'
cd C:\Users\serve\Documents\ENSIM\API
& $mvn clean install
```

Attendez l'affichage :

```text
[INFO] Reactor Summary for TP API et outillage - réseau ferroviaire 1.0-SNAPSHOT:
[INFO]
[INFO] cartographie-lib ................................... SUCCESS
[INFO] gestion-app ........................................ SUCCESS
[INFO] usager-app ......................................... SUCCESS
[INFO]
[INFO] BUILD SUCCESS
```

> Cette étape installe `cartographie-lib` dans le dépôt Maven local et
> construit les deux exécutables
> `gestion-app\target\gestion-app-1.0-SNAPSHOT.jar` et
> `usager-app\target\usager-app-1.0-SNAPSHOT.jar`.

#### Étape A2 : démarrer `gestion-app` (laisser la fenêtre ouverte)

Dans le **même** PowerShell (ou un nouveau, en redéfinissant `JAVA_HOME`) :

```powershell
cd C:\Users\serve\Documents\ENSIM\API\gestion-app
& 'C:\Program Files\JetBrains\IntelliJ IDEA 2026.3\jbr\bin\java.exe' -jar target\gestion-app-1.0-SNAPSHOT.jar
```

Attendez la ligne :

```text
Started App in ... seconds
```

**Ne fermez pas cette fenêtre** : elle fait tourner l'application de gestion.
Tant qu'elle est ouverte, l'invite de commande n'est pas disponible (c'est
normal).

#### Étape A3 : ouvrir un second PowerShell et démarrer `usager-app`

Ouvrez une **deuxième fenêtre PowerShell** (clic droit sur le menu Démarrer →
« Terminal (admin) » ou « Windows PowerShell ») et copiez-collez :

```powershell
cd C:\Users\serve\Documents\ENSIM\API\usager-app
& 'C:\Program Files\JetBrains\IntelliJ IDEA 2026.3\jbr\bin\java.exe' -jar target\usager-app-1.0-SNAPSHOT.jar
```

Attendez `Started App in ... seconds`. **Laissez cette fenêtre ouverte aussi**.

#### Étape A4 : vérifier que les deux applications répondent

Ouvrez un **troisième** PowerShell et testez :

```powershell
Invoke-WebRequest "http://localhost:8080/gares" -UseBasicParsing
Invoke-WebRequest "http://localhost:8081/" -UseBasicParsing
```

Les deux commandes doivent afficher `StatusCode : 200`.

Vous pouvez aussi simplement ouvrir votre navigateur :

- <http://localhost:8080/gares> → liste JSON des gares ;
- <http://localhost:8081/> → page d'accueil de l'application usager.

### Option B — dans IntelliJ IDEA

1. Lancez **IntelliJ IDEA 2026.3**.
2. Menu **File → Open…**. Sélectionnez le dossier
   `C:\Users\serve\Documents\ENSIM\API` puis cliquez sur **OK**.
3. Attendez la fin de l'indexation et de l'import Maven (barre de progression
   en bas). Si demandé, cliquez sur **Trust Project**.
4. Dans la fenêtre **Project** (à gauche), dépliez le dossier
   `gestion-app → src → main → java → fr.cours.info.tp.ferroviaire`.
5. Clic droit sur **`App`** (fichier `App.java`) → **Run 'App.main()'**.
   Le bouton vert ▶ peut aussi être cliqué dans la marge du fichier.
6. Attendez `Started App in ... seconds` dans la console.
7. Faites de même avec `usager-app → src → main → java → fr.cours.info.tp.ferroviaire.usager → App` →
   **Run 'App.main()'**.

> Si IntelliJ affiche une erreur de dépendance sur `cartographie-lib`, ouvrez la
> fenêtre **Maven** (icône `m` à droite), dépliez `cartographie-lib → Lifecycle`,
> double-cliquez sur **install**, puis relancez `gestion-app`.

---

## 3. Utiliser l'application usager (clics dans le navigateur)

Prérequis : `gestion-app` **et** `usager-app` sont démarrées (section 2).

### 3.1 Ouvrir l'accueil

1. Ouvrez votre navigateur.
2. Tapez dans la barre d'adresse : **`http://localhost:8081`** puis **Entrée**.
3. La page **« Espace usager »** s'affiche avec :
   - un champ **« Gare de départ »** contenant par défaut `Le Mans` ;
   - un champ **« Gare d'arrivée »** contenant par défaut `Paris` ;
   - un bouton bleu **« Rechercher »** ;
   - la liste **« Gares disponibles »** : Le Mans, Paris, Gare A, Gare B, Gare C
     avec leur nombre de quais.

> Les champs sont du texte libre. Saisissez exactement le nom d'une gare de la
> liste (les minuscules/majuscules n'ont pas d'importance).

### 3.2 Rechercher un trajet

Pour trouver un trajet qui existe dans le jeu de données de démonstration :

1. Cliquez dans le champ **« Gare de départ »**, effacez `Le Mans` et tapez
   **`Gare C`**.
2. Cliquez dans le champ **« Gare d'arrivée »**, effacez `Paris` et tapez
   **`Gare B`**.
3. Cliquez sur le bouton bleu **« Rechercher »**.

La page **« Trajets de Gare C à Gare B »** s'affiche avec un tableau :

| Train | Arrêts | Durée | Distance | Réservation |
|---|---|---|---|---|
| TER-001 | Gare C (quai 1) - 2026-12-14T09:00:00<br>Gare B (quai 1) - 2026-12-14T09:20:00<br>Gare A (quai 1) - 2026-12-14T09:50:00 | 50 min | 43.0 km | **Réserver** (lien bleu) |

Autres recherches utiles :

- **Gare A → Gare C** : affiche le trajet du matin (TER-001, 08:00 → 08:50).
- **Le Mans → Paris** : affiche **« Aucun trajet trouvé pour cette recherche. »**
  (le jeu de données ne contient pas de trajet entre ces deux gares).

### 3.3 Réserver une place (suivre le scénario 4)

Nous allons faire réserver **Alice** sur la section **Gare C → Gare B**.

1. Sur la page des résultats, cliquez sur le lien bleu **« Réserver »** de la
   ligne du train `TER-001`.
2. La page **« Réserver une place »** s'affiche avec le rappel :
   `Train TER-001, section Gare C → Gare B, départ 2026-12-14T09:00:00`.
3. Dans le champ **« Nom de l'usager »**, tapez **`Alice`**.
4. Laissez **« Places côté fenêtre »** à `1`.
5. Laissez **« Places côté couloir »** à `0`.
6. Cliquez sur le bouton bleu **« Confirmer la réservation »**.
7. La page **« Confirmation »** s'affiche avec un message vert :
   **« Réservation n°1 confirmée pour Alice (Gare C → Gare B). »**
8. Cliquez sur **« Retour à l'accueil »** pour revenir à la recherche.

Répétez maintenant exactement les mêmes clics pour **Bob** qui va plus loin :

1. Sur l'accueil, saisissez **Gare C** → **Gare A**, cliquez sur **Rechercher**.
2. Cliquez sur **Réserver** (train `TER-001`, trajet C → B → A).
3. Nom de l'usager : **`Bob`**, places fenêtre : `1`, places couloir : `0`.
4. Cliquez sur **Confirmer la réservation**.
5. Message vert : **« Réservation n°2 confirmée pour Bob (Gare C → Gare A). »**

**Pourquoi les deux réservations sont acceptées ?** Alice occupe 1 place sur
la section C→B, Bob occupe 1 place sur C→B **et** sur B→A. Sur la partie
commune C→B, il y a 2 places utilisées sur les 35 places fenêtre du train
TER-001 : aucun dépassement. Bob continue seul vers Gare A après que Alice est
descendue à Gare B. C'est exactement le scénario 4 du sujet.

Vous pouvez vérifier la liste des réservations dans le navigateur en ouvrant :

- <http://localhost:8080/reservations>

ou dans la console H2 (section 6).

**Cas d'erreur (refus) :** recommencez une réservation sur **Gare C → Gare A**
avec le nom `Test`, puis saisissez **`40`** dans « Places côté fenêtre » et
cliquez sur **Confirmer la réservation**. La page de confirmation affiche un
message rouge : **« Réservation refusée : le gestionnaire a renvoyé une
erreur. »** (le gestionnaire a répondu HTTP 409 car le train n'a que 35 places
fenêtre). Recommencez avec `0` fenêtre et `0` couloir : même refus (HTTP 400).

### 3.4 Si `gestion-app` n'est pas démarrée

- Sur l'accueil, un message rouge affiche : **« Le gestionnaire est
  indisponible. Démarrez gestion-app sur le port 8080. »**
- Sur la recherche : **« Impossible de contacter le gestionnaire. »**

Démarrez `gestion-app` (section 2) puis rechargez la page (touche **F5**).

---

## 4. Utiliser l'API REST de gestion

L'API est servie par `gestion-app` sur <http://localhost:8080>. La
spécification complète se trouve dans
`gestion-app/src/main/resources/openapi/openapi-spec-ferroviaire.json`.

### 4.0 Qu'est-ce que `curl` et où taper les commandes ?

**`curl`** (sous Windows : **`curl.exe`**) est un petit outil **en ligne de
commande** qui envoie des requêtes HTTP à un serveur et affiche la réponse
dans la fenêtre. Il est **déjà installé dans Windows 10/11**
(`C:\Windows\System32\curl.exe`), rien à télécharger.

- Ton navigateur fait déjà la même chose quand tu tapes une adresse comme
  `http://localhost:8080/gares` : il envoie une requête **GET**.
- `curl.exe` permet en plus d'envoyer des **POST** (créer), **PUT**
  (modifier) et **DELETE** (supprimer), avec un corps JSON. C'est ce que la
  barre d'adresse du navigateur ne sait pas faire.
- L'option **`-i`** ajoute la ligne de statut HTTP en tête de la réponse :
  `200` succès, `201` créé, `204` supprimé (pas de contenu), `400` requête
  invalide, `404` introuvable, `409` conflit (nom déjà pris, plus de places…).

#### Où taper les commandes

1. Clique sur **Démarrer**, tape **`PowerShell`**, puis clique sur
   **Windows PowerShell** dans les résultats.
2. Une fenêtre s'ouvre avec l'invite `PS C:\Users\serve>` et un curseur.
   **C'est dans cette fenêtre** (et pas dans celle qui affiche
   `Started App`, ni dans la console d'IntelliJ) que se collent les
   commandes.
3. **Colle** une commande (clic droit → **Coller**, ou `Ctrl+V`) puis appuie
   sur **Entrée**. La réponse s'affiche en dessous, puis l'invite
   `PS C:\Users\serve>` revient : tu peux coller la suivante.
4. `gestion-app` doit tourner. Il n'est pas nécessaire d'être dans le dossier
   du projet : les adresses commencent par `http://localhost:8080`.

Exemple de ce que tu dois voir :

```text
PS C:\Users\serve> curl.exe "http://localhost:8080/gares"
[{"nom":"Le Mans","nombreQuais":1,"id":1},{"nom":"Paris","nombreQuais":3,"id":2},...]
PS C:\Users\serve>
```

> **Important** : sous PowerShell, écris toujours **`curl.exe`** en entier.
> `curl` tout court y est un alias de `Invoke-WebRequest` qui n'accepte pas
> les options `-i`, `-X`, `-d` utilisées dans ce guide.

#### Deux façons de faire sans taper de commande

- **Navigateur** : toutes les opérations **GET** du guide s'ouvrent comme une
  page web (les adresses sont cliquables ou copiables dans la barre
  d'adresse). Seuls POST/PUT/DELETE ont besoin de `curl.exe`.
- **IntelliJ IDEA** : le fichier
  [`gestion-app/http/api.http`](../gestion-app/http/api.http) contient toutes
  les requêtes du guide. Ouvre-le dans IntelliJ : chaque requête (séparée par
  `###`) affiche un **triangle vert ▶** dans la marge ; clique dessus et la
  réponse s'affiche dans un panneau à droite (onglet *Services*).
  C'est le moyen le plus simple de tester l'API sans terminal.

Les commandes des sections suivantes sont à copier-coller dans la fenêtre
PowerShell, une par une.

### 4.1 Gares

| Méthode | URL | Rôle |
|---|---|---|
| GET | `/gares` | Lister les gares |
| POST | `/gares` | Créer une gare |
| GET | `/gares/{id}` | Consulter une gare |
| PUT | `/gares/{id}` | Modifier une gare |
| DELETE | `/gares/{id}` | Supprimer une gare |

**Lister les gares** (cliquable aussi : <http://localhost:8080/gares>) :

```powershell
curl.exe "http://localhost:8080/gares"
```

Réponse (5 gares du jeu de données) :

```json
[{"nom":"Le Mans","nombreQuais":1,"id":1},{"nom":"Paris","nombreQuais":3,"id":2},{"nom":"Gare A","nombreQuais":1,"id":3},{"nom":"Gare B","nombreQuais":1,"id":4},{"nom":"Gare C","nombreQuais":1,"id":5}]
```

**Créer une gare :**

```powershell
curl.exe -i -X POST "http://localhost:8080/gares" -H "Content-Type: application/json" -d '{"nom":"Laval","nombreQuais":2}'
```

Réponse : `HTTP/1.1 201` et `{"nom":"Laval","nombreQuais":2,"id":6}`.

**Consulter / modifier / supprimer la gare 6 :**

```powershell
curl.exe -i "http://localhost:8080/gares/6"
curl.exe -i -X PUT "http://localhost:8080/gares/6" -H "Content-Type: application/json" -d '{"nom":"Laval Centre","nombreQuais":3}'
curl.exe -i -X DELETE "http://localhost:8080/gares/6"
curl.exe -i "http://localhost:8080/gares/6"
```

- PUT → `200` et `{"nom":"Laval Centre","nombreQuais":3,"id":6}`.
- DELETE → `204` (pas de corps).
- Dernier GET → `404`.

**Cas d'erreur :** créer une gare nommée `Paris` renvoie `409` ; renommer la
gare 6 en `Paris` renvoie aussi `409` ; un nombre de quais à `0` renvoie `400`.

### 4.2 Trains et wagons

| Méthode | URL | Rôle |
|---|---|---|
| GET | `/train/consulter?matricule={matricule}` | Consulter un train (endpoint de référence du sujet) |
| GET | `/trains` | Lister les trains |
| POST | `/trains` | Créer un train avec ses wagons |
| PUT | `/trains/{matricule}` | Modifier type, vitesse et liste des wagons |
| DELETE | `/trains/{matricule}` | Supprimer un train |
| POST | `/trains/{matricule}/wagons` | Ajouter un wagon |
| DELETE | `/trains/{matricule}/wagons/{numero}` | Retirer un wagon |

**Endpoint de référence** (cliquable : <http://localhost:8080/train/consulter?matricule=1234>) :

```powershell
curl.exe "http://localhost:8080/train/consulter?matricule=1234"
```

Réponse :

```json
{"matricule":"1234","type":"TER","vitesseMax":160,"wagons":[]}
```

**Lister les trains :**

```powershell
curl.exe "http://localhost:8080/trains"
```

**Créer le train TER-001 avec ses trois wagons** (scénario 2) :

```powershell
curl.exe -i -X POST "http://localhost:8080/trains" -H "Content-Type: application/json" -d '{"matricule":"TER-002","type":"TER","vitesseMax":160,"wagons":[{"numero":1,"placesFenetre":10,"placesCouloir":10},{"numero":2,"placesFenetre":10,"placesCouloir":10},{"numero":3,"placesFenetre":15,"placesCouloir":15}]}'
```

Réponse : `201` avec les 3 wagons. (Dans le jeu de données initial, le train
`TER-001` joue déjà ce rôle ; `TER-002` est un exemple à créer vous-même.)

**Modifier un train** (remplace type, vitesse et la liste complète des wagons ;
une liste vide retire tous les wagons) :

```powershell
curl.exe -i -X PUT "http://localhost:8080/trains/TER-002" -H "Content-Type: application/json" -d '{"matricule":"TER-002","type":"TGV","vitesseMax":320,"wagons":[]}'
```

**Ajouter puis retirer un wagon :**

```powershell
curl.exe -i -X POST "http://localhost:8080/trains/TER-002/wagons" -H "Content-Type: application/json" -d '{"numero":1,"placesFenetre":20,"placesCouloir":20}'
curl.exe -i -X DELETE "http://localhost:8080/trains/TER-002/wagons/1"
```

- Ajout → `201` avec le train mis à jour.
- Retrait → `200` avec le train mis à jour.
- Retrait d'un numéro inexistant → `404`.
- Ajout d'un numéro déjà présent → `409`.

**Supprimer un train :**

```powershell
curl.exe -i -X DELETE "http://localhost:8080/trains/TER-002"
curl.exe -i -X DELETE "http://localhost:8080/trains/TER-001"
```

- `TER-002` → `204` (aucun trajet ne l'utilise).
- `TER-001` → `409` (des trajets l'utilisent ; supprimez d'abord les trajets).

### 4.3 Trajets

| Méthode | URL | Rôle |
|---|---|---|
| GET | `/trajets` | Lister les trajets |
| GET | `/trajets/{id}` | Consulter un trajet |
| POST | `/trajets` | Créer un trajet |
| DELETE | `/trajets/{id}` | Supprimer un trajet |
| GET | `/trajets/rechercher?depart={gare}&arrivee={gare}` | Rechercher par section |

**Rechercher les trajets Gare C → Gare A** (cliquable :
<http://localhost:8080/trajets/rechercher?depart=Gare%20C&arrivee=Gare%20A>) :

```powershell
curl.exe "http://localhost:8080/trajets/rechercher?depart=Gare%20C&arrivee=Gare%20A"
```

Réponse : le trajet n°2 (`TER-001`, arrêts Gare C 09:00, Gare B 09:20,
Gare A 09:50, `dureeMinutes: 50`).

**Consulter le trajet 2 :**

```powershell
curl.exe "http://localhost:8080/trajets/2"
```

**Créer un trajet** (la durée est calculée automatiquement à partir des dates
des arrêts) :

```powershell
curl.exe -i -X POST "http://localhost:8080/trajets" -H "Content-Type: application/json" -d '{"trainMatricule":"TER-001","arrets":[{"gare":"Paris","quai":1,"dateHeure":"2026-12-15T10:00:00"},{"gare":"Le Mans","quai":1,"dateHeure":"2026-12-15T11:00:00"}]}'
```

Réponse : `201` avec `"dureeMinutes":60` et un `id` (3 si vous n'avez rien
supprimé).

**Supprimer un trajet :**

```powershell
curl.exe -i -X DELETE "http://localhost:8080/trajets/2"
curl.exe -i -X DELETE "http://localhost:8080/trajets/3"
```

- Trajet 2 → `409` si des réservations existent (annulez-les d'abord).
- Trajet 3 → `204` s'il n'a aucune réservation.

**Cas d'erreur :** une date d'arrêt qui n'est pas au format
`AAAA-MM-JJTHH:MM:SS` (par exemple `demain`) renvoie `400`.

### 4.4 Réservations

| Méthode | URL | Rôle |
|---|---|---|
| GET | `/reservations` | Lister les réservations |
| GET | `/reservations/{id}` | Consulter une réservation |
| POST | `/reservations` | Réserver des places sur une section |
| DELETE | `/reservations/{id}` | Annuler une réservation |

**Scénario 4 en ligne de commande** (après avoir redémarré `gestion-app` pour
repartir d'une base vide, ou simplement en utilisant d'autres noms) :

```powershell
curl.exe -i -X POST "http://localhost:8080/reservations" -H "Content-Type: application/json" -d '{"usager":"Alice","trajetId":2,"gareDepart":"Gare C","gareArrivee":"Gare B","dateHeure":"2026-12-14T09:00:00","placesFenetre":1,"placesCouloir":0}'

curl.exe -i -X POST "http://localhost:8080/reservations" -H "Content-Type: application/json" -d '{"usager":"Bob","trajetId":2,"gareDepart":"Gare C","gareArrivee":"Gare A","dateHeure":"2026-12-14T09:00:00","placesFenetre":1,"placesCouloir":0}'
```

Les deux réponses sont `201`. La première renvoie par exemple :

```json
{"usager":"Alice","trajetId":2,"gareDepart":"Gare C","gareArrivee":"Gare B","dateHeure":"2026-12-14T09:00:00","id":1,"placesCouloir":0,"placesFenetre":1}
```

**Vérifier, annuler :**

```powershell
curl.exe "http://localhost:8080/reservations"
curl.exe "http://localhost:8080/reservations/1"
curl.exe -i -X DELETE "http://localhost:8080/reservations/1"
curl.exe -i "http://localhost:8080/reservations/1"
```

- Liste → les réservations restantes.
- Consultation de la 1 → `200` avec son JSON.
- Annulation → `204`.
- Nouvelle consultation → `404`.

**Dépassement de capacité :** demander par exemple `placesFenetre: 40` sur le
trajet 2 renvoie `409` (`Plus assez de places sur cette section`). Demander
`0` fenêtre et `0` couloir renvoie `400`.

---

## 5. Consulter la vue HTML d'un train (Thymeleaf)

Prérequis : `gestion-app` démarrée.

1. Ouvrez votre navigateur.
2. Tapez **`http://localhost:8080/ihm/train?matricule=TER-001`** puis **Entrée**.
3. La page **« Train »** s'affiche avec :
   - `Train TER-001 (TER) - 160 km/h` ;
   - un tableau à trois colonnes **Wagon / Places fenêtre / Places couloir**
     avec les lignes 1 (10/10), 2 (10/10), 3 (15/15) ;
   - en bas, le lien **« Voir les trains via l'API »** : cliquez dessus pour
     voir le JSON de `/trains`.
4. Essayez aussi **`http://localhost:8080/ihm/train?matricule=1234`** : la page
   affiche `Train 1234 (TER) - 160 km/h` et un tableau vide (ce train n'a pas
   de wagon dans le jeu de données).
5. Essayez **`http://localhost:8080/ihm/train?matricule=0000`** : un message
   rouge affiche **« Train introuvable pour le matricule 0000 »**.

---

## 6. Explorer la base avec la console H2

Prérequis : `gestion-app` démarrée.

1. Dans le navigateur, ouvrez **`http://localhost:8080/h2`**.
2. La page **« H2 Console »** s'affiche avec un formulaire de connexion.
3. Vérifiez les champs :
   - **JDBC URL** : `jdbc:h2:mem:ferroviairedb` (si le champ est vide ou
     différent, remplacez-le par cette valeur exacte) ;
   - **User Name** : `sa` ;
   - **Password** : laissez **vide**.
4. Cliquez sur le bouton **« Connect »**.
5. Dans la zone **« SQL statement »**, tapez une requête puis cliquez sur le
   bouton **« Run »** (ou appuyez sur **Ctrl+Entrée**) :

```sql
SELECT * FROM gare;
```

6. Le résultat s'affiche sous forme de tableau dans la partie basse :
   ID, NOM, NOMBRE_QUAIS (Le Mans, Paris, Gare A, Gare B, Gare C).
7. Remplacez la requête et cliquez à nouveau sur **Run** pour explorer les
   autres tables :

```sql
SELECT * FROM train;
SELECT * FROM wagon;
SELECT * FROM trajet;
SELECT * FROM arret;
SELECT * FROM reservation;
```

8. Quelques requêtes utiles :

```sql
-- Réservations triées par usager
SELECT usager, gare_depart, gare_arrivee, places_fenetre, places_couloir
FROM reservation
ORDER BY usager;

-- Nombre de wagons par train
SELECT t.matricule, COUNT(w.id) AS nombre_wagons
FROM train t
LEFT JOIN wagon w ON w.train_id = t.id
GROUP BY t.matricule;
```

> Les noms de colonnes SQL sont en `snake_case` (`nombre_quais`,
> `places_fenetre`, `gare_depart`, etc.) comme demandé dans le sujet.
> Fermer l'onglet H2 ne perd pas les données ; seul le redémarrage de
> `gestion-app` réinitialise la base en mémoire.

---

## 7. Vérifier les quatre scénarios du sujet

| Scénario | Contenu | Comment le vérifier |
|---|---|---|
| **1 — Cartographie** | Une gare avec 1 quai, un chemin à 1 voie, un autre à 2 voies | Exécuter `Scenario1` dans IntelliJ ou `ReseauFerroviaireTest` (voir ci-dessous) |
| **2 — Train** | Un TER avec 3 wagons (2×20 places et 1×30 places) | Train `TER-001` du jeu de données : <http://localhost:8080/train/consulter?matricule=TER-001> |
| **3 — Trajet** | Trajet Gare A → Gare C via Gare B | <http://localhost:8080/trajets/1> |
| **4 — Réservations par section** | Alice C→B, Bob C→A sur le même train | Section 3.3 (interface usager) ou section 4.4 (curl) |

### Scénario 1 dans IntelliJ

1. Ouvrez IntelliJ sur le dossier `C:\Users\serve\Documents\ENSIM\API`.
2. Dépliez `gestion-app → src → main → java → fr.cours.info.tp.ferroviaire → demo`.
3. Clic droit sur **`Scenario1`** → **Run 'Scenario1.main()'**.
4. La console affiche la gare créée avec son quai et les deux chemins de fer
   (un à 1 voie, un à 2 voies).

En ligne de commande, le même scénario est couvert par les tests :

```powershell
cd C:\Users\serve\Documents\ENSIM\API\cartographie-lib
& $mvn test
```

---

## 8. Consulter la Javadoc de la bibliothèque

La Javadoc est générée automatiquement lors du `mvn clean install` (section 2),
dans :

`C:\Users\serve\Documents\ENSIM\API\cartographie-lib\target\reports\apidocs\index.html`

Double-cliquez sur ce fichier dans l'Explorateur Windows (ou ouvrez-le avec
votre navigateur). Vous y trouverez la documentation des classes :

- `Gare` : nom, nombre de quais, chemins adjacents ;
- `CheminDeFer` : gares de départ/arrivée, distance, voies ;
- `Voie` : numéro, vitesse maximale, sens unique, aiguillages ;
- `Aiguillage` : voie d'entrée, voie de sortie ;
- `ReseauFerroviaire` : `ajouterGare`, `relier`, `rechercherGare`,
  `getGares`, `getChemins`.

---

## 9. Lancer les tests

Depuis la racine du projet :

```powershell
$env:JAVA_HOME = 'C:\Program Files\JetBrains\IntelliJ IDEA 2026.3\jbr'
$mvn = 'C:\Program Files\JetBrains\IntelliJ IDEA 2026.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd'
cd C:\Users\serve\Documents\ENSIM\API
& $mvn clean test
```

Résultat obtenu :

- `cartographie-lib` : **4 tests** (`ReseauFerroviaireTest`) ;
- `gestion-app` : **58 tests** (services, scénario 4, contrôleurs REST) ;
- `usager-app` : **8 tests** (`UsagerControllerTest`) ;
- soit **70 tests**, 0 échec.

---

## 10. Arrêter les applications

- Si vous les avez lancées avec `java -jar` ou IntelliJ : cliquez dans la
  fenêtre/console correspondante et appuyez sur **Ctrl+C** (ou cliquez sur le
  bouton rouge ■ dans IntelliJ).
- Si un port reste occupé après un arrêt brutal, voir la section 11.

---

## 11. Dépannage

| Symptôme | Cause probable | Solution |
|---|---|---|
| `Port 8080 was already in use` | Une ancienne instance de `gestion-app` tourne déjà | Dans PowerShell : `Get-NetTCPConnection -LocalPort 8080 \| Select-Object OwningProcess` puis `Stop-Process -Id <numéro> -Force`. Faites de même sur le port `8081` si besoin. |
| `'mvn' n'est pas reconnu` | Maven n'est pas dans le `PATH` | Utilisez la variable `$mvn` comme dans la section 2, ou l'interface Maven d'IntelliJ. |
| `JAVA_HOME` vide dans un nouveau PowerShell | Chaque fenêtre PowerShell repart de zéro | Redéfinissez `$env:JAVA_HOME = 'C:\Program Files\JetBrains\IntelliJ IDEA 2026.3\jbr'` au début de la nouvelle fenêtre. |
| `Could not find artifact fr.cours.info.tp.ferroviaire:cartographie-lib` | La bibliothèque n'a pas été installée | Depuis la racine : `& $mvn clean install`. |
| Page usager : « Le gestionnaire est indisponible » | `gestion-app` n'est pas démarrée, ou mauvaise URL | Démarrez `gestion-app` (port 8080). L'URL est configurée par `gestion.api.url=http://localhost:8080` dans `usager-app/src/main/resources/application.properties`. |
| Console H2 : `Table "GARE" not found` | Mauvaise JDBC URL | Revenez à l'accueil H2, reconnectez-vous avec exactement `jdbc:h2:mem:ferroviairedb`, utilisateur `sa`, mot de passe vide. |
| Console H2 : connexion impossible | `gestion-app` n'est pas démarrée | Démarrez `gestion-app`, puis rechargez `http://localhost:8080/h2`. |
| Caractères `?` ou accents bizarres dans la console PowerShell | Encodage d'affichage de la console | Sans effet sur les données : le navigateur affiche correctement le français. Vous pouvez aussi lancer `chcp 65001` dans PowerShell. |
| `/trajets/rechercher` renvoie `[]` | Inversion départ/arrivée ou gare inconnue | Vérifiez le sens : le trajet 2 va de Gare C vers Gare A (pas l'inverse). |
| Réserver renvoie `409` | Places insuffisantes sur la section qui chevauche les réservations existantes | Réduisez le nombre de places ou annulez des réservations (`DELETE /reservations/{id}`). |

---

## 12. Où trouver les fichiers

```text
C:\Users\serve\Documents\ENSIM\API\
├── README.md                         ← présentation rapide et commandes
├── pom.xml                           ← agrégateur des trois modules
├── docs\
│   ├── guide-utilisation.md          ← ce guide
│   ├── diagramme-classes.md          ← diagramme de classes MVC (Mermaid)
│   └── scenarios.md                  ← correspondance avec les scénarios du sujet
├── cartographie-lib\                 ← bibliothèque métier + Javadoc
│   └── target\reports\apidocs\index.html
├── gestion-app\                      ← API REST, vue Thymeleaf, H2, JPA
│   ├── http\api.http                 ← requêtes API prêtes à cliquer dans IntelliJ
│   └── src\main\resources\
│       ├── openapi\openapi-spec-ferroviaire.json
│       ├── application.properties
│       ├── data.sql
│       └── WEB-INF\templates\ihm_train.html
└── usager-app\                       ← recherche de trajets et réservations
    └── src\main\resources\templates\
        ├── usager_accueil.html
        ├── usager_trajets.html
        ├── usager_reservation.html
        └── usager_confirmation.html
```

- Code généré par OpenAPI : `gestion-app\target\generated-sources\openapi\`
  (**ne pas modifier** ; il est régénéré à chaque build à partir de la
  spécification JSON).
- Entités JPA : `gestion-app\src\main\java\fr\cours\info\tp\ferroviaire\bdd\models\*DAO.java`.
- Repositories Spring Data : `...\bdd\repositories\`.
- Services : `...\services\`.
- Contrôleurs REST : `...\controllers\` (annotés `@RestController`).
- Contrôleur de vue Thymeleaf : `...\controllers\TrainViewController.java`.
- Client REST de l'usager : `usager-app\...\service\GestionClient.java`.

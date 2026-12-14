# Scénarios du sujet

## Scénario 1 — Cartographie

Le gestionnaire ajoute une gare avec un quai, puis deux chemins de fer :
un à une voie, l'autre à deux voies.

```java
Gare gareA = new Gare("Gare A", 1);
reseau.ajouterGare(gareA);
CheminDeFer chemin1 = reseau.relier(gareA, gareB, 12.5, 1);
CheminDeFer chemin2 = reseau.relier(gareA, gareC, 30.0, 2);
```

## Scénario 2 — Train

Le gestionnaire ajoute un TER avec trois wagons : deux de 20 places et un de
30 places.

```http
POST /trains
{
  "matricule": "TER-001",
  "type": "TER",
  "vitesseMax": 160,
  "wagons": [
    { "numero": 1, "placesFenetre": 10, "placesCouloir": 10 },
    { "numero": 2, "placesFenetre": 10, "placesCouloir": 10 },
    { "numero": 3, "placesFenetre": 15, "placesCouloir": 15 }
  ]
}
```

## Scénario 3 — Trajet

Le gestionnaire associe le train aux voies par un trajet A → C passant par B.

```http
POST /trajets
{
  "trainMatricule": "TER-001",
  "arrets": [
    { "gare": "Gare A", "quai": 1, "dateHeure": "2026-12-14T08:00:00" },
    { "gare": "Gare B", "quai": 1, "dateHeure": "2026-12-14T08:20:00" },
    { "gare": "Gare C", "quai": 1, "dateHeure": "2026-12-14T08:50:00" }
  ]
}
```

## Scénario 4 — Réservations sur des sections

Deux usagers réservent le même train à la même heure :

- usager 1 : C → B ;
- usager 2 : C → A.

La réservation est faite sur une section. Les deux usagers partagent le train
sur C→B, puis l'usager 2 continue seul vers A.

```http
POST /reservations
{
  "usager": "Alice",
  "trajetId": 1,
  "gareDepart": "Gare C",
  "gareArrivee": "Gare B",
  "dateHeure": "2026-12-14T08:50:00",
  "placesFenetre": 1,
  "placesCouloir": 0
}
```

```http
POST /reservations
{
  "usager": "Bob",
  "trajetId": 1,
  "gareDepart": "Gare C",
  "gareArrivee": "Gare A",
  "dateHeure": "2026-12-14T08:50:00",
  "placesFenetre": 1,
  "placesCouloir": 0
}
```

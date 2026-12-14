# Diagramme de classes — modèle MVC

Le diagramme ci-dessous présente les trois sous-systèmes du sujet et leurs
interactions MVC. Il reprend l'esprit de l'exemple fourni et ajoute le domaine
cartographie, absent de l'exemple.

```mermaid
classDiagram
    direction LR

    namespace cartographie {
        class Gare {
            -String nom
            -int nombreQuais
            -List~CheminDeFer~ chemins
            +getNom() String
            +getNombreQuais() int
            +ajouterChemin(CheminDeFer) void
        }
        class CheminDeFer {
            -Gare gareDepart
            -Gare gareArrivee
            -double distance
            -List~Voie~ voies
            +ajouterVoie(Voie) void
            +getVoies() List~Voie~
        }
        class Voie {
            -int numero
            -int vitesseMax
            -boolean sensUnique
            -List~Aiguillage~ aiguillages
        }
        class Aiguillage {
            -Voie voieEntree
            -Voie voieSortie
        }
        class ReseauFerroviaire {
            -List~Gare~ gares
            -List~CheminDeFer~ chemins
            +ajouterGare(Gare) void
            +relier(Gare, Gare, double, int) CheminDeFer
        }
    }

    namespace train {
        class Train {
            -String matricule
            -String type
            -int vitesseMax
            -List~Wagon~ wagons
        }
        class Wagon {
            -int numero
            -int placesFenetre
            -int placesCouloir
        }
        class TrainService {
            +creer(String) Train
            +rechercher(String) Train
        }
        class TrainController {
            +consulterTrain(String) Train
        }
        class TrainVue
    }

    namespace trajet {
        class Trajet {
            -Long id
            -String trainMatricule
            -List~Arret~ arrets
            -int dureeMinutes
            +calculerDuree() int
        }
        class Arret {
            -String gare
            -int quai
            -String dateHeure
        }
        class TrajetService {
            +creer(Trajet) Trajet
            +rechercher(String, String) List~Trajet~
        }
        class TrajetController
        class TrajetVue
    }

    namespace reservation {
        class Reservation {
            -Long id
            -String usager
            -Long trajetId
            -String gareDepart
            -String gareArrivee
            -int placesFenetre
            -int placesCouloir
        }
        class ReservationService {
            +reserver(Reservation) Reservation
        }
        class ReservationController
    }

    Gare "1" -- "*" CheminDeFer : relie
    CheminDeFer "1" -- "1..*" Voie : contient
    Voie "1" -- "*" Aiguillage : possède
    ReseauFerroviaire "1" o-- "*" Gare
    ReseauFerroviaire "1" o-- "*" CheminDeFer
    Train "1" *-- "0..*" Wagon
    Trajet "1" *-- "1..*" Arret
    Trajet --> Train : utilise
    Reservation --> Trajet : porte sur
    TrainController --> TrainService
    TrajetController --> TrajetService
    ReservationController --> ReservationService
    TrainService --> Train
    TrajetService --> Trajet
    ReservationService --> Reservation
    TrainController ..> TrainVue
    TrajetController ..> TrajetVue
```

## Lecture du diagramme

- **Cartographie** : la bibliothèque `cartographie-lib` porte les entités du
  réseau et leur API Java. Elle ne dépend ni de Spring ni de la base.
- **Train** : le modèle exposé par l'API est généré depuis OpenAPI ; la
  persistance utilise `TrainDAO` et `WagonDAO`.
- **Trajet** : un trajet est une suite d'arrêts ordonnés, ce qui permet de
  réserver une section (C→B) et pas seulement le trajet complet (C→A).
- **Réservation** : la réservation référence un trajet et une section
  départ/arrivée. Deux réservations peuvent partager le même train sur une
  section commune.

## Séparation MVC

| Couche | Gestion | Rôle |
|---|---|---|
| Modèle | `models` générés, `bdd.models` | Données exposées et persistance |
| Service | `services` | Règles métier et orchestration |
| Contrôleur | `controllers` | API REST et vues HTML |
| Vue | `WEB-INF/templates` | Templates Thymeleaf |

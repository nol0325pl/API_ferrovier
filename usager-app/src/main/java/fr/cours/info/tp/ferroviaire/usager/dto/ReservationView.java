package fr.cours.info.tp.ferroviaire.usager.dto;

/**
 * Vue d'une réservation renvoyée par l'API de gestion.
 *
 * @param id            identifiant
 * @param usager        nom de l'usager
 * @param trajetId      identifiant du trajet
 * @param gareDepart    gare de montée
 * @param gareArrivee   gare de descente
 * @param dateHeure     date et heure ISO-8601
 * @param placesFenetre nombre de places fenêtre
 * @param placesCouloir nombre de places couloir
 */
public record ReservationView(Long id, String usager, Long trajetId, String gareDepart,
                              String gareArrivee, String dateHeure,
                              Integer placesFenetre, Integer placesCouloir) {
}

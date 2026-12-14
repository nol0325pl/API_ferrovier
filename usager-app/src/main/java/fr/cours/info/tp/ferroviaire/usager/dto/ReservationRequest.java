package fr.cours.info.tp.ferroviaire.usager.dto;

/**
 * Demande de réservation envoyée à l'API de gestion.
 *
 * @param usager        nom de l'usager
 * @param trajetId      identifiant du trajet
 * @param gareDepart    gare de montée
 * @param gareArrivee   gare de descente
 * @param dateHeure     date et heure ISO-8601
 * @param placesFenetre nombre de places fenêtre
 * @param placesCouloir nombre de places couloir
 */
public record ReservationRequest(String usager, Long trajetId, String gareDepart,
                                 String gareArrivee, String dateHeure,
                                 Integer placesFenetre, Integer placesCouloir) {
}

package fr.cours.info.tp.ferroviaire.usager.dto;

import java.util.List;

/**
 * Vue d'un trajet renvoyée par l'API de gestion.
 *
 * @param id             identifiant
 * @param trainMatricule matricule du train
 * @param arrets         arrêts ordonnés
 * @param dureeMinutes   durée en minutes
 * @param distanceKm     distance en kilomètres
 */
public record TrajetView(Long id, String trainMatricule, List<ArretView> arrets,
                         Integer dureeMinutes, Double distanceKm) {
}

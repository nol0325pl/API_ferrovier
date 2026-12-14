package fr.cours.info.tp.ferroviaire.usager.dto;

/**
 * Vue d'un arrêt renvoyée par l'API de gestion.
 *
 * @param gare      nom de la gare
 * @param quai      numéro de quai
 * @param dateHeure date et heure ISO-8601
 */
public record ArretView(String gare, Integer quai, String dateHeure) {
}

package fr.cours.info.tp.ferroviaire.usager.dto;

/**
 * Vue d'une gare renvoyée par l'API de gestion.
 *
 * @param id          identifiant
 * @param nom         nom
 * @param nombreQuais nombre de quais
 */
public record GareView(Long id, String nom, Integer nombreQuais) {
}

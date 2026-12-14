package fr.cours.info.tp.ferroviaire.cartographie.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReseauFerroviaireTest {

    @Test
    void relier_deux_gares_cree_un_chemin_avec_une_voie() {
        ReseauFerroviaire reseau = new ReseauFerroviaire();
        Gare a = new Gare("Gare A", 1);
        Gare b = new Gare("Gare B", 2);
        reseau.ajouterGare(a);
        reseau.ajouterGare(b);

        CheminDeFer chemin = reseau.relier(a, b, 12.5, 1);

        assertEquals(12.5, chemin.getDistance());
        assertEquals(1, chemin.getVoies().size());
        assertEquals(1, a.getChemins().size());
        assertEquals(1, reseau.getChemins().size());
    }

    @Test
    void relier_deux_gares_peut_creer_deux_voies() {
        ReseauFerroviaire reseau = new ReseauFerroviaire();
        Gare a = new Gare("Gare A", 1);
        Gare b = new Gare("Gare B", 1);
        reseau.ajouterGare(a);
        reseau.ajouterGare(b);

        CheminDeFer chemin = reseau.relier(a, b, 20, 2);

        assertEquals(2, chemin.getVoies().size());
        assertEquals(160, chemin.getVoies().get(0).getVitesseMax());
    }

    @Test
    void une_gare_non_enregistree_ne_peut_pas_etre_reliee() {
        ReseauFerroviaire reseau = new ReseauFerroviaire();
        Gare a = new Gare("Gare A", 1);
        Gare inconnue = new Gare("Gare inconnue", 1);
        reseau.ajouterGare(a);

        assertThrows(IllegalArgumentException.class, () -> reseau.relier(a, inconnue, 10, 1));
    }

    @Test
    void les_collections_exposees_sont_non_modifiables() {
        ReseauFerroviaire reseau = new ReseauFerroviaire();
        reseau.ajouterGare(new Gare("Gare A", 1));

        assertThrows(UnsupportedOperationException.class,
                () -> reseau.getGares().clear());
        assertTrue(reseau.rechercherGare("gare a").isPresent());
    }
}

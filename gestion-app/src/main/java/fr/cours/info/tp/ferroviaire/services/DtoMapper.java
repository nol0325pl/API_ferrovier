package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.ArretDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.GareDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.ReservationDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrajetDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.WagonDAO;
import org.openapitools.model.Arret;
import org.openapitools.model.Gare;
import org.openapitools.model.Reservation;
import org.openapitools.model.Train;
import org.openapitools.model.Trajet;
import org.openapitools.model.Wagon;

import java.util.List;

/**
 * Conversions entre les modèles exposés par l'API et les entités JPA.
 */
public final class DtoMapper {

    private DtoMapper() {
    }

    /**
     * Convertit une entité gare en modèle API.
     *
     * @param dao entité source
     * @return le modèle API
     */
    public static Gare versDto(GareDAO dao) {
        Gare dto = new Gare(dao.getNom(), dao.getNombreQuais());
        dto.setId(dao.getId());
        return dto;
    }

    /**
     * Convertit un modèle gare en entité JPA.
     *
     * @param dto modèle source
     * @return l'entité JPA
     */
    public static GareDAO versDao(Gare dto) {
        return new GareDAO(dto.getNom(), dto.getNombreQuais());
    }

    /**
     * Convertit une entité wagon en modèle API.
     *
     * @param dao entité source
     * @return le modèle API
     */
    public static Wagon versDto(WagonDAO dao) {
        return new Wagon(dao.getNumero(), dao.getPlacesFenetre(), dao.getPlacesCouloir());
    }

    /**
     * Convertit un modèle wagon en entité JPA.
     *
     * @param dto modèle source
     * @return l'entité JPA
     */
    public static WagonDAO versDao(Wagon dto) {
        return new WagonDAO(dto.getNumero(), dto.getPlacesFenetre(), dto.getPlacesCouloir());
    }

    /**
     * Convertit une entité train et ses wagons en modèle API.
     *
     * @param dao entité source
     * @return le modèle API
     */
    public static Train versDto(TrainDAO dao) {
        Train dto = new Train(dao.getMatricule(), dao.getType(), dao.getVitesseMax());
        dao.getWagons().forEach(wagon -> dto.addWagonsItem(versDto(wagon)));
        return dto;
    }

    /**
     * Convertit un modèle train et ses wagons en entité JPA.
     *
     * @param dto modèle source
     * @return l'entité JPA
     */
    public static TrainDAO versDao(Train dto) {
        TrainDAO dao = new TrainDAO(dto.getMatricule(), dto.getType(), dto.getVitesseMax());
        if (dto.getWagons() != null) {
            dto.getWagons().forEach(wagon -> dao.ajouterWagon(versDao(wagon)));
        }
        return dao;
    }

    /**
     * Convertit une entité arrêt en modèle API.
     *
     * @param dao entité source
     * @return le modèle API
     */
    public static Arret versDto(ArretDAO dao) {
        return new Arret(dao.getGare(), dao.getQuai(), dao.getDateHeure());
    }

    /**
     * Convertit un modèle arrêt en entité JPA.
     *
     * @param dto modèle source
     * @return l'entité JPA
     */
    public static ArretDAO versDao(Arret dto) {
        return new ArretDAO(dto.getGare(), dto.getQuai(), dto.getDateHeure());
    }

    /**
     * Convertit une entité trajet et ses arrêts en modèle API.
     *
     * @param dao entité source
     * @return le modèle API
     */
    public static Trajet versDto(TrajetDAO dao) {
        List<Arret> arrets = dao.getArrets().stream().map(DtoMapper::versDto).toList();
        Trajet dto = new Trajet(dao.getTrainMatricule(), arrets);
        dto.setId(dao.getId());
        dto.setDureeMinutes(dao.getDureeMinutes());
        dto.setDistanceKm(dao.getDistanceKm());
        return dto;
    }

    /**
     * Convertit un modèle trajet et ses arrêts en entité JPA.
     *
     * @param dto modèle source
     * @return l'entité JPA
     */
    public static TrajetDAO versDao(Trajet dto) {
        int duree = dto.getDureeMinutes() == null ? 0 : dto.getDureeMinutes();
        double distance = dto.getDistanceKm() == null ? 0 : dto.getDistanceKm();
        TrajetDAO dao = new TrajetDAO(dto.getTrainMatricule(), duree, distance);
        if (dto.getArrets() != null) {
            dto.getArrets().forEach(arret -> dao.ajouterArret(versDao(arret)));
        }
        return dao;
    }

    /**
     * Convertit une entité réservation en modèle API.
     *
     * @param dao entité source
     * @return le modèle API
     */
    public static Reservation versDto(ReservationDAO dao) {
        Reservation dto = new Reservation(dao.getUsager(), dao.getTrajetId(),
                dao.getGareDepart(), dao.getGareArrivee(), dao.getDateHeure());
        dto.setId(dao.getId());
        dto.setPlacesFenetre(dao.getPlacesFenetre());
        dto.setPlacesCouloir(dao.getPlacesCouloir());
        return dto;
    }

    /**
     * Convertit un modèle réservation en entité JPA.
     *
     * @param dto modèle source
     * @return l'entité JPA
     */
    public static ReservationDAO versDao(Reservation dto) {
        int fenetre = dto.getPlacesFenetre() == null ? 0 : dto.getPlacesFenetre();
        int couloir = dto.getPlacesCouloir() == null ? 0 : dto.getPlacesCouloir();
        return new ReservationDAO(dto.getUsager(), dto.getTrajetId(), dto.getGareDepart(),
                dto.getGareArrivee(), dto.getDateHeure(), fenetre, couloir);
    }
}

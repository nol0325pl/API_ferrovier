package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.GareDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.GareRepository;
import org.openapitools.model.Gare;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import java.util.stream.StreamSupport;

/**
 * Service de gestion des gares.
 */
@Service
public class GareService {

    private final GareRepository repository;

    /**
     * Construit le service.
     *
     * @param repository repository des gares
     */
    @Autowired
    public GareService(GareRepository repository) {
        this.repository = repository;
    }

    /**
     * Crée une gare.
     *
     * @param gare données de la gare
     * @return la gare créée
     * @throws ResponseStatusException si les données sont invalides ou si le nom existe
     */
    @Transactional
    public Gare creer(Gare gare) {
        valider(gare);
        if (repository.findByNomIgnoreCase(gare.getNom()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette gare existe déjà");
        }
        GareDAO saved = repository.save(DtoMapper.versDao(gare));
        return DtoMapper.versDto(saved);
    }

    /**
     * Liste les gares.
     *
     * @return les gares
     */
    @Transactional(readOnly = true)
    public List<Gare> lister() {
        return StreamSupport.stream(repository.findAll().spliterator(), false)
                .map(DtoMapper::versDto)
                .toList();
    }

    /**
     * Recherche une gare par son nom.
     *
     * @param nom nom de la gare
     * @return la gare
     * @throws ResponseStatusException si la gare est introuvable
     */
    @Transactional(readOnly = true)
    public Gare rechercher(String nom) {
        return repository.findByNomIgnoreCase(nom)
                .map(DtoMapper::versDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gare introuvable"));
    }

    /**
     * Recherche une gare par son identifiant.
     *
     * @param id identifiant de la gare
     * @return la gare
     * @throws ResponseStatusException si la gare est introuvable
     */
    @Transactional(readOnly = true)
    public Gare trouver(Long id) {
        return repository.findById(id)
                .map(DtoMapper::versDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gare introuvable"));
    }

    /**
     * Modifie le nom et le nombre de quais d'une gare existante.
     *
     * @param id   identifiant de la gare
     * @param gare nouvelles données
     * @return la gare modifiée
     * @throws ResponseStatusException si la gare est introuvable, si les
     *                                  données sont invalides ou si le nouveau
     *                                  nom appartient à une autre gare
     */
    @Transactional
    public Gare modifier(Long id, Gare gare) {
        GareDAO dao = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gare introuvable"));
        valider(gare);
        repository.findByNomIgnoreCase(gare.getNom())
                .filter(autre -> !Objects.equals(autre.getId(), id))
                .ifPresent(autre -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette gare existe déjà");
                });
        dao.setNom(gare.getNom());
        dao.setNombreQuais(gare.getNombreQuais());
        return DtoMapper.versDto(repository.save(dao));
    }

    /**
     * Supprime une gare.
     *
     * @param id identifiant de la gare
     * @throws ResponseStatusException si la gare est introuvable
     */
    @Transactional
    public void supprimer(Long id) {
        GareDAO dao = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gare introuvable"));
        repository.delete(dao);
    }

    private void valider(Gare gare) {
        if (gare == null || gare.getNom() == null || gare.getNom().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nom de la gare est obligatoire");
        }
        if (gare.getNombreQuais() == null || gare.getNombreQuais() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Une gare doit avoir au moins un quai");
        }
    }
}

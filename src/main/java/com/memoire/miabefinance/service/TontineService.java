package com.memoire.miabefinance.service;

import com.memoire.miabefinance.service.dto.TontineDTO;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.memoire.miabefinance.domain.Tontine}.
 */
public interface TontineService {
    /**
     * Save a tontine.
     *
     * @param tontineDTO the entity to save.
     * @return the persisted entity.
     */
    TontineDTO save(TontineDTO tontineDTO);

    /**
     * Updates a tontine.
     *
     * @param tontineDTO the entity to update.
     * @return the persisted entity.
     */
    TontineDTO update(TontineDTO tontineDTO);

    /**
     * Partially updates a tontine.
     *
     * @param tontineDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<TontineDTO> partialUpdate(TontineDTO tontineDTO);

    /**
     * Get all the tontines with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<TontineDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Get the "id" tontine.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<TontineDTO> findOne(Long id);

    /**
     * Delete the "id" tontine.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    /**
     * Search for the tontine corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<TontineDTO> search(String query, Pageable pageable);

    /**
     * Get all tontines with pending deletion requests.
     *
     * @return the list of tontines with pending deletion requests.
     */
    List<TontineDTO> findDemandesSuppressionEnAttente();

    /**
     * Get the history of all deletion requests.
     *
     * @return the list of all tontines with deletion requests.
     */
    List<TontineDTO> findHistoriqueSuppressionDemandes();

    /**
     * Get all tontines with approved deletion requests pending agent validation.
     *
     * @return the list of tontines with approved deletions.
     */
    List<TontineDTO> findSuppressionsApprouveesEnAttente();
}

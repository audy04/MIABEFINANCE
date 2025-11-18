package com.memoire.miabefinance.service;

import com.memoire.miabefinance.service.dto.DemandeAdhesionDTO;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.memoire.miabefinance.domain.DemandeAdhesion}.
 */
public interface DemandeAdhesionService {
    /**
     * Save a demandeAdhesion.
     *
     * @param demandeAdhesionDTO the entity to save.
     * @return the persisted entity.
     */
    DemandeAdhesionDTO save(DemandeAdhesionDTO demandeAdhesionDTO);

    /**
     * Updates a demandeAdhesion.
     *
     * @param demandeAdhesionDTO the entity to update.
     * @return the persisted entity.
     */
    DemandeAdhesionDTO update(DemandeAdhesionDTO demandeAdhesionDTO);

    /**
     * Partially updates a demandeAdhesion.
     *
     * @param demandeAdhesionDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<DemandeAdhesionDTO> partialUpdate(DemandeAdhesionDTO demandeAdhesionDTO);

    /**
     * Get all the demandeAdhesions with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<DemandeAdhesionDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Get the "id" demandeAdhesion.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<DemandeAdhesionDTO> findOne(Long id);

    /**
     * Delete the "id" demandeAdhesion.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    /**
     * Search for the demandeAdhesion corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<DemandeAdhesionDTO> search(String query, Pageable pageable);
}

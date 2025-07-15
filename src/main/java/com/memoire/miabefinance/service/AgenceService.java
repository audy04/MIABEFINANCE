package com.memoire.miabefinance.service;

import com.memoire.miabefinance.service.dto.AgenceDTO;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.memoire.miabefinance.domain.Agence}.
 */
public interface AgenceService {
    /**
     * Save a agence.
     *
     * @param agenceDTO the entity to save.
     * @return the persisted entity.
     */
    AgenceDTO save(AgenceDTO agenceDTO);

    /**
     * Updates a agence.
     *
     * @param agenceDTO the entity to update.
     * @return the persisted entity.
     */
    AgenceDTO update(AgenceDTO agenceDTO);

    /**
     * Partially updates a agence.
     *
     * @param agenceDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<AgenceDTO> partialUpdate(AgenceDTO agenceDTO);

    /**
     * Get all the agences with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<AgenceDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Get the "id" agence.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<AgenceDTO> findOne(Long id);

    /**
     * Delete the "id" agence.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    /**
     * Search for the agence corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<AgenceDTO> search(String query, Pageable pageable);
}

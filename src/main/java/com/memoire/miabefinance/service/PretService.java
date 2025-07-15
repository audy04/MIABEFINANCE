package com.memoire.miabefinance.service;

import com.memoire.miabefinance.service.dto.PretDTO;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.memoire.miabefinance.domain.Pret}.
 */
public interface PretService {
    /**
     * Save a pret.
     *
     * @param pretDTO the entity to save.
     * @return the persisted entity.
     */
    PretDTO save(PretDTO pretDTO);

    /**
     * Updates a pret.
     *
     * @param pretDTO the entity to update.
     * @return the persisted entity.
     */
    PretDTO update(PretDTO pretDTO);

    /**
     * Partially updates a pret.
     *
     * @param pretDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<PretDTO> partialUpdate(PretDTO pretDTO);

    /**
     * Get all the prets with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<PretDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Get the "id" pret.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<PretDTO> findOne(Long id);

    /**
     * Delete the "id" pret.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    /**
     * Search for the pret corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<PretDTO> search(String query, Pageable pageable);
}

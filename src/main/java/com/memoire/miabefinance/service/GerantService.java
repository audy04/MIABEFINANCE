package com.memoire.miabefinance.service;

import com.memoire.miabefinance.service.dto.GerantDTO;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.memoire.miabefinance.domain.Gerant}.
 */
public interface GerantService {
    /**
     * Save a gerant.
     *
     * @param gerantDTO the entity to save.
     * @return the persisted entity.
     */
    GerantDTO save(GerantDTO gerantDTO);

    /**
     * Updates a gerant.
     *
     * @param gerantDTO the entity to update.
     * @return the persisted entity.
     */
    GerantDTO update(GerantDTO gerantDTO);

    /**
     * Partially updates a gerant.
     *
     * @param gerantDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<GerantDTO> partialUpdate(GerantDTO gerantDTO);

    /**
     * Get all the gerants with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<GerantDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Get the "id" gerant.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<GerantDTO> findOne(Long id);

    /**
     * Delete the "id" gerant.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    /**
     * Search for the gerant corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<GerantDTO> search(String query, Pageable pageable);
}

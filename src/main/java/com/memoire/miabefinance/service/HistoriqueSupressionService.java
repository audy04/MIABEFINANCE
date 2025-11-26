package com.memoire.miabefinance.service;

import com.memoire.miabefinance.service.dto.HistoriqueSupressionDTO;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.memoire.miabefinance.domain.HistoriqueSupression}.
 */
public interface HistoriqueSupressionService {
    /**
     * Save a historiqueSupression.
     *
     * @param historiqueSupressionDTO the entity to save.
     * @return the persisted entity.
     */
    HistoriqueSupressionDTO save(HistoriqueSupressionDTO historiqueSupressionDTO);

    /**
     * Updates a historiqueSupression.
     *
     * @param historiqueSupressionDTO the entity to update.
     * @return the persisted entity.
     */
    HistoriqueSupressionDTO update(HistoriqueSupressionDTO historiqueSupressionDTO);

    /**
     * Partially updates a historiqueSupression.
     *
     * @param historiqueSupressionDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<HistoriqueSupressionDTO> partialUpdate(HistoriqueSupressionDTO historiqueSupressionDTO);

    /**
     * Get all the historiqueSupressions.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<HistoriqueSupressionDTO> findAll(Pageable pageable);

    /**
     * Get all the historiqueSupressions with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<HistoriqueSupressionDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Get the "id" historiqueSupression.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<HistoriqueSupressionDTO> findOne(Long id);

    /**
     * Delete the "id" historiqueSupression.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    /**
     * Search for the historiqueSupression corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<HistoriqueSupressionDTO> search(String query, Pageable pageable);

    /**
     * Get all historiqueSupressions ordered by date.
     *
     * @return the list of entities.
     */
    List<HistoriqueSupressionDTO> findAllOrderByDate();

    /**
     * Get all historiqueSupressions for a specific agent.
     *
     * @param agentId the id of the agent.
     * @return the list of entities.
     */
    List<HistoriqueSupressionDTO> findByAgentId(Long agentId);
}

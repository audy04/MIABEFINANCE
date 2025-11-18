package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.*; // for static metamodels
import com.memoire.miabefinance.domain.DemandeAdhesion;
import com.memoire.miabefinance.repository.DemandeAdhesionRepository;
import com.memoire.miabefinance.repository.search.DemandeAdhesionSearchRepository;
import com.memoire.miabefinance.service.criteria.DemandeAdhesionCriteria;
import com.memoire.miabefinance.service.dto.DemandeAdhesionDTO;
import com.memoire.miabefinance.service.mapper.DemandeAdhesionMapper;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link DemandeAdhesion} entities in the database.
 * The main input is a {@link DemandeAdhesionCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link DemandeAdhesionDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class DemandeAdhesionQueryService extends QueryService<DemandeAdhesion> {

    private static final Logger LOG = LoggerFactory.getLogger(DemandeAdhesionQueryService.class);

    private final DemandeAdhesionRepository demandeAdhesionRepository;

    private final DemandeAdhesionMapper demandeAdhesionMapper;

    private final DemandeAdhesionSearchRepository demandeAdhesionSearchRepository;

    public DemandeAdhesionQueryService(
        DemandeAdhesionRepository demandeAdhesionRepository,
        DemandeAdhesionMapper demandeAdhesionMapper,
        DemandeAdhesionSearchRepository demandeAdhesionSearchRepository
    ) {
        this.demandeAdhesionRepository = demandeAdhesionRepository;
        this.demandeAdhesionMapper = demandeAdhesionMapper;
        this.demandeAdhesionSearchRepository = demandeAdhesionSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link DemandeAdhesionDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<DemandeAdhesionDTO> findByCriteria(DemandeAdhesionCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<DemandeAdhesion> specification = createSpecification(criteria);
        return demandeAdhesionRepository.findAll(specification, page).map(demandeAdhesionMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(DemandeAdhesionCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<DemandeAdhesion> specification = createSpecification(criteria);
        return demandeAdhesionRepository.count(specification);
    }

    /**
     * Function to convert {@link DemandeAdhesionCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<DemandeAdhesion> createSpecification(DemandeAdhesionCriteria criteria) {
        Specification<DemandeAdhesion> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), DemandeAdhesion_.id),
                buildRangeSpecification(criteria.getDateDemande(), DemandeAdhesion_.dateDemande),
                buildRangeSpecification(criteria.getDateTraitement(), DemandeAdhesion_.dateTraitement),
                buildSpecification(criteria.getStatut(), DemandeAdhesion_.statut),
                buildSpecification(criteria.getClientId(), root -> root.join(DemandeAdhesion_.client, JoinType.LEFT).get(Client_.id)),
                buildSpecification(criteria.getTontineId(), root -> root.join(DemandeAdhesion_.tontine, JoinType.LEFT).get(Tontine_.id)),
                buildSpecification(criteria.getAgentTraitantId(), root ->
                    root.join(DemandeAdhesion_.agentTraitant, JoinType.LEFT).get(Agent_.id)
                )
            );
        }
        return specification;
    }
}

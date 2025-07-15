package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.*; // for static metamodels
import com.memoire.miabefinance.domain.Agence;
import com.memoire.miabefinance.repository.AgenceRepository;
import com.memoire.miabefinance.repository.search.AgenceSearchRepository;
import com.memoire.miabefinance.service.criteria.AgenceCriteria;
import com.memoire.miabefinance.service.dto.AgenceDTO;
import com.memoire.miabefinance.service.mapper.AgenceMapper;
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
 * Service for executing complex queries for {@link Agence} entities in the database.
 * The main input is a {@link AgenceCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link AgenceDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class AgenceQueryService extends QueryService<Agence> {

    private static final Logger LOG = LoggerFactory.getLogger(AgenceQueryService.class);

    private final AgenceRepository agenceRepository;

    private final AgenceMapper agenceMapper;

    private final AgenceSearchRepository agenceSearchRepository;

    public AgenceQueryService(AgenceRepository agenceRepository, AgenceMapper agenceMapper, AgenceSearchRepository agenceSearchRepository) {
        this.agenceRepository = agenceRepository;
        this.agenceMapper = agenceMapper;
        this.agenceSearchRepository = agenceSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link AgenceDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<AgenceDTO> findByCriteria(AgenceCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Agence> specification = createSpecification(criteria);
        return agenceRepository.findAll(specification, page).map(agenceMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(AgenceCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Agence> specification = createSpecification(criteria);
        return agenceRepository.count(specification);
    }

    /**
     * Function to convert {@link AgenceCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Agence> createSpecification(AgenceCriteria criteria) {
        Specification<Agence> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Agence_.id),
                buildStringSpecification(criteria.getNom(), Agence_.nom),
                buildStringSpecification(criteria.getLocalisation(), Agence_.localisation),
                buildStringSpecification(criteria.getCodeAgence(), Agence_.codeAgence),
                buildStringSpecification(criteria.getContact(), Agence_.contact),
                buildStringSpecification(criteria.getVille(), Agence_.ville),
                buildSpecification(criteria.getAgentsId(), root -> root.join(Agence_.agents, JoinType.LEFT).get(Agent_.id)),
                buildSpecification(criteria.getGerantId(), root -> root.join(Agence_.gerant, JoinType.LEFT).get(Gerant_.id)),
                buildSpecification(criteria.getTontinesId(), root -> root.join(Agence_.tontines, JoinType.LEFT).get(Tontine_.id))
            );
        }
        return specification;
    }
}

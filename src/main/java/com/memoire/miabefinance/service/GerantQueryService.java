package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.*; // for static metamodels
import com.memoire.miabefinance.domain.Gerant;
import com.memoire.miabefinance.repository.GerantRepository;
import com.memoire.miabefinance.repository.search.GerantSearchRepository;
import com.memoire.miabefinance.service.criteria.GerantCriteria;
import com.memoire.miabefinance.service.dto.GerantDTO;
import com.memoire.miabefinance.service.mapper.GerantMapper;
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
 * Service for executing complex queries for {@link Gerant} entities in the database.
 * The main input is a {@link GerantCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link GerantDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class GerantQueryService extends QueryService<Gerant> {

    private static final Logger LOG = LoggerFactory.getLogger(GerantQueryService.class);

    private final GerantRepository gerantRepository;

    private final GerantMapper gerantMapper;

    private final GerantSearchRepository gerantSearchRepository;

    public GerantQueryService(GerantRepository gerantRepository, GerantMapper gerantMapper, GerantSearchRepository gerantSearchRepository) {
        this.gerantRepository = gerantRepository;
        this.gerantMapper = gerantMapper;
        this.gerantSearchRepository = gerantSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link GerantDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<GerantDTO> findByCriteria(GerantCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Gerant> specification = createSpecification(criteria);
        return gerantRepository.findAll(specification, page).map(gerantMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(GerantCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Gerant> specification = createSpecification(criteria);
        return gerantRepository.count(specification);
    }

    /**
     * Function to convert {@link GerantCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Gerant> createSpecification(GerantCriteria criteria) {
        Specification<Gerant> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Gerant_.id),
                buildStringSpecification(criteria.getNom(), Gerant_.nom),
                buildStringSpecification(criteria.getPrenoms(), Gerant_.prenoms),
                buildStringSpecification(criteria.getEmail(), Gerant_.email),
                buildStringSpecification(criteria.getTelephone(), Gerant_.telephone),
                buildSpecification(criteria.getUserId(), root -> root.join(Gerant_.user, JoinType.LEFT).get(User_.id)),
                buildSpecification(criteria.getAgenceId(), root -> root.join(Gerant_.agences, JoinType.LEFT).get(Agence_.id))
            );
        }
        return specification;
    }
}

package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.*; // for static metamodels
import com.memoire.miabefinance.domain.Pret;
import com.memoire.miabefinance.repository.PretRepository;
import com.memoire.miabefinance.repository.search.PretSearchRepository;
import com.memoire.miabefinance.service.criteria.PretCriteria;
import com.memoire.miabefinance.service.dto.PretDTO;
import com.memoire.miabefinance.service.mapper.PretMapper;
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
 * Service for executing complex queries for {@link Pret} entities in the database.
 * The main input is a {@link PretCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link PretDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class PretQueryService extends QueryService<Pret> {

    private static final Logger LOG = LoggerFactory.getLogger(PretQueryService.class);

    private final PretRepository pretRepository;

    private final PretMapper pretMapper;

    private final PretSearchRepository pretSearchRepository;

    public PretQueryService(PretRepository pretRepository, PretMapper pretMapper, PretSearchRepository pretSearchRepository) {
        this.pretRepository = pretRepository;
        this.pretMapper = pretMapper;
        this.pretSearchRepository = pretSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link PretDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<PretDTO> findByCriteria(PretCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Pret> specification = createSpecification(criteria);
        return pretRepository.findAll(specification, page).map(pretMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(PretCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Pret> specification = createSpecification(criteria);
        return pretRepository.count(specification);
    }

    /**
     * Function to convert {@link PretCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Pret> createSpecification(PretCriteria criteria) {
        Specification<Pret> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Pret_.id),
                buildRangeSpecification(criteria.getMontant(), Pret_.montant),
                buildRangeSpecification(criteria.getDatedemande(), Pret_.datedemande),
                buildRangeSpecification(criteria.getDateApproval(), Pret_.dateApproval),
                buildRangeSpecification(criteria.getTauxInteret(), Pret_.tauxInteret),
                buildRangeSpecification(criteria.getDuree(), Pret_.duree),
                buildStringSpecification(criteria.getRaison(), Pret_.raison),
                buildStringSpecification(criteria.getGaranties(), Pret_.garanties),
                buildSpecification(criteria.getStatut(), Pret_.statut),
                buildStringSpecification(criteria.getReference(), Pret_.reference),
                buildSpecification(criteria.getClientId(), root -> root.join(Pret_.client, JoinType.LEFT).get(Client_.id)),
                buildSpecification(criteria.getAgentId(), root -> root.join(Pret_.agent, JoinType.LEFT).get(Agent_.id)),
                buildSpecification(criteria.getTransactionsId(), root -> root.join(Pret_.transactions, JoinType.LEFT).get(Transaction_.id))
            );
        }
        return specification;
    }
}

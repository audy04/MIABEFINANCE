package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.*; // for static metamodels
import com.memoire.miabefinance.domain.Client;
import com.memoire.miabefinance.repository.ClientRepository;
import com.memoire.miabefinance.repository.search.ClientSearchRepository;
import com.memoire.miabefinance.service.criteria.ClientCriteria;
import com.memoire.miabefinance.service.dto.ClientDTO;
import com.memoire.miabefinance.service.mapper.ClientMapper;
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
 * Service for executing complex queries for {@link Client} entities in the database.
 * The main input is a {@link ClientCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link ClientDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ClientQueryService extends QueryService<Client> {

    private static final Logger LOG = LoggerFactory.getLogger(ClientQueryService.class);

    private final ClientRepository clientRepository;

    private final ClientMapper clientMapper;

    private final ClientSearchRepository clientSearchRepository;

    public ClientQueryService(ClientRepository clientRepository, ClientMapper clientMapper, ClientSearchRepository clientSearchRepository) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
        this.clientSearchRepository = clientSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link ClientDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<ClientDTO> findByCriteria(ClientCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Client> specification = createSpecification(criteria);
        return clientRepository.fetchBagRelationships(clientRepository.findAll(specification, page)).map(clientMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ClientCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Client> specification = createSpecification(criteria);
        return clientRepository.count(specification);
    }

    /**
     * Function to convert {@link ClientCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Client> createSpecification(ClientCriteria criteria) {
        Specification<Client> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Client_.id),
                buildStringSpecification(criteria.getNom(), Client_.nom),
                buildStringSpecification(criteria.getPrenoms(), Client_.prenoms),
                buildStringSpecification(criteria.getTelephone(), Client_.telephone),
                buildStringSpecification(criteria.getEmail(), Client_.email),
                buildRangeSpecification(criteria.getSolde(), Client_.solde),
                buildStringSpecification(criteria.getAdresse(), Client_.adresse),
                buildSpecification(criteria.getUserId(), root -> root.join(Client_.user, JoinType.LEFT).get(User_.id)),
                buildSpecification(criteria.getTontinesId(), root -> root.join(Client_.tontines, JoinType.LEFT).get(Tontine_.id)),
                buildSpecification(criteria.getPretsId(), root -> root.join(Client_.prets, JoinType.LEFT).get(Pret_.id)),
                buildSpecification(criteria.getTransactionsId(), root -> root.join(Client_.transactions, JoinType.LEFT).get(Transaction_.id)
                ),
                buildSpecification(criteria.getAgentId(), root -> root.join(Client_.agent, JoinType.LEFT).get(Agent_.id))
            );
        }
        return specification;
    }
}

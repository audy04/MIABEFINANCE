package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.*; // for static metamodels
import com.memoire.miabefinance.domain.Transaction;
import com.memoire.miabefinance.repository.TransactionRepository;
import com.memoire.miabefinance.repository.search.TransactionSearchRepository;
import com.memoire.miabefinance.service.criteria.TransactionCriteria;
import com.memoire.miabefinance.service.dto.TransactionDTO;
import com.memoire.miabefinance.service.mapper.TransactionMapper;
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
 * Service for executing complex queries for {@link Transaction} entities in the database.
 * The main input is a {@link TransactionCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link TransactionDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class TransactionQueryService extends QueryService<Transaction> {

    private static final Logger LOG = LoggerFactory.getLogger(TransactionQueryService.class);

    private final TransactionRepository transactionRepository;

    private final TransactionMapper transactionMapper;

    private final TransactionSearchRepository transactionSearchRepository;

    public TransactionQueryService(
        TransactionRepository transactionRepository,
        TransactionMapper transactionMapper,
        TransactionSearchRepository transactionSearchRepository
    ) {
        this.transactionRepository = transactionRepository;
        this.transactionMapper = transactionMapper;
        this.transactionSearchRepository = transactionSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link TransactionDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<TransactionDTO> findByCriteria(TransactionCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Transaction> specification = createSpecification(criteria);
        return transactionRepository.findAll(specification, page).map(transactionMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(TransactionCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Transaction> specification = createSpecification(criteria);
        return transactionRepository.count(specification);
    }

    /**
     * Function to convert {@link TransactionCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Transaction> createSpecification(TransactionCriteria criteria) {
        Specification<Transaction> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Transaction_.id),
                buildStringSpecification(criteria.getMontant(), Transaction_.montant),
                buildRangeSpecification(criteria.getDateTransaction(), Transaction_.dateTransaction),
                buildSpecification(criteria.getTypeTransaction(), Transaction_.typeTransaction),
                buildSpecification(criteria.getStatut(), Transaction_.statut),
                buildRangeSpecification(criteria.getFrais(), Transaction_.frais),
                buildStringSpecification(criteria.getReference(), Transaction_.reference),
                buildSpecification(criteria.getModePaiement(), Transaction_.modePaiement),
                buildSpecification(criteria.getClientId(), root -> root.join(Transaction_.client, JoinType.LEFT).get(Client_.id)),
                buildSpecification(criteria.getTontineId(), root -> root.join(Transaction_.tontine, JoinType.LEFT).get(Tontine_.id)),
                buildSpecification(criteria.getPretId(), root -> root.join(Transaction_.pret, JoinType.LEFT).get(Pret_.id))
            );
        }
        return specification;
    }
}

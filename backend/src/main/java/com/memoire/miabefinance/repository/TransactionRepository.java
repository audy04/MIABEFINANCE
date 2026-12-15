package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.Transaction;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Transaction entity.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {
    default Optional<Transaction> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Transaction> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Transaction> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select transaction from Transaction transaction left join fetch transaction.client left join fetch transaction.tontine left join fetch transaction.pret",
        countQuery = "select count(transaction) from Transaction transaction"
    )
    Page<Transaction> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select transaction from Transaction transaction left join fetch transaction.client left join fetch transaction.tontine left join fetch transaction.pret"
    )
    List<Transaction> findAllWithToOneRelationships();

    @Query(
        "select transaction from Transaction transaction left join fetch transaction.client left join fetch transaction.tontine left join fetch transaction.pret where transaction.id =:id"
    )
    Optional<Transaction> findOneWithToOneRelationships(@Param("id") Long id);

    @Modifying
    @Query("delete from Transaction t where t.tontine.id = :tontineId")
    void deleteByTontineId(@Param("tontineId") Long tontineId);
    Page<Transaction> findByClientId(Long clientId, Pageable pageable);

    /** Recherche simple (insensible à la casse) ; q doit déjà contenir les jokers, ex. "%dupont%". */
    @Query(value = "select e from Transaction e left join e.client c where (lower(e.montant) like :q or lower(c.nom) like :q or lower(c.prenoms) like :q)", countQuery = "select count(e) from Transaction e left join e.client c where (lower(e.montant) like :q or lower(c.nom) like :q or lower(c.prenoms) like :q)")
    Page<Transaction> search(@Param("q") String q, Pageable pageable);

    @Query(value = "select e from Transaction e left join e.client c where c.id = :clientId and (lower(e.montant) like :q or lower(c.nom) like :q or lower(c.prenoms) like :q)", countQuery = "select count(e) from Transaction e left join e.client c where c.id = :clientId and (lower(e.montant) like :q or lower(c.nom) like :q or lower(c.prenoms) like :q)")
    Page<Transaction> searchForClient(@Param("q") String q, @Param("clientId") Long clientId, Pageable pageable);
}

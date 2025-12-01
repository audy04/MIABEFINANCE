package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.Paiement;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Paiement entity.
 */
@SuppressWarnings("unused")
@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    List<Paiement> findByClientId(Long clientId);

    List<Paiement> findByTontineId(Long tontineId);

    List<Paiement> findByClientIdOrderByDateCreationDesc(Long clientId);

    Paiement findByTransactionIdFedapay(String transactionId);

    Paiement findByReferenceExterne(String referenceExterne);

    @Query("select p from Paiement p where p.client.agent.id = :agentId order by p.dateCreation desc")
    List<Paiement> findByClientAgentIdOrderByDateCreationDesc(@org.springframework.data.repository.query.Param("agentId") Long agentId);
}

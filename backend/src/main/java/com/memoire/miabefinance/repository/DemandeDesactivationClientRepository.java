package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.DemandeDesactivationClient;
import com.memoire.miabefinance.domain.enumeration.StatutDemande;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the DemandeDesactivationClient entity.
 */
@Repository
public interface DemandeDesactivationClientRepository
    extends JpaRepository<DemandeDesactivationClient, Long>, JpaSpecificationExecutor<DemandeDesactivationClient> {
    default Optional<DemandeDesactivationClient> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<DemandeDesactivationClient> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<DemandeDesactivationClient> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select demandeDesactivation from DemandeDesactivationClient demandeDesactivation left join fetch demandeDesactivation.client left join fetch demandeDesactivation.agentDemandeur left join fetch demandeDesactivation.gerantTraitant",
        countQuery = "select count(demandeDesactivation) from DemandeDesactivationClient demandeDesactivation"
    )
    Page<DemandeDesactivationClient> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select demandeDesactivation from DemandeDesactivationClient demandeDesactivation left join fetch demandeDesactivation.client left join fetch demandeDesactivation.agentDemandeur left join fetch demandeDesactivation.gerantTraitant"
    )
    List<DemandeDesactivationClient> findAllWithToOneRelationships();

    @Query(
        "select demandeDesactivation from DemandeDesactivationClient demandeDesactivation left join fetch demandeDesactivation.client left join fetch demandeDesactivation.agentDemandeur left join fetch demandeDesactivation.gerantTraitant where demandeDesactivation.id =:id"
    )
    Optional<DemandeDesactivationClient> findOneWithToOneRelationships(@Param("id") Long id);

    List<DemandeDesactivationClient> findByAgentDemandeurId(Long agentId);

    List<DemandeDesactivationClient> findByStatut(StatutDemande statut);

    List<DemandeDesactivationClient> findByClientIdAndStatut(Long clientId, StatutDemande statut);
}

package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.DemandeModificationTontine;
import com.memoire.miabefinance.domain.enumeration.StatutDemande;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the DemandeModificationTontine entity.
 */
@Repository
public interface DemandeModificationTontineRepository
    extends JpaRepository<DemandeModificationTontine, Long>, JpaSpecificationExecutor<DemandeModificationTontine> {
    default Optional<DemandeModificationTontine> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<DemandeModificationTontine> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<DemandeModificationTontine> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select demandeModification from DemandeModificationTontine demandeModification left join fetch demandeModification.tontine left join fetch demandeModification.agentDemandeur left join fetch demandeModification.gerantTraitant",
        countQuery = "select count(demandeModification) from DemandeModificationTontine demandeModification"
    )
    Page<DemandeModificationTontine> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select demandeModification from DemandeModificationTontine demandeModification left join fetch demandeModification.tontine left join fetch demandeModification.agentDemandeur left join fetch demandeModification.gerantTraitant"
    )
    List<DemandeModificationTontine> findAllWithToOneRelationships();

    @Query(
        "select demandeModification from DemandeModificationTontine demandeModification left join fetch demandeModification.tontine left join fetch demandeModification.agentDemandeur left join fetch demandeModification.gerantTraitant where demandeModification.id =:id"
    )
    Optional<DemandeModificationTontine> findOneWithToOneRelationships(@Param("id") Long id);

    List<DemandeModificationTontine> findByAgentDemandeurId(Long agentId);

    List<DemandeModificationTontine> findByStatut(StatutDemande statut);

    List<DemandeModificationTontine> findByTontineIdAndStatut(Long tontineId, StatutDemande statut);

    @Modifying
    @Query("delete from DemandeModificationTontine dmt where dmt.tontine.id = :tontineId")
    void deleteByTontineId(@Param("tontineId") Long tontineId);
}

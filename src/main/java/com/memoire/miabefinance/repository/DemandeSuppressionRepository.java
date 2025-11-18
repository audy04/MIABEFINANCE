package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.DemandeSuppression;
import com.memoire.miabefinance.domain.enumeration.StatutDemandeSuppression;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the DemandeSuppression entity.
 */
@Repository
public interface DemandeSuppressionRepository
    extends JpaRepository<DemandeSuppression, Long>, JpaSpecificationExecutor<DemandeSuppression> {
    default Optional<DemandeSuppression> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<DemandeSuppression> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<DemandeSuppression> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select demandeSuppression from DemandeSuppression demandeSuppression left join fetch demandeSuppression.tontine left join fetch demandeSuppression.agentDemandeur left join fetch demandeSuppression.gerantTraitant",
        countQuery = "select count(demandeSuppression) from DemandeSuppression demandeSuppression"
    )
    Page<DemandeSuppression> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select demandeSuppression from DemandeSuppression demandeSuppression left join fetch demandeSuppression.tontine left join fetch demandeSuppression.agentDemandeur left join fetch demandeSuppression.gerantTraitant"
    )
    List<DemandeSuppression> findAllWithToOneRelationships();

    @Query(
        "select demandeSuppression from DemandeSuppression demandeSuppression left join fetch demandeSuppression.tontine left join fetch demandeSuppression.agentDemandeur left join fetch demandeSuppression.gerantTraitant where demandeSuppression.id =:id"
    )
    Optional<DemandeSuppression> findOneWithToOneRelationships(@Param("id") Long id);

    List<DemandeSuppression> findByStatut(StatutDemandeSuppression statut);

    List<DemandeSuppression> findByAgentDemandeurId(Long agentId);

    List<DemandeSuppression> findByGerantTraitantId(Long gerantId);

    List<DemandeSuppression> findByTontineId(Long tontineId);
}

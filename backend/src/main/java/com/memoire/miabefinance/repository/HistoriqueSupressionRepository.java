package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.HistoriqueSupression;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the HistoriqueSupression entity.
 */
@Repository
public interface HistoriqueSupressionRepository
    extends JpaRepository<HistoriqueSupression, Long>, JpaSpecificationExecutor<HistoriqueSupression> {
    default Optional<HistoriqueSupression> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<HistoriqueSupression> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<HistoriqueSupression> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select historiqueSupression from HistoriqueSupression historiqueSupression " +
        "left join fetch historiqueSupression.agentDemandeur " +
        "left join fetch historiqueSupression.gerantValidateur",
        countQuery = "select count(historiqueSupression) from HistoriqueSupression historiqueSupression"
    )
    Page<HistoriqueSupression> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select historiqueSupression from HistoriqueSupression historiqueSupression " +
        "left join fetch historiqueSupression.agentDemandeur " +
        "left join fetch historiqueSupression.gerantValidateur"
    )
    List<HistoriqueSupression> findAllWithToOneRelationships();

    @Query(
        "select historiqueSupression from HistoriqueSupression historiqueSupression " +
        "left join fetch historiqueSupression.agentDemandeur " +
        "left join fetch historiqueSupression.gerantValidateur " +
        "where historiqueSupression.id =:id"
    )
    Optional<HistoriqueSupression> findOneWithToOneRelationships(@Param("id") Long id);

    @Query(
        "select hs from HistoriqueSupression hs " +
        "left join fetch hs.agentDemandeur " +
        "left join fetch hs.gerantValidateur " +
        "order by hs.dateSuppression desc"
    )
    List<HistoriqueSupression> findAllOrderByDateSuppressionDesc();

    @Query(
        "select hs from HistoriqueSupression hs " +
        "left join fetch hs.agentDemandeur ad " +
        "left join fetch hs.gerantValidateur " +
        "where ad.id = :agentId " +
        "order by hs.dateSuppression desc"
    )
    List<HistoriqueSupression> findByAgentDemandeurIdOrderByDateSuppressionDesc(@Param("agentId") Long agentId);

    List<HistoriqueSupression> findByTypeEntite(String typeEntite);
}

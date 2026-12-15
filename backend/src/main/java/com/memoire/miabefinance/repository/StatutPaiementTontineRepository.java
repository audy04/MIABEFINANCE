package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.StatutPaiementTontine;
import com.memoire.miabefinance.domain.enumeration.StatutPaiement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the StatutPaiementTontine entity.
 */
@Repository
public interface StatutPaiementTontineRepository
    extends JpaRepository<StatutPaiementTontine, Long>, JpaSpecificationExecutor<StatutPaiementTontine> {
    default Optional<StatutPaiementTontine> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<StatutPaiementTontine> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<StatutPaiementTontine> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select statutPaiementTontine from StatutPaiementTontine statutPaiementTontine left join fetch statutPaiementTontine.client left join fetch statutPaiementTontine.tontine",
        countQuery = "select count(statutPaiementTontine) from StatutPaiementTontine statutPaiementTontine"
    )
    Page<StatutPaiementTontine> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select statutPaiementTontine from StatutPaiementTontine statutPaiementTontine left join fetch statutPaiementTontine.client left join fetch statutPaiementTontine.tontine"
    )
    List<StatutPaiementTontine> findAllWithToOneRelationships();

    @Query(
        "select statutPaiementTontine from StatutPaiementTontine statutPaiementTontine left join fetch statutPaiementTontine.client left join fetch statutPaiementTontine.tontine where statutPaiementTontine.id =:id"
    )
    Optional<StatutPaiementTontine> findOneWithToOneRelationships(@Param("id") Long id);

    List<StatutPaiementTontine> findByTontineIdAndPeriode(Long tontineId, LocalDate periode);

    List<StatutPaiementTontine> findByTontineIdAndStatut(Long tontineId, StatutPaiement statut);

    List<StatutPaiementTontine> findByClientIdAndTontineId(Long clientId, Long tontineId);

    @Modifying
    @Query("delete from StatutPaiementTontine spt where spt.tontine.id = :tontineId")
    void deleteByTontineId(@Param("tontineId") Long tontineId);
}

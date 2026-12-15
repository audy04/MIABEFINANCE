package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.Rapport;
import com.memoire.miabefinance.domain.enumeration.TypeRapport;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Rapport entity.
 */
@Repository
public interface RapportRepository extends JpaRepository<Rapport, Long>, JpaSpecificationExecutor<Rapport> {
    default Optional<Rapport> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Rapport> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Rapport> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select rapport from Rapport rapport left join fetch rapport.gerant left join fetch rapport.agent",
        countQuery = "select count(rapport) from Rapport rapport"
    )
    Page<Rapport> findAllWithToOneRelationships(Pageable pageable);

    @Query("select rapport from Rapport rapport left join fetch rapport.gerant left join fetch rapport.agent")
    List<Rapport> findAllWithToOneRelationships();

    @Query("select rapport from Rapport rapport left join fetch rapport.gerant left join fetch rapport.agent where rapport.id =:id")
    Optional<Rapport> findOneWithToOneRelationships(@Param("id") Long id);

    List<Rapport> findByGerantIdOrderByDateGenerationDesc(Long gerantId);

    List<Rapport> findByAgentIdOrderByDateGenerationDesc(Long agentId);

    List<Rapport> findByTypeAndDatePeriodeFinAfterOrderByDateGenerationDesc(TypeRapport type, LocalDate dateDebut);

    List<Rapport> findByGenereAutomatiquement(Boolean genereAutomatiquement);
}

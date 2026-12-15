package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.Pret;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Pret entity.
 */
@Repository
public interface PretRepository extends JpaRepository<Pret, Long>, JpaSpecificationExecutor<Pret> {
    default Optional<Pret> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Pret> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Pret> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select pret from Pret pret left join fetch pret.client left join fetch pret.agent",
        countQuery = "select count(pret) from Pret pret"
    )
    Page<Pret> findAllWithToOneRelationships(Pageable pageable);

    @Query("select pret from Pret pret left join fetch pret.client left join fetch pret.agent")
    List<Pret> findAllWithToOneRelationships();

    @Query("select pret from Pret pret left join fetch pret.client left join fetch pret.agent where pret.id =:id")
    Optional<Pret> findOneWithToOneRelationships(@Param("id") Long id);

    List<Pret> findByAgentIdAndStatut(Long agentId, com.memoire.miabefinance.domain.enumeration.StatutPret statut);

    @Query(
        "select p from Pret p " +
        "left join fetch p.client " +
        "left join fetch p.agent " +
        "where p.client.id = :clientId " +
        "order by p.datedemande desc"
    )
    List<Pret> findByClientId(@Param("clientId") Long clientId);

    long countByAgentIdAndDateApprovalBetween(Long agentId, java.time.LocalDate dateDebut, java.time.LocalDate dateFin);

    long countByStatut(com.memoire.miabefinance.domain.enumeration.StatutPret statut);

    /** Recherche simple (insensible à la casse) ; q doit déjà contenir les jokers, ex. "%dupont%". */
    @Query(value = "select e from Pret e left join e.client c where (lower(e.reference) like :q or lower(e.raison) like :q or lower(c.nom) like :q or lower(c.prenoms) like :q)", countQuery = "select count(e) from Pret e left join e.client c where (lower(e.reference) like :q or lower(e.raison) like :q or lower(c.nom) like :q or lower(c.prenoms) like :q)")
    Page<Pret> search(@Param("q") String q, Pageable pageable);
}

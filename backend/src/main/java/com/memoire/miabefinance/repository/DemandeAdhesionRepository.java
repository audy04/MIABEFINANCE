package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.DemandeAdhesion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the DemandeAdhesion entity.
 */
@Repository
public interface DemandeAdhesionRepository extends JpaRepository<DemandeAdhesion, Long>, JpaSpecificationExecutor<DemandeAdhesion> {
    default Optional<DemandeAdhesion> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<DemandeAdhesion> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<DemandeAdhesion> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select demandeAdhesion from DemandeAdhesion demandeAdhesion left join fetch demandeAdhesion.client left join fetch demandeAdhesion.tontine left join fetch demandeAdhesion.agentTraitant",
        countQuery = "select count(demandeAdhesion) from DemandeAdhesion demandeAdhesion"
    )
    Page<DemandeAdhesion> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select demandeAdhesion from DemandeAdhesion demandeAdhesion left join fetch demandeAdhesion.client left join fetch demandeAdhesion.tontine left join fetch demandeAdhesion.agentTraitant"
    )
    List<DemandeAdhesion> findAllWithToOneRelationships();

    @Query(
        "select demandeAdhesion from DemandeAdhesion demandeAdhesion left join fetch demandeAdhesion.client left join fetch demandeAdhesion.tontine left join fetch demandeAdhesion.agentTraitant where demandeAdhesion.id =:id"
    )
    Optional<DemandeAdhesion> findOneWithToOneRelationships(@Param("id") Long id);

    List<DemandeAdhesion> findByClientIdAndStatut(Long clientId, com.memoire.miabefinance.domain.enumeration.StatutDemande statut);

    @Query(
        "select da from DemandeAdhesion da " +
        "left join fetch da.client " +
        "left join fetch da.tontine " +
        "left join fetch da.agentTraitant " +
        "where da.client.id = :clientId " +
        "order by da.dateDemande desc"
    )
    List<DemandeAdhesion> findByClientId(@Param("clientId") Long clientId);

    List<DemandeAdhesion> findByAgentTraitantIdAndStatut(Long agentId, com.memoire.miabefinance.domain.enumeration.StatutDemande statut);

    @Query(
        "select da from DemandeAdhesion da " +
        "left join fetch da.client " +
        "left join fetch da.tontine t " +
        "left join fetch da.agentTraitant " +
        "where t.agence.id = :agenceId and da.statut = :statut"
    )
    List<DemandeAdhesion> findByTontineAgenceIdAndStatut(
        @Param("agenceId") Long agenceId,
        @Param("statut") com.memoire.miabefinance.domain.enumeration.StatutDemande statut
    );

    // Méthodes pour la gestion des demandes de suppression
    @Query(
        "select da from DemandeAdhesion da " +
        "left join fetch da.client " +
        "left join fetch da.tontine " +
        "left join fetch da.agentTraitant " +
        "left join fetch da.agentDemandeurSuppression " +
        "where da.demandeSuppressionEnvoyee = :demandeEnvoyee and da.suppressionApprouvee is null"
    )
    List<DemandeAdhesion> findByDemandeSuppressionEnvoyeeAndSuppressionApprouveeIsNull(@Param("demandeEnvoyee") Boolean demandeEnvoyee);

    @Query(
        "select da from DemandeAdhesion da " +
        "left join fetch da.client " +
        "left join fetch da.tontine " +
        "left join fetch da.agentTraitant " +
        "left join fetch da.agentDemandeurSuppression " +
        "where da.demandeSuppressionEnvoyee = :demandeEnvoyee"
    )
    List<DemandeAdhesion> findByDemandeSuppressionEnvoyee(@Param("demandeEnvoyee") Boolean demandeEnvoyee);

    @Modifying
    @Query("delete from DemandeAdhesion da where da.tontine.id = :tontineId")
    void deleteByTontineId(@Param("tontineId") Long tontineId);

    /** Recherche simple (insensible à la casse) ; q doit déjà contenir les jokers, ex. "%dupont%". */
    @Query(value = "select e from DemandeAdhesion e left join e.client c left join e.tontine t where (lower(c.nom) like :q or lower(c.prenoms) like :q or lower(t.nom) like :q or lower(t.codeTontine) like :q)", countQuery = "select count(e) from DemandeAdhesion e left join e.client c left join e.tontine t where (lower(c.nom) like :q or lower(c.prenoms) like :q or lower(t.nom) like :q or lower(t.codeTontine) like :q)")
    Page<DemandeAdhesion> search(@Param("q") String q, Pageable pageable);
}

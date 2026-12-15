package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.Tontine;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Tontine entity.
 *
 * When extending this class, extend TontineRepositoryWithBagRelationships too.
 * Les relations ManyToMany sont chargées en deux requêtes pour éviter le produit cartésien.
 */
@Repository
public interface TontineRepository
    extends TontineRepositoryWithBagRelationships, JpaRepository<Tontine, Long>, JpaSpecificationExecutor<Tontine> {
    default Optional<Tontine> findOneWithEagerRelationships(Long id) {
        return this.fetchBagRelationships(this.findOneWithToOneRelationships(id));
    }

    default List<Tontine> findAllWithEagerRelationships() {
        return this.fetchBagRelationships(this.findAllWithToOneRelationships());
    }

    default Page<Tontine> findAllWithEagerRelationships(Pageable pageable) {
        return this.fetchBagRelationships(this.findAllWithToOneRelationships(pageable));
    }

    @Query(
        value = "select tontine from Tontine tontine left join fetch tontine.agence",
        countQuery = "select count(tontine) from Tontine tontine"
    )
    Page<Tontine> findAllWithToOneRelationships(Pageable pageable);

    @Query("select tontine from Tontine tontine left join fetch tontine.agence")
    List<Tontine> findAllWithToOneRelationships();

    @Query("select tontine from Tontine tontine left join fetch tontine.agence where tontine.id =:id")
    Optional<Tontine> findOneWithToOneRelationships(@Param("id") Long id);

    List<Tontine> findByAgenceId(Long agenceId);

    long countByAgenceId(Long agenceId);

    /**
     * Récupère les tontines actives d'une agence (excluant celles en cours de suppression).
     * Une tontine est considérée comme active si :
     * - Elle n'a pas de demande de suppression en cours
     * - OU sa demande a été refusée
     * Exclut :
     * - Tontines avec demande en attente de traitement
     * - Tontines dont la suppression a été approuvée
     */
    @Query(
        "select t from Tontine t " +
        "where t.agence.id = :agenceId " +
        "and (t.demandeSuppressionEnvoyee is null or t.demandeSuppressionEnvoyee = false " +
        "or (t.demandeSuppressionEnvoyee = true and t.suppressionApprouvee = false))"
    )
    List<Tontine> findActiveByAgenceId(@Param("agenceId") Long agenceId);

    @Query(
        "select t from Tontine t left join fetch t.clients where t.statut in (com.memoire.miabefinance.domain.enumeration.StatutTontine.EN_ATTENTE, com.memoire.miabefinance.domain.enumeration.StatutTontine.ACTIVE) and SIZE(t.clients) < t.nombreMaxParticipants"
    )
    List<Tontine> findTontinesDisponibles();

    // Méthodes pour la gestion des demandes de suppression
    @Query(
        "select t from Tontine t " +
        "left join fetch t.agence " +
        "left join fetch t.clients " +
        "left join fetch t.agentDemandeurSuppression " +
        "where t.demandeSuppressionEnvoyee = :demandeEnvoyee and t.suppressionApprouvee is null"
    )
    List<Tontine> findByDemandeSuppressionEnvoyeeAndSuppressionApprouveeIsNull(@Param("demandeEnvoyee") Boolean demandeEnvoyee);

    @Query(
        "select t from Tontine t " +
        "left join fetch t.agence " +
        "left join fetch t.clients " +
        "left join fetch t.agentDemandeurSuppression " +
        "where t.demandeSuppressionEnvoyee = :demandeEnvoyee"
    )
    List<Tontine> findByDemandeSuppressionEnvoyee(@Param("demandeEnvoyee") Boolean demandeEnvoyee);

    @Query(
        "select t from Tontine t " +
        "left join fetch t.agence " +
        "left join fetch t.clients " +
        "left join fetch t.agentDemandeurSuppression " +
        "left join fetch t.gerantValidateur " +
        "where t.demandeSuppressionEnvoyee = :demandeEnvoyee and t.suppressionApprouvee = :suppressionApprouvee"
    )
    List<Tontine> findByDemandeSuppressionEnvoyeeAndSuppressionApprouvee(
        @Param("demandeEnvoyee") Boolean demandeEnvoyee,
        @Param("suppressionApprouvee") Boolean suppressionApprouvee
    );

    /** Recherche simple (insensible à la casse) ; q doit déjà contenir les jokers, ex. "%dupont%". */
    @Query(value = "select e from Tontine e where (lower(e.codeTontine) like :q or lower(e.nom) like :q or lower(e.description) like :q)", countQuery = "select count(e) from Tontine e where (lower(e.codeTontine) like :q or lower(e.nom) like :q or lower(e.description) like :q)")
    Page<Tontine> search(@Param("q") String q, Pageable pageable);
}

package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.Agence;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Agence entity.
 */
@Repository
public interface AgenceRepository extends JpaRepository<Agence, Long>, JpaSpecificationExecutor<Agence> {
    default Optional<Agence> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Agence> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Agence> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(value = "select agence from Agence agence left join fetch agence.gerant", countQuery = "select count(agence) from Agence agence")
    Page<Agence> findAllWithToOneRelationships(Pageable pageable);

    @Query("select agence from Agence agence left join fetch agence.gerant")
    List<Agence> findAllWithToOneRelationships();

    @Query("select agence from Agence agence left join fetch agence.gerant where agence.id =:id")
    Optional<Agence> findOneWithToOneRelationships(@Param("id") Long id);

    /** Recherche simple (insensible à la casse) ; q doit déjà contenir les jokers, ex. "%dupont%". */
    @Query(value = "select e from Agence e where (lower(e.nom) like :q or lower(e.localisation) like :q or lower(e.codeAgence) like :q or lower(e.contact) like :q or lower(e.ville) like :q)", countQuery = "select count(e) from Agence e where (lower(e.nom) like :q or lower(e.localisation) like :q or lower(e.codeAgence) like :q or lower(e.contact) like :q or lower(e.ville) like :q)")
    Page<Agence> search(@Param("q") String q, Pageable pageable);
}

package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.HistoriqueAgence;
import com.memoire.miabefinance.domain.enumeration.TypeModificationAgence;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the HistoriqueAgence entity.
 */
@Repository
public interface HistoriqueAgenceRepository extends JpaRepository<HistoriqueAgence, Long>, JpaSpecificationExecutor<HistoriqueAgence> {
    default Optional<HistoriqueAgence> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<HistoriqueAgence> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<HistoriqueAgence> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select historique from HistoriqueAgence historique left join fetch historique.agence left join fetch historique.utilisateur",
        countQuery = "select count(historique) from HistoriqueAgence historique"
    )
    Page<HistoriqueAgence> findAllWithToOneRelationships(Pageable pageable);

    @Query("select historique from HistoriqueAgence historique left join fetch historique.agence left join fetch historique.utilisateur")
    List<HistoriqueAgence> findAllWithToOneRelationships();

    @Query(
        "select historique from HistoriqueAgence historique left join fetch historique.agence left join fetch historique.utilisateur where historique.id =:id"
    )
    Optional<HistoriqueAgence> findOneWithToOneRelationships(@Param("id") Long id);

    List<HistoriqueAgence> findByAgenceIdOrderByDateModificationDesc(Long agenceId);

    List<HistoriqueAgence> findByTypeModification(TypeModificationAgence typeModification);
}

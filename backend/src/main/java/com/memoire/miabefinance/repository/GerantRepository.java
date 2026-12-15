package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.Gerant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Gerant entity.
 */
@Repository
public interface GerantRepository extends JpaRepository<Gerant, Long>, JpaSpecificationExecutor<Gerant> {
    default Optional<Gerant> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Gerant> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Gerant> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(value = "select gerant from Gerant gerant left join fetch gerant.user", countQuery = "select count(gerant) from Gerant gerant")
    Page<Gerant> findAllWithToOneRelationships(Pageable pageable);

    @Query("select gerant from Gerant gerant left join fetch gerant.user")
    List<Gerant> findAllWithToOneRelationships();

    @Query("select gerant from Gerant gerant left join fetch gerant.user where gerant.id =:id")
    Optional<Gerant> findOneWithToOneRelationships(@Param("id") Long id);

    @Query("select gerant from Gerant gerant left join fetch gerant.user where gerant.user.login = :login")
    Optional<Gerant> findOneByUserLogin(@Param("login") String login);

    /** Recherche simple (insensible à la casse) ; q doit déjà contenir les jokers, ex. "%dupont%". */
    @Query(value = "select e from Gerant e where (lower(e.nom) like :q or lower(e.prenoms) like :q or lower(e.email) like :q or lower(e.telephone) like :q)", countQuery = "select count(e) from Gerant e where (lower(e.nom) like :q or lower(e.prenoms) like :q or lower(e.email) like :q or lower(e.telephone) like :q)")
    Page<Gerant> search(@Param("q") String q, Pageable pageable);
}

package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.Agent;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Agent entity.
 */
@Repository
public interface AgentRepository extends JpaRepository<Agent, Long>, JpaSpecificationExecutor<Agent> {
    default Optional<Agent> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Agent> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Agent> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select agent from Agent agent left join fetch agent.user left join fetch agent.agence",
        countQuery = "select count(agent) from Agent agent"
    )
    Page<Agent> findAllWithToOneRelationships(Pageable pageable);

    @Query("select agent from Agent agent left join fetch agent.user left join fetch agent.agence")
    List<Agent> findAllWithToOneRelationships();

    @Query("select agent from Agent agent left join fetch agent.user left join fetch agent.agence where agent.id =:id")
    Optional<Agent> findOneWithToOneRelationships(@Param("id") Long id);

    @Query("select agent from Agent agent left join fetch agent.user where agent.user.login = :login")
    Optional<Agent> findOneByUserLogin(@Param("login") String login);

    /** Recherche simple (insensible à la casse) ; q doit déjà contenir les jokers, ex. "%dupont%". */
    @Query(value = "select e from Agent e where (lower(e.nom) like :q or lower(e.prenoms) like :q or lower(e.telephone) like :q or lower(e.email) like :q or lower(e.adresse) like :q)", countQuery = "select count(e) from Agent e where (lower(e.nom) like :q or lower(e.prenoms) like :q or lower(e.telephone) like :q or lower(e.email) like :q or lower(e.adresse) like :q)")
    Page<Agent> search(@Param("q") String q, Pageable pageable);
}

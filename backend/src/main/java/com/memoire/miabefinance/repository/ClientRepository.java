package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.Client;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Client entity.
 *
 * When extending this class, extend ClientRepositoryWithBagRelationships too.
 * Les relations ManyToMany sont chargées en deux requêtes pour éviter le produit cartésien.
 */
@Repository
public interface ClientRepository
    extends ClientRepositoryWithBagRelationships, JpaRepository<Client, Long>, JpaSpecificationExecutor<Client> {
    default Optional<Client> findOneWithEagerRelationships(Long id) {
        return this.fetchBagRelationships(this.findOneWithToOneRelationships(id));
    }

    default List<Client> findAllWithEagerRelationships() {
        return this.fetchBagRelationships(this.findAllWithToOneRelationships());
    }

    default Page<Client> findAllWithEagerRelationships(Pageable pageable) {
        return this.fetchBagRelationships(this.findAllWithToOneRelationships(pageable));
    }

    @Query(
        value = "select client from Client client left join fetch client.user left join fetch client.agent",
        countQuery = "select count(client) from Client client"
    )
    Page<Client> findAllWithToOneRelationships(Pageable pageable);

    @Query("select client from Client client left join fetch client.user left join fetch client.agent")
    List<Client> findAllWithToOneRelationships();

    @Query("select client from Client client left join fetch client.user left join fetch client.agent where client.id =:id")
    Optional<Client> findOneWithToOneRelationships(@Param("id") Long id);

    boolean existsByNumeroCompte(String numeroCompte);

    Optional<Client> findByNumeroCompte(String numeroCompte);

    List<Client> findByAgentId(Long agentId);

    @Query("select client from Client client left join fetch client.user where client.user.login = :login")
    Optional<Client> findOneByUserLogin(@Param("login") String login);

    @Query("select MAX(CAST(c.numeroCompte AS integer)) from Client c where c.numeroCompte is not null")
    Optional<Integer> findMaxNumeroCompte();

    /** Recherche simple (insensible à la casse) ; q doit déjà contenir les jokers, ex. "%dupont%". */
    @Query(value = "select e from Client e where (lower(e.nom) like :q or lower(e.prenoms) like :q or lower(e.telephone) like :q or lower(e.email) like :q or lower(e.numeroCompte) like :q)", countQuery = "select count(e) from Client e where (lower(e.nom) like :q or lower(e.prenoms) like :q or lower(e.telephone) like :q or lower(e.email) like :q or lower(e.numeroCompte) like :q)")
    Page<Client> search(@Param("q") String q, Pageable pageable);
}

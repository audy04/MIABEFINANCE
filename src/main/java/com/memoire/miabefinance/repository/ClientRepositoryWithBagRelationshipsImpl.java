package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.Client;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

/**
 * Utility repository to load bag relationships based on https://vladmihalcea.com/hibernate-multiplebagfetchexception/
 */
public class ClientRepositoryWithBagRelationshipsImpl implements ClientRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String CLIENTS_PARAMETER = "clients";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<Client> fetchBagRelationships(Optional<Client> client) {
        return client.map(this::fetchTontines);
    }

    @Override
    public Page<Client> fetchBagRelationships(Page<Client> clients) {
        return new PageImpl<>(fetchBagRelationships(clients.getContent()), clients.getPageable(), clients.getTotalElements());
    }

    @Override
    public List<Client> fetchBagRelationships(List<Client> clients) {
        return Optional.of(clients).map(this::fetchTontines).orElse(Collections.emptyList());
    }

    Client fetchTontines(Client result) {
        return entityManager
            .createQuery("select client from Client client left join fetch client.tontines where client.id = :id", Client.class)
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<Client> fetchTontines(List<Client> clients) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, clients.size()).forEach(index -> order.put(clients.get(index).getId(), index));
        List<Client> result = entityManager
            .createQuery("select client from Client client left join fetch client.tontines where client in :clients", Client.class)
            .setParameter(CLIENTS_PARAMETER, clients)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}

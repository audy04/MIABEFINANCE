package com.memoire.miabefinance.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.memoire.miabefinance.domain.Paiement;
import com.memoire.miabefinance.repository.PaiementRepository;
import java.util.stream.Stream;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Spring Data Elasticsearch repository for the {@link Paiement} entity.
 */
public interface PaiementSearchRepository extends PaiementSearchRepositoryInternal {}

interface PaiementSearchRepositoryInternal {
    Stream<Paiement> search(String query);

    Stream<Paiement> search(Query query);

    @Async
    void index(Paiement entity);

    @Async
    void deleteFromIndexById(Long id);

    void delete(Paiement entity);

    Iterable<Paiement> findAll();
}

@Component
@ConditionalOnProperty(name = "spring.data.elasticsearch.repositories.enabled", havingValue = "true", matchIfMissing = false)
class PaiementSearchRepositoryInternalImpl implements PaiementSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final PaiementRepository repository;

    PaiementSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, PaiementRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Stream<Paiement> search(String query) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery);
    }

    @Override
    public Stream<Paiement> search(Query query) {
        return elasticsearchTemplate.search(query, Paiement.class).map(SearchHit::getContent).stream();
    }

    @Override
    public void index(Paiement entity) {
        // Créer une copie détachée sans charger les relations lazy
        // On utilise l'entité passée en paramètre au lieu de la recharger
        try {
            Paiement detached = new Paiement();
            detached.setId(entity.getId());
            detached.setMontant(entity.getMontant());
            detached.setStatut(entity.getStatut());
            detached.setReferenceExterne(entity.getReferenceExterne());
            detached.setTransactionIdFedapay(entity.getTransactionIdFedapay());
            detached.setMoyenPaiement(entity.getMoyenPaiement());
            detached.setNumeroTelephone(entity.getNumeroTelephone());
            detached.setDateCreation(entity.getDateCreation());
            detached.setDatePaiement(entity.getDatePaiement());
            detached.setMessageErreur(entity.getMessageErreur());
            detached.setDescription(entity.getDescription());
            // Ne pas copier client et tontine pour éviter LazyInitializationException
            elasticsearchTemplate.save(detached);
        } catch (Exception e) {
            // Log l'erreur mais ne pas faire échouer l'opération principale
            // L'indexation Elasticsearch est secondaire
        }
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), Paiement.class);
    }

    @Override
    public void delete(Paiement entity) {
        elasticsearchTemplate.delete(entity);
    }

    @Override
    public Iterable<Paiement> findAll() {
        return elasticsearchTemplate.search(NativeQuery.builder().build(), Paiement.class).map(SearchHit::getContent).stream().toList();
    }
}

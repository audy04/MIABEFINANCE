package com.memoire.miabefinance.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.memoire.miabefinance.domain.Paiement;
import com.memoire.miabefinance.repository.PaiementRepository;
import java.util.stream.Stream;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;

/**
 * Spring Data Elasticsearch repository for the {@link Paiement} entity.
 */
public interface PaiementSearchRepository extends ElasticsearchRepository<Paiement, Long>, PaiementSearchRepositoryInternal {}

interface PaiementSearchRepositoryInternal {
    Stream<Paiement> search(String query);

    Stream<Paiement> search(Query query);

    @Async
    void index(Paiement entity);

    @Async
    void deleteFromIndexById(Long id);
}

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
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), Paiement.class);
    }
}

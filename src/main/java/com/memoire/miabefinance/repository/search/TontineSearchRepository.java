package com.memoire.miabefinance.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.memoire.miabefinance.domain.Tontine;
import com.memoire.miabefinance.repository.TontineRepository;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Spring Data Elasticsearch repository for the {@link Tontine} entity.
 */
public interface TontineSearchRepository extends TontineSearchRepositoryInternal {}

interface TontineSearchRepositoryInternal {
    Page<Tontine> search(String query, Pageable pageable);

    Page<Tontine> search(Query query);

    @Async
    void index(Tontine entity);

    @Async
    void deleteFromIndexById(Long id);

    void delete(Tontine entity);

    Iterable<Tontine> findAll();
}

@Component
@ConditionalOnProperty(name = "spring.data.elasticsearch.repositories.enabled", havingValue = "true", matchIfMissing = false)
class TontineSearchRepositoryInternalImpl implements TontineSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final TontineRepository repository;

    TontineSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, TontineRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<Tontine> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<Tontine> search(Query query) {
        SearchHits<Tontine> searchHits = elasticsearchTemplate.search(query, Tontine.class);
        List<Tontine> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(Tontine entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), Tontine.class);
    }

    @Override
    public void delete(Tontine entity) {
        elasticsearchTemplate.delete(entity);
    }

    @Override
    public Iterable<Tontine> findAll() {
        return elasticsearchTemplate.search(NativeQuery.builder().build(), Tontine.class).map(SearchHit::getContent).toList();
    }
}

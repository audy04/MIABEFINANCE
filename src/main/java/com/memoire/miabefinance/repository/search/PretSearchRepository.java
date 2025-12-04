package com.memoire.miabefinance.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.memoire.miabefinance.domain.Pret;
import com.memoire.miabefinance.repository.PretRepository;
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
 * Spring Data Elasticsearch repository for the {@link Pret} entity.
 */
public interface PretSearchRepository extends PretSearchRepositoryInternal {}

interface PretSearchRepositoryInternal {
    Page<Pret> search(String query, Pageable pageable);

    Page<Pret> search(Query query);

    @Async
    void index(Pret entity);

    @Async
    void deleteFromIndexById(Long id);

    void delete(Pret entity);

    Iterable<Pret> findAll();
}

@Component
@ConditionalOnProperty(name = "spring.data.elasticsearch.repositories.enabled", havingValue = "true", matchIfMissing = false)
class PretSearchRepositoryInternalImpl implements PretSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final PretRepository repository;

    PretSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, PretRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<Pret> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<Pret> search(Query query) {
        SearchHits<Pret> searchHits = elasticsearchTemplate.search(query, Pret.class);
        List<Pret> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(Pret entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), Pret.class);
    }

    @Override
    public void delete(Pret entity) {
        elasticsearchTemplate.delete(entity);
    }

    @Override
    public Iterable<Pret> findAll() {
        return elasticsearchTemplate.search(NativeQuery.builder().build(), Pret.class).map(SearchHit::getContent).toList();
    }
}

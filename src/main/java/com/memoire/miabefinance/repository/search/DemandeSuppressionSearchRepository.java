package com.memoire.miabefinance.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.memoire.miabefinance.domain.DemandeSuppression;
import com.memoire.miabefinance.repository.DemandeSuppressionRepository;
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
 * Spring Data Elasticsearch repository for the {@link DemandeSuppression} entity.
 */
public interface DemandeSuppressionSearchRepository extends DemandeSuppressionSearchRepositoryInternal {}

interface DemandeSuppressionSearchRepositoryInternal {
    Page<DemandeSuppression> search(String query, Pageable pageable);

    Page<DemandeSuppression> search(Query query);

    @Async
    void index(DemandeSuppression entity);

    @Async
    void deleteFromIndexById(Long id);

    void delete(DemandeSuppression entity);

    Iterable<DemandeSuppression> findAll();
}

@Component
@ConditionalOnProperty(name = "spring.data.elasticsearch.repositories.enabled", havingValue = "true", matchIfMissing = false)
class DemandeSuppressionSearchRepositoryInternalImpl implements DemandeSuppressionSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final DemandeSuppressionRepository repository;

    DemandeSuppressionSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, DemandeSuppressionRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<DemandeSuppression> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<DemandeSuppression> search(Query query) {
        SearchHits<DemandeSuppression> searchHits = elasticsearchTemplate.search(query, DemandeSuppression.class);
        List<DemandeSuppression> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(DemandeSuppression entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), DemandeSuppression.class);
    }

    @Override
    public void delete(DemandeSuppression entity) {
        elasticsearchTemplate.delete(entity);
    }

    @Override
    public Iterable<DemandeSuppression> findAll() {
        return elasticsearchTemplate.search(NativeQuery.builder().build(), DemandeSuppression.class).map(SearchHit::getContent).toList();
    }
}

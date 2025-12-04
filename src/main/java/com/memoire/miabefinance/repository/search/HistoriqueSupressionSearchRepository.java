package com.memoire.miabefinance.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.memoire.miabefinance.domain.HistoriqueSupression;
import com.memoire.miabefinance.repository.HistoriqueSupressionRepository;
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
 * Spring Data Elasticsearch repository for the {@link HistoriqueSupression} entity.
 */
public interface HistoriqueSupressionSearchRepository extends HistoriqueSupressionSearchRepositoryInternal {}

interface HistoriqueSupressionSearchRepositoryInternal {
    Page<HistoriqueSupression> search(String query, Pageable pageable);

    Page<HistoriqueSupression> search(Query query);

    @Async
    void index(HistoriqueSupression entity);

    @Async
    void deleteFromIndexById(Long id);

    void delete(HistoriqueSupression entity);

    Iterable<HistoriqueSupression> findAll();
}

@Component
@ConditionalOnProperty(name = "spring.data.elasticsearch.repositories.enabled", havingValue = "true", matchIfMissing = false)
class HistoriqueSupressionSearchRepositoryInternalImpl implements HistoriqueSupressionSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final HistoriqueSupressionRepository repository;

    HistoriqueSupressionSearchRepositoryInternalImpl(
        ElasticsearchTemplate elasticsearchTemplate,
        HistoriqueSupressionRepository repository
    ) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<HistoriqueSupression> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<HistoriqueSupression> search(Query query) {
        SearchHits<HistoriqueSupression> searchHits = elasticsearchTemplate.search(query, HistoriqueSupression.class);
        List<HistoriqueSupression> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(HistoriqueSupression entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), HistoriqueSupression.class);
    }

    @Override
    public void delete(HistoriqueSupression entity) {
        elasticsearchTemplate.delete(entity);
    }

    @Override
    public Iterable<HistoriqueSupression> findAll() {
        return elasticsearchTemplate.search(NativeQuery.builder().build(), HistoriqueSupression.class).map(SearchHit::getContent).toList();
    }
}

package com.memoire.miabefinance.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.memoire.miabefinance.domain.DemandeAdhesion;
import com.memoire.miabefinance.repository.DemandeAdhesionRepository;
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
 * Spring Data Elasticsearch repository for the {@link DemandeAdhesion} entity.
 */
public interface DemandeAdhesionSearchRepository extends DemandeAdhesionSearchRepositoryInternal {}

interface DemandeAdhesionSearchRepositoryInternal {
    Page<DemandeAdhesion> search(String query, Pageable pageable);

    Page<DemandeAdhesion> search(Query query);

    @Async
    void index(DemandeAdhesion entity);

    @Async
    void deleteFromIndexById(Long id);

    void delete(DemandeAdhesion entity);

    Iterable<DemandeAdhesion> findAll();
}

@Component
@ConditionalOnProperty(name = "spring.data.elasticsearch.repositories.enabled", havingValue = "true", matchIfMissing = false)
class DemandeAdhesionSearchRepositoryInternalImpl implements DemandeAdhesionSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final DemandeAdhesionRepository repository;

    DemandeAdhesionSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, DemandeAdhesionRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<DemandeAdhesion> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<DemandeAdhesion> search(Query query) {
        SearchHits<DemandeAdhesion> searchHits = elasticsearchTemplate.search(query, DemandeAdhesion.class);
        List<DemandeAdhesion> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(DemandeAdhesion entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), DemandeAdhesion.class);
    }

    @Override
    public void delete(DemandeAdhesion entity) {
        elasticsearchTemplate.delete(entity);
    }

    @Override
    public Iterable<DemandeAdhesion> findAll() {
        return elasticsearchTemplate.search(NativeQuery.builder().build(), DemandeAdhesion.class).map(SearchHit::getContent).toList();
    }
}

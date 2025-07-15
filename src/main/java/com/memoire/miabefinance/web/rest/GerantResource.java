package com.memoire.miabefinance.web.rest;

import com.memoire.miabefinance.repository.GerantRepository;
import com.memoire.miabefinance.service.GerantQueryService;
import com.memoire.miabefinance.service.GerantService;
import com.memoire.miabefinance.service.criteria.GerantCriteria;
import com.memoire.miabefinance.service.dto.GerantDTO;
import com.memoire.miabefinance.web.rest.errors.BadRequestAlertException;
import com.memoire.miabefinance.web.rest.errors.ElasticsearchExceptionMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.memoire.miabefinance.domain.Gerant}.
 */
@RestController
@RequestMapping("/api/gerants")
public class GerantResource {

    private static final Logger LOG = LoggerFactory.getLogger(GerantResource.class);

    private static final String ENTITY_NAME = "gerant";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final GerantService gerantService;

    private final GerantRepository gerantRepository;

    private final GerantQueryService gerantQueryService;

    public GerantResource(GerantService gerantService, GerantRepository gerantRepository, GerantQueryService gerantQueryService) {
        this.gerantService = gerantService;
        this.gerantRepository = gerantRepository;
        this.gerantQueryService = gerantQueryService;
    }

    /**
     * {@code POST  /gerants} : Create a new gerant.
     *
     * @param gerantDTO the gerantDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new gerantDTO, or with status {@code 400 (Bad Request)} if the gerant has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<GerantDTO> createGerant(@Valid @RequestBody GerantDTO gerantDTO) throws URISyntaxException {
        LOG.debug("REST request to save Gerant : {}", gerantDTO);
        if (gerantDTO.getId() != null) {
            throw new BadRequestAlertException("A new gerant cannot already have an ID", ENTITY_NAME, "idexists");
        }
        if (Objects.isNull(gerantDTO.getUser())) {
            throw new BadRequestAlertException("Invalid association value provided", ENTITY_NAME, "null");
        }
        gerantDTO = gerantService.save(gerantDTO);
        return ResponseEntity.created(new URI("/api/gerants/" + gerantDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, gerantDTO.getId().toString()))
            .body(gerantDTO);
    }

    /**
     * {@code PUT  /gerants/:id} : Updates an existing gerant.
     *
     * @param id the id of the gerantDTO to save.
     * @param gerantDTO the gerantDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated gerantDTO,
     * or with status {@code 400 (Bad Request)} if the gerantDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the gerantDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<GerantDTO> updateGerant(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody GerantDTO gerantDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Gerant : {}, {}", id, gerantDTO);
        if (gerantDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, gerantDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!gerantRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        gerantDTO = gerantService.update(gerantDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, gerantDTO.getId().toString()))
            .body(gerantDTO);
    }

    /**
     * {@code PATCH  /gerants/:id} : Partial updates given fields of an existing gerant, field will ignore if it is null
     *
     * @param id the id of the gerantDTO to save.
     * @param gerantDTO the gerantDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated gerantDTO,
     * or with status {@code 400 (Bad Request)} if the gerantDTO is not valid,
     * or with status {@code 404 (Not Found)} if the gerantDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the gerantDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<GerantDTO> partialUpdateGerant(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody GerantDTO gerantDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Gerant partially : {}, {}", id, gerantDTO);
        if (gerantDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, gerantDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!gerantRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<GerantDTO> result = gerantService.partialUpdate(gerantDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, gerantDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /gerants} : get all the gerants.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of gerants in body.
     */
    @GetMapping("")
    public ResponseEntity<List<GerantDTO>> getAllGerants(
        GerantCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Gerants by criteria: {}", criteria);

        Page<GerantDTO> page = gerantQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /gerants/count} : count all the gerants.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countGerants(GerantCriteria criteria) {
        LOG.debug("REST request to count Gerants by criteria: {}", criteria);
        return ResponseEntity.ok().body(gerantQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /gerants/:id} : get the "id" gerant.
     *
     * @param id the id of the gerantDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the gerantDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<GerantDTO> getGerant(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Gerant : {}", id);
        Optional<GerantDTO> gerantDTO = gerantService.findOne(id);
        return ResponseUtil.wrapOrNotFound(gerantDTO);
    }

    /**
     * {@code DELETE  /gerants/:id} : delete the "id" gerant.
     *
     * @param id the id of the gerantDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGerant(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Gerant : {}", id);
        gerantService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /gerants/_search?query=:query} : search for the gerant corresponding
     * to the query.
     *
     * @param query the query of the gerant search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public ResponseEntity<List<GerantDTO>> searchGerants(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to search for a page of Gerants for query {}", query);
        try {
            Page<GerantDTO> page = gerantService.search(query, pageable);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
            return ResponseEntity.ok().headers(headers).body(page.getContent());
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

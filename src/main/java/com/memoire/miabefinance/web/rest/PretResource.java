package com.memoire.miabefinance.web.rest;

import com.memoire.miabefinance.repository.PretRepository;
import com.memoire.miabefinance.service.PretQueryService;
import com.memoire.miabefinance.service.PretService;
import com.memoire.miabefinance.service.criteria.PretCriteria;
import com.memoire.miabefinance.service.dto.PretDTO;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.memoire.miabefinance.domain.Pret}.
 */
@RestController
@RequestMapping("/api/prets")
public class PretResource {

    private static final Logger LOG = LoggerFactory.getLogger(PretResource.class);

    private static final String ENTITY_NAME = "pret";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final PretService pretService;

    private final PretRepository pretRepository;

    private final PretQueryService pretQueryService;

    public PretResource(PretService pretService, PretRepository pretRepository, PretQueryService pretQueryService) {
        this.pretService = pretService;
        this.pretRepository = pretRepository;
        this.pretQueryService = pretQueryService;
    }

    /**
     * {@code POST  /prets} : Create a new pret.
     *
     * @param pretDTO the pretDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new pretDTO, or with status {@code 400 (Bad Request)} if the pret has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<PretDTO> createPret(@Valid @RequestBody PretDTO pretDTO) throws URISyntaxException {
        LOG.debug("REST request to save Pret : {}", pretDTO);
        if (pretDTO.getId() != null) {
            throw new BadRequestAlertException("A new pret cannot already have an ID", ENTITY_NAME, "idexists");
        }
        pretDTO = pretService.save(pretDTO);
        return ResponseEntity.created(new URI("/api/prets/" + pretDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, pretDTO.getId().toString()))
            .body(pretDTO);
    }

    /**
     * {@code PUT  /prets/:id} : Updates an existing pret.
     *
     * @param id the id of the pretDTO to save.
     * @param pretDTO the pretDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated pretDTO,
     * or with status {@code 400 (Bad Request)} if the pretDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the pretDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<PretDTO> updatePret(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody PretDTO pretDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Pret : {}, {}", id, pretDTO);
        if (pretDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, pretDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!pretRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        pretDTO = pretService.update(pretDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, pretDTO.getId().toString()))
            .body(pretDTO);
    }

    /**
     * {@code PATCH  /prets/:id} : Partial updates given fields of an existing pret, field will ignore if it is null
     *
     * @param id the id of the pretDTO to save.
     * @param pretDTO the pretDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated pretDTO,
     * or with status {@code 400 (Bad Request)} if the pretDTO is not valid,
     * or with status {@code 404 (Not Found)} if the pretDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the pretDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<PretDTO> partialUpdatePret(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody PretDTO pretDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Pret partially : {}, {}", id, pretDTO);
        if (pretDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, pretDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!pretRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<PretDTO> result = pretService.partialUpdate(pretDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, pretDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /prets} : get all the prets.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of prets in body.
     */
    @GetMapping("")
    public ResponseEntity<List<PretDTO>> getAllPrets(
        PretCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Prets by criteria: {}", criteria);

        Page<PretDTO> page = pretQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /prets/count} : count all the prets.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countPrets(PretCriteria criteria) {
        LOG.debug("REST request to count Prets by criteria: {}", criteria);
        return ResponseEntity.ok().body(pretQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /prets/:id} : get the "id" pret.
     *
     * @param id the id of the pretDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the pretDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PretDTO> getPret(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Pret : {}", id);
        Optional<PretDTO> pretDTO = pretService.findOne(id);
        return ResponseUtil.wrapOrNotFound(pretDTO);
    }

    /**
     * {@code DELETE  /prets/:id} : delete the "id" pret.
     *
     * @param id the id of the pretDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Void> deletePret(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Pret : {}", id);
        pretService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /prets/_search?query=:query} : search for the pret corresponding
     * to the query.
     *
     * @param query the query of the pret search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public ResponseEntity<List<PretDTO>> searchPrets(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to search for a page of Prets for query {}", query);
        try {
            Page<PretDTO> page = pretService.search(query, pageable);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
            return ResponseEntity.ok().headers(headers).body(page.getContent());
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

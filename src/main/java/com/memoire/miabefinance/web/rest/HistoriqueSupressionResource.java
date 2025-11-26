package com.memoire.miabefinance.web.rest;

import com.memoire.miabefinance.repository.HistoriqueSupressionRepository;
import com.memoire.miabefinance.service.HistoriqueSupressionService;
import com.memoire.miabefinance.service.dto.HistoriqueSupressionDTO;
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
 * REST controller for managing {@link com.memoire.miabefinance.domain.HistoriqueSupression}.
 */
@RestController
@RequestMapping("/api/historique-supressions")
public class HistoriqueSupressionResource {

    private static final Logger LOG = LoggerFactory.getLogger(HistoriqueSupressionResource.class);

    private static final String ENTITY_NAME = "historiqueSupression";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final HistoriqueSupressionService historiqueSupressionService;

    private final HistoriqueSupressionRepository historiqueSupressionRepository;

    public HistoriqueSupressionResource(
        HistoriqueSupressionService historiqueSupressionService,
        HistoriqueSupressionRepository historiqueSupressionRepository
    ) {
        this.historiqueSupressionService = historiqueSupressionService;
        this.historiqueSupressionRepository = historiqueSupressionRepository;
    }

    /**
     * {@code POST  /historique-supressions} : Create a new historiqueSupression.
     *
     * @param historiqueSupressionDTO the historiqueSupressionDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new historiqueSupressionDTO, or with status {@code 400 (Bad Request)} if the historiqueSupression has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    @PreAuthorize("hasAnyAuthority('ROLE_GERANT', 'ROLE_AGENT')")
    public ResponseEntity<HistoriqueSupressionDTO> createHistoriqueSupression(
        @Valid @RequestBody HistoriqueSupressionDTO historiqueSupressionDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to save HistoriqueSupression : {}", historiqueSupressionDTO);
        if (historiqueSupressionDTO.getId() != null) {
            throw new BadRequestAlertException("A new historiqueSupression cannot already have an ID", ENTITY_NAME, "idexists");
        }
        historiqueSupressionDTO = historiqueSupressionService.save(historiqueSupressionDTO);
        return ResponseEntity.created(new URI("/api/historique-supressions/" + historiqueSupressionDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, historiqueSupressionDTO.getId().toString()))
            .body(historiqueSupressionDTO);
    }

    /**
     * {@code PUT  /historique-supressions/:id} : Updates an existing historiqueSupression.
     *
     * @param id the id of the historiqueSupressionDTO to save.
     * @param historiqueSupressionDTO the historiqueSupressionDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated historiqueSupressionDTO,
     * or with status {@code 400 (Bad Request)} if the historiqueSupressionDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the historiqueSupressionDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<HistoriqueSupressionDTO> updateHistoriqueSupression(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody HistoriqueSupressionDTO historiqueSupressionDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update HistoriqueSupression : {}, {}", id, historiqueSupressionDTO);
        if (historiqueSupressionDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, historiqueSupressionDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!historiqueSupressionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        historiqueSupressionDTO = historiqueSupressionService.update(historiqueSupressionDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, historiqueSupressionDTO.getId().toString()))
            .body(historiqueSupressionDTO);
    }

    /**
     * {@code PATCH  /historique-supressions/:id} : Partial updates given fields of an existing historiqueSupression, field will ignore if it is null
     *
     * @param id the id of the historiqueSupressionDTO to save.
     * @param historiqueSupressionDTO the historiqueSupressionDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated historiqueSupressionDTO,
     * or with status {@code 400 (Bad Request)} if the historiqueSupressionDTO is not valid,
     * or with status {@code 404 (Not Found)} if the historiqueSupressionDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the historiqueSupressionDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<HistoriqueSupressionDTO> partialUpdateHistoriqueSupression(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody HistoriqueSupressionDTO historiqueSupressionDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update HistoriqueSupression partially : {}, {}", id, historiqueSupressionDTO);
        if (historiqueSupressionDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, historiqueSupressionDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!historiqueSupressionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<HistoriqueSupressionDTO> result = historiqueSupressionService.partialUpdate(historiqueSupressionDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, historiqueSupressionDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /historique-supressions} : get all the historiqueSupressions.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of historiqueSupressions in body.
     */
    @GetMapping("")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<List<HistoriqueSupressionDTO>> getAllHistoriqueSupressions(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of HistoriqueSupressions");
        Page<HistoriqueSupressionDTO> page;
        if (eagerload) {
            page = historiqueSupressionService.findAllWithEagerRelationships(pageable);
        } else {
            page = historiqueSupressionService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /historique-supressions/all} : get all the historiqueSupressions without pagination.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of historiqueSupressions in body.
     */
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<List<HistoriqueSupressionDTO>> getAllHistoriqueSupressionsNoPagination() {
        LOG.debug("REST request to get all HistoriqueSupressions without pagination");
        List<HistoriqueSupressionDTO> historique = historiqueSupressionService.findAllOrderByDate();
        return ResponseEntity.ok().body(historique);
    }

    /**
     * {@code GET  /historique-supressions/agent/:agentId} : get historiqueSupressions for a specific agent.
     *
     * @param agentId the id of the agent.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of historiqueSupressions in body.
     */
    @GetMapping("/agent/{agentId}")
    @PreAuthorize("hasAnyAuthority('ROLE_GERANT', 'ROLE_AGENT')")
    public ResponseEntity<List<HistoriqueSupressionDTO>> getHistoriqueSupressionsByAgent(@PathVariable("agentId") Long agentId) {
        LOG.debug("REST request to get HistoriqueSupressions for agent : {}", agentId);
        List<HistoriqueSupressionDTO> historique = historiqueSupressionService.findByAgentId(agentId);
        return ResponseEntity.ok().body(historique);
    }

    /**
     * {@code GET  /historique-supressions/:id} : get the "id" historiqueSupression.
     *
     * @param id the id of the historiqueSupressionDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the historiqueSupressionDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_GERANT', 'ROLE_AGENT')")
    public ResponseEntity<HistoriqueSupressionDTO> getHistoriqueSupression(@PathVariable("id") Long id) {
        LOG.debug("REST request to get HistoriqueSupression : {}", id);
        Optional<HistoriqueSupressionDTO> historiqueSupressionDTO = historiqueSupressionService.findOne(id);
        return ResponseUtil.wrapOrNotFound(historiqueSupressionDTO);
    }

    /**
     * {@code DELETE  /historique-supressions/:id} : delete the "id" historiqueSupression.
     *
     * @param id the id of the historiqueSupressionDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<Void> deleteHistoriqueSupression(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete HistoriqueSupression : {}", id);
        historiqueSupressionService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /historique-supressions/_search?query=:query} : search for the historiqueSupression corresponding
     * to the query.
     *
     * @param query the query of the historiqueSupression search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<List<HistoriqueSupressionDTO>> searchHistoriqueSupressions(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to search for a page of HistoriqueSupressions for query {}", query);
        try {
            Page<HistoriqueSupressionDTO> page = historiqueSupressionService.search(query, pageable);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
            return ResponseEntity.ok().headers(headers).body(page.getContent());
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

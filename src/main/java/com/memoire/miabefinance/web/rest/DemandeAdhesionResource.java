package com.memoire.miabefinance.web.rest;

import com.memoire.miabefinance.repository.AgentRepository;
import com.memoire.miabefinance.repository.DemandeAdhesionRepository;
import com.memoire.miabefinance.service.DemandeAdhesionQueryService;
import com.memoire.miabefinance.service.DemandeAdhesionService;
import com.memoire.miabefinance.service.criteria.DemandeAdhesionCriteria;
import com.memoire.miabefinance.service.dto.DemandeAdhesionDTO;
import com.memoire.miabefinance.service.mapper.DemandeAdhesionMapper;
import com.memoire.miabefinance.web.rest.errors.BadRequestAlertException;
import com.memoire.miabefinance.web.rest.errors.ElasticsearchExceptionMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDate;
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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.memoire.miabefinance.domain.DemandeAdhesion}.
 */
@RestController
@RequestMapping("/api/demande-adhesions")
public class DemandeAdhesionResource {

    private static final Logger LOG = LoggerFactory.getLogger(DemandeAdhesionResource.class);

    private static final String ENTITY_NAME = "demandeAdhesion";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DemandeAdhesionService demandeAdhesionService;

    private final DemandeAdhesionRepository demandeAdhesionRepository;

    private final DemandeAdhesionQueryService demandeAdhesionQueryService;

    private final AgentRepository agentRepository;

    private final DemandeAdhesionMapper demandeAdhesionMapper;

    public DemandeAdhesionResource(
        DemandeAdhesionService demandeAdhesionService,
        DemandeAdhesionRepository demandeAdhesionRepository,
        DemandeAdhesionQueryService demandeAdhesionQueryService,
        AgentRepository agentRepository,
        DemandeAdhesionMapper demandeAdhesionMapper
    ) {
        this.demandeAdhesionService = demandeAdhesionService;
        this.demandeAdhesionRepository = demandeAdhesionRepository;
        this.demandeAdhesionQueryService = demandeAdhesionQueryService;
        this.agentRepository = agentRepository;
        this.demandeAdhesionMapper = demandeAdhesionMapper;
    }

    /**
     * {@code POST  /demande-adhesions} : Create a new demandeAdhesion.
     *
     * @param demandeAdhesionDTO the demandeAdhesionDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new demandeAdhesionDTO, or with status {@code 400 (Bad Request)} if the demandeAdhesion has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<DemandeAdhesionDTO> createDemandeAdhesion(@Valid @RequestBody DemandeAdhesionDTO demandeAdhesionDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save DemandeAdhesion : {}", demandeAdhesionDTO);
        if (demandeAdhesionDTO.getId() != null) {
            throw new BadRequestAlertException("A new demandeAdhesion cannot already have an ID", ENTITY_NAME, "idexists");
        }
        demandeAdhesionDTO = demandeAdhesionService.save(demandeAdhesionDTO);
        return ResponseEntity.created(new URI("/api/demande-adhesions/" + demandeAdhesionDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, demandeAdhesionDTO.getId().toString()))
            .body(demandeAdhesionDTO);
    }

    /**
     * {@code PUT  /demande-adhesions/:id} : Updates an existing demandeAdhesion.
     *
     * @param id the id of the demandeAdhesionDTO to save.
     * @param demandeAdhesionDTO the demandeAdhesionDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated demandeAdhesionDTO,
     * or with status {@code 400 (Bad Request)} if the demandeAdhesionDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the demandeAdhesionDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<DemandeAdhesionDTO> updateDemandeAdhesion(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody DemandeAdhesionDTO demandeAdhesionDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update DemandeAdhesion : {}, {}", id, demandeAdhesionDTO);
        if (demandeAdhesionDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, demandeAdhesionDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!demandeAdhesionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        demandeAdhesionDTO = demandeAdhesionService.update(demandeAdhesionDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, demandeAdhesionDTO.getId().toString()))
            .body(demandeAdhesionDTO);
    }

    /**
     * {@code PATCH  /demande-adhesions/:id} : Partial updates given fields of an existing demandeAdhesion, field will ignore if it is null
     *
     * @param id the id of the demandeAdhesionDTO to save.
     * @param demandeAdhesionDTO the demandeAdhesionDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated demandeAdhesionDTO,
     * or with status {@code 400 (Bad Request)} if the demandeAdhesionDTO is not valid,
     * or with status {@code 404 (Not Found)} if the demandeAdhesionDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the demandeAdhesionDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<DemandeAdhesionDTO> partialUpdateDemandeAdhesion(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody DemandeAdhesionDTO demandeAdhesionDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update DemandeAdhesion partially : {}, {}", id, demandeAdhesionDTO);
        if (demandeAdhesionDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, demandeAdhesionDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!demandeAdhesionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DemandeAdhesionDTO> result = demandeAdhesionService.partialUpdate(demandeAdhesionDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, demandeAdhesionDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /demande-adhesions} : get all the demandeAdhesions.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of demandeAdhesions in body.
     */
    @GetMapping("")
    public ResponseEntity<List<DemandeAdhesionDTO>> getAllDemandeAdhesions(
        DemandeAdhesionCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get DemandeAdhesions by criteria: {}", criteria);

        Page<DemandeAdhesionDTO> page = demandeAdhesionQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /demande-adhesions/count} : count all the demandeAdhesions.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countDemandeAdhesions(DemandeAdhesionCriteria criteria) {
        LOG.debug("REST request to count DemandeAdhesions by criteria: {}", criteria);
        return ResponseEntity.ok().body(demandeAdhesionQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /demande-adhesions/:id} : get the "id" demandeAdhesion.
     *
     * @param id the id of the demandeAdhesionDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the demandeAdhesionDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DemandeAdhesionDTO> getDemandeAdhesion(@PathVariable("id") Long id) {
        LOG.debug("REST request to get DemandeAdhesion : {}", id);
        Optional<DemandeAdhesionDTO> demandeAdhesionDTO = demandeAdhesionService.findOne(id);
        return ResponseUtil.wrapOrNotFound(demandeAdhesionDTO);
    }

    /**
     * {@code DELETE  /demande-adhesions/:id} : delete the "id" demandeAdhesion.
     *
     * @param id the id of the demandeAdhesionDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<Void> deleteDemandeAdhesion(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete DemandeAdhesion : {}", id);
        demandeAdhesionService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /demande-adhesions/_search?query=:query} : search for the demandeAdhesion corresponding
     * to the query.
     *
     * @param query the query of the demandeAdhesion search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public ResponseEntity<List<DemandeAdhesionDTO>> searchDemandeAdhesions(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to search for a page of DemandeAdhesions for query {}", query);
        try {
            Page<DemandeAdhesionDTO> page = demandeAdhesionService.search(query, pageable);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
            return ResponseEntity.ok().headers(headers).body(page.getContent());
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }

    /**
     * {@code POST  /demande-adhesions/:id/demander-suppression} : Demande la suppression d'une demande d'adhésion.
     *
     * @param id the id of the demandeAdhesionDTO to request deletion.
     * @param motif the reason for deletion request.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated demandeAdhesionDTO.
     */
    @PostMapping("/{id}/demander-suppression")
    @PreAuthorize("hasAuthority('ROLE_AGENT')")
    public ResponseEntity<DemandeAdhesionDTO> demanderSuppression(@PathVariable("id") Long id, @RequestParam("motif") String motif) {
        LOG.debug("REST request to request deletion of DemandeAdhesion : {}", id);

        Optional<DemandeAdhesionDTO> demandeAdhesionDTO = demandeAdhesionService.findOne(id);
        if (demandeAdhesionDTO.isEmpty()) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        DemandeAdhesionDTO demande = demandeAdhesionDTO.get();
        demande.setDemandeSuppressionEnvoyee(true);
        demande.setDateDemandeSuppression(LocalDate.now());
        demande.setMotifDemandeSuppression(motif);

        // Récupérer l'agent connecté
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        final DemandeAdhesionDTO finalDemande = demande;
        agentRepository
            .findOneByUserLogin(username)
            .ifPresent(agent -> {
                com.memoire.miabefinance.service.dto.AgentDTO agentDTO = new com.memoire.miabefinance.service.dto.AgentDTO();
                agentDTO.setId(agent.getId());
                finalDemande.setAgentDemandeurSuppression(agentDTO);
            });

        demande = demandeAdhesionService.update(finalDemande);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createAlert(applicationName, "Demande de suppression envoyée", id.toString()))
            .body(demande);
    }

    /**
     * {@code GET  /demande-adhesions/demandes-suppression-en-attente} : Récupère toutes les demandes de suppression en attente.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of demandeAdhesions with pending deletion requests.
     */
    @GetMapping("/demandes-suppression-en-attente")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<List<DemandeAdhesionDTO>> getDemandesSuppressionEnAttente() {
        LOG.debug("REST request to get all DemandeAdhesions with pending deletion requests");
        List<DemandeAdhesionDTO> demandes = demandeAdhesionRepository
            .findByDemandeSuppressionEnvoyeeAndSuppressionApprouveeIsNull(true)
            .stream()
            .map(demandeAdhesionMapper::toDto)
            .toList();
        return ResponseEntity.ok().body(demandes);
    }

    /**
     * {@code POST  /demande-adhesions/:id/approuver-suppression} : Approuve la suppression d'une demande d'adhésion.
     *
     * @param id the id of the demandeAdhesionDTO to approve deletion.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated demandeAdhesionDTO.
     */
    @PostMapping("/{id}/approuver-suppression")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<Void> approuverSuppression(@PathVariable("id") Long id) {
        LOG.debug("REST request to approve deletion of DemandeAdhesion : {}", id);

        Optional<DemandeAdhesionDTO> demandeAdhesionDTO = demandeAdhesionService.findOne(id);
        if (demandeAdhesionDTO.isEmpty()) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        DemandeAdhesionDTO demande = demandeAdhesionDTO.get();
        demande.setSuppressionApprouvee(true);
        demande.setDateTraitementSuppression(LocalDate.now());
        demandeAdhesionService.update(demande);

        // Supprimer l'entité après approbation
        demandeAdhesionService.delete(id);

        return ResponseEntity.noContent()
            .headers(HeaderUtil.createAlert(applicationName, "Suppression approuvée et effectuée", id.toString()))
            .build();
    }

    /**
     * {@code POST  /demande-adhesions/:id/refuser-suppression} : Refuse la suppression d'une demande d'adhésion.
     *
     * @param id the id of the demandeAdhesionDTO to refuse deletion.
     * @param motifRefus the reason for refusal.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated demandeAdhesionDTO.
     */
    @PostMapping("/{id}/refuser-suppression")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<DemandeAdhesionDTO> refuserSuppression(
        @PathVariable("id") Long id,
        @RequestParam("motifRefus") String motifRefus
    ) {
        LOG.debug("REST request to refuse deletion of DemandeAdhesion : {}", id);

        Optional<DemandeAdhesionDTO> demandeAdhesionDTO = demandeAdhesionService.findOne(id);
        if (demandeAdhesionDTO.isEmpty()) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        DemandeAdhesionDTO demande = demandeAdhesionDTO.get();
        demande.setSuppressionApprouvee(false);
        demande.setDateTraitementSuppression(LocalDate.now());
        demande.setMotifRefusSuppression(motifRefus);

        demande = demandeAdhesionService.update(demande);
        return ResponseEntity.ok().headers(HeaderUtil.createAlert(applicationName, "Suppression refusée", id.toString())).body(demande);
    }

    /**
     * {@code GET  /demande-adhesions/historique-suppression} : Récupère l'historique de toutes les demandes de suppression.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of all deletion requests.
     */
    @GetMapping("/historique-suppression")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<List<DemandeAdhesionDTO>> getHistoriqueSuppression() {
        LOG.debug("REST request to get all deletion requests history");
        List<DemandeAdhesionDTO> demandes = demandeAdhesionRepository
            .findByDemandeSuppressionEnvoyee(true)
            .stream()
            .map(demandeAdhesionMapper::toDto)
            .toList();
        return ResponseEntity.ok().body(demandes);
    }
}

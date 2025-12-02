package com.memoire.miabefinance.web.rest;

import com.memoire.miabefinance.repository.AgentRepository;
import com.memoire.miabefinance.repository.DemandeAdhesionRepository;
import com.memoire.miabefinance.repository.DemandeModificationTontineRepository;
import com.memoire.miabefinance.repository.GerantRepository;
import com.memoire.miabefinance.repository.PaiementRepository;
import com.memoire.miabefinance.repository.StatutPaiementTontineRepository;
import com.memoire.miabefinance.repository.TontineRepository;
import com.memoire.miabefinance.repository.TransactionRepository;
import com.memoire.miabefinance.service.HistoriqueSupressionService;
import com.memoire.miabefinance.service.TontineQueryService;
import com.memoire.miabefinance.service.TontineService;
import com.memoire.miabefinance.service.criteria.TontineCriteria;
import com.memoire.miabefinance.service.dto.HistoriqueSupressionDTO;
import com.memoire.miabefinance.service.dto.TontineDTO;
import com.memoire.miabefinance.service.mapper.TontineMapper;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.memoire.miabefinance.domain.Tontine}.
 */
@RestController
@RequestMapping("/api/tontines")
public class TontineResource {

    private static final Logger LOG = LoggerFactory.getLogger(TontineResource.class);

    private static final String ENTITY_NAME = "tontine";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final TontineService tontineService;

    private final TontineRepository tontineRepository;

    private final TontineQueryService tontineQueryService;

    private final AgentRepository agentRepository;

    private final TontineMapper tontineMapper;

    private final DemandeAdhesionRepository demandeAdhesionRepository;

    private final TransactionRepository transactionRepository;

    private final PaiementRepository paiementRepository;

    private final DemandeModificationTontineRepository demandeModificationTontineRepository;

    private final StatutPaiementTontineRepository statutPaiementTontineRepository;

    private final HistoriqueSupressionService historiqueSupressionService;

    private final GerantRepository gerantRepository;

    public TontineResource(
        TontineService tontineService,
        TontineRepository tontineRepository,
        TontineQueryService tontineQueryService,
        AgentRepository agentRepository,
        TontineMapper tontineMapper,
        DemandeAdhesionRepository demandeAdhesionRepository,
        TransactionRepository transactionRepository,
        PaiementRepository paiementRepository,
        DemandeModificationTontineRepository demandeModificationTontineRepository,
        StatutPaiementTontineRepository statutPaiementTontineRepository,
        HistoriqueSupressionService historiqueSupressionService,
        GerantRepository gerantRepository
    ) {
        this.tontineService = tontineService;
        this.tontineRepository = tontineRepository;
        this.tontineQueryService = tontineQueryService;
        this.agentRepository = agentRepository;
        this.tontineMapper = tontineMapper;
        this.demandeAdhesionRepository = demandeAdhesionRepository;
        this.transactionRepository = transactionRepository;
        this.paiementRepository = paiementRepository;
        this.demandeModificationTontineRepository = demandeModificationTontineRepository;
        this.statutPaiementTontineRepository = statutPaiementTontineRepository;
        this.historiqueSupressionService = historiqueSupressionService;
        this.gerantRepository = gerantRepository;
    }

    /**
     * {@code POST  /tontines} : Create a new tontine.
     *
     * @param tontineDTO the tontineDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new tontineDTO, or with status {@code 400 (Bad Request)} if the tontine has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<TontineDTO> createTontine(@Valid @RequestBody TontineDTO tontineDTO) throws URISyntaxException {
        LOG.debug("REST request to save Tontine : {}", tontineDTO);
        if (tontineDTO.getId() != null) {
            throw new BadRequestAlertException("A new tontine cannot already have an ID", ENTITY_NAME, "idexists");
        }
        tontineDTO = tontineService.save(tontineDTO);
        return ResponseEntity.created(new URI("/api/tontines/" + tontineDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, tontineDTO.getId().toString()))
            .body(tontineDTO);
    }

    /**
     * {@code PUT  /tontines/:id} : Updates an existing tontine.
     *
     * @param id the id of the tontineDTO to save.
     * @param tontineDTO the tontineDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated tontineDTO,
     * or with status {@code 400 (Bad Request)} if the tontineDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the tontineDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<TontineDTO> updateTontine(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody TontineDTO tontineDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Tontine : {}, {}", id, tontineDTO);
        if (tontineDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tontineDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!tontineRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        tontineDTO = tontineService.update(tontineDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, tontineDTO.getId().toString()))
            .body(tontineDTO);
    }

    /**
     * {@code PATCH  /tontines/:id} : Partial updates given fields of an existing tontine, field will ignore if it is null
     *
     * @param id the id of the tontineDTO to save.
     * @param tontineDTO the tontineDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated tontineDTO,
     * or with status {@code 400 (Bad Request)} if the tontineDTO is not valid,
     * or with status {@code 404 (Not Found)} if the tontineDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the tontineDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<TontineDTO> partialUpdateTontine(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody TontineDTO tontineDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Tontine partially : {}, {}", id, tontineDTO);
        if (tontineDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tontineDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!tontineRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<TontineDTO> result = tontineService.partialUpdate(tontineDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, tontineDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /tontines} : get all the tontines.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of tontines in body.
     */
    @GetMapping("")
    public ResponseEntity<List<TontineDTO>> getAllTontines(
        TontineCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Tontines by criteria: {}", criteria);

        Page<TontineDTO> page = tontineQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /tontines/count} : count all the tontines.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countTontines(TontineCriteria criteria) {
        LOG.debug("REST request to count Tontines by criteria: {}", criteria);
        return ResponseEntity.ok().body(tontineQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /tontines/:id} : get the "id" tontine.
     *
     * @param id the id of the tontineDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the tontineDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<TontineDTO> getTontine(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Tontine : {}", id);
        Optional<TontineDTO> tontineDTO = tontineService.findOne(id);
        return ResponseUtil.wrapOrNotFound(tontineDTO);
    }

    /**
     * {@code DELETE  /tontines/:id} : delete the "id" tontine.
     *
     * @param id the id of the tontineDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<Void> deleteTontine(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Tontine : {}", id);
        tontineService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /tontines/_search?query=:query} : search for the tontine corresponding
     * to the query.
     *
     * @param query the query of the tontine search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public ResponseEntity<List<TontineDTO>> searchTontines(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to search for a page of Tontines for query {}", query);
        try {
            Page<TontineDTO> page = tontineService.search(query, pageable);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
            return ResponseEntity.ok().headers(headers).body(page.getContent());
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }

    /**
     * {@code POST  /tontines/:id/demander-suppression} : Demande la suppression d'une tontine.
     *
     * @param id the id of the tontineDTO to request deletion.
     * @param motif the reason for deletion request.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated tontineDTO.
     */
    @PostMapping("/{id}/demander-suppression")
    @PreAuthorize("hasAuthority('ROLE_AGENT')")
    public ResponseEntity<TontineDTO> demanderSuppression(@PathVariable("id") Long id, @RequestParam("motif") String motif) {
        LOG.debug("REST request to request deletion of Tontine : {}", id);

        Optional<TontineDTO> tontineDTO = tontineService.findOne(id);
        if (tontineDTO.isEmpty()) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        TontineDTO tontine = tontineDTO.get();
        tontine.setDemandeSuppressionEnvoyee(true);
        tontine.setDateDemandeSuppression(LocalDate.now());
        tontine.setMotifDemandeSuppression(motif);

        // Récupérer l'agent connecté
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        agentRepository
            .findOneByUserLogin(username)
            .ifPresent(agent -> {
                com.memoire.miabefinance.service.dto.AgentDTO agentDTO = new com.memoire.miabefinance.service.dto.AgentDTO();
                agentDTO.setId(agent.getId());
                tontine.setAgentDemandeurSuppression(agentDTO);
            });

        TontineDTO updatedTontine = tontineService.update(tontine);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createAlert(applicationName, "Demande de suppression envoyée", id.toString()))
            .body(updatedTontine);
    }

    /**
     * {@code POST  /tontines/:id/annuler-demande-suppression} : Annule une demande de suppression en cours.
     * Permet à l'agent ou au gérant d'annuler une demande si elle n'a pas encore été traitée.
     *
     * @param id the id of the tontineDTO to cancel deletion request.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated tontineDTO.
     */
    @PostMapping("/{id}/annuler-demande-suppression")
    @PreAuthorize("hasAnyAuthority('ROLE_AGENT', 'ROLE_GERANT', 'ROLE_ADMIN')")
    public ResponseEntity<TontineDTO> annulerDemandeSuppression(@PathVariable("id") Long id) {
        LOG.debug("REST request to cancel deletion request of Tontine : {}", id);

        Optional<TontineDTO> tontineDTO = tontineService.findOne(id);
        if (tontineDTO.isEmpty()) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        TontineDTO tontine = tontineDTO.get();

        // Vérifier qu'une demande est en cours et pas encore traitée
        if (!Boolean.TRUE.equals(tontine.getDemandeSuppressionEnvoyee())) {
            throw new BadRequestAlertException("Aucune demande de suppression en cours", ENTITY_NAME, "no_request");
        }

        if (tontine.getSuppressionApprouvee() != null) {
            throw new BadRequestAlertException("La demande a déjà été traitée par le gérant", ENTITY_NAME, "already_processed");
        }

        // Réinitialiser les champs de demande de suppression
        tontine.setDemandeSuppressionEnvoyee(false);
        tontine.setDateDemandeSuppression(null);
        tontine.setMotifDemandeSuppression(null);
        tontine.setAgentDemandeurSuppression(null);

        TontineDTO updatedTontine = tontineService.update(tontine);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createAlert(applicationName, "Demande de suppression annulée", id.toString()))
            .body(updatedTontine);
    }

    /**
     * {@code GET  /tontines/demandes-suppression-en-attente} : Récupère toutes les demandes de suppression en attente.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of tontines with pending deletion requests.
     */
    @GetMapping("/demandes-suppression-en-attente")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<List<TontineDTO>> getDemandesSuppressionEnAttente() {
        LOG.debug("REST request to get all Tontines with pending deletion requests");
        List<TontineDTO> tontines = tontineService.findDemandesSuppressionEnAttente();
        return ResponseEntity.ok().body(tontines);
    }

    /**
     * {@code POST  /tontines/:id/approuver-suppression} : Approuve la suppression d'une tontine par le gérant.
     * La suppression ne sera effective qu'après validation finale de l'agent.
     *
     * @param id the id of the tontineDTO to approve deletion.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)}.
     */
    @PostMapping("/{id}/approuver-suppression")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<TontineDTO> approuverSuppression(@PathVariable("id") Long id) {
        LOG.debug("REST request to approve deletion of Tontine : {}", id);

        Optional<TontineDTO> tontineDTO = tontineService.findOne(id);
        if (tontineDTO.isEmpty()) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        TontineDTO tontine = tontineDTO.get();

        // Marquer comme approuvée par le gérant (notification envoyée à l'agent)
        tontine.setSuppressionApprouvee(true);
        tontine.setDateTraitementSuppression(LocalDate.now());

        // Récupérer le gérant connecté
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        gerantRepository
            .findOneByUserLogin(username)
            .ifPresent(gerant -> {
                com.memoire.miabefinance.service.dto.GerantDTO gerantDTO = new com.memoire.miabefinance.service.dto.GerantDTO();
                gerantDTO.setId(gerant.getId());
                tontine.setGerantValidateur(gerantDTO);
            });

        TontineDTO updatedTontine = tontineService.update(tontine);

        return ResponseEntity.ok()
            .headers(
                HeaderUtil.createAlert(applicationName, "Suppression approuvée. En attente de validation finale par l'agent", id.toString())
            )
            .body(updatedTontine);
    }

    /**
     * {@code POST  /tontines/:id/refuser-suppression} : Refuse la suppression d'une tontine.
     *
     * @param id the id of the tontineDTO to refuse deletion.
     * @param motifRefus the reason for refusal.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated tontineDTO.
     */
    @PostMapping("/{id}/refuser-suppression")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<TontineDTO> refuserSuppression(@PathVariable("id") Long id, @RequestParam("motifRefus") String motifRefus) {
        LOG.debug("REST request to refuse deletion of Tontine : {}", id);

        Optional<TontineDTO> tontineDTO = tontineService.findOne(id);
        if (tontineDTO.isEmpty()) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        TontineDTO tontine = tontineDTO.get();
        tontine.setSuppressionApprouvee(false);
        tontine.setDateTraitementSuppression(LocalDate.now());
        tontine.setMotifRefusSuppression(motifRefus);

        tontine = tontineService.update(tontine);
        return ResponseEntity.ok().headers(HeaderUtil.createAlert(applicationName, "Suppression refusée", id.toString())).body(tontine);
    }

    /**
     * {@code GET  /tontines/historique-suppression} : Récupère l'historique de toutes les demandes de suppression.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of all deletion requests.
     */
    @GetMapping("/historique-suppression")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<List<TontineDTO>> getHistoriqueSuppression() {
        LOG.debug("REST request to get all deletion requests history");
        List<TontineDTO> tontines = tontineService.findHistoriqueSuppressionDemandes();
        return ResponseEntity.ok().body(tontines);
    }

    /**
     * {@code GET  /tontines/suppressions-approuvees-en-attente} : Récupère les tontines approuvées par le gérant en attente de validation agent.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of tontines.
     */
    @GetMapping("/suppressions-approuvees-en-attente")
    @PreAuthorize("hasAuthority('ROLE_AGENT')")
    public ResponseEntity<List<TontineDTO>> getSuppressionsApprouveesEnAttente() {
        LOG.debug("REST request to get all Tontines with approved deletions pending agent validation");
        List<TontineDTO> tontines = tontineService.findSuppressionsApprouveesEnAttente();
        return ResponseEntity.ok().body(tontines);
    }

    /**
     * {@code POST  /tontines/:id/valider-suppression-agent} : L'agent valide définitivement la suppression.
     * Cette action effectue la suppression définitive de la tontine et enregistre dans l'historique.
     *
     * @param id the id of the tontineDTO to validate deletion.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @PostMapping("/{id}/valider-suppression-agent")
    @PreAuthorize("hasAuthority('ROLE_AGENT')")
    @Transactional
    public ResponseEntity<Void> validerSuppressionAgent(@PathVariable("id") Long id) {
        LOG.debug("REST request by agent to validate final deletion of Tontine : {}", id);

        Optional<TontineDTO> tontineDTO = tontineService.findOne(id);
        if (tontineDTO.isEmpty()) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        TontineDTO tontine = tontineDTO.get();

        // Vérifier que la suppression a été approuvée par le gérant
        if (tontine.getSuppressionApprouvee() == null || !tontine.getSuppressionApprouvee()) {
            throw new BadRequestAlertException("La suppression n'a pas été approuvée par le gérant", ENTITY_NAME, "not_approved");
        }

        // Récupérer la tontine complète avec toutes ses relations (y compris les clients)
        com.memoire.miabefinance.domain.Tontine tontineEntity = tontineRepository
            .findOneWithEagerRelationships(id)
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));

        // Créer un enregistrement dans l'historique avant la suppression
        HistoriqueSupressionDTO historique = new HistoriqueSupressionDTO();
        historique.setDateSuppression(LocalDate.now());
        historique.setTypeEntite("Tontine");
        historique.setEntiteId(tontine.getId());
        historique.setNomEntite(tontine.getNom());

        // Construire les détails de la tontine
        StringBuilder details = new StringBuilder();
        details.append("Nom: ").append(tontine.getNom()).append("; ");
        if (tontine.getMontantPeriodique() != null) {
            details.append("Montant périodique: ").append(tontine.getMontantPeriodique()).append("; ");
        }
        if (tontine.getDateDebut() != null) {
            details.append("Date début: ").append(tontine.getDateDebut()).append("; ");
        }
        if (tontine.getDateFin() != null) {
            details.append("Date fin: ").append(tontine.getDateFin()).append("; ");
        }
        if (tontine.getAgence() != null && tontine.getAgence().getNom() != null) {
            details.append("Agence: ").append(tontine.getAgence().getNom());
        }

        historique.setDetailsEntite(details.toString());
        historique.setMotifSuppression(tontine.getMotifDemandeSuppression());
        historique.setDateDemandeSuppression(tontine.getDateDemandeSuppression());
        historique.setDateValidationGerant(tontine.getDateTraitementSuppression());
        historique.setDateValidationAgent(LocalDate.now());
        historique.setAgentDemandeur(tontine.getAgentDemandeurSuppression());
        historique.setGerantValidateur(tontine.getGerantValidateur());

        // Sauvegarder l'historique
        historiqueSupressionService.save(historique);

        // 1. Supprimer les statuts de paiement liés à cette tontine
        statutPaiementTontineRepository.deleteByTontineId(id);

        // 2. Supprimer les paiements liés à cette tontine
        paiementRepository.deleteByTontineId(id);

        // 3. Supprimer les transactions liées à cette tontine
        transactionRepository.deleteByTontineId(id);

        // 4. Supprimer les demandes de modification liées à cette tontine
        demandeModificationTontineRepository.deleteByTontineId(id);

        // 5. Supprimer les demandes d'adhésion liées à cette tontine
        demandeAdhesionRepository.deleteByTontineId(id);

        // 6. Supprimer les relations many-to-many avec les clients (bidirectionnel)
        // Supprimer la référence de la tontine dans chaque client
        tontineEntity
            .getClients()
            .forEach(client -> {
                client.getTontines().remove(tontineEntity);
            });
        // Vider la collection de clients de la tontine
        tontineEntity.getClients().clear();
        tontineRepository.save(tontineEntity);

        // 7. Finalement, supprimer la tontine
        tontineService.delete(id);

        return ResponseEntity.noContent()
            .headers(HeaderUtil.createAlert(applicationName, "Suppression définitive effectuée avec succès", id.toString()))
            .build();
    }
}

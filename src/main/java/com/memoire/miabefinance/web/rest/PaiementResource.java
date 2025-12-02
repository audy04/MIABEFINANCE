package com.memoire.miabefinance.web.rest;

import com.memoire.miabefinance.repository.AgentRepository;
import com.memoire.miabefinance.repository.ClientRepository;
import com.memoire.miabefinance.security.SecurityUtils;
import com.memoire.miabefinance.service.PaiementService;
import com.memoire.miabefinance.service.dto.PaiementDTO;
import com.memoire.miabefinance.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.memoire.miabefinance.domain.Paiement}.
 */
@RestController
@RequestMapping("/api/paiements")
public class PaiementResource {

    private static final Logger log = LoggerFactory.getLogger(PaiementResource.class);

    private static final String ENTITY_NAME = "paiement";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final PaiementService paiementService;
    private final AgentRepository agentRepository;
    private final ClientRepository clientRepository;

    public PaiementResource(PaiementService paiementService, AgentRepository agentRepository, ClientRepository clientRepository) {
        this.paiementService = paiementService;
        this.agentRepository = agentRepository;
        this.clientRepository = clientRepository;
    }

    /**
     * {@code POST  /paiements} : Create a new paiement.
     *
     * @param paiementDTO the paiementDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new paiementDTO, or with status {@code 400 (Bad Request)} if the paiement has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<PaiementDTO> createPaiement(@Valid @RequestBody PaiementDTO paiementDTO) throws URISyntaxException {
        log.debug("REST request to save Paiement : {}", paiementDTO);
        if (paiementDTO.getId() != null) {
            throw new BadRequestAlertException("A new paiement cannot already have an ID", ENTITY_NAME, "idexists");
        }

        paiementDTO = paiementService.save(paiementDTO);
        return ResponseEntity.created(new URI("/api/paiements/" + paiementDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, paiementDTO.getId().toString()))
            .body(paiementDTO);
    }

    /**
     * {@code POST  /paiements/initier} : Initiate a payment with FedaPay.
     *
     * @param paiementDTO the paiementDTO to initiate.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new paiementDTO with FedaPay transaction info.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/initier")
    public ResponseEntity<PaiementDTO> initierPaiement(@Valid @RequestBody PaiementDTO paiementDTO) throws URISyntaxException {
        log.debug("REST request to initiate Paiement : {}", paiementDTO);
        if (paiementDTO.getId() != null) {
            throw new BadRequestAlertException("A new paiement cannot already have an ID", ENTITY_NAME, "idexists");
        }

        paiementDTO = paiementService.initierPaiement(paiementDTO);
        return ResponseEntity.created(new URI("/api/paiements/" + paiementDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, paiementDTO.getId().toString()))
            .body(paiementDTO);
    }

    /**
     * {@code GET  /paiements/verifier/:transactionId} : Verify payment status.
     *
     * @param transactionId the FedaPay transaction ID.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated paiementDTO.
     */
    @GetMapping("/verifier/{transactionId}")
    public ResponseEntity<PaiementDTO> verifierPaiement(@PathVariable String transactionId) {
        log.debug("REST request to verify Paiement : {}", transactionId);
        PaiementDTO paiementDTO = paiementService.verifierStatutPaiement(transactionId);
        return ResponseEntity.ok().body(paiementDTO);
    }

    /**
     * {@code POST  /paiements/webhook} : Process FedaPay webhook.
     *
     * @param webhookData the webhook data from FedaPay.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)}.
     */
    @PostMapping("/webhook")
    public ResponseEntity<Void> webhookPaiement(@RequestBody String webhookData) {
        log.debug("REST request to process FedaPay webhook");
        paiementService.traiterWebhook(webhookData);
        return ResponseEntity.ok().build();
    }

    /**
     * {@code GET  /paiements/webhook} : Handle FedaPay return redirect for clients.
     * This endpoint receives the client after payment and redirects to the frontend success page.
     *
     * @param status the payment status from FedaPay.
     * @param id the FedaPay transaction ID.
     * @return Redirects to the frontend payment success page.
     */
    @GetMapping("/webhook")
    public ResponseEntity<Void> handleFedaPayReturn(
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String id
    ) {
        log.debug("FedaPay return redirect - status: {}, transaction_id: {}", status, id);

        // Si l'ID de transaction est fourni, rediriger vers la page de succès avec ce paramètre
        if (id != null && !id.isEmpty()) {
            String redirectUrl = "http://localhost:9000/#/paiement-succes?transaction_id=" + id;
            return ResponseEntity.status(302).header("Location", redirectUrl).build();
        }

        // Sinon rediriger vers la page de succès sans paramètre (elle affichera une erreur)
        String redirectUrl = "http://localhost:9000/#/paiement-succes";
        return ResponseEntity.status(302).header("Location", redirectUrl).build();
    }

    /**
     * {@code PUT  /paiements/:id} : Updates an existing paiement.
     *
     * @param id the id of the paiementDTO to save.
     * @param paiementDTO the paiementDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated paiementDTO,
     * or with status {@code 400 (Bad Request)} if the paiementDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the paiementDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<PaiementDTO> updatePaiement(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody PaiementDTO paiementDTO
    ) throws URISyntaxException {
        log.debug("REST request to update Paiement : {}, {}", id, paiementDTO);
        if (paiementDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, paiementDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!paiementService.findOne(id).isPresent()) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        paiementDTO = paiementService.update(paiementDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, paiementDTO.getId().toString()))
            .body(paiementDTO);
    }

    /**
     * {@code PATCH  /paiements/:id} : Partial updates given fields of an existing paiement, field will ignore if it is null
     *
     * @param id the id of the paiementDTO to save.
     * @param paiementDTO the paiementDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated paiementDTO,
     * or with status {@code 400 (Bad Request)} if the paiementDTO is not valid,
     * or with status {@code 404 (Not Found)} if the paiementDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the paiementDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<PaiementDTO> partialUpdatePaiement(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody PaiementDTO paiementDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update Paiement partially : {}, {}", id, paiementDTO);
        if (paiementDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, paiementDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!paiementService.findOne(id).isPresent()) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<PaiementDTO> result = paiementService.partialUpdate(paiementDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, paiementDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /paiements} : get all the paiements.
     * Filtre selon le rôle de l'utilisateur:
     * - CLIENT: uniquement ses propres paiements
     * - AGENT: uniquement les paiements de ses clients
     * - GERANT/ADMIN: tous les paiements
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of paiements in body.
     */
    @GetMapping("")
    public List<PaiementDTO> getAllPaiements() {
        log.debug("REST request to get all Paiements");

        String currentLogin = SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new RuntimeException("User not found"));

        // Si l'utilisateur est un CLIENT, filtrer uniquement ses paiements
        if (SecurityUtils.hasCurrentUserThisAuthority("ROLE_CLIENT")) {
            return clientRepository
                .findOneByUserLogin(currentLogin)
                .map(client -> {
                    log.debug("Filtering paiements for client: {}", client.getId());
                    return paiementService.findByClientId(client.getId());
                })
                .orElseThrow(() -> new RuntimeException("Client not found for user: " + currentLogin));
        }

        // Si l'utilisateur est un AGENT, filtrer uniquement les paiements de ses clients
        if (SecurityUtils.hasCurrentUserThisAuthority("ROLE_AGENT")) {
            return agentRepository
                .findOneByUserLogin(currentLogin)
                .map(agent -> {
                    log.debug("Filtering paiements for agent's clients: {}", agent.getId());
                    return paiementService.findByAgentId(agent.getId());
                })
                .orElseThrow(() -> new RuntimeException("Agent not found for user: " + currentLogin));
        }

        // Sinon (GERANT, ADMIN), retourner tous les paiements
        return paiementService.findAll();
    }

    /**
     * {@code GET  /paiements/client/:clientId} : get all paiements for a client.
     *
     * @param clientId the id of the client.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of paiements in body.
     */
    @GetMapping("/client/{clientId}")
    public List<PaiementDTO> getPaiementsByClient(@PathVariable Long clientId) {
        log.debug("REST request to get Paiements for client : {}", clientId);
        return paiementService.findByClientId(clientId);
    }

    /**
     * {@code GET  /paiements/tontine/:tontineId} : get all paiements for a tontine.
     *
     * @param tontineId the id of the tontine.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of paiements in body.
     */
    @GetMapping("/tontine/{tontineId}")
    public List<PaiementDTO> getPaiementsByTontine(@PathVariable Long tontineId) {
        log.debug("REST request to get Paiements for tontine : {}", tontineId);
        return paiementService.findByTontineId(tontineId);
    }

    /**
     * {@code GET  /paiements/:id} : get the "id" paiement.
     *
     * @param id the id of the paiementDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the paiementDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PaiementDTO> getPaiement(@PathVariable("id") Long id) {
        log.debug("REST request to get Paiement : {}", id);
        Optional<PaiementDTO> paiementDTO = paiementService.findOne(id);
        return ResponseUtil.wrapOrNotFound(paiementDTO);
    }

    /**
     * {@code DELETE  /paiements/:id} : delete the "id" paiement.
     *
     * @param id the id of the paiementDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePaiement(@PathVariable("id") Long id) {
        log.debug("REST request to delete Paiement : {}", id);
        paiementService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /paiements/_search?query=:query} : search for the paiement corresponding
     * to the query.
     *
     * @param query the query of the paiement search.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public List<PaiementDTO> searchPaiements(@RequestParam("query") String query) {
        log.debug("REST request to search Paiements for query {}", query);
        return paiementService.search(query);
    }
}

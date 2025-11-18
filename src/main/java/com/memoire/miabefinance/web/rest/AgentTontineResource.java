package com.memoire.miabefinance.web.rest;

import com.memoire.miabefinance.service.AgentTontineService;
import com.memoire.miabefinance.service.dto.DemandeAdhesionDTO;
import com.memoire.miabefinance.service.dto.DemandeSuppressionDTO;
import com.memoire.miabefinance.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;

/**
 * REST controller for Agent Tontine operations.
 */
@RestController
@RequestMapping("/api/agent")
public class AgentTontineResource {

    private static final Logger LOG = LoggerFactory.getLogger(AgentTontineResource.class);

    private static final String ENTITY_NAME = "agentTontine";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final AgentTontineService agentTontineService;

    public AgentTontineResource(AgentTontineService agentTontineService) {
        this.agentTontineService = agentTontineService;
    }

    /**
     * {@code GET  /agent/demandes-adhesion/:agentId} : Get all demandes d'adhésion en attente for an agent.
     *
     * @param agentId the ID of the agent
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of demandes d'adhésion in body.
     */
    @GetMapping("/demandes-adhesion/{agentId}")
    public ResponseEntity<List<DemandeAdhesionDTO>> getDemandesAdhesionEnAttente(@PathVariable Long agentId) {
        LOG.debug("REST request to get demandes d'adhésion en attente for Agent : {}", agentId);
        List<DemandeAdhesionDTO> demandes = agentTontineService.getDemandesAdhesionEnAttente(agentId);
        return ResponseEntity.ok().body(demandes);
    }

    /**
     * {@code PUT  /agent/demandes-adhesion/:demandeId/approuver} : Approve a demande d'adhésion.
     *
     * @param demandeId the ID of the demande
     * @param agentId the ID of the agent
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated demande d'adhésion.
     */
    @PutMapping("/demandes-adhesion/{demandeId}/approuver")
    public ResponseEntity<DemandeAdhesionDTO> approuverDemandeAdhesion(@PathVariable Long demandeId, @RequestParam Long agentId) {
        LOG.debug("REST request to approve DemandeAdhesion : {} by Agent : {}", demandeId, agentId);
        DemandeAdhesionDTO result = agentTontineService.approuverDemandeAdhesion(demandeId, agentId);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, "demandeAdhesion", demandeId.toString()))
            .body(result);
    }

    /**
     * {@code PUT  /agent/demandes-adhesion/:demandeId/rejeter} : Reject a demande d'adhésion.
     *
     * @param demandeId the ID of the demande
     * @param agentId the ID of the agent
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated demande d'adhésion.
     */
    @PutMapping("/demandes-adhesion/{demandeId}/rejeter")
    public ResponseEntity<DemandeAdhesionDTO> rejeterDemandeAdhesion(@PathVariable Long demandeId, @RequestParam Long agentId) {
        LOG.debug("REST request to reject DemandeAdhesion : {} by Agent : {}", demandeId, agentId);
        DemandeAdhesionDTO result = agentTontineService.rejeterDemandeAdhesion(demandeId, agentId);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, "demandeAdhesion", demandeId.toString()))
            .body(result);
    }

    /**
     * {@code POST  /agent/tontines/:tontineId/demander-suppression} : Request deletion of a tontine.
     *
     * @param tontineId the ID of the tontine
     * @param agentId the ID of the agent
     * @param motif the reason for deletion
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new demande de suppression.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/tontines/{tontineId}/demander-suppression")
    public ResponseEntity<DemandeSuppressionDTO> demanderSuppressionTontine(
        @PathVariable Long tontineId,
        @RequestParam Long agentId,
        @RequestParam String motif
    ) throws URISyntaxException {
        LOG.debug("REST request to delete Tontine : {} by Agent : {}", tontineId, agentId);
        DemandeSuppressionDTO result = agentTontineService.demanderSuppressionTontine(tontineId, agentId, motif);
        return ResponseEntity.created(new URI("/api/agent/demandes-suppression/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, "demandeSuppression", result.getId().toString()))
            .body(result);
    }

    /**
     * {@code GET  /agent/demandes-suppression/:agentId} : Get all demandes de suppression for an agent.
     *
     * @param agentId the ID of the agent
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of demandes de suppression in body.
     */
    @GetMapping("/demandes-suppression/{agentId}")
    public ResponseEntity<List<DemandeSuppressionDTO>> getDemandesSuppression(@PathVariable Long agentId) {
        LOG.debug("REST request to get demandes de suppression for Agent : {}", agentId);
        List<DemandeSuppressionDTO> demandes = agentTontineService.getDemandesSuppression(agentId);
        return ResponseEntity.ok().body(demandes);
    }
}

package com.memoire.miabefinance.web.rest;

import com.memoire.miabefinance.service.AgentTontineService;
import com.memoire.miabefinance.service.dto.DemandeAdhesionDTO;
import com.memoire.miabefinance.web.rest.errors.BadRequestAlertException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.memoire.miabefinance.web.rest.util.HeaderUtil;

/**
 * REST controller for Agent Tontine operations.
 */
@RestController
@RequestMapping("/api/agent")
public class AgentTontineResource {

    private static final Logger LOG = LoggerFactory.getLogger(AgentTontineResource.class);

    private static final String ENTITY_NAME = "agentTontine";

    @Value("${application.client-app-name}")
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
     * @param justificatif the reason for rejection
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated demande d'adhésion.
     */
    @PutMapping("/demandes-adhesion/{demandeId}/rejeter")
    public ResponseEntity<DemandeAdhesionDTO> rejeterDemandeAdhesion(
        @PathVariable Long demandeId,
        @RequestParam Long agentId,
        @RequestParam String justificatif
    ) {
        LOG.debug("REST request to reject DemandeAdhesion : {} by Agent : {} with justificatif: {}", demandeId, agentId, justificatif);
        DemandeAdhesionDTO result = agentTontineService.rejeterDemandeAdhesion(demandeId, agentId, justificatif);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, "demandeAdhesion", demandeId.toString()))
            .body(result);
    }
    /*
     * NOTE: Les endpoints de gestion des demandes de suppression ont été déplacés vers
     * TontineResource et DemandeAdhesionResource. On utilise maintenant l'approche simplifiée
     * avec les champs de suppression directement dans les entités Tontine et DemandeAdhesion.
     *
     * Voir:
     * - POST /api/tontines/{id}/demander-suppression
     * - POST /api/demande-adhesions/{id}/demander-suppression
     * - GET /api/tontines/demandes-suppression-en-attente
     * - GET /api/demande-adhesions/demandes-suppression-en-attente
     */
}

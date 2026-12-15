package com.memoire.miabefinance.web.rest;

import com.memoire.miabefinance.domain.enumeration.ActionDesactivation;
import com.memoire.miabefinance.service.*;
import com.memoire.miabefinance.service.dto.*;
import com.memoire.miabefinance.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.memoire.miabefinance.web.rest.util.HeaderUtil;

/**
 * REST controller pour le dashboard agent complet.
 */
@RestController
@RequestMapping("/api/agent")
public class AgentDashboardCompleteResource {

    private static final Logger log = LoggerFactory.getLogger(AgentDashboardCompleteResource.class);

    private static final String ENTITY_NAME = "agentDashboard";

    @Value("${application.client-app-name}")
    private String applicationName;

    private final AgentDashboardCompleteService agentDashboardCompleteService;
    private final TontineDetailService tontineDetailService;

    public AgentDashboardCompleteResource(
        AgentDashboardCompleteService agentDashboardCompleteService,
        TontineDetailService tontineDetailService
    ) {
        this.agentDashboardCompleteService = agentDashboardCompleteService;
        this.tontineDetailService = tontineDetailService;
    }

    /**
     * {@code GET  /dashboard/:agentId} : Récupère le dashboard complet d'un agent.
     */
    @GetMapping("/dashboard/{agentId}")
    @PreAuthorize("hasAuthority('ROLE_AGENT')")
    public ResponseEntity<AgentDashboardDTO> getDashboard(@PathVariable("agentId") Long agentId) {
        log.debug("REST request to get Agent Dashboard : {}", agentId);
        AgentDashboardDTO dashboard = agentDashboardCompleteService.getDashboard(agentId);
        return ResponseEntity.ok().body(dashboard);
    }

    /**
     * {@code GET  /demandes-pret/:agentId} : Récupère les demandes de prêt en attente.
     */
    @GetMapping("/demandes-pret/{agentId}")
    @PreAuthorize("hasAuthority('ROLE_AGENT')")
    public ResponseEntity<List<PretDTO>> getDemandesPretEnAttente(@PathVariable("agentId") Long agentId) {
        log.debug("REST request to get demandes prêt for Agent : {}", agentId);
        List<PretDTO> demandes = agentDashboardCompleteService.getDemandesPretEnAttente(agentId);
        return ResponseEntity.ok().body(demandes);
    }

    /**
     * {@code PUT  /demandes-pret/:pretId/traiter} : Traite une demande de prêt.
     */
    @PutMapping("/demandes-pret/{pretId}/traiter")
    @PreAuthorize("hasAuthority('ROLE_AGENT')")
    public ResponseEntity<PretDTO> traiterDemandePret(
        @PathVariable("pretId") Long pretId,
        @RequestParam("agentId") Long agentId,
        @RequestParam("accepte") boolean accepte,
        @RequestParam("justification") String justification
    ) {
        log.debug("REST request to traiter demande prêt : {} by agent {}", pretId, agentId);
        PretDTO result = agentDashboardCompleteService.traiterDemandePret(pretId, agentId, accepte, justification);
        return ResponseEntity.ok().body(result);
    }

    /**
     * {@code POST  /clients} : Crée un nouveau client avec génération auto du numéro de compte.
     */
    @PostMapping("/clients")
    @PreAuthorize("hasAuthority('ROLE_AGENT')")
    public ResponseEntity<ClientDTO> creerClient(@Valid @RequestBody ClientDTO clientDTO, @RequestParam("agentId") Long agentId)
        throws URISyntaxException {
        log.debug("REST request to create Client by Agent : {}", clientDTO);
        if (clientDTO.getId() != null) {
            throw new BadRequestAlertException("A new client cannot already have an ID", ENTITY_NAME, "idexists");
        }
        ClientDTO result = agentDashboardCompleteService.creerClient(clientDTO, agentId);
        return ResponseEntity.created(new URI("/api/agent/clients/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, "client", result.getId().toString()))
            .body(result);
    }

    /**
     * {@code POST  /tontines/:tontineId/demande-modification} : Demande modification tontine.
     */
    @PostMapping("/tontines/{tontineId}/demande-modification")
    @PreAuthorize("hasAuthority('ROLE_AGENT')")
    public ResponseEntity<DemandeModificationTontineDTO> demanderModificationTontine(
        @PathVariable("tontineId") Long tontineId,
        @RequestParam("agentId") Long agentId,
        @RequestParam("motif") String motif
    ) throws URISyntaxException {
        log.debug("REST request to demander modification tontine : {} by agent {}", tontineId, agentId);
        DemandeModificationTontineDTO result = agentDashboardCompleteService.demanderModificationTontine(tontineId, agentId, motif);
        return ResponseEntity.created(new URI("/api/agent/demandes-modification/" + result.getId()))
            .headers(HeaderUtil.createAlert(applicationName, "Demande de modification envoyée au gérant", tontineId.toString()))
            .body(result);
    }

    /**
     * {@code POST  /clients/:clientId/demande-desactivation} : Demande désactivation/réactivation client.
     */
    @PostMapping("/clients/{clientId}/demande-desactivation")
    @PreAuthorize("hasAuthority('ROLE_AGENT')")
    public ResponseEntity<DemandeDesactivationClientDTO> demanderDesactivationClient(
        @PathVariable("clientId") Long clientId,
        @RequestParam("agentId") Long agentId,
        @RequestParam("motif") String motif,
        @RequestParam("action") ActionDesactivation action
    ) throws URISyntaxException {
        log.debug("REST request to demander désactivation client : {} by agent {}", clientId, agentId);
        DemandeDesactivationClientDTO result = agentDashboardCompleteService.demanderDesactivationClient(clientId, agentId, motif, action);
        return ResponseEntity.created(new URI("/api/agent/demandes-desactivation/" + result.getId()))
            .headers(HeaderUtil.createAlert(applicationName, "Demande envoyée au gérant", clientId.toString()))
            .body(result);
    }

    /**
     * {@code GET  /tontines/:tontineId/details} : Récupère les détails d'une tontine avec participants.
     */
    @GetMapping("/tontines/{tontineId}/details")
    @PreAuthorize("hasAuthority('ROLE_AGENT')")
    public ResponseEntity<TontineDetailDTO> getDetailsAvecParticipants(@PathVariable("tontineId") Long tontineId) {
        log.debug("REST request to get Tontine details with participants : {}", tontineId);
        TontineDetailDTO details = tontineDetailService.getDetailsAvecParticipants(tontineId);
        return ResponseEntity.ok().body(details);
    }

    /**
     * {@code GET  /tontines} : Récupère les tontines créées par l'agence de l'agent.
     */
    @GetMapping("/tontines")
    @PreAuthorize("hasAuthority('ROLE_AGENT')")
    public ResponseEntity<List<TontineDTO>> getTontinesCrees(@RequestParam("agentId") Long agentId) {
        log.debug("REST request to get Tontines for Agent : {}", agentId);
        List<TontineDTO> tontines = agentDashboardCompleteService.getTontinesCrees(agentId);
        return ResponseEntity.ok().body(tontines);
    }
}

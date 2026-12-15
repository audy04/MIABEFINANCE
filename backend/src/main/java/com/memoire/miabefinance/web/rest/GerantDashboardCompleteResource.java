package com.memoire.miabefinance.web.rest;

import com.memoire.miabefinance.domain.*;
import com.memoire.miabefinance.service.*;
import com.memoire.miabefinance.service.dto.*;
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
 * REST controller pour le dashboard gérant complet.
 */
@RestController
@RequestMapping("/api/gerant")
public class GerantDashboardCompleteResource {

    private static final Logger log = LoggerFactory.getLogger(GerantDashboardCompleteResource.class);

    @Value("${application.client-app-name}")
    private String applicationName;

    private final GerantDashboardCompleteService gerantDashboardCompleteService;

    public GerantDashboardCompleteResource(GerantDashboardCompleteService gerantDashboardCompleteService) {
        this.gerantDashboardCompleteService = gerantDashboardCompleteService;
    }

    /**
     * {@code GET  /tontines} : Récupère toutes les tontines.
     */
    @GetMapping("/tontines")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<List<TontineDTO>> getToutesLesTontines() {
        log.debug("REST request to get all Tontines");
        List<TontineDTO> tontines = gerantDashboardCompleteService.getToutesLesTontines();
        return ResponseEntity.ok().body(tontines);
    }

    /**
     * {@code GET  /agents} : Récupère tous les agents.
     */
    @GetMapping("/agents")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<List<AgentDTO>> getTousLesAgents() {
        log.debug("REST request to get all Agents");
        List<AgentDTO> agents = gerantDashboardCompleteService.getTousLesAgents();
        return ResponseEntity.ok().body(agents);
    }

    /**
     * {@code GET  /agences} : Récupère toutes les agences.
     */
    @GetMapping("/agences")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<List<AgenceDTO>> getToutesLesAgences() {
        log.debug("REST request to get all Agences");
        List<AgenceDTO> agences = gerantDashboardCompleteService.getToutesLesAgences();
        return ResponseEntity.ok().body(agences);
    }

    /**
     * {@code GET  /clients} : Récupère tous les clients.
     */
    @GetMapping("/clients")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<List<ClientDTO>> getTousLesClients() {
        log.debug("REST request to get all Clients");
        List<ClientDTO> clients = gerantDashboardCompleteService.getTousLesClients();
        return ResponseEntity.ok().body(clients);
    }

    /**
     * {@code GET  /demandes-modification} : Récupère les demandes de modification en attente.
     */
    @GetMapping("/demandes-modification")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<List<DemandeModificationTontine>> getDemandesModificationEnAttente() {
        log.debug("REST request to get demandes modification en attente");
        List<DemandeModificationTontine> demandes = gerantDashboardCompleteService.getDemandesModificationEnAttente();
        return ResponseEntity.ok().body(demandes);
    }

    /**
     * {@code PUT  /demandes-modification/:demandeId/traiter} : Traite une demande de modification.
     */
    @PutMapping("/demandes-modification/{demandeId}/traiter")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<Void> traiterDemandeModification(
        @PathVariable("demandeId") Long demandeId,
        @RequestParam("gerantId") Long gerantId,
        @RequestParam("approuve") boolean approuve
    ) {
        log.debug("REST request to traiter demande modification : {}", demandeId);
        gerantDashboardCompleteService.traiterDemandeModificationTontine(demandeId, gerantId, approuve);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createAlert(applicationName, "Demande traitée avec succès", demandeId.toString()))
            .build();
    }

    /**
     * {@code GET  /demandes-desactivation} : Récupère les demandes de désactivation en attente.
     */
    @GetMapping("/demandes-desactivation")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<List<DemandeDesactivationClient>> getDemandesDesactivationEnAttente() {
        log.debug("REST request to get demandes désactivation en attente");
        List<DemandeDesactivationClient> demandes = gerantDashboardCompleteService.getDemandesDesactivationEnAttente();
        return ResponseEntity.ok().body(demandes);
    }

    /**
     * {@code PUT  /demandes-desactivation/:demandeId/traiter} : Traite une demande de désactivation.
     */
    @PutMapping("/demandes-desactivation/{demandeId}/traiter")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<Void> traiterDemandeDesactivation(
        @PathVariable("demandeId") Long demandeId,
        @RequestParam("gerantId") Long gerantId,
        @RequestParam("approuve") boolean approuve
    ) {
        log.debug("REST request to traiter demande désactivation : {}", demandeId);
        gerantDashboardCompleteService.traiterDemandeDesactivationClient(demandeId, gerantId, approuve);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createAlert(applicationName, "Demande traitée avec succès", demandeId.toString()))
            .build();
    }

    /**
     * {@code POST  /agences} : Crée une nouvelle agence.
     */
    @PostMapping("/agences")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<AgenceDTO> creerAgence(@RequestBody AgenceDTO agenceDTO, @RequestParam("gerantId") Long gerantId)
        throws URISyntaxException {
        log.debug("REST request to create Agence by Gerant : {}", agenceDTO);
        AgenceDTO result = gerantDashboardCompleteService.creerAgence(agenceDTO, gerantId);
        return ResponseEntity.created(new URI("/api/gerant/agences/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, "agence", result.getId().toString()))
            .body(result);
    }

    /**
     * {@code POST  /agents/:agentId/affecter/:agenceId} : Affecte un agent à une agence.
     */
    @PostMapping("/agents/{agentId}/affecter/{agenceId}")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<Void> affecterAgentAgence(
        @PathVariable("agentId") Long agentId,
        @PathVariable("agenceId") Long agenceId,
        @RequestParam("gerantId") Long gerantId
    ) {
        log.debug("REST request to affecter Agent {} to Agence {}", agentId, agenceId);
        gerantDashboardCompleteService.affecterAgentAgence(agentId, agenceId, gerantId);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createAlert(applicationName, "Agent affecté avec succès", agentId.toString()))
            .build();
    }

    /**
     * {@code GET  /agences/:agenceId/historique} : Récupère l'historique d'une agence.
     */
    @GetMapping("/agences/{agenceId}/historique")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<List<HistoriqueAgence>> getHistoriqueAgence(@PathVariable("agenceId") Long agenceId) {
        log.debug("REST request to get historique for Agence : {}", agenceId);
        List<HistoriqueAgence> historique = gerantDashboardCompleteService.getHistoriqueAgence(agenceId);
        return ResponseEntity.ok().body(historique);
    }

    /**
     * {@code GET  /demandes-suppression} : Récupère les demandes de suppression en attente.
     */
    @GetMapping("/demandes-suppression")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<List<DemandeSuppression>> getDemandesSuppressionEnAttente() {
        log.debug("REST request to get demandes suppression en attente");
        List<DemandeSuppression> demandes = gerantDashboardCompleteService.getDemandesSuppressionEnAttente();
        return ResponseEntity.ok().body(demandes);
    }

    /**
     * {@code PUT  /demandes-suppression/:demandeId/approuver} : Approuve une demande de suppression.
     */
    @PutMapping("/demandes-suppression/{demandeId}/approuver")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<Void> approuverDemandeSuppression(
        @PathVariable("demandeId") Long demandeId,
        @RequestParam("gerantId") Long gerantId
    ) {
        log.debug("REST request to approve demande suppression : {}", demandeId);
        gerantDashboardCompleteService.approuverDemandeSuppression(demandeId, gerantId);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createAlert(applicationName, "Demande de suppression approuvée", demandeId.toString()))
            .build();
    }

    /**
     * {@code PUT  /demandes-suppression/:demandeId/rejeter} : Rejette une demande de suppression.
     */
    @PutMapping("/demandes-suppression/{demandeId}/rejeter")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<Void> rejeterDemandeSuppression(
        @PathVariable("demandeId") Long demandeId,
        @RequestParam("gerantId") Long gerantId
    ) {
        log.debug("REST request to reject demande suppression : {}", demandeId);
        gerantDashboardCompleteService.rejeterDemandeSuppression(demandeId, gerantId);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createAlert(applicationName, "Demande de suppression rejetée", demandeId.toString()))
            .build();
    }
}

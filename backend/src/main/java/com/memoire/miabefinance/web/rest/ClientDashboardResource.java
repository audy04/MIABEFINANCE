package com.memoire.miabefinance.web.rest;

import com.memoire.miabefinance.service.ClientDashboardService;
import com.memoire.miabefinance.service.dto.ClientDashboardDTO;
import com.memoire.miabefinance.service.dto.DemandeAdhesionDTO;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.memoire.miabefinance.web.rest.util.HeaderUtil;
import com.memoire.miabefinance.web.rest.util.ResponseUtil;

/**
 * REST controller for managing Client Dashboard.
 */
@RestController
@RequestMapping("/api/client")
public class ClientDashboardResource {

    private static final Logger LOG = LoggerFactory.getLogger(ClientDashboardResource.class);

    @Value("${application.client-app-name}")
    private String applicationName;

    private final ClientDashboardService clientDashboardService;

    public ClientDashboardResource(ClientDashboardService clientDashboardService) {
        this.clientDashboardService = clientDashboardService;
    }

    /**
     * {@code GET  /client/dashboard} : get the dashboard data for the current client.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the dashboard data in body.
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ClientDashboardDTO> getClientDashboard() {
        LOG.debug("REST request to get Client Dashboard");
        Optional<ClientDashboardDTO> dashboardDTO = clientDashboardService.getCurrentClientDashboard();
        return ResponseUtil.wrapOrNotFound(dashboardDTO);
    }

    /**
     * {@code GET  /client/mes-tontines} : get all tontines for the current client.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of tontines in body.
     */
    @GetMapping("/mes-tontines")
    public ResponseEntity<?> getMesTontines() {
        LOG.debug("REST request to get mes tontines for current client");
        return ResponseEntity.ok(clientDashboardService.getMesTontines());
    }

    /**
     * {@code GET  /client/tontines-disponibles} : get all available tontines for the current client.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of available tontines in body.
     */
    @GetMapping("/tontines-disponibles")
    public ResponseEntity<?> getTontinesDisponibles() {
        LOG.debug("REST request to get tontines disponibles for current client");
        return ResponseEntity.ok(clientDashboardService.getTontinesDisponibles());
    }

    /**
     * {@code GET  /client/mes-demandes-adhesion} : get all demandes d'adhesion for the current client.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of demandes in body.
     */
    @GetMapping("/mes-demandes-adhesion")
    public ResponseEntity<?> getMesDemandesAdhesion() {
        LOG.debug("REST request to get mes demandes adhesion for current client");
        return ResponseEntity.ok(clientDashboardService.getMesDemandesAdhesion());
    }

    /**
     * {@code GET  /client/mes-prets} : get all prets for the current client.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of prets in body.
     */
    @GetMapping("/mes-prets")
    public ResponseEntity<?> getMesPrets() {
        LOG.debug("REST request to get mes prets for current client");
        return ResponseEntity.ok(clientDashboardService.getMesPrets());
    }

    /**
     * {@code POST  /client/:clientId/tontines/:tontineId/demande-adhesion} : Create a demande d'adhésion for a tontine.
     *
     * @param clientId the ID of the client
     * @param tontineId the ID of the tontine
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new demande d'adhésion.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/{clientId}/tontines/{tontineId}/demande-adhesion")
    public ResponseEntity<DemandeAdhesionDTO> creerDemandeAdhesion(@PathVariable Long clientId, @PathVariable Long tontineId)
        throws URISyntaxException {
        LOG.debug("REST request to create DemandeAdhesion for Client : {} and Tontine : {}", clientId, tontineId);
        DemandeAdhesionDTO result = clientDashboardService.creerDemandeAdhesion(clientId, tontineId);
        return ResponseEntity.created(new URI("/api/client/" + clientId + "/demande-adhesion/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, "demandeAdhesion", result.getId().toString()))
            .body(result);
    }
}

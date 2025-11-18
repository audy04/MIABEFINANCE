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
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing Client Dashboard.
 */
@RestController
@RequestMapping("/api/client")
public class ClientDashboardResource {

    private static final Logger LOG = LoggerFactory.getLogger(ClientDashboardResource.class);

    @Value("${jhipster.clientApp.name}")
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

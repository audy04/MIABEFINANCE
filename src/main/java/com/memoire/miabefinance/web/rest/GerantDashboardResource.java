package com.memoire.miabefinance.web.rest;

import com.memoire.miabefinance.service.GerantDashboardService;
import com.memoire.miabefinance.service.dto.DemandeSuppressionDTO;
import com.memoire.miabefinance.service.dto.TontineDTO;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;

/**
 * REST controller for Gerant Dashboard operations.
 */
@RestController
@RequestMapping("/api/gerant")
public class GerantDashboardResource {

    private static final Logger LOG = LoggerFactory.getLogger(GerantDashboardResource.class);

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final GerantDashboardService gerantDashboardService;

    public GerantDashboardResource(GerantDashboardService gerantDashboardService) {
        this.gerantDashboardService = gerantDashboardService;
    }

    /**
     * {@code GET  /gerant/tontines/vue-ensemble} : Get all tontines with their details (vue d'ensemble).
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of tontines in body.
     */
    @GetMapping("/tontines/vue-ensemble")
    public ResponseEntity<List<TontineDTO>> getAllTontinesVueEnsemble() {
        LOG.debug("REST request to get all tontines for Gerant vue d'ensemble");
        List<TontineDTO> tontines = gerantDashboardService.getAllTontinesVueEnsemble();
        return ResponseEntity.ok().body(tontines);
    }

    /**
     * {@code GET  /gerant/demandes-suppression/all} : Get all demandes de suppression (all statuses).
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of all demandes de suppression in body.
     */
    @GetMapping("/demandes-suppression/all")
    public ResponseEntity<List<DemandeSuppressionDTO>> getAllDemandesSuppression() {
        LOG.debug("REST request to get all demandes de suppression");
        List<DemandeSuppressionDTO> demandes = gerantDashboardService.getAllDemandesSuppression();
        return ResponseEntity.ok().body(demandes);
    }

    /**
     * {@code GET  /gerant/tontines/with-pending-deletion} : Get IDs of tontines with pending deletion requests.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of tontine IDs in body.
     */
    @GetMapping("/tontines/with-pending-deletion")
    public ResponseEntity<List<Long>> getTontinesAvecDemandeSuppressionEnAttente() {
        LOG.debug("REST request to get tontines with pending deletion requests");
        List<Long> tontineIds = gerantDashboardService.getTontinesAvecDemandeSuppressionEnAttente();
        return ResponseEntity.ok().body(tontineIds);
    }
}

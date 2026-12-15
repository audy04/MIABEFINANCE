package com.memoire.miabefinance.web.rest;

import com.memoire.miabefinance.service.GerantDashboardService;
import com.memoire.miabefinance.service.dto.AgenceDTO;
import com.memoire.miabefinance.service.dto.AgentDTO;
import com.memoire.miabefinance.service.dto.ClientDTO;
import com.memoire.miabefinance.service.dto.TontineDTO;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.memoire.miabefinance.web.rest.util.HeaderUtil;

/**
 * REST controller for Gerant Dashboard operations.
 * NOTE: Les endpoints principaux sont dans GerantDashboardCompleteResource.
 * Ce contrôleur contient uniquement des endpoints spécifiques non dupliqués.
 */
@RestController
@RequestMapping("/api/gerant-legacy")
public class GerantDashboardResource {

    private static final Logger LOG = LoggerFactory.getLogger(GerantDashboardResource.class);

    @Value("${application.client-app-name}")
    private String applicationName;

    private final GerantDashboardService gerantDashboardService;

    public GerantDashboardResource(GerantDashboardService gerantDashboardService) {
        this.gerantDashboardService = gerantDashboardService;
    }

    /**
     * {@code GET  /gerant-legacy/tontines/with-pending-deletion} : Get IDs of tontines with pending deletion requests.
     * NOTE: Deprecated - use GerantDashboardCompleteResource endpoints instead.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of tontine IDs in body.
     */
    @GetMapping("/tontines/with-pending-deletion")
    @Deprecated
    public ResponseEntity<List<Long>> getTontinesAvecDemandeSuppressionEnAttente() {
        LOG.debug("REST request to get tontines with pending deletion requests");
        List<Long> tontineIds = gerantDashboardService.getTontinesAvecDemandeSuppressionEnAttente();
        return ResponseEntity.ok().body(tontineIds);
    }
}

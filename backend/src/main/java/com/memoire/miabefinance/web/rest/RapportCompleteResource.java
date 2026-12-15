package com.memoire.miabefinance.web.rest;

import com.memoire.miabefinance.service.RapportService;
import com.memoire.miabefinance.service.dto.RapportDTO;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.memoire.miabefinance.web.rest.util.HeaderUtil;

/**
 * REST controller pour la gestion des rapports.
 */
@RestController
@RequestMapping("/api/rapports")
public class RapportCompleteResource {

    private static final Logger log = LoggerFactory.getLogger(RapportCompleteResource.class);

    @Value("${application.client-app-name}")
    private String applicationName;

    private final RapportService rapportService;

    public RapportCompleteResource(RapportService rapportService) {
        this.rapportService = rapportService;
    }

    /**
     * {@code POST  /agent/:agentId} : Génère un rapport d'activité pour un agent.
     */
    @PostMapping("/agent/{agentId}")
    @PreAuthorize("hasAnyAuthority('ROLE_AGENT', 'ROLE_GERANT')")
    public ResponseEntity<RapportDTO> genererRapportAgent(
        @PathVariable("agentId") Long agentId,
        @RequestParam("dateDebut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
        @RequestParam("dateFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin
    ) throws URISyntaxException {
        log.debug("REST request to generate rapport for Agent : {}", agentId);
        RapportDTO result = rapportService.genererRapportActiviteAgent(agentId, dateDebut, dateFin, false);
        return ResponseEntity.created(new URI("/api/rapports/" + result.getId()))
            .headers(HeaderUtil.createAlert(applicationName, "Rapport généré avec succès", agentId.toString()))
            .body(result);
    }

    /**
     * {@code POST  /gerant/:gerantId} : Génère un rapport d'activité pour un gérant.
     */
    @PostMapping("/gerant/{gerantId}")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<RapportDTO> genererRapportGerant(
        @PathVariable("gerantId") Long gerantId,
        @RequestParam("dateDebut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
        @RequestParam("dateFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin
    ) throws URISyntaxException {
        log.debug("REST request to generate rapport for Gerant : {}", gerantId);
        RapportDTO result = rapportService.genererRapportActiviteGerant(gerantId, dateDebut, dateFin, false);
        return ResponseEntity.created(new URI("/api/rapports/" + result.getId()))
            .headers(HeaderUtil.createAlert(applicationName, "Rapport généré avec succès", gerantId.toString()))
            .body(result);
    }

    /**
     * {@code POST  /financier} : Génère un rapport financier global.
     */
    @PostMapping("/financier")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<RapportDTO> genererRapportFinancier(
        @RequestParam("dateDebut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
        @RequestParam("dateFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin
    ) throws URISyntaxException {
        log.debug("REST request to generate rapport financier");
        RapportDTO result = rapportService.genererRapportFinancier(dateDebut, dateFin, false);
        return ResponseEntity.created(new URI("/api/rapports/" + result.getId()))
            .headers(HeaderUtil.createAlert(applicationName, "Rapport financier généré avec succès", ""))
            .body(result);
    }

    /**
     * {@code GET  /agent/:agentId} : Récupère les rapports d'un agent.
     */
    @GetMapping("/agent/{agentId}")
    @PreAuthorize("hasAnyAuthority('ROLE_AGENT', 'ROLE_GERANT')")
    public ResponseEntity<List<RapportDTO>> getRapportsAgent(@PathVariable("agentId") Long agentId) {
        log.debug("REST request to get rapports for Agent : {}", agentId);
        List<RapportDTO> rapports = rapportService.getRapportsAgent(agentId);
        return ResponseEntity.ok().body(rapports);
    }

    /**
     * {@code GET  /gerant/:gerantId} : Récupère les rapports d'un gérant.
     */
    @GetMapping("/gerant/{gerantId}")
    @PreAuthorize("hasAuthority('ROLE_GERANT')")
    public ResponseEntity<List<RapportDTO>> getRapportsGerant(@PathVariable("gerantId") Long gerantId) {
        log.debug("REST request to get rapports for Gerant : {}", gerantId);
        List<RapportDTO> rapports = rapportService.getRapportsGerant(gerantId);
        return ResponseEntity.ok().body(rapports);
    }
}

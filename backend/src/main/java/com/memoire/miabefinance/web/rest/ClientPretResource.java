package com.memoire.miabefinance.web.rest;

import com.memoire.miabefinance.domain.Client;
import com.memoire.miabefinance.domain.Pret;
import com.memoire.miabefinance.domain.enumeration.StatutPret;
import com.memoire.miabefinance.repository.ClientRepository;
import com.memoire.miabefinance.repository.PretRepository;
import com.memoire.miabefinance.security.SecurityUtils;
import com.memoire.miabefinance.service.dto.PretDTO;
import com.memoire.miabefinance.service.mapper.PretMapper;
import com.memoire.miabefinance.web.rest.errors.BadRequestAlertException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import com.memoire.miabefinance.web.rest.util.HeaderUtil;

/**
 * REST controller for managing Client Pret requests.
 */
@RestController
@RequestMapping("/api/client")
@Transactional
public class ClientPretResource {

    private static final Logger LOG = LoggerFactory.getLogger(ClientPretResource.class);

    private static final String ENTITY_NAME = "pret";

    @Value("${application.client-app-name}")
    private String applicationName;

    private final PretRepository pretRepository;
    private final ClientRepository clientRepository;
    private final PretMapper pretMapper;

    public ClientPretResource(PretRepository pretRepository, ClientRepository clientRepository, PretMapper pretMapper) {
        this.pretRepository = pretRepository;
        this.clientRepository = clientRepository;
        this.pretMapper = pretMapper;
    }

    /**
     * {@code POST  /pret} : Create a new pret for the authenticated client.
     *
     * @param pretDTO the pretDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new pretDTO.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/pret")
    @PreAuthorize("hasAuthority('ROLE_CLIENT')")
    public ResponseEntity<PretDTO> createPretDemande(@RequestBody PretDTO pretDTO) throws URISyntaxException {
        LOG.debug("REST request to save Pret for client : {}", pretDTO);

        if (pretDTO.getId() != null) {
            throw new BadRequestAlertException("A new pret cannot already have an ID", ENTITY_NAME, "idexists");
        }

        // Récupérer le client authentifié
        Optional<Client> clientOpt = SecurityUtils.getCurrentUserLogin().flatMap(clientRepository::findOneByUserLogin);

        if (clientOpt.isEmpty()) {
            throw new BadRequestAlertException("Client not found", ENTITY_NAME, "clientnotfound");
        }

        Client client = clientOpt.get();

        // Vérifier que le client a un agent
        if (client.getAgent() == null) {
            throw new BadRequestAlertException("Client must have an agent", ENTITY_NAME, "noagent");
        }

        // Créer le prêt
        Pret pret = new Pret();
        pret.setMontant(pretDTO.getMontant());
        pret.setDuree(pretDTO.getDuree());
        pret.setRaison(pretDTO.getRaison());
        pret.setGaranties(pretDTO.getGaranties());

        // Copier tous les champs additionnels du DTO
        pret.setPieceIdentite(pretDTO.getPieceIdentite());
        pret.setPhotoIdentite(pretDTO.getPhotoIdentite());
        pret.setPlanRemboursement(pretDTO.getPlanRemboursement());
        pret.setProfession(pretDTO.getProfession());
        pret.setEmployeur(pretDTO.getEmployeur());
        pret.setDocumentProfessionnel(pretDTO.getDocumentProfessionnel());
        pret.setRevenusMensuels(pretDTO.getRevenusMensuels());
        pret.setDocumentsRevenus(pretDTO.getDocumentsRevenus());
        pret.setAutresRevenus(pretDTO.getAutresRevenus());
        pret.setNomGarant1(pretDTO.getNomGarant1());
        pret.setPhotoGarant1(pretDTO.getPhotoGarant1());
        pret.setCniGarant1(pretDTO.getCniGarant1());
        pret.setTelephoneGarant1(pretDTO.getTelephoneGarant1());
        pret.setEmailGarant1(pretDTO.getEmailGarant1());
        pret.setNomGarant2(pretDTO.getNomGarant2());
        pret.setPhotoGarant2(pretDTO.getPhotoGarant2());
        pret.setCniGarant2(pretDTO.getCniGarant2());
        pret.setTelephoneGarant2(pretDTO.getTelephoneGarant2());
        pret.setEmailGarant2(pretDTO.getEmailGarant2());
        pret.setEngagementGarants(pretDTO.getEngagementGarants());
        pret.setCollateral(pretDTO.getCollateral());

        // Définir automatiquement les champs
        pret.setDatedemande(LocalDate.now());
        pret.setDateApproval(LocalDate.now()); // Temporaire, sera mise à jour lors de l'approbation
        pret.setStatut(StatutPret.EN_ATTENTE);
        pret.setTauxInteret(java.math.BigDecimal.ZERO); // Sera défini par l'agent
        pret.setClient(client);
        pret.setAgent(client.getAgent());

        // Générer une référence unique
        pret.setReference(generateReference());

        Pret result = pretRepository.save(pret);
        PretDTO resultDTO = pretMapper.toDto(result);

        return ResponseEntity.created(new URI("/api/client/pret/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(resultDTO);
    }

    /**
     * Generate a unique reference for the pret.
     *
     * @return the reference
     */
    private String generateReference() {
        // Génère un nombre basé sur le timestamp + un nombre aléatoire pour garantir l'unicité
        long timestamp = System.currentTimeMillis() % 1000000000; // 9 chiffres max
        int random = (int) (Math.random() * 1000); // 3 chiffres max
        return String.format("PRET-%d%03d", timestamp, random);
    }
}

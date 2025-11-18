package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.*;
import com.memoire.miabefinance.domain.enumeration.StatutPaiement;
import com.memoire.miabefinance.repository.*;
import com.memoire.miabefinance.service.dto.*;
import com.memoire.miabefinance.service.mapper.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service pour les détails des tontines avec participants et statuts de paiement.
 */
@Service
@Transactional(readOnly = true)
public class TontineDetailService {

    private static final Logger log = LoggerFactory.getLogger(TontineDetailService.class);

    private final TontineRepository tontineRepository;
    private final StatutPaiementTontineRepository statutPaiementTontineRepository;
    private final TontineMapper tontineMapper;

    public TontineDetailService(
        TontineRepository tontineRepository,
        StatutPaiementTontineRepository statutPaiementTontineRepository,
        TontineMapper tontineMapper
    ) {
        this.tontineRepository = tontineRepository;
        this.statutPaiementTontineRepository = statutPaiementTontineRepository;
        this.tontineMapper = tontineMapper;
    }

    /**
     * Récupère les détails complets d'une tontine avec ses participants et statuts de paiement.
     */
    public TontineDetailDTO getDetailsAvecParticipants(Long tontineId) {
        log.debug("Récupération des détails de la tontine : {}", tontineId);

        Tontine tontine = tontineRepository
            .findOneWithEagerRelationships(tontineId)
            .orElseThrow(() -> new RuntimeException("Tontine non trouvée"));

        TontineDetailDTO detailDTO = new TontineDetailDTO();
        detailDTO.setTontine(tontineMapper.toDto(tontine));

        // Récupérer les participants
        List<ParticipantTontineDTO> participants = new ArrayList<>();

        for (Client client : tontine.getClients()) {
            ParticipantTontineDTO participantDTO = new ParticipantTontineDTO();
            participantDTO.setClientId(client.getId());
            participantDTO.setNom(client.getNom());
            participantDTO.setPrenoms(client.getPrenoms());
            participantDTO.setNumeroCompte(client.getNumeroCompte());

            // Récupérer les statuts de paiement du client pour cette tontine
            List<StatutPaiementTontine> paiements = statutPaiementTontineRepository.findByClientIdAndTontineId(client.getId(), tontineId);

            // Compter les paiements en retard
            long paiementsEnRetard = paiements.stream().filter(p -> p.getStatut() == StatutPaiement.EN_RETARD).count();

            participantDTO.setNombrePaiementsEnRetard((int) paiementsEnRetard);

            // Définir le statut de paiement courant (le plus récent)
            if (!paiements.isEmpty()) {
                StatutPaiementTontine dernierPaiement = paiements.get(0);
                participantDTO.setStatutPaiementCourant(dernierPaiement.getStatut());
            } else {
                participantDTO.setStatutPaiementCourant(StatutPaiement.NON_PAYE);
            }

            participants.add(participantDTO);
        }

        detailDTO.setParticipants(participants);
        detailDTO.setNombreParticipants(tontine.getClients().size());
        detailDTO.setNombrePlacesRestantes(tontine.getNombrePlacesRestantes());

        return detailDTO;
    }

    /**
     * Récupère les statuts de paiement pour une période donnée.
     */
    public List<StatutPaiementTontineDTO> getStatutsPaiementParPeriode(Long tontineId) {
        log.debug("Récupération des statuts de paiement pour la tontine : {}", tontineId);

        List<StatutPaiementTontine> statuts = statutPaiementTontineRepository.findByTontineIdAndStatut(tontineId, StatutPaiement.EN_RETARD);

        // Mapper vers DTO (à implémenter avec le mapper approprié)
        return new ArrayList<>();
    }
}

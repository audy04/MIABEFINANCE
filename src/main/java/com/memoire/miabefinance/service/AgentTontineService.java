package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.*;
import com.memoire.miabefinance.domain.enumeration.StatutDemande;
import com.memoire.miabefinance.domain.enumeration.StatutDemandeSuppression;
import com.memoire.miabefinance.repository.*;
import com.memoire.miabefinance.service.dto.*;
import com.memoire.miabefinance.service.mapper.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing Agent Tontine operations.
 */
@Service
@Transactional
public class AgentTontineService {

    private static final Logger LOG = LoggerFactory.getLogger(AgentTontineService.class);

    private final TontineRepository tontineRepository;
    private final DemandeAdhesionRepository demandeAdhesionRepository;
    private final DemandeSuppressionRepository demandeSuppressionRepository;
    private final ClientRepository clientRepository;
    private final AgentRepository agentRepository;
    private final DemandeAdhesionMapper demandeAdhesionMapper;
    private final DemandeSuppressionMapper demandeSuppressionMapper;
    private final TontineMapper tontineMapper;

    public AgentTontineService(
        TontineRepository tontineRepository,
        DemandeAdhesionRepository demandeAdhesionRepository,
        DemandeSuppressionRepository demandeSuppressionRepository,
        ClientRepository clientRepository,
        AgentRepository agentRepository,
        DemandeAdhesionMapper demandeAdhesionMapper,
        DemandeSuppressionMapper demandeSuppressionMapper,
        TontineMapper tontineMapper
    ) {
        this.tontineRepository = tontineRepository;
        this.demandeAdhesionRepository = demandeAdhesionRepository;
        this.demandeSuppressionRepository = demandeSuppressionRepository;
        this.clientRepository = clientRepository;
        this.agentRepository = agentRepository;
        this.demandeAdhesionMapper = demandeAdhesionMapper;
        this.demandeSuppressionMapper = demandeSuppressionMapper;
        this.tontineMapper = tontineMapper;
    }

    /**
     * Get all demandes d'adhésion en attente pour un agent.
     * Récupère les demandes pour les tontines de l'agence de l'agent.
     *
     * @param agentId l'ID de l'agent
     * @return la liste des demandes d'adhésion en attente
     */
    @Transactional(readOnly = true)
    public List<DemandeAdhesionDTO> getDemandesAdhesionEnAttente(Long agentId) {
        LOG.debug("Request to get all demandes d'adhésion en attente for Agent : {}", agentId);

        Optional<Agent> agentOpt = agentRepository.findById(agentId);
        if (agentOpt.isEmpty() || agentOpt.get().getAgence() == null) {
            return java.util.Collections.emptyList();
        }

        Long agenceId = agentOpt.get().getAgence().getId();
        List<DemandeAdhesion> demandes = demandeAdhesionRepository.findByTontineAgenceIdAndStatut(agenceId, StatutDemande.EN_ATTENTE);
        return demandeAdhesionMapper.toDto(demandes);
    }

    /**
     * Approuver une demande d'adhésion.
     *
     * @param demandeId l'ID de la demande
     * @param agentId l'ID de l'agent qui traite
     * @return la demande mise à jour
     */
    public DemandeAdhesionDTO approuverDemandeAdhesion(Long demandeId, Long agentId) {
        LOG.debug("Request to approve DemandeAdhesion : {} by Agent : {}", demandeId, agentId);

        Optional<DemandeAdhesion> demandeOpt = demandeAdhesionRepository.findById(demandeId);
        if (demandeOpt.isEmpty()) {
            throw new RuntimeException("Demande d'adhésion non trouvée");
        }

        Optional<Agent> agentOpt = agentRepository.findById(agentId);
        if (agentOpt.isEmpty()) {
            throw new RuntimeException("Agent non trouvé");
        }

        DemandeAdhesion demande = demandeOpt.get();

        // Vérifier si la tontine n'est pas pleine
        Tontine tontine = demande.getTontine();
        int nombreParticipantsActuels = tontine.getClients().size();

        if (nombreParticipantsActuels >= tontine.getNombreMaxParticipants()) {
            throw new RuntimeException("La tontine a atteint le nombre maximum de participants");
        }

        // Approuver la demande et assigner l'agent traitant
        demande.setStatut(StatutDemande.APPROUVEE);
        demande.setDateTraitement(LocalDate.now());
        demande.setAgentTraitant(agentOpt.get());

        // Ajouter le client à la tontine
        Client client = demande.getClient();
        tontine.addClients(client);

        tontineRepository.save(tontine);
        DemandeAdhesion savedDemande = demandeAdhesionRepository.save(demande);

        return demandeAdhesionMapper.toDto(savedDemande);
    }

    /**
     * Rejeter une demande d'adhésion.
     *
     * @param demandeId l'ID de la demande
     * @param agentId l'ID de l'agent qui traite
     * @return la demande mise à jour
     */
    public DemandeAdhesionDTO rejeterDemandeAdhesion(Long demandeId, Long agentId) {
        LOG.debug("Request to reject DemandeAdhesion : {} by Agent : {}", demandeId, agentId);

        Optional<DemandeAdhesion> demandeOpt = demandeAdhesionRepository.findById(demandeId);
        if (demandeOpt.isEmpty()) {
            throw new RuntimeException("Demande d'adhésion non trouvée");
        }

        Optional<Agent> agentOpt = agentRepository.findById(agentId);
        if (agentOpt.isEmpty()) {
            throw new RuntimeException("Agent non trouvé");
        }

        DemandeAdhesion demande = demandeOpt.get();
        demande.setStatut(StatutDemande.REJETEE);
        demande.setDateTraitement(LocalDate.now());
        demande.setAgentTraitant(agentOpt.get());

        DemandeAdhesion savedDemande = demandeAdhesionRepository.save(demande);
        return demandeAdhesionMapper.toDto(savedDemande);
    }

    /**
     * Demander la suppression d'une tontine au gérant.
     *
     * @param tontineId l'ID de la tontine
     * @param agentId l'ID de l'agent demandeur
     * @param motif le motif de la suppression
     * @return la demande de suppression créée
     */
    public DemandeSuppressionDTO demanderSuppressionTontine(Long tontineId, Long agentId, String motif) {
        LOG.debug("Request to delete Tontine : {} by Agent : {}", tontineId, agentId);

        Optional<Tontine> tontineOpt = tontineRepository.findById(tontineId);
        Optional<Agent> agentOpt = agentRepository.findById(agentId);

        if (tontineOpt.isEmpty()) {
            throw new RuntimeException("Tontine non trouvée");
        }
        if (agentOpt.isEmpty()) {
            throw new RuntimeException("Agent non trouvé");
        }

        DemandeSuppression demandeSuppression = new DemandeSuppression();
        demandeSuppression.setTontine(tontineOpt.get());
        demandeSuppression.setAgentDemandeur(agentOpt.get());
        demandeSuppression.setMotif(motif);
        demandeSuppression.setDateDemande(LocalDate.now());
        demandeSuppression.setStatut(StatutDemandeSuppression.EN_ATTENTE);

        DemandeSuppression savedDemande = demandeSuppressionRepository.save(demandeSuppression);
        return demandeSuppressionMapper.toDto(savedDemande);
    }

    /**
     * Get all demandes de suppression pour un agent.
     *
     * @param agentId l'ID de l'agent
     * @return la liste des demandes de suppression
     */
    @Transactional(readOnly = true)
    public List<DemandeSuppressionDTO> getDemandesSuppression(Long agentId) {
        LOG.debug("Request to get all demandes de suppression for Agent : {}", agentId);
        List<DemandeSuppression> demandes = demandeSuppressionRepository.findByAgentDemandeurId(agentId);
        return demandeSuppressionMapper.toDto(demandes);
    }
}

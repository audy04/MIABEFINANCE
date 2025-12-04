package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.Tontine;
import com.memoire.miabefinance.repository.AgenceRepository;
import com.memoire.miabefinance.repository.AgentRepository;
import com.memoire.miabefinance.repository.ClientRepository;
import com.memoire.miabefinance.repository.TontineRepository;
import com.memoire.miabefinance.service.dto.AgenceDTO;
import com.memoire.miabefinance.service.dto.AgentDTO;
import com.memoire.miabefinance.service.dto.ClientDTO;
import com.memoire.miabefinance.service.dto.TontineDTO;
import com.memoire.miabefinance.service.mapper.AgenceMapper;
import com.memoire.miabefinance.service.mapper.AgentMapper;
import com.memoire.miabefinance.service.mapper.ClientMapper;
import com.memoire.miabefinance.service.mapper.TontineMapper;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing Gerant Dashboard operations.
 */
@Service
@Transactional
public class GerantDashboardService {

    private static final Logger LOG = LoggerFactory.getLogger(GerantDashboardService.class);

    private final TontineRepository tontineRepository;
    private final TontineMapper tontineMapper;
    private final AgentRepository agentRepository;
    private final AgentMapper agentMapper;
    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;
    private final AgenceRepository agenceRepository;
    private final AgenceMapper agenceMapper;

    public GerantDashboardService(
        TontineRepository tontineRepository,
        TontineMapper tontineMapper,
        AgentRepository agentRepository,
        AgentMapper agentMapper,
        ClientRepository clientRepository,
        ClientMapper clientMapper,
        AgenceRepository agenceRepository,
        AgenceMapper agenceMapper
    ) {
        this.tontineRepository = tontineRepository;
        this.tontineMapper = tontineMapper;
        this.agentRepository = agentRepository;
        this.agentMapper = agentMapper;
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
        this.agenceRepository = agenceRepository;
        this.agenceMapper = agenceMapper;
    }

    /**
     * Get all tontines with their details (vue d'ensemble).
     *
     * @return la liste de toutes les tontines
     */
    @Transactional(readOnly = true)
    public List<TontineDTO> getAllTontinesVueEnsemble() {
        LOG.debug("Request to get all tontines for Gerant vue d'ensemble");
        List<Tontine> tontines = tontineRepository.findAllWithEagerRelationships();
        return tontineMapper.toDto(tontines);
    }

    /*
     * NOTE: Les méthodes de récupération des demandes de suppression ont été supprimées.
     * Utiliser les endpoints dans TontineResource et DemandeAdhesionResource:
     * - GET /api/tontines/demandes-suppression-en-attente
     * - GET /api/tontines/historique-suppression
     * - GET /api/demande-adhesions/demandes-suppression-en-attente
     * - GET /api/demande-adhesions/historique-suppression
     */

    /*
     * NOTE: Les méthodes suivantes sont commentées car elles utilisaient l'ancienne structure
     * avec un lien direct entre DemandeSuppression et Tontine. On utilise maintenant l'approche
     * simplifiée avec les champs de suppression directement dans DemandeAdhesion et Tontine.
     * Voir DemandeAdhesionResource et TontineResource pour les nouveaux endpoints.
     */

    /*
    public DemandeSuppressionDTO approuverDemandeSuppression(Long demandeId, Long gerantId) {
        // Cette méthode n'est plus utilisée - voir DemandeAdhesionResource et TontineResource
        throw new UnsupportedOperationException("Utiliser DemandeAdhesionResource ou TontineResource");
    }

    public DemandeSuppressionDTO rejeterDemandeSuppression(Long demandeId, Long gerantId) {
        // Cette méthode n'est plus utilisée - voir DemandeAdhesionResource et TontineResource
        throw new UnsupportedOperationException("Utiliser DemandeAdhesionResource ou TontineResource");
    }
    */

    /**
     * Get tontines avec demande de suppression en attente (ne peuvent pas être supprimées directement).
     *
     * @return la liste des IDs de tontines avec demande de suppression en attente
     */
    @Transactional(readOnly = true)
    public List<Long> getTontinesAvecDemandeSuppressionEnAttente() {
        LOG.debug("Request to get tontines with pending deletion requests");
        // Utiliser le repository de Tontine pour trouver celles avec demande de suppression en attente
        List<Tontine> tontines = tontineRepository.findAll();
        return tontines
            .stream()
            .filter(t -> Boolean.TRUE.equals(t.getDemandeSuppressionEnvoyee()) && t.getSuppressionApprouvee() == null)
            .map(Tontine::getId)
            .collect(Collectors.toList());
    }

    /**
     * Get all agents.
     *
     * @return la liste de tous les agents
     */
    @Transactional(readOnly = true)
    public List<AgentDTO> getAllAgents() {
        LOG.debug("Request to get all agents for Gerant dashboard");
        return agentMapper.toDto(agentRepository.findAll());
    }

    /**
     * Get all clients.
     *
     * @return la liste de tous les clients
     */
    @Transactional(readOnly = true)
    public List<ClientDTO> getAllClients() {
        LOG.debug("Request to get all clients for Gerant dashboard");
        return clientMapper.toDto(clientRepository.findAll());
    }

    /**
     * Get all agences.
     *
     * @return la liste de toutes les agences
     */
    @Transactional(readOnly = true)
    public List<AgenceDTO> getAllAgences() {
        LOG.debug("Request to get all agences for Gerant dashboard");
        return agenceMapper.toDto(agenceRepository.findAll());
    }
}

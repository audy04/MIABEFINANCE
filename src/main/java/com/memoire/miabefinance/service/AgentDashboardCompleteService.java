package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.*;
import com.memoire.miabefinance.domain.enumeration.*;
import com.memoire.miabefinance.repository.*;
import com.memoire.miabefinance.service.dto.*;
import com.memoire.miabefinance.service.mapper.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service pour la gestion du dashboard de l'agent.
 */
@Service
@Transactional
public class AgentDashboardCompleteService {

    private static final Logger log = LoggerFactory.getLogger(AgentDashboardCompleteService.class);

    private final AgentRepository agentRepository;
    private final PretRepository pretRepository;
    private final TontineRepository tontineRepository;
    private final ClientRepository clientRepository;
    private final DemandeModificationTontineRepository demandeModificationTontineRepository;
    private final DemandeDesactivationClientRepository demandeDesactivationClientRepository;
    private final NumeroCompteService numeroCompteService;
    private final PretMapper pretMapper;
    private final TontineMapper tontineMapper;
    private final ClientMapper clientMapper;
    private final AgentMapper agentMapper;

    public AgentDashboardCompleteService(
        AgentRepository agentRepository,
        PretRepository pretRepository,
        TontineRepository tontineRepository,
        ClientRepository clientRepository,
        DemandeModificationTontineRepository demandeModificationTontineRepository,
        DemandeDesactivationClientRepository demandeDesactivationClientRepository,
        NumeroCompteService numeroCompteService,
        PretMapper pretMapper,
        TontineMapper tontineMapper,
        ClientMapper clientMapper,
        AgentMapper agentMapper
    ) {
        this.agentRepository = agentRepository;
        this.pretRepository = pretRepository;
        this.tontineRepository = tontineRepository;
        this.clientRepository = clientRepository;
        this.demandeModificationTontineRepository = demandeModificationTontineRepository;
        this.demandeDesactivationClientRepository = demandeDesactivationClientRepository;
        this.numeroCompteService = numeroCompteService;
        this.pretMapper = pretMapper;
        this.tontineMapper = tontineMapper;
        this.clientMapper = clientMapper;
        this.agentMapper = agentMapper;
    }

    /**
     * Récupère le dashboard complet d'un agent.
     */
    public AgentDashboardDTO getDashboard(Long agentId) {
        log.debug("Récupération du dashboard pour l'agent : {}", agentId);

        Agent agent = agentRepository.findById(agentId).orElseThrow(() -> new RuntimeException("Agent non trouvé"));

        AgentDashboardDTO dashboard = new AgentDashboardDTO();
        dashboard.setAgent(agentMapper.toDto(agent));

        // Demandes de prêt en attente
        List<Pret> pretEnAttente = pretRepository.findByAgentIdAndStatut(agentId, StatutPret.EN_ATTENTE);
        dashboard.setDemandesPretEnAttente(pretMapper.toDto(pretEnAttente));
        dashboard.setNombreDemandesPret((long) pretEnAttente.size());

        // Tontines actives créées par l'agence (excluant celles en cours de suppression)
        List<Tontine> tontines = tontineRepository.findActiveByAgenceId(agent.getAgence().getId());
        dashboard.setTontinesCrees(tontineMapper.toDto(tontines));
        dashboard.setNombreTontines((long) tontines.size());

        // Clients gérés par l'agent
        List<Client> clients = clientRepository.findByAgentId(agentId);
        dashboard.setClients(clientMapper.toDto(clients));
        dashboard.setNombreClients((long) clients.size());

        return dashboard;
    }

    /**
     * Traite une demande de prêt (acceptation ou refus avec justification).
     */
    public PretDTO traiterDemandePret(Long pretId, Long agentId, boolean accepte, String justification) {
        log.debug("Traitement de la demande de prêt {} par l'agent {}", pretId, agentId);

        Pret pret = pretRepository.findById(pretId).orElseThrow(() -> new RuntimeException("Prêt non trouvé"));

        if (!pret.getAgent().getId().equals(agentId)) {
            throw new RuntimeException("Cet agent n'est pas autorisé à traiter cette demande");
        }

        if (pret.getStatut() != StatutPret.EN_ATTENTE) {
            throw new RuntimeException("Cette demande a déjà été traitée");
        }

        pret.setStatut(accepte ? StatutPret.APPROUVE : StatutPret.REJETE);
        pret.setJustification(justification);
        pret.setDateApproval(LocalDate.now());

        Pret savedPret = pretRepository.save(pret);
        return pretMapper.toDto(savedPret);
    }

    /**
     * Crée un nouveau client avec génération automatique du numéro de compte.
     */
    public ClientDTO creerClient(ClientDTO clientDTO, Long agentId) {
        log.debug("Création d'un nouveau client par l'agent {}", agentId);

        Agent agent = agentRepository.findById(agentId).orElseThrow(() -> new RuntimeException("Agent non trouvé"));

        Client client = clientMapper.toEntity(clientDTO);
        client.setAgent(agent);
        client.setNumeroCompte(numeroCompteService.genererNumeroCompte());
        client.setActif(true);

        if (client.getSolde() == null) {
            client.setSolde(BigDecimal.ZERO);
        }

        Client savedClient = clientRepository.save(client);
        return clientMapper.toDto(savedClient);
    }

    /**
     * Demande la modification d'une tontine (nécessite autorisation du gérant).
     */
    public DemandeModificationTontineDTO demanderModificationTontine(Long tontineId, Long agentId, String motif) {
        log.debug("Demande de modification de tontine {} par l'agent {}", tontineId, agentId);

        Agent agent = agentRepository.findById(agentId).orElseThrow(() -> new RuntimeException("Agent non trouvé"));

        Tontine tontine = tontineRepository.findById(tontineId).orElseThrow(() -> new RuntimeException("Tontine non trouvée"));

        // Vérifier qu'il n'y a pas déjà une demande en attente
        List<DemandeModificationTontine> demandesEnAttente = demandeModificationTontineRepository.findByTontineIdAndStatut(
            tontineId,
            StatutDemande.EN_ATTENTE
        );

        if (!demandesEnAttente.isEmpty()) {
            throw new RuntimeException("Une demande de modification est déjà en attente pour cette tontine");
        }

        DemandeModificationTontine demande = new DemandeModificationTontine();
        demande.setTontine(tontine);
        demande.setAgentDemandeur(agent);
        demande.setDateDemande(LocalDate.now());
        demande.setMotif(motif);
        demande.setStatut(StatutDemande.EN_ATTENTE);

        DemandeModificationTontine savedDemande = demandeModificationTontineRepository.save(demande);
        return new DemandeModificationTontineDTO(); // À mapper correctement
    }

    /**
     * Demande la désactivation ou réactivation d'un client (nécessite autorisation du gérant).
     */
    public DemandeDesactivationClientDTO demanderDesactivationClient(
        Long clientId,
        Long agentId,
        String motif,
        ActionDesactivation action
    ) {
        log.debug("Demande de désactivation/réactivation du client {} par l'agent {}", clientId, agentId);

        Agent agent = agentRepository.findById(agentId).orElseThrow(() -> new RuntimeException("Agent non trouvé"));

        Client client = clientRepository.findById(clientId).orElseThrow(() -> new RuntimeException("Client non trouvé"));

        if (!client.getAgent().getId().equals(agentId)) {
            throw new RuntimeException("Cet agent ne gère pas ce client");
        }

        // Vérifier qu'il n'y a pas déjà une demande en attente
        List<DemandeDesactivationClient> demandesEnAttente = demandeDesactivationClientRepository.findByClientIdAndStatut(
            clientId,
            StatutDemande.EN_ATTENTE
        );

        if (!demandesEnAttente.isEmpty()) {
            throw new RuntimeException("Une demande est déjà en attente pour ce client");
        }

        DemandeDesactivationClient demande = new DemandeDesactivationClient();
        demande.setClient(client);
        demande.setAgentDemandeur(agent);
        demande.setDateDemande(LocalDate.now());
        demande.setMotif(motif);
        demande.setAction(action);
        demande.setStatut(StatutDemande.EN_ATTENTE);

        DemandeDesactivationClient savedDemande = demandeDesactivationClientRepository.save(demande);
        return new DemandeDesactivationClientDTO(); // À mapper correctement
    }

    /**
     * Récupère les demandes de prêt en attente pour un agent.
     */
    public List<PretDTO> getDemandesPretEnAttente(Long agentId) {
        List<Pret> prets = pretRepository.findByAgentIdAndStatut(agentId, StatutPret.EN_ATTENTE);
        return pretMapper.toDto(prets);
    }

    /**
     * Récupère les tontines actives créées par l'agence de l'agent (excluant celles en cours de suppression).
     */
    public List<TontineDTO> getTontinesCrees(Long agentId) {
        Agent agent = agentRepository.findById(agentId).orElseThrow(() -> new RuntimeException("Agent non trouvé"));

        List<Tontine> tontines = tontineRepository.findActiveByAgenceId(agent.getAgence().getId());
        return tontineMapper.toDto(tontines);
    }
}

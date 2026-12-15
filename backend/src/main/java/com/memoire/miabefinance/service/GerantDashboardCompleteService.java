package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.*;
import com.memoire.miabefinance.domain.enumeration.*;
import com.memoire.miabefinance.repository.*;
import com.memoire.miabefinance.service.dto.*;
import com.memoire.miabefinance.service.mapper.*;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service étendu pour la gestion du dashboard du gérant.
 */
@Service
@Transactional
public class GerantDashboardCompleteService {

    private static final Logger log = LoggerFactory.getLogger(GerantDashboardCompleteService.class);

    private final GerantRepository gerantRepository;
    private final TontineRepository tontineRepository;
    private final AgentRepository agentRepository;
    private final AgenceRepository agenceRepository;
    private final ClientRepository clientRepository;
    private final DemandeSuppressionRepository demandeSuppressionRepository;
    private final DemandeModificationTontineRepository demandeModificationTontineRepository;
    private final DemandeDesactivationClientRepository demandeDesactivationClientRepository;
    private final HistoriqueAgenceRepository historiqueAgenceRepository;
    private final TontineMapper tontineMapper;
    private final AgentMapper agentMapper;
    private final AgenceMapper agenceMapper;
    private final ClientMapper clientMapper;
    private final UserService userService;

    public GerantDashboardCompleteService(
        GerantRepository gerantRepository,
        TontineRepository tontineRepository,
        AgentRepository agentRepository,
        AgenceRepository agenceRepository,
        ClientRepository clientRepository,
        DemandeSuppressionRepository demandeSuppressionRepository,
        DemandeModificationTontineRepository demandeModificationTontineRepository,
        DemandeDesactivationClientRepository demandeDesactivationClientRepository,
        HistoriqueAgenceRepository historiqueAgenceRepository,
        TontineMapper tontineMapper,
        AgentMapper agentMapper,
        AgenceMapper agenceMapper,
        ClientMapper clientMapper,
        UserService userService
    ) {
        this.gerantRepository = gerantRepository;
        this.tontineRepository = tontineRepository;
        this.agentRepository = agentRepository;
        this.agenceRepository = agenceRepository;
        this.clientRepository = clientRepository;
        this.demandeSuppressionRepository = demandeSuppressionRepository;
        this.demandeModificationTontineRepository = demandeModificationTontineRepository;
        this.demandeDesactivationClientRepository = demandeDesactivationClientRepository;
        this.historiqueAgenceRepository = historiqueAgenceRepository;
        this.tontineMapper = tontineMapper;
        this.agentMapper = agentMapper;
        this.agenceMapper = agenceMapper;
        this.clientMapper = clientMapper;
        this.userService = userService;
    }

    /**
     * Récupère toutes les tontines.
     */
    public List<TontineDTO> getToutesLesTontines() {
        log.debug("Récupération de toutes les tontines");
        List<Tontine> tontines = tontineRepository.findAll();
        return tontineMapper.toDto(tontines);
    }

    /**
     * Récupère tous les agents (toutes agences confondues).
     */
    public List<AgentDTO> getTousLesAgents() {
        log.debug("Récupération de tous les agents");
        List<Agent> agents = agentRepository.findAll();
        return agentMapper.toDto(agents);
    }

    /**
     * Récupère toutes les agences avec leurs agents.
     */
    public List<AgenceDTO> getToutesLesAgences() {
        log.debug("Récupération de toutes les agences");
        List<Agence> agences = agenceRepository.findAll();
        return agenceMapper.toDto(agences);
    }

    /**
     * Récupère tous les clients.
     */
    public List<ClientDTO> getTousLesClients() {
        log.debug("Récupération de tous les clients");
        List<Client> clients = clientRepository.findAll();
        return clientMapper.toDto(clients);
    }

    /**
     * Récupère les demandes de modification de tontine en attente.
     */
    public List<DemandeModificationTontine> getDemandesModificationEnAttente() {
        return demandeModificationTontineRepository.findByStatut(StatutDemande.EN_ATTENTE);
    }

    /**
     * Traite une demande de modification de tontine.
     */
    public void traiterDemandeModificationTontine(Long demandeId, Long gerantId, boolean approuve) {
        log.debug("Traitement de la demande de modification {} par le gérant {}", demandeId, gerantId);

        Gerant gerant = gerantRepository.findById(gerantId).orElseThrow(() -> new RuntimeException("Gérant non trouvé"));

        DemandeModificationTontine demande = demandeModificationTontineRepository
            .findById(demandeId)
            .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        if (demande.getStatut() != StatutDemande.EN_ATTENTE) {
            throw new RuntimeException("Cette demande a déjà été traitée");
        }

        demande.setStatut(approuve ? StatutDemande.APPROUVEE : StatutDemande.REJETEE);
        demande.setDateTraitement(LocalDate.now());
        demande.setGerantTraitant(gerant);

        demandeModificationTontineRepository.save(demande);
    }

    /**
     * Récupère les demandes de désactivation de client en attente.
     */
    public List<DemandeDesactivationClient> getDemandesDesactivationEnAttente() {
        return demandeDesactivationClientRepository.findByStatut(StatutDemande.EN_ATTENTE);
    }

    /**
     * Traite une demande de désactivation/réactivation de client.
     */
    public void traiterDemandeDesactivationClient(Long demandeId, Long gerantId, boolean approuve) {
        log.debug("Traitement de la demande de désactivation {} par le gérant {}", demandeId, gerantId);

        Gerant gerant = gerantRepository.findById(gerantId).orElseThrow(() -> new RuntimeException("Gérant non trouvé"));

        DemandeDesactivationClient demande = demandeDesactivationClientRepository
            .findById(demandeId)
            .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        if (demande.getStatut() != StatutDemande.EN_ATTENTE) {
            throw new RuntimeException("Cette demande a déjà été traitée");
        }

        demande.setStatut(approuve ? StatutDemande.APPROUVEE : StatutDemande.REJETEE);
        demande.setDateTraitement(LocalDate.now());
        demande.setGerantTraitant(gerant);

        // Si approuvé, appliquer l'action
        if (approuve) {
            Client client = demande.getClient();
            if (demande.getAction() == ActionDesactivation.DESACTIVER) {
                client.setActif(false);
            } else {
                client.setActif(true);
            }
            clientRepository.save(client);
        }

        demandeDesactivationClientRepository.save(demande);
    }

    /**
     * Crée une nouvelle agence avec historique.
     */
    @Transactional
    public AgenceDTO creerAgence(AgenceDTO agenceDTO, Long gerantId) {
        log.debug("Création d'une nouvelle agence par le gérant {}", gerantId);

        Gerant gerant = gerantRepository.findById(gerantId).orElseThrow(() -> new RuntimeException("Gérant non trouvé"));

        Agence agence = agenceMapper.toEntity(agenceDTO);
        agence.setGerant(gerant);

        Agence savedAgence = agenceRepository.save(agence);

        // Créer l'historique
        creerHistorique(savedAgence, gerant.getUser(), TypeModificationAgence.CREATION, "Création de l'agence " + agence.getNom());

        return agenceMapper.toDto(savedAgence);
    }

    /**
     * Affecte un agent à une agence avec historique.
     */
    @Transactional
    public void affecterAgentAgence(Long agentId, Long agenceId, Long gerantId) {
        log.debug("Affectation de l'agent {} à l'agence {} par le gérant {}", agentId, agenceId, gerantId);

        Gerant gerant = gerantRepository.findById(gerantId).orElseThrow(() -> new RuntimeException("Gérant non trouvé"));

        Agent agent = agentRepository.findById(agentId).orElseThrow(() -> new RuntimeException("Agent non trouvé"));

        Agence agence = agenceRepository.findById(agenceId).orElseThrow(() -> new RuntimeException("Agence non trouvée"));

        Agence ancienneAgence = agent.getAgence();
        agent.setAgence(agence);
        agentRepository.save(agent);

        // Créer l'historique
        String details = String.format("Affectation de l'agent %s %s à l'agence %s", agent.getNom(), agent.getPrenoms(), agence.getNom());
        if (ancienneAgence != null) {
            details += " (précédemment : " + ancienneAgence.getNom() + ")";
        }

        creerHistorique(agence, gerant.getUser(), TypeModificationAgence.AFFECTATION_AGENT, details);
    }

    /**
     * Crée un enregistrement d'historique.
     */
    private void creerHistorique(Agence agence, User utilisateur, TypeModificationAgence type, String details) {
        HistoriqueAgence historique = new HistoriqueAgence();
        historique.setAgence(agence);
        historique.setUtilisateur(utilisateur);
        historique.setDateModification(LocalDate.now());
        historique.setTypeModification(type);
        historique.setDetails(details);

        historiqueAgenceRepository.save(historique);
    }

    /**
     * Récupère l'historique d'une agence.
     */
    public List<HistoriqueAgence> getHistoriqueAgence(Long agenceId) {
        return historiqueAgenceRepository.findByAgenceIdOrderByDateModificationDesc(agenceId);
    }

    /**
     * Récupère les demandes de suppression de tontine en attente.
     */
    public List<DemandeSuppression> getDemandesSuppressionEnAttente() {
        return demandeSuppressionRepository.findByStatut(StatutDemandeSuppression.EN_ATTENTE);
    }

    /**
     * Approuve une demande de suppression de tontine.
     */
    @Transactional
    public void approuverDemandeSuppression(Long demandeId, Long gerantId) {
        log.debug("Approbation de la demande de suppression {} par le gérant {}", demandeId, gerantId);

        Gerant gerant = gerantRepository.findById(gerantId).orElseThrow(() -> new RuntimeException("Gérant non trouvé"));

        DemandeSuppression demande = demandeSuppressionRepository
            .findById(demandeId)
            .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        if (demande.getStatut() != StatutDemandeSuppression.EN_ATTENTE) {
            throw new RuntimeException("Cette demande a déjà été traitée");
        }

        demande.setStatut(StatutDemandeSuppression.APPROUVEE);
        demande.setDateTraitement(LocalDate.now());
        demande.setGerant(gerant.getUser());

        // Supprimer la tontine
        if (demande.getEntiteId() != null && demande.getTypeEntite() == TypeEntiteSuppression.TONTINE) {
            tontineRepository
                .findById(demande.getEntiteId())
                .ifPresent(tontine -> {
                    tontineRepository.delete(tontine);
                });
        }

        demandeSuppressionRepository.save(demande);
    }

    /**
     * Rejette une demande de suppression de tontine.
     */
    @Transactional
    public void rejeterDemandeSuppression(Long demandeId, Long gerantId) {
        log.debug("Rejet de la demande de suppression {} par le gérant {}", demandeId, gerantId);

        Gerant gerant = gerantRepository.findById(gerantId).orElseThrow(() -> new RuntimeException("Gérant non trouvé"));

        DemandeSuppression demande = demandeSuppressionRepository
            .findById(demandeId)
            .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        if (demande.getStatut() != StatutDemandeSuppression.EN_ATTENTE) {
            throw new RuntimeException("Cette demande a déjà été traitée");
        }

        demande.setStatut(StatutDemandeSuppression.REFUSEE);
        demande.setDateTraitement(LocalDate.now());
        demande.setGerant(gerant.getUser());

        demandeSuppressionRepository.save(demande);
    }
}

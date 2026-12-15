package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.Client;
import com.memoire.miabefinance.domain.DemandeAdhesion;
import com.memoire.miabefinance.domain.Pret;
import com.memoire.miabefinance.domain.Tontine;
import com.memoire.miabefinance.domain.enumeration.StatutDemande;
import com.memoire.miabefinance.domain.enumeration.StatutPret;
import com.memoire.miabefinance.domain.enumeration.StatutTontine;
import com.memoire.miabefinance.repository.ClientRepository;
import com.memoire.miabefinance.repository.DemandeAdhesionRepository;
import com.memoire.miabefinance.repository.PretRepository;
import com.memoire.miabefinance.repository.TontineRepository;
import com.memoire.miabefinance.security.SecurityUtils;
import com.memoire.miabefinance.service.dto.ClientDashboardDTO;
import com.memoire.miabefinance.service.dto.DemandeAdhesionDTO;
import com.memoire.miabefinance.service.dto.PretDTO;
import com.memoire.miabefinance.service.dto.TontineDTO;
import com.memoire.miabefinance.service.dto.TontineDisponibleDTO;
import com.memoire.miabefinance.service.mapper.DemandeAdhesionMapper;
import com.memoire.miabefinance.service.mapper.PretMapper;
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
 * Service for managing Client Dashboard.
 */
@Service
@Transactional(readOnly = true)
public class ClientDashboardService {

    private static final Logger LOG = LoggerFactory.getLogger(ClientDashboardService.class);

    private final ClientRepository clientRepository;

    private final TontineRepository tontineRepository;

    private final DemandeAdhesionRepository demandeAdhesionRepository;

    private final PretRepository pretRepository;

    private final TontineMapper tontineMapper;

    private final DemandeAdhesionMapper demandeAdhesionMapper;

    private final PretMapper pretMapper;

    public ClientDashboardService(
        ClientRepository clientRepository,
        TontineRepository tontineRepository,
        DemandeAdhesionRepository demandeAdhesionRepository,
        PretRepository pretRepository,
        TontineMapper tontineMapper,
        DemandeAdhesionMapper demandeAdhesionMapper,
        PretMapper pretMapper
    ) {
        this.clientRepository = clientRepository;
        this.tontineRepository = tontineRepository;
        this.demandeAdhesionRepository = demandeAdhesionRepository;
        this.pretRepository = pretRepository;
        this.tontineMapper = tontineMapper;
        this.demandeAdhesionMapper = demandeAdhesionMapper;
        this.pretMapper = pretMapper;
    }

    /**
     * Get dashboard data for the currently authenticated client.
     *
     * @return the dashboard data
     */
    public Optional<ClientDashboardDTO> getCurrentClientDashboard() {
        LOG.debug("Request to get dashboard for current client");

        return SecurityUtils.getCurrentUserLogin().flatMap(clientRepository::findOneByUserLogin).map(this::buildDashboard);
    }

    /**
     * Get all tontines for the currently authenticated client.
     *
     * @return the list of tontines
     */
    public List<TontineDTO> getMesTontines() {
        LOG.debug("Request to get mes tontines for current client");

        return SecurityUtils.getCurrentUserLogin()
            .flatMap(clientRepository::findOneByUserLogin)
            .map(client -> client.getTontines().stream().map(tontineMapper::toDto).collect(Collectors.toList()))
            .orElse(List.of());
    }

    /**
     * Get all available tontines for the currently authenticated client.
     *
     * @return a map containing available tontines, client ID, and pending requests count
     */
    public java.util.Map<String, Object> getTontinesDisponibles() {
        LOG.debug("Request to get tontines disponibles for current client");

        return SecurityUtils.getCurrentUserLogin()
            .flatMap(clientRepository::findOneByUserLogin)
            .map(client -> {
                java.util.Map<String, Object> result = new java.util.HashMap<>();

                // Récupérer les tontines disponibles (non complètes et actives)
                List<Tontine> tontinesDisponibles = tontineRepository.findTontinesDisponibles();

                // Récupérer toutes les demandes du client
                List<DemandeAdhesion> toutesDemandesClient = demandeAdhesionRepository.findByClientId(client.getId());

                // Récupérer les IDs des tontines pour lesquelles le client a une demande en attente
                List<Long> tontinesAvecDemandeEnAttente = toutesDemandesClient
                    .stream()
                    .filter(d -> d.getStatut() == StatutDemande.EN_ATTENTE)
                    .map(d -> d.getTontine().getId())
                    .collect(Collectors.toList());

                // Récupérer les IDs des tontines pour lesquelles le client a déjà une demande (tous statuts)
                List<Long> tontinesAvecDemande = toutesDemandesClient
                    .stream()
                    .map(d -> d.getTontine().getId())
                    .collect(Collectors.toList());

                // Récupérer les IDs des tontines auxquelles le client est déjà inscrit
                List<Long> tontinesInscrites = client.getTontines().stream().map(Tontine::getId).collect(Collectors.toList());

                // Filtrer les tontines disponibles pour exclure celles qui ont déjà une demande ou auxquelles le client est déjà inscrit
                List<TontineDisponibleDTO> tontinesDisponiblesDTOs = tontinesDisponibles
                    .stream()
                    .filter(tontine -> !tontinesAvecDemande.contains(tontine.getId()) && !tontinesInscrites.contains(tontine.getId()))
                    .map(tontine -> convertToTontineDisponibleDTO(tontine, tontinesAvecDemandeEnAttente))
                    .collect(Collectors.toList());

                result.put("tontinesDisponibles", tontinesDisponiblesDTOs);
                result.put("clientId", client.getId());
                result.put("nombreDemandesEnAttente", (int) tontinesAvecDemandeEnAttente.size());

                return result;
            })
            .orElse(java.util.Map.of());
    }

    /**
     * Get all demandes d'adhésion for the currently authenticated client.
     *
     * @return the list of demandes d'adhésion
     */
    public List<DemandeAdhesionDTO> getMesDemandesAdhesion() {
        LOG.debug("Request to get mes demandes adhesion for current client");

        return SecurityUtils.getCurrentUserLogin()
            .flatMap(clientRepository::findOneByUserLogin)
            .map(client ->
                demandeAdhesionRepository
                    .findByClientId(client.getId())
                    .stream()
                    .map(demandeAdhesionMapper::toDto)
                    .collect(Collectors.toList())
            )
            .orElse(List.of());
    }

    /**
     * Get all prets for the currently authenticated client.
     *
     * @return the list of prets
     */
    public List<PretDTO> getMesPrets() {
        LOG.debug("Request to get mes prets for current client");

        return SecurityUtils.getCurrentUserLogin()
            .flatMap(clientRepository::findOneByUserLogin)
            .map(client -> pretRepository.findByClientId(client.getId()).stream().map(pretMapper::toDto).collect(Collectors.toList()))
            .orElse(List.of());
    }

    /**
     * Get dashboard data for a specific client.
     *
     * @param clientId the client id
     * @return the dashboard data
     */
    public Optional<ClientDashboardDTO> getClientDashboard(Long clientId) {
        LOG.debug("Request to get dashboard for client : {}", clientId);

        return clientRepository.findById(clientId).map(this::buildDashboard);
    }

    /**
     * Build dashboard DTO from Client entity.
     *
     * @param client the client entity
     * @return the dashboard DTO
     */
    private ClientDashboardDTO buildDashboard(Client client) {
        ClientDashboardDTO dashboard = new ClientDashboardDTO();

        // Informations du client
        dashboard.setClientId(client.getId());
        dashboard.setNom(client.getNom());
        dashboard.setPrenoms(client.getPrenoms());
        dashboard.setEmail(client.getEmail());
        dashboard.setTelephone(client.getTelephone());
        dashboard.setSolde(client.getSolde());

        // RÃ©cupÃ©rer les tontines disponibles (non complÃ¨tes et actives/en attente)
        List<Tontine> tontinesDisponibles = tontineRepository.findTontinesDisponibles();

        // Récupérer toutes les demandes du client (tous statuts)
        List<DemandeAdhesion> toutesDemandesClient = demandeAdhesionRepository.findByClientId(client.getId());

        // Compter les demandes en attente du client
        long nombreDemandesEnAttente = toutesDemandesClient.stream().filter(d -> d.getStatut() == StatutDemande.EN_ATTENTE).count();
        dashboard.setNombreDemandesEnAttente((int) nombreDemandesEnAttente);

        // RÃ©cupÃ©rer les IDs des tontines pour lesquelles le client a une demande en attente
        List<Long> tontinesAvecDemandeEnAttente = toutesDemandesClient
            .stream()
            .filter(d -> d.getStatut() == StatutDemande.EN_ATTENTE)
            .map(d -> d.getTontine().getId())
            .collect(Collectors.toList());

        // RÃ©cupÃ©rer les IDs des tontines pour lesquelles le client a déjà une demande (tous statuts)
        List<Long> tontinesAvecDemande = toutesDemandesClient.stream().map(d -> d.getTontine().getId()).collect(Collectors.toList());

        // Filtrer les tontines disponibles pour exclure celles qui ont déjà une demande
        dashboard.setTontinesDisponibles(
            tontinesDisponibles
                .stream()
                .filter(tontine -> !tontinesAvecDemande.contains(tontine.getId()))
                .map(tontine -> convertToTontineDisponibleDTO(tontine, tontinesAvecDemandeEnAttente))
                .collect(Collectors.toList())
        );

        // RÃ©cupÃ©rer les tontines auxquelles le client est inscrit
        List<TontineDTO> mesTontines = client.getTontines().stream().map(tontineMapper::toDto).collect(Collectors.toList());
        dashboard.setMesTontines(mesTontines);
        dashboard.setNombreTontinesInscrit(mesTontines.size());

        // Récupérer toutes les demandes d'adhésion du client (tous statuts confondus)
        List<DemandeAdhesion> toutesLesDemandesAdhesion = demandeAdhesionRepository.findByClientId(client.getId());
        List<DemandeAdhesionDTO> demandesAdhesionDTOs = toutesLesDemandesAdhesion
            .stream()
            .map(demandeAdhesionMapper::toDto)
            .collect(Collectors.toList());
        dashboard.setMesDemandesAdhesion(demandesAdhesionDTOs);

        // Récupérer tous les prêts du client
        List<Pret> tousPrets = pretRepository.findByClientId(client.getId());
        List<PretDTO> pretDTOs = tousPrets.stream().map(pretMapper::toDto).collect(Collectors.toList());
        dashboard.setMesPrets(pretDTOs);

        // Compter les prêts en attente
        long nombrePretsEnAttente = tousPrets.stream().filter(p -> p.getStatut() == StatutPret.EN_ATTENTE).count();
        dashboard.setNombrePretsEnAttente((int) nombrePretsEnAttente);

        return dashboard;
    }

    /**
     * Convert Tontine entity to TontineDisponibleDTO.
     *
     * @param tontine the tontine entity
     * @param tontinesAvecDemandeEnAttente list of tontine IDs with pending requests
     * @return the DTO
     */
    private TontineDisponibleDTO convertToTontineDisponibleDTO(Tontine tontine, List<Long> tontinesAvecDemandeEnAttente) {
        TontineDisponibleDTO dto = new TontineDisponibleDTO();
        dto.setId(tontine.getId());
        dto.setCodeTontine(tontine.getCodeTontine());
        dto.setNom(tontine.getNom());
        dto.setDescription(tontine.getDescription());
        dto.setMontantCotisation(tontine.getMontantCotisation());
        dto.setFrequence(tontine.getFrequence());
        dto.setDateDebut(tontine.getDateDebut());
        dto.setDateFin(tontine.getDateFin());
        dto.setStatut(tontine.getStatut());
        dto.setNombreParticipantsMax(tontine.getNombreMaxParticipants());
        dto.setNombreParticipantsActuels(tontine.getClients().size());
        dto.setPlacesDisponibles(tontine.getNombreMaxParticipants() - tontine.getClients().size());

        if (tontine.getAgence() != null) {
            dto.setNomAgence(tontine.getAgence().getNom());
        }

        // VÃ©rifier si le client a une demande en attente pour cette tontine
        dto.setDemandeEnAttente(tontinesAvecDemandeEnAttente.contains(tontine.getId()));

        return dto;
    }

    /**
     * Create a demande d'adhÃ©sion for a tontine.
     *
     * @param clientId the client ID
     * @param tontineId the tontine ID
     * @return the created demande d'adhÃ©sion
     */
    @Transactional
    public DemandeAdhesionDTO creerDemandeAdhesion(Long clientId, Long tontineId) {
        LOG.debug("Request to create DemandeAdhesion for Client : {} and Tontine : {}", clientId, tontineId);

        Optional<Client> clientOpt = clientRepository.findById(clientId);
        Optional<Tontine> tontineOpt = tontineRepository.findById(tontineId);

        if (clientOpt.isEmpty()) {
            throw new RuntimeException("Client non trouvÃ©");
        }
        if (tontineOpt.isEmpty()) {
            throw new RuntimeException("Tontine non trouvÃ©e");
        }

        Tontine tontine = tontineOpt.get();

        // VÃ©rifier si la tontine n'est pas pleine
        if (tontine.getClients().size() >= tontine.getNombreMaxParticipants()) {
            throw new RuntimeException("La tontine a atteint le nombre maximum de participants");
        }

        // VÃ©rifier si le client n'a pas dÃ©jÃ  une demande en attente pour cette tontine
        List<DemandeAdhesion> demandesExistantes = demandeAdhesionRepository.findByClientIdAndStatut(clientId, StatutDemande.EN_ATTENTE);
        boolean demandeExiste = demandesExistantes.stream().anyMatch(d -> d.getTontine().getId().equals(tontineId));

        if (demandeExiste) {
            throw new RuntimeException("Vous avez dÃ©jÃ  une demande en attente pour cette tontine");
        }

        // VÃ©rifier si le client n'est pas dÃ©jÃ  membre de cette tontine
        boolean dejaMembre = tontine.getClients().stream().anyMatch(c -> c.getId().equals(clientId));
        if (dejaMembre) {
            throw new RuntimeException("Vous Ãªtes dÃ©jÃ  membre de cette tontine");
        }

        DemandeAdhesion demande = new DemandeAdhesion();
        demande.setClient(clientOpt.get());
        demande.setTontine(tontine);
        demande.setDateDemande(LocalDate.now());
        demande.setStatut(StatutDemande.EN_ATTENTE);

        // L'agent sera assignÃ© plus tard lors du traitement
        // demande.setAgentTraitant(tontine.getAgence().getAgents().iterator().next());

        DemandeAdhesion savedDemande = demandeAdhesionRepository.save(demande);
        return demandeAdhesionMapper.toDto(savedDemande);
    }
}

package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.Client;
import com.memoire.miabefinance.domain.DemandeAdhesion;
import com.memoire.miabefinance.domain.Tontine;
import com.memoire.miabefinance.domain.enumeration.StatutDemande;
import com.memoire.miabefinance.domain.enumeration.StatutTontine;
import com.memoire.miabefinance.repository.ClientRepository;
import com.memoire.miabefinance.repository.DemandeAdhesionRepository;
import com.memoire.miabefinance.repository.TontineRepository;
import com.memoire.miabefinance.security.SecurityUtils;
import com.memoire.miabefinance.service.dto.ClientDashboardDTO;
import com.memoire.miabefinance.service.dto.DemandeAdhesionDTO;
import com.memoire.miabefinance.service.dto.TontineDTO;
import com.memoire.miabefinance.service.dto.TontineDisponibleDTO;
import com.memoire.miabefinance.service.mapper.DemandeAdhesionMapper;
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

    private final TontineMapper tontineMapper;

    private final DemandeAdhesionMapper demandeAdhesionMapper;

    public ClientDashboardService(
        ClientRepository clientRepository,
        TontineRepository tontineRepository,
        DemandeAdhesionRepository demandeAdhesionRepository,
        TontineMapper tontineMapper,
        DemandeAdhesionMapper demandeAdhesionMapper
    ) {
        this.clientRepository = clientRepository;
        this.tontineRepository = tontineRepository;
        this.demandeAdhesionRepository = demandeAdhesionRepository;
        this.tontineMapper = tontineMapper;
        this.demandeAdhesionMapper = demandeAdhesionMapper;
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

        // Compter les demandes en attente du client
        List<DemandeAdhesion> demandesEnAttente = demandeAdhesionRepository.findByClientIdAndStatut(
            client.getId(),
            StatutDemande.EN_ATTENTE
        );
        dashboard.setNombreDemandesEnAttente(demandesEnAttente.size());

        // RÃ©cupÃ©rer les IDs des tontines pour lesquelles le client a une demande en attente
        List<Long> tontinesAvecDemandeEnAttente = demandesEnAttente.stream().map(d -> d.getTontine().getId()).collect(Collectors.toList());

        dashboard.setTontinesDisponibles(
            tontinesDisponibles
                .stream()
                .map(tontine -> convertToTontineDisponibleDTO(tontine, tontinesAvecDemandeEnAttente))
                .collect(Collectors.toList())
        );

        // RÃ©cupÃ©rer les tontines auxquelles le client est inscrit
        List<TontineDTO> mesTontines = client.getTontines().stream().map(tontineMapper::toDto).collect(Collectors.toList());
        dashboard.setMesTontines(mesTontines);
        dashboard.setNombreTontinesInscrit(mesTontines.size());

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

package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.*;
import com.memoire.miabefinance.domain.enumeration.TypeRapport;
import com.memoire.miabefinance.repository.*;
import com.memoire.miabefinance.service.dto.RapportDTO;
import com.memoire.miabefinance.service.mapper.RapportMapper;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service pour la génération et gestion des rapports.
 */
@Service
@Transactional
public class RapportService {

    private static final Logger log = LoggerFactory.getLogger(RapportService.class);

    private final RapportRepository rapportRepository;
    private final AgentRepository agentRepository;
    private final GerantRepository gerantRepository;
    private final TontineRepository tontineRepository;
    private final PretRepository pretRepository;
    private final TransactionRepository transactionRepository;
    private final RapportMapper rapportMapper;

    public RapportService(
        RapportRepository rapportRepository,
        AgentRepository agentRepository,
        GerantRepository gerantRepository,
        TontineRepository tontineRepository,
        PretRepository pretRepository,
        TransactionRepository transactionRepository,
        RapportMapper rapportMapper
    ) {
        this.rapportRepository = rapportRepository;
        this.agentRepository = agentRepository;
        this.gerantRepository = gerantRepository;
        this.tontineRepository = tontineRepository;
        this.pretRepository = pretRepository;
        this.transactionRepository = transactionRepository;
        this.rapportMapper = rapportMapper;
    }

    /**
     * Génère un rapport d'activité pour un agent.
     */
    public RapportDTO genererRapportActiviteAgent(Long agentId, LocalDate dateDebut, LocalDate dateFin, boolean automatique) {
        log.debug("Génération du rapport d'activité pour l'agent {} du {} au {}", agentId, dateDebut, dateFin);

        Agent agent = agentRepository.findById(agentId).orElseThrow(() -> new RuntimeException("Agent non trouvé"));

        // Récupérer les données pour le rapport
        long nombreClientsGeres = agent.getClients().size();
        long nombrePretTraites = pretRepository.countByAgentIdAndDateApprovalBetween(agentId, dateDebut, dateFin);
        long nombreTontinesAgence = tontineRepository.countByAgenceId(agent.getAgence().getId());

        // Générer le contenu du rapport en JSON
        String contenu = String.format(
            "{\"agent\":\"%s %s\",\"periode\":{\"debut\":\"%s\",\"fin\":\"%s\"},\"statistiques\":{\"clients\":%d,\"prets\":%d,\"tontines\":%d}}",
            agent.getNom(),
            agent.getPrenoms(),
            dateDebut,
            dateFin,
            nombreClientsGeres,
            nombrePretTraites,
            nombreTontinesAgence
        );

        Rapport rapport = new Rapport();
        rapport.setDateGeneration(LocalDate.now());
        rapport.setDatePeriodeDebut(dateDebut);
        rapport.setDatePeriodeFin(dateFin);
        rapport.setType(TypeRapport.ACTIVITE_AGENT);
        rapport.setContenu(contenu);
        rapport.setGenereAutomatiquement(automatique);
        rapport.setAgent(agent);

        Rapport savedRapport = rapportRepository.save(rapport);
        return rapportMapper.toDto(savedRapport);
    }

    /**
     * Génère un rapport d'activité pour un gérant.
     */
    public RapportDTO genererRapportActiviteGerant(Long gerantId, LocalDate dateDebut, LocalDate dateFin, boolean automatique) {
        log.debug("Génération du rapport d'activité pour le gérant {} du {} au {}", gerantId, dateDebut, dateFin);

        Gerant gerant = gerantRepository.findById(gerantId).orElseThrow(() -> new RuntimeException("Gérant non trouvé"));

        // Récupérer les données pour le rapport
        long nombreAgences = gerant.getAgences().size();
        long nombreTontinesTotales = tontineRepository.count();
        long nombreAgentsTotal = agentRepository.count();

        String contenu = String.format(
            "{\"gerant\":\"%s %s\",\"periode\":{\"debut\":\"%s\",\"fin\":\"%s\"},\"statistiques\":{\"agences\":%d,\"tontines\":%d,\"agents\":%d}}",
            gerant.getNom(),
            gerant.getPrenoms(),
            dateDebut,
            dateFin,
            nombreAgences,
            nombreTontinesTotales,
            nombreAgentsTotal
        );

        Rapport rapport = new Rapport();
        rapport.setDateGeneration(LocalDate.now());
        rapport.setDatePeriodeDebut(dateDebut);
        rapport.setDatePeriodeFin(dateFin);
        rapport.setType(TypeRapport.ACTIVITE_GERANT);
        rapport.setContenu(contenu);
        rapport.setGenereAutomatiquement(automatique);
        rapport.setGerant(gerant);

        Rapport savedRapport = rapportRepository.save(rapport);
        return rapportMapper.toDto(savedRapport);
    }

    /**
     * Génère un rapport financier global.
     */
    public RapportDTO genererRapportFinancier(LocalDate dateDebut, LocalDate dateFin, boolean automatique) {
        log.debug("Génération du rapport financier du {} au {}", dateDebut, dateFin);

        // Récupérer les données financières
        long nombreTransactions = transactionRepository.count();
        long nombrePretsApprouves = pretRepository.countByStatut(com.memoire.miabefinance.domain.enumeration.StatutPret.APPROUVE);

        String contenu = String.format(
            "{\"periode\":{\"debut\":\"%s\",\"fin\":\"%s\"},\"statistiques\":{\"transactions\":%d,\"pretsApprouves\":%d}}",
            dateDebut,
            dateFin,
            nombreTransactions,
            nombrePretsApprouves
        );

        Rapport rapport = new Rapport();
        rapport.setDateGeneration(LocalDate.now());
        rapport.setDatePeriodeDebut(dateDebut);
        rapport.setDatePeriodeFin(dateFin);
        rapport.setType(TypeRapport.FINANCIER);
        rapport.setContenu(contenu);
        rapport.setGenereAutomatiquement(automatique);

        Rapport savedRapport = rapportRepository.save(rapport);
        return rapportMapper.toDto(savedRapport);
    }

    /**
     * Récupère tous les rapports d'un agent.
     */
    public List<RapportDTO> getRapportsAgent(Long agentId) {
        List<Rapport> rapports = rapportRepository.findByAgentIdOrderByDateGenerationDesc(agentId);
        return rapportMapper.toDto(rapports);
    }

    /**
     * Récupère tous les rapports d'un gérant.
     */
    public List<RapportDTO> getRapportsGerant(Long gerantId) {
        List<Rapport> rapports = rapportRepository.findByGerantIdOrderByDateGenerationDesc(gerantId);
        return rapportMapper.toDto(rapports);
    }

    /**
     * Génère les rapports automatiques pour tous les agents et gérants (appelé par le scheduler).
     */
    public void genererRapportsAutomatiques() {
        log.info("Génération automatique des rapports (tous les 28 jours)");

        LocalDate dateFin = LocalDate.now();
        LocalDate dateDebut = dateFin.minusDays(28);

        // Rapports pour tous les agents
        List<Agent> agents = agentRepository.findAll();
        for (Agent agent : agents) {
            try {
                genererRapportActiviteAgent(agent.getId(), dateDebut, dateFin, true);
            } catch (Exception e) {
                log.error("Erreur lors de la génération du rapport pour l'agent {}", agent.getId(), e);
            }
        }

        // Rapports pour tous les gérants
        List<Gerant> gerants = gerantRepository.findAll();
        for (Gerant gerant : gerants) {
            try {
                genererRapportActiviteGerant(gerant.getId(), dateDebut, dateFin, true);
            } catch (Exception e) {
                log.error("Erreur lors de la génération du rapport pour le gérant {}", gerant.getId(), e);
            }
        }

        // Rapport financier global
        try {
            genererRapportFinancier(dateDebut, dateFin, true);
        } catch (Exception e) {
            log.error("Erreur lors de la génération du rapport financier", e);
        }

        log.info("Génération automatique des rapports terminée");
    }
}

package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.DemandeSuppression;
import com.memoire.miabefinance.domain.Gerant;
import com.memoire.miabefinance.domain.Tontine;
import com.memoire.miabefinance.domain.enumeration.StatutDemandeSuppression;
import com.memoire.miabefinance.repository.DemandeSuppressionRepository;
import com.memoire.miabefinance.repository.GerantRepository;
import com.memoire.miabefinance.repository.TontineRepository;
import com.memoire.miabefinance.service.dto.DemandeSuppressionDTO;
import com.memoire.miabefinance.service.dto.TontineDTO;
import com.memoire.miabefinance.service.mapper.DemandeSuppressionMapper;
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
    private final DemandeSuppressionRepository demandeSuppressionRepository;
    private final GerantRepository gerantRepository;
    private final TontineMapper tontineMapper;
    private final DemandeSuppressionMapper demandeSuppressionMapper;

    public GerantDashboardService(
        TontineRepository tontineRepository,
        DemandeSuppressionRepository demandeSuppressionRepository,
        GerantRepository gerantRepository,
        TontineMapper tontineMapper,
        DemandeSuppressionMapper demandeSuppressionMapper
    ) {
        this.tontineRepository = tontineRepository;
        this.demandeSuppressionRepository = demandeSuppressionRepository;
        this.gerantRepository = gerantRepository;
        this.tontineMapper = tontineMapper;
        this.demandeSuppressionMapper = demandeSuppressionMapper;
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

    /**
     * Get all demandes de suppression en attente.
     *
     * @return la liste des demandes de suppression en attente
     */
    @Transactional(readOnly = true)
    public List<DemandeSuppressionDTO> getDemandesSuppressionEnAttente() {
        LOG.debug("Request to get all demandes de suppression en attente");
        List<DemandeSuppression> demandes = demandeSuppressionRepository.findByStatut(StatutDemandeSuppression.EN_ATTENTE);
        return demandeSuppressionMapper.toDto(demandes);
    }

    /**
     * Get all demandes de suppression (toutes les demandes, peu importe le statut).
     *
     * @return la liste de toutes les demandes de suppression
     */
    @Transactional(readOnly = true)
    public List<DemandeSuppressionDTO> getAllDemandesSuppression() {
        LOG.debug("Request to get all demandes de suppression");
        List<DemandeSuppression> demandes = demandeSuppressionRepository.findAll();
        return demandeSuppressionMapper.toDto(demandes);
    }

    /**
     * Approuver une demande de suppression et supprimer la tontine.
     *
     * @param demandeId l'ID de la demande
     * @param gerantId l'ID du gérant qui traite
     * @return la demande mise à jour
     */
    public DemandeSuppressionDTO approuverDemandeSuppression(Long demandeId, Long gerantId) {
        LOG.debug("Request to approve DemandeSuppression : {} by Gerant : {}", demandeId, gerantId);

        Optional<DemandeSuppression> demandeOpt = demandeSuppressionRepository.findById(demandeId);
        Optional<Gerant> gerantOpt = gerantRepository.findById(gerantId);

        if (demandeOpt.isEmpty()) {
            throw new RuntimeException("Demande de suppression non trouvée");
        }
        if (gerantOpt.isEmpty()) {
            throw new RuntimeException("Gérant non trouvé");
        }

        DemandeSuppression demande = demandeOpt.get();
        demande.setStatut(StatutDemandeSuppression.APPROUVEE);
        demande.setDateTraitement(LocalDate.now());
        demande.setGerantTraitant(gerantOpt.get());

        // Supprimer la tontine
        Tontine tontine = demande.getTontine();
        tontineRepository.delete(tontine);

        DemandeSuppression savedDemande = demandeSuppressionRepository.save(demande);
        return demandeSuppressionMapper.toDto(savedDemande);
    }

    /**
     * Rejeter une demande de suppression.
     *
     * @param demandeId l'ID de la demande
     * @param gerantId l'ID du gérant qui traite
     * @return la demande mise à jour
     */
    public DemandeSuppressionDTO rejeterDemandeSuppression(Long demandeId, Long gerantId) {
        LOG.debug("Request to reject DemandeSuppression : {} by Gerant : {}", demandeId, gerantId);

        Optional<DemandeSuppression> demandeOpt = demandeSuppressionRepository.findById(demandeId);
        Optional<Gerant> gerantOpt = gerantRepository.findById(gerantId);

        if (demandeOpt.isEmpty()) {
            throw new RuntimeException("Demande de suppression non trouvée");
        }
        if (gerantOpt.isEmpty()) {
            throw new RuntimeException("Gérant non trouvé");
        }

        DemandeSuppression demande = demandeOpt.get();
        demande.setStatut(StatutDemandeSuppression.REJETEE);
        demande.setDateTraitement(LocalDate.now());
        demande.setGerantTraitant(gerantOpt.get());

        DemandeSuppression savedDemande = demandeSuppressionRepository.save(demande);
        return demandeSuppressionMapper.toDto(savedDemande);
    }

    /**
     * Get tontines avec demande de suppression en attente (ne peuvent pas être supprimées directement).
     *
     * @return la liste des IDs de tontines avec demande de suppression en attente
     */
    @Transactional(readOnly = true)
    public List<Long> getTontinesAvecDemandeSuppressionEnAttente() {
        LOG.debug("Request to get tontines with pending deletion requests");
        List<DemandeSuppression> demandes = demandeSuppressionRepository.findByStatut(StatutDemandeSuppression.EN_ATTENTE);
        return demandes.stream().map(d -> d.getTontine().getId()).collect(Collectors.toList());
    }
}

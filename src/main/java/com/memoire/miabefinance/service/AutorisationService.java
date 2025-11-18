package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.*;
import com.memoire.miabefinance.domain.enumeration.StatutDemande;
import com.memoire.miabefinance.repository.*;
import com.memoire.miabefinance.security.AuthoritiesConstants;
import com.memoire.miabefinance.security.SecurityUtils;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service pour la gestion des autorisations et permissions.
 */
@Service
@Transactional(readOnly = true)
public class AutorisationService {

    private static final Logger log = LoggerFactory.getLogger(AutorisationService.class);

    private final TontineRepository tontineRepository;
    private final ClientRepository clientRepository;
    private final AgentRepository agentRepository;
    private final DemandeModificationTontineRepository demandeModificationTontineRepository;
    private final DemandeSuppressionRepository demandeSuppressionRepository;
    private final DemandeDesactivationClientRepository demandeDesactivationClientRepository;
    private final UserRepository userRepository;

    public AutorisationService(
        TontineRepository tontineRepository,
        ClientRepository clientRepository,
        AgentRepository agentRepository,
        DemandeModificationTontineRepository demandeModificationTontineRepository,
        DemandeSuppressionRepository demandeSuppressionRepository,
        DemandeDesactivationClientRepository demandeDesactivationClientRepository,
        UserRepository userRepository
    ) {
        this.tontineRepository = tontineRepository;
        this.clientRepository = clientRepository;
        this.agentRepository = agentRepository;
        this.demandeModificationTontineRepository = demandeModificationTontineRepository;
        this.demandeSuppressionRepository = demandeSuppressionRepository;
        this.demandeDesactivationClientRepository = demandeDesactivationClientRepository;
        this.userRepository = userRepository;
    }

    /**
     * VÃ©rifie si l'utilisateur peut modifier une tontine.
     * Les agents doivent avoir une autorisation approuvÃ©e du gÃ©rant.
     */
    public boolean peutModifierTontine(Long tontineId, Long userId) {
        log.debug("VÃ©rification autorisation modification tontine {} pour utilisateur {}", tontineId, userId);

        // Le gÃ©rant peut toujours modifier
        if (SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.GERANT)) {
            return true;
        }

        // L'agent doit avoir une demande approuvÃ©e
        if (SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.AGENT)) {
            List<DemandeModificationTontine> demandesApprouvees = demandeModificationTontineRepository.findByTontineIdAndStatut(
                tontineId,
                StatutDemande.APPROUVEE
            );
            return !demandesApprouvees.isEmpty();
        }

        return false;
    }

    /**
     * VÃ©rifie si l'utilisateur peut supprimer une tontine.
     * Les agents doivent avoir une autorisation approuvÃ©e du gÃ©rant.
     */
    public boolean peutSupprimerTontine(Long tontineId, Long userId) {
        log.debug("VÃ©rification autorisation suppression tontine {} pour utilisateur {}", tontineId, userId);

        // Le gÃ©rant peut toujours supprimer aprÃ¨s approbation de la demande
        if (SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.GERANT)) {
            List<DemandeSuppression> demandesApprouvees = demandeSuppressionRepository
                .findByTontineId(tontineId)
                .stream()
                .filter(d -> d.getStatut() == com.memoire.miabefinance.domain.enumeration.StatutDemandeSuppression.APPROUVEE)
                .toList();
            return !demandesApprouvees.isEmpty();
        }

        // L'agent ne peut jamais supprimer directement
        return false;
    }

    /**
     * VÃ©rifie si l'utilisateur peut dÃ©sactiver/rÃ©activer un client.
     * Les agents doivent avoir une autorisation approuvÃ©e du gÃ©rant.
     */
    public boolean peutDesactiverClient(Long clientId, Long userId) {
        log.debug("VÃ©rification autorisation dÃ©sactivation client {} pour utilisateur {}", clientId, userId);

        // Le gÃ©rant peut toujours dÃ©sactiver aprÃ¨s approbation de la demande
        if (SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.GERANT)) {
            List<DemandeDesactivationClient> demandesApprouvees = demandeDesactivationClientRepository.findByClientIdAndStatut(
                clientId,
                StatutDemande.APPROUVEE
            );
            return !demandesApprouvees.isEmpty();
        }

        // L'agent ne peut jamais dÃ©sactiver directement
        return false;
    }

    /**
     * VÃ©rifie si un agent gÃ¨re un client spÃ©cifique.
     */
    public boolean agentGereClient(Long agentId, Long clientId) {
        Client client = clientRepository.findById(clientId).orElse(null);
        if (client == null || client.getAgent() == null) {
            return false;
        }
        return client.getAgent().getId().equals(agentId);
    }

    /**
     * VÃ©rifie si une tontine appartient Ã  l'agence d'un agent.
     */
    public boolean tontineAppartientAgenceAgent(Long agentId, Long tontineId) {
        Agent agent = agentRepository.findById(agentId).orElse(null);
        Tontine tontine = tontineRepository.findById(tontineId).orElse(null);

        if (agent == null || tontine == null || agent.getAgence() == null) {
            return false;
        }

        return tontine.getAgence().getId().equals(agent.getAgence().getId());
    }
}

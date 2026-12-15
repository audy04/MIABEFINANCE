package com.memoire.miabefinance.service.scheduler;

import com.memoire.miabefinance.service.RapportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduler pour la génération automatique des rapports tous les 28 jours.
 */
@Component
public class RapportScheduler {

    private static final Logger log = LoggerFactory.getLogger(RapportScheduler.class);

    private final RapportService rapportService;

    public RapportScheduler(RapportService rapportService) {
        this.rapportService = rapportService;
    }

    /**
     * Génère les rapports automatiques tous les 28 jours.
     * Cron expression : 0 0 2 1/28 * ? = Tous les 28 jours à 2h du matin
     */
    @Scheduled(cron = "0 0 2 1/28 * ?")
    public void genererRapportsAutomatiques() {
        log.info("Démarrage de la génération automatique des rapports (tous les 28 jours)");
        try {
            rapportService.genererRapportsAutomatiques();
            log.info("Génération automatique des rapports terminée avec succès");
        } catch (Exception e) {
            log.error("Erreur lors de la génération automatique des rapports", e);
        }
    }
    /**
     * Pour tester manuellement : génère les rapports toutes les 5 minutes
     * À décommenter pour les tests, commenter en production
     */
    // @Scheduled(cron = "0 */5 * * * ?")
    // public void genererRapportsTest() {
    //     log.info("Test - Génération des rapports (toutes les 5 minutes)");
    //     rapportService.genererRapportsAutomatiques();
    // }
}

package com.memoire.miabefinance.service;

import com.memoire.miabefinance.repository.ClientRepository;
import java.security.SecureRandom;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service pour la génération de numéros de compte uniques à 6 chiffres.
 */
@Service
@Transactional
public class NumeroCompteService {

    private final ClientRepository clientRepository;
    private final SecureRandom secureRandom;

    public NumeroCompteService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
        this.secureRandom = new SecureRandom();
    }

    /**
     * Génère un numéro de compte unique à 6 chiffres.
     * @return un numéro de compte unique
     */
    public String genererNumeroCompte() {
        String numeroCompte;
        int tentatives = 0;
        final int MAX_TENTATIVES = 100;

        do {
            numeroCompte = genererNumeroAleatoire();
            tentatives++;

            if (tentatives >= MAX_TENTATIVES) {
                throw new RuntimeException("Impossible de générer un numéro de compte unique après " + MAX_TENTATIVES + " tentatives");
            }
        } while (clientRepository.existsByNumeroCompte(numeroCompte));

        return numeroCompte;
    }

    /**
     * Génère un numéro aléatoire à 6 chiffres.
     * @return un String de 6 chiffres
     */
    private String genererNumeroAleatoire() {
        // Génère un nombre entre 100000 et 999999
        int numero = 100000 + secureRandom.nextInt(900000);
        return String.valueOf(numero);
    }
}

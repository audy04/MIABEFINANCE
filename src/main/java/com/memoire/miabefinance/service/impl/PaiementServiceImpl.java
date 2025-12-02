package com.memoire.miabefinance.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.memoire.miabefinance.domain.Client;
import com.memoire.miabefinance.domain.Paiement;
import com.memoire.miabefinance.domain.enumeration.ModePaiement;
import com.memoire.miabefinance.domain.enumeration.StatutPaiement;
import com.memoire.miabefinance.domain.enumeration.TransactionType;
import com.memoire.miabefinance.repository.ClientRepository;
import com.memoire.miabefinance.repository.PaiementRepository;
import com.memoire.miabefinance.repository.search.PaiementSearchRepository;
import com.memoire.miabefinance.service.FedaPayService;
import com.memoire.miabefinance.service.PaiementService;
import com.memoire.miabefinance.service.TransactionService;
import com.memoire.miabefinance.service.dto.ClientDTO;
import com.memoire.miabefinance.service.dto.PaiementDTO;
import com.memoire.miabefinance.service.dto.TontineDTO;
import com.memoire.miabefinance.service.dto.TransactionDTO;
import com.memoire.miabefinance.service.mapper.PaiementMapper;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.memoire.miabefinance.domain.Paiement}.
 */
@Service
@Transactional
public class PaiementServiceImpl implements PaiementService {

    private static final Logger log = LoggerFactory.getLogger(PaiementServiceImpl.class);

    private final PaiementRepository paiementRepository;
    private final PaiementMapper paiementMapper;
    private final PaiementSearchRepository paiementSearchRepository;
    private final FedaPayService fedaPayService;
    private final ObjectMapper objectMapper;
    private final ClientRepository clientRepository;
    private final TransactionService transactionService;

    public PaiementServiceImpl(
        PaiementRepository paiementRepository,
        PaiementMapper paiementMapper,
        PaiementSearchRepository paiementSearchRepository,
        FedaPayService fedaPayService,
        ObjectMapper objectMapper,
        ClientRepository clientRepository,
        TransactionService transactionService
    ) {
        this.paiementRepository = paiementRepository;
        this.paiementMapper = paiementMapper;
        this.paiementSearchRepository = paiementSearchRepository;
        this.fedaPayService = fedaPayService;
        this.objectMapper = objectMapper;
        this.clientRepository = clientRepository;
        this.transactionService = transactionService;
    }

    @Override
    public PaiementDTO save(PaiementDTO paiementDTO) {
        log.debug("Request to save Paiement : {}", paiementDTO);
        Paiement paiement = paiementMapper.toEntity(paiementDTO);
        paiement = paiementRepository.save(paiement);
        paiementSearchRepository.index(paiement);
        return paiementMapper.toDto(paiement);
    }

    @Override
    public PaiementDTO update(PaiementDTO paiementDTO) {
        log.debug("Request to update Paiement : {}", paiementDTO);
        Paiement paiement = paiementMapper.toEntity(paiementDTO);
        paiement = paiementRepository.save(paiement);
        paiementSearchRepository.index(paiement);
        return paiementMapper.toDto(paiement);
    }

    @Override
    public Optional<PaiementDTO> partialUpdate(PaiementDTO paiementDTO) {
        log.debug("Request to partially update Paiement : {}", paiementDTO);

        return paiementRepository
            .findById(paiementDTO.getId())
            .map(existingPaiement -> {
                paiementMapper.partialUpdate(existingPaiement, paiementDTO);
                return existingPaiement;
            })
            .map(paiementRepository::save)
            .map(savedPaiement -> {
                paiementSearchRepository.index(savedPaiement);
                return savedPaiement;
            })
            .map(paiementMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaiementDTO> findAll() {
        log.debug("Request to get all Paiements");
        return paiementRepository.findAll().stream().map(paiementMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PaiementDTO> findOne(Long id) {
        log.debug("Request to get Paiement : {}", id);
        return paiementRepository.findById(id).map(paiementMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        log.debug("Request to delete Paiement : {}", id);
        paiementRepository.deleteById(id);
        paiementSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaiementDTO> search(String query) {
        log.debug("Request to search Paiements for query {}", query);
        return paiementSearchRepository.search(query).map(paiementMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaiementDTO> findByClientId(Long clientId) {
        log.debug("Request to get all Paiements for client : {}", clientId);
        return paiementRepository
            .findByClientIdOrderByDateCreationDesc(clientId)
            .stream()
            .map(paiementMapper::toDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaiementDTO> findByTontineId(Long tontineId) {
        log.debug("Request to get all Paiements for tontine : {}", tontineId);
        return paiementRepository.findByTontineId(tontineId).stream().map(paiementMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaiementDTO> findByAgentId(Long agentId) {
        log.debug("Request to get all Paiements for agent's clients : {}", agentId);
        return paiementRepository
            .findByClientAgentIdOrderByDateCreationDesc(agentId)
            .stream()
            .map(paiementMapper::toDto)
            .collect(Collectors.toList());
    }

    @Override
    public PaiementDTO initierPaiement(PaiementDTO paiementDTO) {
        log.debug("Request to initiate payment : {}", paiementDTO);

        // Charger les données du client pour FedaPay
        if (paiementDTO.getClientId() != null) {
            Optional<Client> clientOpt = clientRepository.findById(paiementDTO.getClientId());
            if (clientOpt.isPresent()) {
                Client client = clientOpt.get();
                paiementDTO.setClientNom(client.getNom());
                paiementDTO.setClientPrenoms(client.getPrenoms());
                log.debug("Client data loaded: {} {}", client.getNom(), client.getPrenoms());
            } else {
                throw new RuntimeException("Client non trouvé avec l'ID: " + paiementDTO.getClientId());
            }
        }

        // Générer une référence unique
        if (paiementDTO.getReferenceExterne() == null || paiementDTO.getReferenceExterne().isEmpty()) {
            paiementDTO.setReferenceExterne("PAY-" + UUID.randomUUID().toString());
        }

        // Définir une description par défaut si vide
        if (paiementDTO.getDescription() == null || paiementDTO.getDescription().isEmpty()) {
            if (paiementDTO.getTontineId() != null) {
                paiementDTO.setDescription("Paiement adhésion tontine");
            } else {
                paiementDTO.setDescription("Paiement");
            }
        }

        // Définir la date de création
        paiementDTO.setDateCreation(Instant.now());

        // Définir le statut initial
        paiementDTO.setStatut(StatutPaiement.EN_ATTENTE);

        // Sauvegarder le paiement
        Paiement paiement = paiementMapper.toEntity(paiementDTO);
        paiement = paiementRepository.save(paiement);

        // Conserver l'ID généré mais garder les données client du DTO original
        paiementDTO.setId(paiement.getId());

        try {
            // Initier la transaction avec FedaPay (utilise paiementDTO avec les données client complètes)
            log.debug("Initiating FedaPay transaction for payment: {}", paiementDTO.getReferenceExterne());
            Map<String, Object> fedaPayResponse = fedaPayService.initierTransaction(paiementDTO);

            // Mettre à jour le paiement avec les informations de FedaPay
            paiementDTO.setTransactionIdFedapay((String) fedaPayResponse.get("transaction_id"));

            // Ajouter l'URL de paiement pour redirection côté client
            if (fedaPayResponse.containsKey("url")) {
                paiementDTO.setUrlPaiement((String) fedaPayResponse.get("url"));
                log.debug("Payment URL added to DTO: {}", fedaPayResponse.get("url"));
            }

            paiement = paiementMapper.toEntity(paiementDTO);
            paiement = paiementRepository.save(paiement);
            paiementSearchRepository.index(paiement);

            log.info("Payment initiated successfully with FedaPay transaction ID: {}", fedaPayResponse.get("transaction_id"));
            return paiementDTO;
        } catch (Exception e) {
            // Mettre à jour le statut en cas d'erreur
            log.error("Error initiating payment with FedaPay", e);
            paiement.setStatut(StatutPaiement.ECHOUE);
            paiement.setMessageErreur(e.getMessage());
            paiement = paiementRepository.save(paiement);
            paiementSearchRepository.index(paiement);

            throw new RuntimeException("Erreur lors de l'initiation du paiement: " + e.getMessage(), e);
        }
    }

    @Override
    public PaiementDTO verifierStatutPaiement(String transactionId) {
        log.debug("Request to verify payment status for transaction : {}", transactionId);

        Paiement paiement = paiementRepository.findByTransactionIdFedapay(transactionId);
        if (paiement == null) {
            throw new RuntimeException("Paiement non trouvé pour la transaction: " + transactionId);
        }

        try {
            Map<String, Object> statusInfo = fedaPayService.verifierTransaction(transactionId);

            String status = (String) statusInfo.get("status");
            Boolean approved = (Boolean) statusInfo.get("approved");

            if (approved != null && approved) {
                paiement.setStatut(StatutPaiement.APPROUVE);
                paiement.setDatePaiement(Instant.now());

                // Mettre à jour le solde du client
                Client client = paiement.getClient();
                if (client != null) {
                    log.debug("Updating client balance for payment: {}", transactionId);
                    BigDecimal nouveauSolde = (client.getSolde() != null ? client.getSolde() : BigDecimal.ZERO).add(paiement.getMontant());
                    client.setSolde(nouveauSolde);
                    clientRepository.save(client);
                    log.info("Client {} balance updated: {} FCFA", client.getId(), nouveauSolde);
                }

                // Créer une Transaction si le paiement concerne une tontine
                if (paiement.getTontine() != null) {
                    log.debug("Creating Transaction for approved tontine payment: {}", transactionId);
                    try {
                        creerTransactionPourPaiement(paiement);
                    } catch (Exception e) {
                        log.error("Error creating Transaction for payment: {}", transactionId, e);
                        // Continue même si la création de transaction échoue
                    }
                }
            } else if ("canceled".equals(status)) {
                paiement.setStatut(StatutPaiement.ANNULE);
            } else if ("declined".equals(status)) {
                paiement.setStatut(StatutPaiement.ECHOUE);
                if (statusInfo.containsKey("reason")) {
                    paiement.setMessageErreur((String) statusInfo.get("reason"));
                }
            }

            paiement = paiementRepository.save(paiement);
            paiementSearchRepository.index(paiement);

            log.info("Payment status updated for transaction {}: {}", transactionId, paiement.getStatut());
            return paiementMapper.toDto(paiement);
        } catch (Exception e) {
            log.error("Error verifying payment status", e);
            throw new RuntimeException("Erreur lors de la vérification du statut: " + e.getMessage(), e);
        }
    }

    @Override
    public void traiterWebhook(String webhookData) {
        log.debug("Processing FedaPay webhook");

        try {
            JsonNode webhookJson = objectMapper.readTree(webhookData);
            String transactionId = webhookJson.get("entity").get("id").asText();

            verifierStatutPaiement(transactionId);

            log.info("Webhook processed successfully for transaction: {}", transactionId);
        } catch (Exception e) {
            log.error("Error processing FedaPay webhook", e);
            throw new RuntimeException("Erreur lors du traitement du webhook: " + e.getMessage(), e);
        }
    }

    /**
     * Crée une Transaction à partir d'un Paiement approuvé pour une tontine
     */
    private void creerTransactionPourPaiement(Paiement paiement) {
        log.debug("Creating Transaction for payment: {}", paiement.getId());

        TransactionDTO transactionDTO = new TransactionDTO();

        // Montant
        transactionDTO.setMontant(paiement.getMontant().toString());

        // Type de transaction: COTISATION pour les paiements de tontine
        transactionDTO.setTypeTransaction(TransactionType.COTISATION);

        // Mode de paiement: détecter selon le numéro de téléphone ou moyenPaiement
        transactionDTO.setModePaiement(determinerModePaiement(paiement));

        // Client
        ClientDTO clientDTO = new ClientDTO();
        clientDTO.setId(paiement.getClient().getId());
        transactionDTO.setClient(clientDTO);

        // Tontine
        TontineDTO tontineDTO = new TontineDTO();
        tontineDTO.setId(paiement.getTontine().getId());
        transactionDTO.setTontine(tontineDTO);

        // Pret: null pour les cotisations de tontine
        transactionDTO.setPret(null);

        // Sauvegarder la transaction
        TransactionDTO savedTransaction = transactionService.save(transactionDTO);

        log.info(
            "Transaction created successfully: {} for payment: {} (tontine: {})",
            savedTransaction.getId(),
            paiement.getId(),
            paiement.getTontine().getId()
        );
    }

    /**
     * Détermine le mode de paiement selon les informations du paiement
     */
    private ModePaiement determinerModePaiement(Paiement paiement) {
        String numeroTelephone = paiement.getNumeroTelephone();
        String moyenPaiement = paiement.getMoyenPaiement();

        // Si le moyen de paiement est déjà défini
        if (moyenPaiement != null && !moyenPaiement.isEmpty()) {
            if (moyenPaiement.toUpperCase().contains("TMONEY")) {
                return ModePaiement.TMONEY;
            } else if (moyenPaiement.toUpperCase().contains("FLOOZ") || moyenPaiement.toUpperCase().contains("MOOV")) {
                return ModePaiement.FLOOZ;
            }
        }

        // Détecter selon le numéro de téléphone (préfixes au Bénin)
        if (numeroTelephone != null && !numeroTelephone.isEmpty()) {
            // TMoney (Togocel): commence généralement par +228 ou 228
            if (numeroTelephone.startsWith("+228") || numeroTelephone.startsWith("228")) {
                return ModePaiement.TMONEY;
            }
            // Flooz (Moov Bénin): autres numéros béninois
            if (numeroTelephone.startsWith("+229") || numeroTelephone.startsWith("229")) {
                return ModePaiement.FLOOZ;
            }
        }

        // Par défaut: FLOOZ (le plus courant au Bénin)
        return ModePaiement.FLOOZ;
    }
}

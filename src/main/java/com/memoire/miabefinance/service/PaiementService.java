package com.memoire.miabefinance.service;

import com.memoire.miabefinance.service.dto.PaiementDTO;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link com.memoire.miabefinance.domain.Paiement}.
 */
public interface PaiementService {
    /**
     * Save a paiement.
     *
     * @param paiementDTO the entity to save.
     * @return the persisted entity.
     */
    PaiementDTO save(PaiementDTO paiementDTO);

    /**
     * Updates a paiement.
     *
     * @param paiementDTO the entity to update.
     * @return the persisted entity.
     */
    PaiementDTO update(PaiementDTO paiementDTO);

    /**
     * Partially updates a paiement.
     *
     * @param paiementDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<PaiementDTO> partialUpdate(PaiementDTO paiementDTO);

    /**
     * Get all the paiements.
     *
     * @return the list of entities.
     */
    List<PaiementDTO> findAll();

    /**
     * Get the "id" paiement.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<PaiementDTO> findOne(Long id);

    /**
     * Delete the "id" paiement.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    /**
     * Search for the paiement corresponding to the query.
     *
     * @param query the query of the search.
     * @return the list of entities.
     */
    List<PaiementDTO> search(String query);

    /**
     * Get all paiements for a client.
     *
     * @param clientId the id of the client.
     * @return the list of entities.
     */
    List<PaiementDTO> findByClientId(Long clientId);

    /**
     * Get all paiements for a tontine.
     *
     * @param tontineId the id of the tontine.
     * @return the list of entities.
     */
    List<PaiementDTO> findByTontineId(Long tontineId);

    /**
     * Get all paiements for clients of an agent.
     *
     * @param agentId the id of the agent.
     * @return the list of entities.
     */
    List<PaiementDTO> findByAgentId(Long agentId);

    /**
     * Initiate a payment with FedaPay.
     *
     * @param paiementDTO the payment details.
     * @return the payment DTO with transaction info.
     */
    PaiementDTO initierPaiement(PaiementDTO paiementDTO);

    /**
     * Verify a payment status with FedaPay.
     *
     * @param transactionId the FedaPay transaction ID.
     * @return the updated payment DTO.
     */
    PaiementDTO verifierStatutPaiement(String transactionId);

    /**
     * Process webhook from FedaPay.
     *
     * @param webhookData the webhook data.
     */
    void traiterWebhook(String webhookData);
}

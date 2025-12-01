package com.memoire.miabefinance.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.memoire.miabefinance.config.ApplicationProperties;
import com.memoire.miabefinance.service.dto.PaiementDTO;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Service pour l'intégration avec FedaPay
 */
@Service
public class FedaPayService {

    private static final Logger log = LoggerFactory.getLogger(FedaPayService.class);

    private final ApplicationProperties applicationProperties;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public FedaPayService(ApplicationProperties applicationProperties, RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.applicationProperties = applicationProperties;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Initialise une transaction de paiement avec FedaPay
     */
    public Map<String, Object> initierTransaction(PaiementDTO paiementDTO) {
        try {
            String url = getBaseUrl() + "/v1/transactions";

            Map<String, Object> requestBody = new HashMap<>();

            // Customer information
            Map<String, Object> customer = new HashMap<>();
            customer.put("firstname", paiementDTO.getClientPrenoms());
            customer.put("lastname", paiementDTO.getClientNom());

            // Phone number as object with number and country
            Map<String, Object> phoneNumber = new HashMap<>();
            phoneNumber.put("number", paiementDTO.getNumeroTelephone());
            phoneNumber.put("country", "BJ"); // Benin
            customer.put("phone_number", phoneNumber);

            // Build request body
            requestBody.put("description", paiementDTO.getDescription()); // String simple, pas un objet
            requestBody.put("amount", paiementDTO.getMontant().intValue());
            requestBody.put("currency", Map.of("iso", "XOF"));
            requestBody.put("customer", customer);
            requestBody.put("callback_url", applicationProperties.getFedapay().getCallbackUrl()); // Webhook serveur-à-serveur

            // URL de retour pour l'utilisateur après paiement - redirection vers la page de détails de la tontine
            if (applicationProperties.getFedapay().getReturnUrl() != null && paiementDTO.getTontineId() != null) {
                // Rediriger vers la page de détails de la tontine après paiement
                String returnUrl = applicationProperties
                    .getFedapay()
                    .getReturnUrl()
                    .replace("/paiement-succes", "/tontine/" + paiementDTO.getTontineId() + "/view");
                requestBody.put("return_url", returnUrl);
            } else if (applicationProperties.getFedapay().getReturnUrl() != null) {
                requestBody.put("return_url", applicationProperties.getFedapay().getReturnUrl());
            }

            // Stocker l'ID de la tontine dans les métadonnées
            Map<String, Object> metadata = new java.util.HashMap<>();
            metadata.put("reference", paiementDTO.getReferenceExterne());
            if (paiementDTO.getTontineId() != null) {
                metadata.put("tontineId", paiementDTO.getTontineId().toString());
            }
            requestBody.put("custom_metadata", metadata);

            HttpHeaders headers = createHeaders();
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            log.debug("Sending FedaPay request to: {} (environment: {})", url, applicationProperties.getFedapay().getEnvironment());
            log.debug("Request body: {}", objectMapper.writeValueAsString(requestBody));
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, request, String.class);

            if (response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) {
                JsonNode responseJson = objectMapper.readTree(response.getBody());
                log.debug("FedaPay response body: {}", response.getBody());

                JsonNode transactionNode = responseJson.get("v1/transaction");
                if (transactionNode == null) {
                    log.error("Cannot find 'v1/transaction' in response. Response keys: {}", responseJson.fieldNames());
                    throw new RuntimeException("Format de réponse FedaPay inattendu");
                }

                Map<String, Object> result = new HashMap<>();
                result.put("transaction_id", String.valueOf(transactionNode.get("id").asLong()));
                result.put("token", transactionNode.has("payment_token") ? transactionNode.get("payment_token").asText() : null);
                result.put("url", transactionNode.has("payment_url") ? transactionNode.get("payment_url").asText() : null);
                result.put("status", transactionNode.get("status").asText());

                log.info("Transaction FedaPay créée avec succès: {}", result.get("transaction_id"));
                return result;
            } else {
                log.error("Erreur lors de la création de la transaction FedaPay: {}", response.getBody());
                throw new RuntimeException("Erreur lors de la création de la transaction: " + response.getStatusCode());
            }
        } catch (Exception e) {
            log.error("Erreur lors de l'initialisation de la transaction FedaPay", e);
            throw new RuntimeException("Erreur lors de l'initialisation du paiement: " + e.getMessage(), e);
        }
    }

    /**
     * Vérifie le statut d'une transaction FedaPay
     */
    public Map<String, Object> verifierTransaction(String transactionId) {
        try {
            String url = getBaseUrl() + "/v1/transactions/" + transactionId;

            HttpHeaders headers = createHeaders();
            HttpEntity<Void> request = new HttpEntity<>(headers);

            log.debug("Vérification de la transaction FedaPay: {}", transactionId);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode responseJson = objectMapper.readTree(response.getBody());
                JsonNode transactionNode = responseJson.get("v1/transaction");

                Map<String, Object> result = new HashMap<>();
                result.put("transaction_id", String.valueOf(transactionNode.get("id").asLong()));
                result.put("status", transactionNode.get("status").asText());
                result.put("amount", transactionNode.get("amount").asInt());
                result.put("approved", "approved".equals(transactionNode.get("status").asText()));

                if (transactionNode.has("reason")) {
                    result.put("reason", transactionNode.get("reason").asText());
                }

                log.info("Statut de la transaction {}: {}", transactionId, result.get("status"));
                return result;
            } else {
                log.error("Erreur lors de la vérification de la transaction: {}", response.getBody());
                throw new RuntimeException("Erreur lors de la vérification: " + response.getStatusCode());
            }
        } catch (Exception e) {
            log.error("Erreur lors de la vérification de la transaction FedaPay", e);
            throw new RuntimeException("Erreur lors de la vérification du paiement: " + e.getMessage(), e);
        }
    }

    /**
     * Génère un token pour le paiement (utilisé côté client)
     */
    public String genererTokenPaiement(BigDecimal montant, String description) {
        try {
            String url = getBaseUrl() + "/v1/transactions";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("description", description);
            requestBody.put("amount", montant.intValue());
            requestBody.put("currency", Map.of("iso", "XOF"));

            HttpHeaders headers = createHeaders();
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, request, String.class);

            if (response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) {
                JsonNode responseJson = objectMapper.readTree(response.getBody());
                JsonNode transactionNode = responseJson.get("v1/transaction");
                return transactionNode.has("payment_token") ? transactionNode.get("payment_token").asText() : null;
            } else {
                throw new RuntimeException("Erreur lors de la génération du token");
            }
        } catch (Exception e) {
            log.error("Erreur lors de la génération du token FedaPay", e);
            throw new RuntimeException("Erreur lors de la génération du token: " + e.getMessage(), e);
        }
    }

    /**
     * Crée les headers HTTP avec l'authentification Bearer Token
     */
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String privateKey = applicationProperties.getFedapay().getPrivateKey();

        if (privateKey == null || privateKey.isEmpty()) {
            log.error("FedaPay private key is null or empty!");
            throw new RuntimeException("FedaPay private key not configured");
        }

        // FedaPay utilise Bearer Token, pas Basic Auth
        headers.set("Authorization", "Bearer " + privateKey);

        log.debug(
            "FedaPay Authentication configured with Bearer token for environment: {}",
            applicationProperties.getFedapay().getEnvironment()
        );

        return headers;
    }

    /**
     * Retourne l'URL de base selon l'environnement
     */
    private String getBaseUrl() {
        return "sandbox".equals(applicationProperties.getFedapay().getEnvironment())
            ? "https://sandbox-api.fedapay.com"
            : "https://api.fedapay.com";
    }
}

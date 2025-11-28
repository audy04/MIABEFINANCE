package com.memoire.miabefinance.service.dto;

import com.memoire.miabefinance.domain.enumeration.StatutPaiement;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.memoire.miabefinance.domain.Paiement} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PaiementDTO implements Serializable {

    private Long id;

    @NotNull
    private BigDecimal montant;

    private StatutPaiement statut;

    private String referenceExterne;

    private String transactionIdFedapay;

    private String moyenPaiement;

    private String numeroTelephone;

    private Instant dateCreation;

    private Instant datePaiement;

    private String messageErreur;

    private String description;

    @NotNull
    private Long clientId;

    private String clientNom;

    private String clientPrenoms;

    private Long tontineId;

    private String tontineNom;

    // Champ transient pour l'URL de paiement FedaPay (non stocké en base)
    private transient String urlPaiement;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public StatutPaiement getStatut() {
        return statut;
    }

    public void setStatut(StatutPaiement statut) {
        this.statut = statut;
    }

    public String getReferenceExterne() {
        return referenceExterne;
    }

    public void setReferenceExterne(String referenceExterne) {
        this.referenceExterne = referenceExterne;
    }

    public String getTransactionIdFedapay() {
        return transactionIdFedapay;
    }

    public void setTransactionIdFedapay(String transactionIdFedapay) {
        this.transactionIdFedapay = transactionIdFedapay;
    }

    public String getMoyenPaiement() {
        return moyenPaiement;
    }

    public void setMoyenPaiement(String moyenPaiement) {
        this.moyenPaiement = moyenPaiement;
    }

    public String getNumeroTelephone() {
        return numeroTelephone;
    }

    public void setNumeroTelephone(String numeroTelephone) {
        this.numeroTelephone = numeroTelephone;
    }

    public Instant getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(Instant dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Instant getDatePaiement() {
        return datePaiement;
    }

    public void setDatePaiement(Instant datePaiement) {
        this.datePaiement = datePaiement;
    }

    public String getMessageErreur() {
        return messageErreur;
    }

    public void setMessageErreur(String messageErreur) {
        this.messageErreur = messageErreur;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public String getClientNom() {
        return clientNom;
    }

    public void setClientNom(String clientNom) {
        this.clientNom = clientNom;
    }

    public String getClientPrenoms() {
        return clientPrenoms;
    }

    public void setClientPrenoms(String clientPrenoms) {
        this.clientPrenoms = clientPrenoms;
    }

    public Long getTontineId() {
        return tontineId;
    }

    public void setTontineId(Long tontineId) {
        this.tontineId = tontineId;
    }

    public String getTontineNom() {
        return tontineNom;
    }

    public void setTontineNom(String tontineNom) {
        this.tontineNom = tontineNom;
    }

    public String getUrlPaiement() {
        return urlPaiement;
    }

    public void setUrlPaiement(String urlPaiement) {
        this.urlPaiement = urlPaiement;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PaiementDTO)) {
            return false;
        }

        PaiementDTO paiementDTO = (PaiementDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, paiementDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return (
            "PaiementDTO{" +
            "id=" +
            getId() +
            ", montant=" +
            getMontant() +
            ", statut='" +
            getStatut() +
            "'" +
            ", referenceExterne='" +
            getReferenceExterne() +
            "'" +
            ", transactionIdFedapay='" +
            getTransactionIdFedapay() +
            "'" +
            ", clientId=" +
            getClientId() +
            ", tontineId=" +
            getTontineId() +
            "}"
        );
    }
}

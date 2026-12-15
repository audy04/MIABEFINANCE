package com.memoire.miabefinance.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.memoire.miabefinance.domain.enumeration.StatutPaiement;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * A Paiement.
 */
@Entity
@Table(name = "paiement")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Paiement implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "montant", precision = 21, scale = 2, nullable = false)
    private BigDecimal montant;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutPaiement statut;

    @Column(name = "reference_externe")
    private String referenceExterne;

    @Column(name = "transaction_id_fedapay")
    private String transactionIdFedapay;

    @Column(name = "moyen_paiement")
    private String moyenPaiement;

    @Column(name = "numero_telephone")
    private String numeroTelephone;

    @NotNull
    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation;

    @Column(name = "date_paiement")
    private Instant datePaiement;

    @Column(name = "message_erreur", length = 500)
    private String messageErreur;

    @Column(name = "description")
    private String description;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "tontines", "prets", "transactions", "agent" }, allowSetters = true)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "agence", "clients", "transactions" }, allowSetters = true)
    private Tontine tontine;


    public Long getId() {
        return this.id;
    }

    public Paiement id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getMontant() {
        return this.montant;
    }

    public Paiement montant(BigDecimal montant) {
        this.setMontant(montant);
        return this;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public StatutPaiement getStatut() {
        return this.statut;
    }

    public Paiement statut(StatutPaiement statut) {
        this.setStatut(statut);
        return this;
    }

    public void setStatut(StatutPaiement statut) {
        this.statut = statut;
    }

    public String getReferenceExterne() {
        return this.referenceExterne;
    }

    public Paiement referenceExterne(String referenceExterne) {
        this.setReferenceExterne(referenceExterne);
        return this;
    }

    public void setReferenceExterne(String referenceExterne) {
        this.referenceExterne = referenceExterne;
    }

    public String getTransactionIdFedapay() {
        return this.transactionIdFedapay;
    }

    public Paiement transactionIdFedapay(String transactionIdFedapay) {
        this.setTransactionIdFedapay(transactionIdFedapay);
        return this;
    }

    public void setTransactionIdFedapay(String transactionIdFedapay) {
        this.transactionIdFedapay = transactionIdFedapay;
    }

    public String getMoyenPaiement() {
        return this.moyenPaiement;
    }

    public Paiement moyenPaiement(String moyenPaiement) {
        this.setMoyenPaiement(moyenPaiement);
        return this;
    }

    public void setMoyenPaiement(String moyenPaiement) {
        this.moyenPaiement = moyenPaiement;
    }

    public String getNumeroTelephone() {
        return this.numeroTelephone;
    }

    public Paiement numeroTelephone(String numeroTelephone) {
        this.setNumeroTelephone(numeroTelephone);
        return this;
    }

    public void setNumeroTelephone(String numeroTelephone) {
        this.numeroTelephone = numeroTelephone;
    }

    public Instant getDateCreation() {
        return this.dateCreation;
    }

    public Paiement dateCreation(Instant dateCreation) {
        this.setDateCreation(dateCreation);
        return this;
    }

    public void setDateCreation(Instant dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Instant getDatePaiement() {
        return this.datePaiement;
    }

    public Paiement datePaiement(Instant datePaiement) {
        this.setDatePaiement(datePaiement);
        return this;
    }

    public void setDatePaiement(Instant datePaiement) {
        this.datePaiement = datePaiement;
    }

    public String getMessageErreur() {
        return this.messageErreur;
    }

    public Paiement messageErreur(String messageErreur) {
        this.setMessageErreur(messageErreur);
        return this;
    }

    public void setMessageErreur(String messageErreur) {
        this.messageErreur = messageErreur;
    }

    public String getDescription() {
        return this.description;
    }

    public Paiement description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Client getClient() {
        return this.client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Paiement client(Client client) {
        this.setClient(client);
        return this;
    }

    public Tontine getTontine() {
        return this.tontine;
    }

    public void setTontine(Tontine tontine) {
        this.tontine = tontine;
    }

    public Paiement tontine(Tontine tontine) {
        this.setTontine(tontine);
        return this;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Paiement)) {
            return false;
        }
        return getId() != null && getId().equals(((Paiement) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return (
            "Paiement{" +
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
            ", moyenPaiement='" +
            getMoyenPaiement() +
            "'" +
            ", dateCreation='" +
            getDateCreation() +
            "'" +
            ", datePaiement='" +
            getDatePaiement() +
            "'" +
            "}"
        );
    }
}

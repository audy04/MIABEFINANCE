package com.memoire.miabefinance.service.dto;

import com.memoire.miabefinance.domain.enumeration.ModePaiement;
import com.memoire.miabefinance.domain.enumeration.TransactionType;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.memoire.miabefinance.domain.Transaction} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TransactionDTO implements Serializable {

    private Long id;

    @NotNull
    private String montant;

    @NotNull
    private TransactionType typeTransaction;

    @NotNull
    private ModePaiement modePaiement;

    @NotNull
    private ClientDTO client;

    @NotNull
    private TontineDTO tontine;

    @NotNull
    private PretDTO pret;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMontant() {
        return montant;
    }

    public void setMontant(String montant) {
        this.montant = montant;
    }

    public TransactionType getTypeTransaction() {
        return typeTransaction;
    }

    public void setTypeTransaction(TransactionType typeTransaction) {
        this.typeTransaction = typeTransaction;
    }

    public ModePaiement getModePaiement() {
        return modePaiement;
    }

    public void setModePaiement(ModePaiement modePaiement) {
        this.modePaiement = modePaiement;
    }

    public ClientDTO getClient() {
        return client;
    }

    public void setClient(ClientDTO client) {
        this.client = client;
    }

    public TontineDTO getTontine() {
        return tontine;
    }

    public void setTontine(TontineDTO tontine) {
        this.tontine = tontine;
    }

    public PretDTO getPret() {
        return pret;
    }

    public void setPret(PretDTO pret) {
        this.pret = pret;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TransactionDTO)) {
            return false;
        }

        TransactionDTO transactionDTO = (TransactionDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, transactionDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TransactionDTO{" +
            "id=" + getId() +
            ", montant='" + getMontant() + "'" +
            ", typeTransaction='" + getTypeTransaction() + "'" +
            ", modePaiement='" + getModePaiement() + "'" +
            ", client=" + getClient() +
            ", tontine=" + getTontine() +
            ", pret=" + getPret() +
            "}";
    }
}

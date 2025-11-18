package com.memoire.miabefinance.service.dto;

import com.memoire.miabefinance.domain.enumeration.StatutPaiement;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.memoire.miabefinance.domain.StatutPaiementTontine} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class StatutPaiementTontineDTO implements Serializable {

    private Long id;

    @NotNull
    private LocalDate periode;

    @NotNull
    private BigDecimal montant;

    @NotNull
    private StatutPaiement statut;

    private LocalDate datePaiement;

    private ClientDTO client;

    private TontineDTO tontine;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getPeriode() {
        return periode;
    }

    public void setPeriode(LocalDate periode) {
        this.periode = periode;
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

    public LocalDate getDatePaiement() {
        return datePaiement;
    }

    public void setDatePaiement(LocalDate datePaiement) {
        this.datePaiement = datePaiement;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StatutPaiementTontineDTO)) {
            return false;
        }

        StatutPaiementTontineDTO statutPaiementTontineDTO = (StatutPaiementTontineDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, statutPaiementTontineDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return (
            "StatutPaiementTontineDTO{" +
            "id=" +
            getId() +
            ", periode='" +
            getPeriode() +
            "'" +
            ", montant=" +
            getMontant() +
            ", statut='" +
            getStatut() +
            "'" +
            ", datePaiement='" +
            getDatePaiement() +
            "'" +
            ", client=" +
            getClient() +
            ", tontine=" +
            getTontine() +
            "}"
        );
    }
}

package com.memoire.miabefinance.service.dto;

import com.memoire.miabefinance.domain.enumeration.StatutDemande;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.memoire.miabefinance.domain.DemandeModificationTontine} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DemandeModificationTontineDTO implements Serializable {

    private Long id;

    @NotNull
    private LocalDate dateDemande;

    private LocalDate dateTraitement;

    @NotNull
    private String motif;

    @NotNull
    private StatutDemande statut;

    private TontineDTO tontine;

    private AgentDTO agentDemandeur;

    private GerantDTO gerantTraitant;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDateDemande() {
        return dateDemande;
    }

    public void setDateDemande(LocalDate dateDemande) {
        this.dateDemande = dateDemande;
    }

    public LocalDate getDateTraitement() {
        return dateTraitement;
    }

    public void setDateTraitement(LocalDate dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public StatutDemande getStatut() {
        return statut;
    }

    public void setStatut(StatutDemande statut) {
        this.statut = statut;
    }

    public TontineDTO getTontine() {
        return tontine;
    }

    public void setTontine(TontineDTO tontine) {
        this.tontine = tontine;
    }

    public AgentDTO getAgentDemandeur() {
        return agentDemandeur;
    }

    public void setAgentDemandeur(AgentDTO agentDemandeur) {
        this.agentDemandeur = agentDemandeur;
    }

    public GerantDTO getGerantTraitant() {
        return gerantTraitant;
    }

    public void setGerantTraitant(GerantDTO gerantTraitant) {
        this.gerantTraitant = gerantTraitant;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DemandeModificationTontineDTO)) {
            return false;
        }

        DemandeModificationTontineDTO demandeModificationTontineDTO = (DemandeModificationTontineDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, demandeModificationTontineDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return (
            "DemandeModificationTontineDTO{" +
            "id=" +
            getId() +
            ", dateDemande='" +
            getDateDemande() +
            "'" +
            ", dateTraitement='" +
            getDateTraitement() +
            "'" +
            ", motif='" +
            getMotif() +
            "'" +
            ", statut='" +
            getStatut() +
            "'" +
            ", tontine=" +
            getTontine() +
            ", agentDemandeur=" +
            getAgentDemandeur() +
            ", gerantTraitant=" +
            getGerantTraitant() +
            "}"
        );
    }
}

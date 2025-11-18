package com.memoire.miabefinance.service.dto;

import com.memoire.miabefinance.domain.enumeration.StatutDemande;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.memoire.miabefinance.domain.DemandeAdhesion} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DemandeAdhesionDTO implements Serializable {

    private Long id;

    @NotNull
    private LocalDate dateDemande;

    private LocalDate dateTraitement;

    private StatutDemande statut;

    private ClientDTO client;

    private TontineDTO tontine;

    private AgentDTO agentTraitant;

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

    public StatutDemande getStatut() {
        return statut;
    }

    public void setStatut(StatutDemande statut) {
        this.statut = statut;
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

    public AgentDTO getAgentTraitant() {
        return agentTraitant;
    }

    public void setAgentTraitant(AgentDTO agentTraitant) {
        this.agentTraitant = agentTraitant;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DemandeAdhesionDTO)) {
            return false;
        }

        DemandeAdhesionDTO demandeAdhesionDTO = (DemandeAdhesionDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, demandeAdhesionDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DemandeAdhesionDTO{" +
            "id=" + getId() +
            ", dateDemande='" + getDateDemande() + "'" +
            ", dateTraitement='" + getDateTraitement() + "'" +
            ", statut='" + getStatut() + "'" +
            ", client=" + getClient() +
            ", tontine=" + getTontine() +
            ", agentTraitant=" + getAgentTraitant() +
            "}";
    }
}

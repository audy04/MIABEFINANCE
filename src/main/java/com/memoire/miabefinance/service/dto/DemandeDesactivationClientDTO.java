package com.memoire.miabefinance.service.dto;

import com.memoire.miabefinance.domain.enumeration.ActionDesactivation;
import com.memoire.miabefinance.domain.enumeration.StatutDemande;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.memoire.miabefinance.domain.DemandeDesactivationClient} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DemandeDesactivationClientDTO implements Serializable {

    private Long id;

    @NotNull
    private LocalDate dateDemande;

    private LocalDate dateTraitement;

    @NotNull
    private String motif;

    @NotNull
    private ActionDesactivation action;

    @NotNull
    private StatutDemande statut;

    private ClientDTO client;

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

    public ActionDesactivation getAction() {
        return action;
    }

    public void setAction(ActionDesactivation action) {
        this.action = action;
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
        if (!(o instanceof DemandeDesactivationClientDTO)) {
            return false;
        }

        DemandeDesactivationClientDTO demandeDesactivationClientDTO = (DemandeDesactivationClientDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, demandeDesactivationClientDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return (
            "DemandeDesactivationClientDTO{" +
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
            ", action='" +
            getAction() +
            "'" +
            ", statut='" +
            getStatut() +
            "'" +
            ", client=" +
            getClient() +
            ", agentDemandeur=" +
            getAgentDemandeur() +
            ", gerantTraitant=" +
            getGerantTraitant() +
            "}"
        );
    }
}

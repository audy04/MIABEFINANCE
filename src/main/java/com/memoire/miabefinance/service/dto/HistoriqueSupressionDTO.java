package com.memoire.miabefinance.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.memoire.miabefinance.domain.HistoriqueSupression} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class HistoriqueSupressionDTO implements Serializable {

    private Long id;

    @NotNull
    private LocalDate dateSuppression;

    @NotNull
    private String typeEntite;

    private Long entiteId;

    private String nomEntite;

    private String detailsEntite;

    private String motifSuppression;

    private LocalDate dateDemandeSuppression;

    private LocalDate dateValidationGerant;

    private LocalDate dateValidationAgent;

    private AgentDTO agentDemandeur;

    private GerantDTO gerantValidateur;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDateSuppression() {
        return dateSuppression;
    }

    public void setDateSuppression(LocalDate dateSuppression) {
        this.dateSuppression = dateSuppression;
    }

    public String getTypeEntite() {
        return typeEntite;
    }

    public void setTypeEntite(String typeEntite) {
        this.typeEntite = typeEntite;
    }

    public Long getEntiteId() {
        return entiteId;
    }

    public void setEntiteId(Long entiteId) {
        this.entiteId = entiteId;
    }

    public String getNomEntite() {
        return nomEntite;
    }

    public void setNomEntite(String nomEntite) {
        this.nomEntite = nomEntite;
    }

    public String getDetailsEntite() {
        return detailsEntite;
    }

    public void setDetailsEntite(String detailsEntite) {
        this.detailsEntite = detailsEntite;
    }

    public String getMotifSuppression() {
        return motifSuppression;
    }

    public void setMotifSuppression(String motifSuppression) {
        this.motifSuppression = motifSuppression;
    }

    public LocalDate getDateDemandeSuppression() {
        return dateDemandeSuppression;
    }

    public void setDateDemandeSuppression(LocalDate dateDemandeSuppression) {
        this.dateDemandeSuppression = dateDemandeSuppression;
    }

    public LocalDate getDateValidationGerant() {
        return dateValidationGerant;
    }

    public void setDateValidationGerant(LocalDate dateValidationGerant) {
        this.dateValidationGerant = dateValidationGerant;
    }

    public LocalDate getDateValidationAgent() {
        return dateValidationAgent;
    }

    public void setDateValidationAgent(LocalDate dateValidationAgent) {
        this.dateValidationAgent = dateValidationAgent;
    }

    public AgentDTO getAgentDemandeur() {
        return agentDemandeur;
    }

    public void setAgentDemandeur(AgentDTO agentDemandeur) {
        this.agentDemandeur = agentDemandeur;
    }

    public GerantDTO getGerantValidateur() {
        return gerantValidateur;
    }

    public void setGerantValidateur(GerantDTO gerantValidateur) {
        this.gerantValidateur = gerantValidateur;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof HistoriqueSupressionDTO)) {
            return false;
        }

        HistoriqueSupressionDTO historiqueSupressionDTO = (HistoriqueSupressionDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, historiqueSupressionDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return (
            "HistoriqueSupressionDTO{" +
            "id=" +
            getId() +
            ", dateSuppression='" +
            getDateSuppression() +
            "'" +
            ", typeEntite='" +
            getTypeEntite() +
            "'" +
            ", entiteId=" +
            getEntiteId() +
            ", nomEntite='" +
            getNomEntite() +
            "'" +
            ", detailsEntite='" +
            getDetailsEntite() +
            "'" +
            ", motifSuppression='" +
            getMotifSuppression() +
            "'" +
            ", dateDemandeSuppression='" +
            getDateDemandeSuppression() +
            "'" +
            ", dateValidationGerant='" +
            getDateValidationGerant() +
            "'" +
            ", dateValidationAgent='" +
            getDateValidationAgent() +
            "'" +
            ", agentDemandeur=" +
            getAgentDemandeur() +
            ", gerantValidateur=" +
            getGerantValidateur() +
            "}"
        );
    }
}

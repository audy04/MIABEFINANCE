package com.memoire.miabefinance.service.dto;

import com.memoire.miabefinance.domain.enumeration.TypeRapport;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.memoire.miabefinance.domain.Rapport} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RapportDTO implements Serializable {

    private Long id;

    @NotNull
    private LocalDate dateGeneration;

    @NotNull
    private LocalDate datePeriodeDebut;

    @NotNull
    private LocalDate datePeriodeFin;

    @NotNull
    private TypeRapport type;

    @NotNull
    private String contenu;

    @NotNull
    private Boolean genereAutomatiquement;

    private GerantDTO gerant;

    private AgentDTO agent;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDateGeneration() {
        return dateGeneration;
    }

    public void setDateGeneration(LocalDate dateGeneration) {
        this.dateGeneration = dateGeneration;
    }

    public LocalDate getDatePeriodeDebut() {
        return datePeriodeDebut;
    }

    public void setDatePeriodeDebut(LocalDate datePeriodeDebut) {
        this.datePeriodeDebut = datePeriodeDebut;
    }

    public LocalDate getDatePeriodeFin() {
        return datePeriodeFin;
    }

    public void setDatePeriodeFin(LocalDate datePeriodeFin) {
        this.datePeriodeFin = datePeriodeFin;
    }

    public TypeRapport getType() {
        return type;
    }

    public void setType(TypeRapport type) {
        this.type = type;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public Boolean getGenereAutomatiquement() {
        return genereAutomatiquement;
    }

    public void setGenereAutomatiquement(Boolean genereAutomatiquement) {
        this.genereAutomatiquement = genereAutomatiquement;
    }

    public GerantDTO getGerant() {
        return gerant;
    }

    public void setGerant(GerantDTO gerant) {
        this.gerant = gerant;
    }

    public AgentDTO getAgent() {
        return agent;
    }

    public void setAgent(AgentDTO agent) {
        this.agent = agent;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RapportDTO)) {
            return false;
        }

        RapportDTO rapportDTO = (RapportDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, rapportDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return (
            "RapportDTO{" +
            "id=" +
            getId() +
            ", dateGeneration='" +
            getDateGeneration() +
            "'" +
            ", datePeriodeDebut='" +
            getDatePeriodeDebut() +
            "'" +
            ", datePeriodeFin='" +
            getDatePeriodeFin() +
            "'" +
            ", type='" +
            getType() +
            "'" +
            ", contenu='" +
            getContenu() +
            "'" +
            ", genereAutomatiquement='" +
            getGenereAutomatiquement() +
            "'" +
            ", gerant=" +
            getGerant() +
            ", agent=" +
            getAgent() +
            "}"
        );
    }
}

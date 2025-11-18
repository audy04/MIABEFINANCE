package com.memoire.miabefinance.service.dto;

import com.memoire.miabefinance.domain.enumeration.TypeModificationAgence;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.memoire.miabefinance.domain.HistoriqueAgence} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class HistoriqueAgenceDTO implements Serializable {

    private Long id;

    @NotNull
    private LocalDate dateModification;

    @NotNull
    private TypeModificationAgence typeModification;

    @NotNull
    private String details;

    private AgenceDTO agence;

    private AdminUserDTO utilisateur;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDateModification() {
        return dateModification;
    }

    public void setDateModification(LocalDate dateModification) {
        this.dateModification = dateModification;
    }

    public TypeModificationAgence getTypeModification() {
        return typeModification;
    }

    public void setTypeModification(TypeModificationAgence typeModification) {
        this.typeModification = typeModification;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public AgenceDTO getAgence() {
        return agence;
    }

    public void setAgence(AgenceDTO agence) {
        this.agence = agence;
    }

    public AdminUserDTO getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(AdminUserDTO utilisateur) {
        this.utilisateur = utilisateur;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof HistoriqueAgenceDTO)) {
            return false;
        }

        HistoriqueAgenceDTO historiqueAgenceDTO = (HistoriqueAgenceDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, historiqueAgenceDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return (
            "HistoriqueAgenceDTO{" +
            "id=" +
            getId() +
            ", dateModification='" +
            getDateModification() +
            "'" +
            ", typeModification='" +
            getTypeModification() +
            "'" +
            ", details='" +
            getDetails() +
            "'" +
            ", agence=" +
            getAgence() +
            ", utilisateur=" +
            getUtilisateur() +
            "}"
        );
    }
}

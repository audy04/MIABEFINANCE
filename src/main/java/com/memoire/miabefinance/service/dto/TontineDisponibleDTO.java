package com.memoire.miabefinance.service.dto;

import com.memoire.miabefinance.domain.enumeration.Frequence;
import com.memoire.miabefinance.domain.enumeration.StatutTontine;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO representing available Tontines (not yet full).
 */
public class TontineDisponibleDTO implements Serializable {

    private Long id;

    private String codeTontine;

    private String nom;

    private String description;

    private BigDecimal montantCotisation;

    private Frequence frequence;

    private LocalDate dateDebut;

    private LocalDate dateFin;

    private StatutTontine statut;

    private Integer nombreParticipantsMax;

    private Integer nombreParticipantsActuels;

    private Integer placesDisponibles;

    private String nomAgence;

    private Boolean demandeEnAttente;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodeTontine() {
        return codeTontine;
    }

    public void setCodeTontine(String codeTontine) {
        this.codeTontine = codeTontine;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getMontantCotisation() {
        return montantCotisation;
    }

    public void setMontantCotisation(BigDecimal montantCotisation) {
        this.montantCotisation = montantCotisation;
    }

    public Frequence getFrequence() {
        return frequence;
    }

    public void setFrequence(Frequence frequence) {
        this.frequence = frequence;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public StatutTontine getStatut() {
        return statut;
    }

    public void setStatut(StatutTontine statut) {
        this.statut = statut;
    }

    public Integer getNombreParticipantsMax() {
        return nombreParticipantsMax;
    }

    public void setNombreParticipantsMax(Integer nombreParticipantsMax) {
        this.nombreParticipantsMax = nombreParticipantsMax;
    }

    public Integer getNombreParticipantsActuels() {
        return nombreParticipantsActuels;
    }

    public void setNombreParticipantsActuels(Integer nombreParticipantsActuels) {
        this.nombreParticipantsActuels = nombreParticipantsActuels;
        // Calculer automatiquement les places disponibles
        if (nombreParticipantsMax != null && nombreParticipantsActuels != null) {
            this.placesDisponibles = nombreParticipantsMax - nombreParticipantsActuels;
        }
    }

    public Integer getPlacesDisponibles() {
        return placesDisponibles;
    }

    public void setPlacesDisponibles(Integer placesDisponibles) {
        this.placesDisponibles = placesDisponibles;
    }

    public String getNomAgence() {
        return nomAgence;
    }

    public void setNomAgence(String nomAgence) {
        this.nomAgence = nomAgence;
    }

    public Boolean getDemandeEnAttente() {
        return demandeEnAttente;
    }

    public void setDemandeEnAttente(Boolean demandeEnAttente) {
        this.demandeEnAttente = demandeEnAttente;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TontineDisponibleDTO)) {
            return false;
        }

        TontineDisponibleDTO tontineDisponibleDTO = (TontineDisponibleDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, tontineDisponibleDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TontineDisponibleDTO{" +
            "id=" + getId() +
            ", codeTontine='" + getCodeTontine() + "'" +
            ", nom='" + getNom() + "'" +
            ", description='" + getDescription() + "'" +
            ", montantCotisation=" + getMontantCotisation() +
            ", frequence='" + getFrequence() + "'" +
            ", dateDebut='" + getDateDebut() + "'" +
            ", dateFin='" + getDateFin() + "'" +
            ", statut='" + getStatut() + "'" +
            ", nombreParticipantsMax=" + getNombreParticipantsMax() +
            ", nombreParticipantsActuels=" + getNombreParticipantsActuels() +
            ", placesDisponibles=" + getPlacesDisponibles() +
            ", nomAgence='" + getNomAgence() + "'" +
            ", demandeEnAttente=" + getDemandeEnAttente() +
            "}";
    }
}

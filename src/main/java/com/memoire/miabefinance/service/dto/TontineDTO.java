package com.memoire.miabefinance.service.dto;

import com.memoire.miabefinance.domain.enumeration.Frequence;
import com.memoire.miabefinance.domain.enumeration.StatutTontine;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A DTO for the {@link com.memoire.miabefinance.domain.Tontine} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TontineDTO implements Serializable {

    private Long id;

    @NotNull
    @Pattern(regexp = "^TONT-[0-9]{4}-[A-Z]{2}$")
    private String codeTontine;

    @NotNull
    private String nom;

    @NotNull
    private String description;

    @NotNull
    private BigDecimal montantCotisation;

    @NotNull
    private Frequence frequence;

    @NotNull
    private LocalDate dateDebut;

    @NotNull
    private LocalDate dateFin;

    @NotNull
    private StatutTontine statut;

    @NotNull
    private Integer nombreMaxParticipants;

    @NotNull
    private AgenceDTO agence;

    private Set<ClientDTO> clients = new HashSet<>();

    // Champs pour la gestion des demandes de suppression
    private Boolean demandeSuppressionEnvoyee;
    private LocalDate dateDemandeSuppression;
    private String motifDemandeSuppression;
    private Boolean suppressionApprouvee;
    private LocalDate dateTraitementSuppression;
    private String motifRefusSuppression;
    private AgentDTO agentDemandeurSuppression;
    private GerantDTO gerantValidateur;
    private BigDecimal montantPeriodique;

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

    public Integer getNombreMaxParticipants() {
        return nombreMaxParticipants;
    }

    public void setNombreMaxParticipants(Integer nombreMaxParticipants) {
        this.nombreMaxParticipants = nombreMaxParticipants;
    }

    public AgenceDTO getAgence() {
        return agence;
    }

    public void setAgence(AgenceDTO agence) {
        this.agence = agence;
    }

    public Set<ClientDTO> getClients() {
        return clients;
    }

    public void setClients(Set<ClientDTO> clients) {
        this.clients = clients;
    }

    public Boolean getDemandeSuppressionEnvoyee() {
        return demandeSuppressionEnvoyee;
    }

    public void setDemandeSuppressionEnvoyee(Boolean demandeSuppressionEnvoyee) {
        this.demandeSuppressionEnvoyee = demandeSuppressionEnvoyee;
    }

    public LocalDate getDateDemandeSuppression() {
        return dateDemandeSuppression;
    }

    public void setDateDemandeSuppression(LocalDate dateDemandeSuppression) {
        this.dateDemandeSuppression = dateDemandeSuppression;
    }

    public String getMotifDemandeSuppression() {
        return motifDemandeSuppression;
    }

    public void setMotifDemandeSuppression(String motifDemandeSuppression) {
        this.motifDemandeSuppression = motifDemandeSuppression;
    }

    public Boolean getSuppressionApprouvee() {
        return suppressionApprouvee;
    }

    public void setSuppressionApprouvee(Boolean suppressionApprouvee) {
        this.suppressionApprouvee = suppressionApprouvee;
    }

    public LocalDate getDateTraitementSuppression() {
        return dateTraitementSuppression;
    }

    public void setDateTraitementSuppression(LocalDate dateTraitementSuppression) {
        this.dateTraitementSuppression = dateTraitementSuppression;
    }

    public String getMotifRefusSuppression() {
        return motifRefusSuppression;
    }

    public void setMotifRefusSuppression(String motifRefusSuppression) {
        this.motifRefusSuppression = motifRefusSuppression;
    }

    public AgentDTO getAgentDemandeurSuppression() {
        return agentDemandeurSuppression;
    }

    public void setAgentDemandeurSuppression(AgentDTO agentDemandeurSuppression) {
        this.agentDemandeurSuppression = agentDemandeurSuppression;
    }

    public GerantDTO getGerantValidateur() {
        return gerantValidateur;
    }

    public void setGerantValidateur(GerantDTO gerantValidateur) {
        this.gerantValidateur = gerantValidateur;
    }

    public BigDecimal getMontantPeriodique() {
        return montantPeriodique;
    }

    public void setMontantPeriodique(BigDecimal montantPeriodique) {
        this.montantPeriodique = montantPeriodique;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TontineDTO)) {
            return false;
        }

        TontineDTO tontineDTO = (TontineDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, tontineDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TontineDTO{" +
            "id=" + getId() +
            ", codeTontine='" + getCodeTontine() + "'" +
            ", nom='" + getNom() + "'" +
            ", description='" + getDescription() + "'" +
            ", montantCotisation=" + getMontantCotisation() +
            ", frequence='" + getFrequence() + "'" +
            ", dateDebut='" + getDateDebut() + "'" +
            ", dateFin='" + getDateFin() + "'" +
            ", statut='" + getStatut() + "'" +
            ", nombreMaxParticipants=" + getNombreMaxParticipants() +
            ", agence=" + getAgence() +
            ", clients=" + getClients() +
            "}";
    }
}

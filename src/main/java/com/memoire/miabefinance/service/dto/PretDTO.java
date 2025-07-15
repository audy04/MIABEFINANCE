package com.memoire.miabefinance.service.dto;

import com.memoire.miabefinance.domain.enumeration.StatutPret;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.memoire.miabefinance.domain.Pret} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PretDTO implements Serializable {

    private Long id;

    @NotNull
    private BigDecimal montant;

    @NotNull
    private LocalDate datedemande;

    @NotNull
    private LocalDate dateApproval;

    @NotNull
    private BigDecimal tauxInteret;

    @NotNull
    @Min(value = 1)
    private Integer duree;

    @NotNull
    private String raison;

    @NotNull
    private String garanties;

    @NotNull
    private StatutPret statut;

    @NotNull
    @Pattern(regexp = "^PRET-\\d{3,}$")
    private String reference;

    @NotNull
    private ClientDTO client;

    @NotNull
    private AgentDTO agent;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public LocalDate getDatedemande() {
        return datedemande;
    }

    public void setDatedemande(LocalDate datedemande) {
        this.datedemande = datedemande;
    }

    public LocalDate getDateApproval() {
        return dateApproval;
    }

    public void setDateApproval(LocalDate dateApproval) {
        this.dateApproval = dateApproval;
    }

    public BigDecimal getTauxInteret() {
        return tauxInteret;
    }

    public void setTauxInteret(BigDecimal tauxInteret) {
        this.tauxInteret = tauxInteret;
    }

    public Integer getDuree() {
        return duree;
    }

    public void setDuree(Integer duree) {
        this.duree = duree;
    }

    public String getRaison() {
        return raison;
    }

    public void setRaison(String raison) {
        this.raison = raison;
    }

    public String getGaranties() {
        return garanties;
    }

    public void setGaranties(String garanties) {
        this.garanties = garanties;
    }

    public StatutPret getStatut() {
        return statut;
    }

    public void setStatut(StatutPret statut) {
        this.statut = statut;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public ClientDTO getClient() {
        return client;
    }

    public void setClient(ClientDTO client) {
        this.client = client;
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
        if (!(o instanceof PretDTO)) {
            return false;
        }

        PretDTO pretDTO = (PretDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, pretDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PretDTO{" +
            "id=" + getId() +
            ", montant=" + getMontant() +
            ", datedemande='" + getDatedemande() + "'" +
            ", dateApproval='" + getDateApproval() + "'" +
            ", tauxInteret=" + getTauxInteret() +
            ", duree=" + getDuree() +
            ", raison='" + getRaison() + "'" +
            ", garanties='" + getGaranties() + "'" +
            ", statut='" + getStatut() + "'" +
            ", reference='" + getReference() + "'" +
            ", client=" + getClient() +
            ", agent=" + getAgent() +
            "}";
    }
}

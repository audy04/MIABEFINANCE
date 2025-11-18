package com.memoire.miabefinance.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.memoire.miabefinance.domain.enumeration.StatutDemandeSuppression;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A DemandeSuppression.
 */
@Entity
@Table(name = "demande_suppression")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "demandesuppression")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DemandeSuppression implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "date_demande", nullable = false)
    private LocalDate dateDemande;

    @Column(name = "date_traitement")
    private LocalDate dateTraitement;

    @Column(name = "motif")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String motif;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private StatutDemandeSuppression statut;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "agence", "clients", "transactions" }, allowSetters = true)
    private Tontine tontine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "agence", "prets", "clients" }, allowSetters = true)
    private Agent agentDemandeur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "agences" }, allowSetters = true)
    private Gerant gerantTraitant;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public DemandeSuppression id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDateDemande() {
        return this.dateDemande;
    }

    public DemandeSuppression dateDemande(LocalDate dateDemande) {
        this.setDateDemande(dateDemande);
        return this;
    }

    public void setDateDemande(LocalDate dateDemande) {
        this.dateDemande = dateDemande;
    }

    public LocalDate getDateTraitement() {
        return this.dateTraitement;
    }

    public DemandeSuppression dateTraitement(LocalDate dateTraitement) {
        this.setDateTraitement(dateTraitement);
        return this;
    }

    public void setDateTraitement(LocalDate dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public String getMotif() {
        return this.motif;
    }

    public DemandeSuppression motif(String motif) {
        this.setMotif(motif);
        return this;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public StatutDemandeSuppression getStatut() {
        return this.statut;
    }

    public DemandeSuppression statut(StatutDemandeSuppression statut) {
        this.setStatut(statut);
        return this;
    }

    public void setStatut(StatutDemandeSuppression statut) {
        this.statut = statut;
    }

    public Tontine getTontine() {
        return this.tontine;
    }

    public void setTontine(Tontine tontine) {
        this.tontine = tontine;
    }

    public DemandeSuppression tontine(Tontine tontine) {
        this.setTontine(tontine);
        return this;
    }

    public Agent getAgentDemandeur() {
        return this.agentDemandeur;
    }

    public void setAgentDemandeur(Agent agent) {
        this.agentDemandeur = agent;
    }

    public DemandeSuppression agentDemandeur(Agent agent) {
        this.setAgentDemandeur(agent);
        return this;
    }

    public Gerant getGerantTraitant() {
        return this.gerantTraitant;
    }

    public void setGerantTraitant(Gerant gerant) {
        this.gerantTraitant = gerant;
    }

    public DemandeSuppression gerantTraitant(Gerant gerant) {
        this.setGerantTraitant(gerant);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DemandeSuppression)) {
            return false;
        }
        return getId() != null && getId().equals(((DemandeSuppression) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DemandeSuppression{" +
            "id=" + getId() +
            ", dateDemande='" + getDateDemande() + "'" +
            ", dateTraitement='" + getDateTraitement() + "'" +
            ", motif='" + getMotif() + "'" +
            ", statut='" + getStatut() + "'" +
            "}";
    }
}

package com.memoire.miabefinance.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.memoire.miabefinance.domain.enumeration.StatutDemande;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A DemandeModificationTontine.
 */
@Entity
@Table(name = "demande_modification_tontine")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "demandemodificationtontine")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DemandeModificationTontine implements Serializable {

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

    @NotNull
    @Column(name = "motif", nullable = false, columnDefinition = "TEXT")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String motif;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private StatutDemande statut;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "agence", "clients", "transactions" }, allowSetters = true)
    private Tontine tontine;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "agence", "prets", "clients" }, allowSetters = true)
    private Agent agentDemandeur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "agences" }, allowSetters = true)
    private Gerant gerantTraitant;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public DemandeModificationTontine id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDateDemande() {
        return this.dateDemande;
    }

    public DemandeModificationTontine dateDemande(LocalDate dateDemande) {
        this.setDateDemande(dateDemande);
        return this;
    }

    public void setDateDemande(LocalDate dateDemande) {
        this.dateDemande = dateDemande;
    }

    public LocalDate getDateTraitement() {
        return this.dateTraitement;
    }

    public DemandeModificationTontine dateTraitement(LocalDate dateTraitement) {
        this.setDateTraitement(dateTraitement);
        return this;
    }

    public void setDateTraitement(LocalDate dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public String getMotif() {
        return this.motif;
    }

    public DemandeModificationTontine motif(String motif) {
        this.setMotif(motif);
        return this;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public StatutDemande getStatut() {
        return this.statut;
    }

    public DemandeModificationTontine statut(StatutDemande statut) {
        this.setStatut(statut);
        return this;
    }

    public void setStatut(StatutDemande statut) {
        this.statut = statut;
    }

    public Tontine getTontine() {
        return this.tontine;
    }

    public void setTontine(Tontine tontine) {
        this.tontine = tontine;
    }

    public DemandeModificationTontine tontine(Tontine tontine) {
        this.setTontine(tontine);
        return this;
    }

    public Agent getAgentDemandeur() {
        return this.agentDemandeur;
    }

    public void setAgentDemandeur(Agent agent) {
        this.agentDemandeur = agent;
    }

    public DemandeModificationTontine agentDemandeur(Agent agent) {
        this.setAgentDemandeur(agent);
        return this;
    }

    public Gerant getGerantTraitant() {
        return this.gerantTraitant;
    }

    public void setGerantTraitant(Gerant gerant) {
        this.gerantTraitant = gerant;
    }

    public DemandeModificationTontine gerantTraitant(Gerant gerant) {
        this.setGerantTraitant(gerant);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DemandeModificationTontine)) {
            return false;
        }
        return getId() != null && getId().equals(((DemandeModificationTontine) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DemandeModificationTontine{" +
            "id=" + getId() +
            ", dateDemande='" + getDateDemande() + "'" +
            ", dateTraitement='" + getDateTraitement() + "'" +
            ", motif='" + getMotif() + "'" +
            ", statut='" + getStatut() + "'" +
            "}";
    }
}

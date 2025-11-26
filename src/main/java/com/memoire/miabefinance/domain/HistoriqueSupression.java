package com.memoire.miabefinance.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A HistoriqueSupression - Enregistre toutes les suppressions effectuées par les agents.
 */
@Entity
@Table(name = "historique_supression")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "historiquesupression")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class HistoriqueSupression implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "date_suppression", nullable = false)
    private LocalDate dateSuppression;

    @NotNull
    @Column(name = "type_entite", nullable = false, length = 100)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private String typeEntite; // Tontine, Client, DemandeAdhesion, etc.

    @Column(name = "entite_id")
    private Long entiteId;

    @Column(name = "nom_entite", length = 255)
    private String nomEntite;

    @Column(name = "details_entite", length = 1000)
    private String detailsEntite; // JSON ou texte avec les détails de l'entité supprimée

    @Column(name = "motif_suppression", length = 500)
    private String motifSuppression;

    @Column(name = "date_demande_suppression")
    private LocalDate dateDemandeSuppression;

    @Column(name = "date_validation_gerant")
    private LocalDate dateValidationGerant;

    @Column(name = "date_validation_agent")
    private LocalDate dateValidationAgent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "agence", "prets", "clients" }, allowSetters = true)
    private Agent agentDemandeur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "agence", "agents" }, allowSetters = true)
    private Gerant gerantValidateur;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public HistoriqueSupression id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDateSuppression() {
        return this.dateSuppression;
    }

    public HistoriqueSupression dateSuppression(LocalDate dateSuppression) {
        this.setDateSuppression(dateSuppression);
        return this;
    }

    public void setDateSuppression(LocalDate dateSuppression) {
        this.dateSuppression = dateSuppression;
    }

    public String getTypeEntite() {
        return this.typeEntite;
    }

    public HistoriqueSupression typeEntite(String typeEntite) {
        this.setTypeEntite(typeEntite);
        return this;
    }

    public void setTypeEntite(String typeEntite) {
        this.typeEntite = typeEntite;
    }

    public Long getEntiteId() {
        return this.entiteId;
    }

    public HistoriqueSupression entiteId(Long entiteId) {
        this.setEntiteId(entiteId);
        return this;
    }

    public void setEntiteId(Long entiteId) {
        this.entiteId = entiteId;
    }

    public String getNomEntite() {
        return this.nomEntite;
    }

    public HistoriqueSupression nomEntite(String nomEntite) {
        this.setNomEntite(nomEntite);
        return this;
    }

    public void setNomEntite(String nomEntite) {
        this.nomEntite = nomEntite;
    }

    public String getDetailsEntite() {
        return this.detailsEntite;
    }

    public HistoriqueSupression detailsEntite(String detailsEntite) {
        this.setDetailsEntite(detailsEntite);
        return this;
    }

    public void setDetailsEntite(String detailsEntite) {
        this.detailsEntite = detailsEntite;
    }

    public String getMotifSuppression() {
        return this.motifSuppression;
    }

    public HistoriqueSupression motifSuppression(String motifSuppression) {
        this.setMotifSuppression(motifSuppression);
        return this;
    }

    public void setMotifSuppression(String motifSuppression) {
        this.motifSuppression = motifSuppression;
    }

    public LocalDate getDateDemandeSuppression() {
        return this.dateDemandeSuppression;
    }

    public HistoriqueSupression dateDemandeSuppression(LocalDate dateDemandeSuppression) {
        this.setDateDemandeSuppression(dateDemandeSuppression);
        return this;
    }

    public void setDateDemandeSuppression(LocalDate dateDemandeSuppression) {
        this.dateDemandeSuppression = dateDemandeSuppression;
    }

    public LocalDate getDateValidationGerant() {
        return this.dateValidationGerant;
    }

    public HistoriqueSupression dateValidationGerant(LocalDate dateValidationGerant) {
        this.setDateValidationGerant(dateValidationGerant);
        return this;
    }

    public void setDateValidationGerant(LocalDate dateValidationGerant) {
        this.dateValidationGerant = dateValidationGerant;
    }

    public LocalDate getDateValidationAgent() {
        return this.dateValidationAgent;
    }

    public HistoriqueSupression dateValidationAgent(LocalDate dateValidationAgent) {
        this.setDateValidationAgent(dateValidationAgent);
        return this;
    }

    public void setDateValidationAgent(LocalDate dateValidationAgent) {
        this.dateValidationAgent = dateValidationAgent;
    }

    public Agent getAgentDemandeur() {
        return this.agentDemandeur;
    }

    public void setAgentDemandeur(Agent agent) {
        this.agentDemandeur = agent;
    }

    public HistoriqueSupression agentDemandeur(Agent agent) {
        this.setAgentDemandeur(agent);
        return this;
    }

    public Gerant getGerantValidateur() {
        return this.gerantValidateur;
    }

    public void setGerantValidateur(Gerant gerant) {
        this.gerantValidateur = gerant;
    }

    public HistoriqueSupression gerantValidateur(Gerant gerant) {
        this.setGerantValidateur(gerant);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof HistoriqueSupression)) {
            return false;
        }
        return getId() != null && getId().equals(((HistoriqueSupression) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return (
            "HistoriqueSupression{" +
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
            "}"
        );
    }
}

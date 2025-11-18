package com.memoire.miabefinance.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.memoire.miabefinance.domain.enumeration.ActionDesactivation;
import com.memoire.miabefinance.domain.enumeration.StatutDemande;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A DemandeDesactivationClient.
 */
@Entity
@Table(name = "demande_desactivation_client")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "demandedesactivationclient")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DemandeDesactivationClient implements Serializable {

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
    @Column(name = "action", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private ActionDesactivation action;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private StatutDemande statut;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "tontines", "prets", "transactions", "agent" }, allowSetters = true)
    private Client client;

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

    public DemandeDesactivationClient id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDateDemande() {
        return this.dateDemande;
    }

    public DemandeDesactivationClient dateDemande(LocalDate dateDemande) {
        this.setDateDemande(dateDemande);
        return this;
    }

    public void setDateDemande(LocalDate dateDemande) {
        this.dateDemande = dateDemande;
    }

    public LocalDate getDateTraitement() {
        return this.dateTraitement;
    }

    public DemandeDesactivationClient dateTraitement(LocalDate dateTraitement) {
        this.setDateTraitement(dateTraitement);
        return this;
    }

    public void setDateTraitement(LocalDate dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public String getMotif() {
        return this.motif;
    }

    public DemandeDesactivationClient motif(String motif) {
        this.setMotif(motif);
        return this;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public ActionDesactivation getAction() {
        return this.action;
    }

    public DemandeDesactivationClient action(ActionDesactivation action) {
        this.setAction(action);
        return this;
    }

    public void setAction(ActionDesactivation action) {
        this.action = action;
    }

    public StatutDemande getStatut() {
        return this.statut;
    }

    public DemandeDesactivationClient statut(StatutDemande statut) {
        this.setStatut(statut);
        return this;
    }

    public void setStatut(StatutDemande statut) {
        this.statut = statut;
    }

    public Client getClient() {
        return this.client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public DemandeDesactivationClient client(Client client) {
        this.setClient(client);
        return this;
    }

    public Agent getAgentDemandeur() {
        return this.agentDemandeur;
    }

    public void setAgentDemandeur(Agent agent) {
        this.agentDemandeur = agent;
    }

    public DemandeDesactivationClient agentDemandeur(Agent agent) {
        this.setAgentDemandeur(agent);
        return this;
    }

    public Gerant getGerantTraitant() {
        return this.gerantTraitant;
    }

    public void setGerantTraitant(Gerant gerant) {
        this.gerantTraitant = gerant;
    }

    public DemandeDesactivationClient gerantTraitant(Gerant gerant) {
        this.setGerantTraitant(gerant);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DemandeDesactivationClient)) {
            return false;
        }
        return getId() != null && getId().equals(((DemandeDesactivationClient) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DemandeDesactivationClient{" +
            "id=" + getId() +
            ", dateDemande='" + getDateDemande() + "'" +
            ", dateTraitement='" + getDateTraitement() + "'" +
            ", motif='" + getMotif() + "'" +
            ", action='" + getAction() + "'" +
            ", statut='" + getStatut() + "'" +
            "}";
    }
}

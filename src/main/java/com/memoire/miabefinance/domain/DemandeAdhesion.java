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
 * A DemandeAdhesion.
 */
@Entity
@Table(name = "demande_adhesion")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "demandeadhesion")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DemandeAdhesion implements Serializable {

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

    @Enumerated(EnumType.STRING)
    @Column(name = "statut")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private StatutDemande statut;

    @Column(name = "justificatif", length = 500)
    private String justificatif;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "tontines", "prets", "transactions", "agent" }, allowSetters = true)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "agence", "clients", "transactions" }, allowSetters = true)
    private Tontine tontine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "agence", "prets", "clients" }, allowSetters = true)
    private Agent agentTraitant;

    // Champs pour la gestion des demandes de suppression
    @Column(name = "demande_suppression_envoyee")
    private Boolean demandeSuppressionEnvoyee;

    @Column(name = "date_demande_suppression")
    private LocalDate dateDemandeSuppression;

    @Column(name = "motif_demande_suppression", length = 500)
    private String motifDemandeSuppression;

    @Column(name = "suppression_approuvee")
    private Boolean suppressionApprouvee;

    @Column(name = "date_traitement_suppression")
    private LocalDate dateTraitementSuppression;

    @Column(name = "motif_refus_suppression", length = 500)
    private String motifRefusSuppression;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "agence", "prets", "clients" }, allowSetters = true)
    private Agent agentDemandeurSuppression;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public DemandeAdhesion id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDateDemande() {
        return this.dateDemande;
    }

    public DemandeAdhesion dateDemande(LocalDate dateDemande) {
        this.setDateDemande(dateDemande);
        return this;
    }

    public void setDateDemande(LocalDate dateDemande) {
        this.dateDemande = dateDemande;
    }

    public LocalDate getDateTraitement() {
        return this.dateTraitement;
    }

    public DemandeAdhesion dateTraitement(LocalDate dateTraitement) {
        this.setDateTraitement(dateTraitement);
        return this;
    }

    public void setDateTraitement(LocalDate dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public StatutDemande getStatut() {
        return this.statut;
    }

    public DemandeAdhesion statut(StatutDemande statut) {
        this.setStatut(statut);
        return this;
    }

    public void setStatut(StatutDemande statut) {
        this.statut = statut;
    }

    public String getJustificatif() {
        return this.justificatif;
    }

    public DemandeAdhesion justificatif(String justificatif) {
        this.setJustificatif(justificatif);
        return this;
    }

    public void setJustificatif(String justificatif) {
        this.justificatif = justificatif;
    }

    public Client getClient() {
        return this.client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public DemandeAdhesion client(Client client) {
        this.setClient(client);
        return this;
    }

    public Tontine getTontine() {
        return this.tontine;
    }

    public void setTontine(Tontine tontine) {
        this.tontine = tontine;
    }

    public DemandeAdhesion tontine(Tontine tontine) {
        this.setTontine(tontine);
        return this;
    }

    public Agent getAgentTraitant() {
        return this.agentTraitant;
    }

    public void setAgentTraitant(Agent agent) {
        this.agentTraitant = agent;
    }

    public DemandeAdhesion agentTraitant(Agent agent) {
        this.setAgentTraitant(agent);
        return this;
    }

    // Getters and Setters pour les champs de demande de suppression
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

    public Agent getAgentDemandeurSuppression() {
        return agentDemandeurSuppression;
    }

    public void setAgentDemandeurSuppression(Agent agentDemandeurSuppression) {
        this.agentDemandeurSuppression = agentDemandeurSuppression;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DemandeAdhesion)) {
            return false;
        }
        return getId() != null && getId().equals(((DemandeAdhesion) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DemandeAdhesion{" +
            "id=" + getId() +
            ", dateDemande='" + getDateDemande() + "'" +
            ", dateTraitement='" + getDateTraitement() + "'" +
            ", statut='" + getStatut() + "'" +
            ", justificatif='" + getJustificatif() + "'" +
            "}";
    }
}

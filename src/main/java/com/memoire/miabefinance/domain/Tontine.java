package com.memoire.miabefinance.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.memoire.miabefinance.domain.enumeration.Frequence;
import com.memoire.miabefinance.domain.enumeration.StatutTontine;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Tontine.
 */
@Entity
@Table(name = "tontine")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "tontine")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Tontine implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Pattern(regexp = "^TONT-[0-9]{4}-[A-Z]{2}$")
    @Column(name = "code_tontine", nullable = false, unique = true)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String codeTontine;

    @NotNull
    @Column(name = "nom", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String nom;

    @NotNull
    @Column(name = "description", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String description;

    @NotNull
    @Column(name = "montant_cotisation", precision = 21, scale = 2, nullable = false)
    private BigDecimal montantCotisation;

    @Column(name = "montant_periodique", precision = 21, scale = 2)
    private BigDecimal montantPeriodique;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "frequence", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private Frequence frequence;

    @NotNull
    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @NotNull
    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private StatutTontine statut;

    @NotNull
    @Column(name = "nombre_max_participants", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer nombreMaxParticipants;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "agents", "gerant", "tontines" }, allowSetters = true)
    private Agence agence;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rel_tontine__clients",
        joinColumns = @JoinColumn(name = "tontine_id"),
        inverseJoinColumns = @JoinColumn(name = "clients_id")
    )
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "user", "tontines", "prets", "transactions", "agent" }, allowSetters = true)
    private Set<Client> clients = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "tontine")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "client", "tontine", "pret" }, allowSetters = true)
    private Set<Transaction> transactions = new HashSet<>();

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "agence" }, allowSetters = true)
    private Gerant gerantValidateur;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Tontine id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodeTontine() {
        return this.codeTontine;
    }

    public Tontine codeTontine(String codeTontine) {
        this.setCodeTontine(codeTontine);
        return this;
    }

    public void setCodeTontine(String codeTontine) {
        this.codeTontine = codeTontine;
    }

    public String getNom() {
        return this.nom;
    }

    public Tontine nom(String nom) {
        this.setNom(nom);
        return this;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return this.description;
    }

    public Tontine description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getMontantCotisation() {
        return this.montantCotisation;
    }

    public Tontine montantCotisation(BigDecimal montantCotisation) {
        this.setMontantCotisation(montantCotisation);
        return this;
    }

    public void setMontantCotisation(BigDecimal montantCotisation) {
        this.montantCotisation = montantCotisation;
    }

    public BigDecimal getMontantPeriodique() {
        return this.montantPeriodique;
    }

    public Tontine montantPeriodique(BigDecimal montantPeriodique) {
        this.setMontantPeriodique(montantPeriodique);
        return this;
    }

    public void setMontantPeriodique(BigDecimal montantPeriodique) {
        this.montantPeriodique = montantPeriodique;
    }

    public Frequence getFrequence() {
        return this.frequence;
    }

    public Tontine frequence(Frequence frequence) {
        this.setFrequence(frequence);
        return this;
    }

    public void setFrequence(Frequence frequence) {
        this.frequence = frequence;
    }

    public LocalDate getDateDebut() {
        return this.dateDebut;
    }

    public Tontine dateDebut(LocalDate dateDebut) {
        this.setDateDebut(dateDebut);
        return this;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return this.dateFin;
    }

    public Tontine dateFin(LocalDate dateFin) {
        this.setDateFin(dateFin);
        return this;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public StatutTontine getStatut() {
        return this.statut;
    }

    public Tontine statut(StatutTontine statut) {
        this.setStatut(statut);
        return this;
    }

    public void setStatut(StatutTontine statut) {
        this.statut = statut;
    }

    public Agence getAgence() {
        return this.agence;
    }

    public void setAgence(Agence agence) {
        this.agence = agence;
    }

    public Tontine agence(Agence agence) {
        this.setAgence(agence);
        return this;
    }

    public Set<Client> getClients() {
        return this.clients;
    }

    public void setClients(Set<Client> clients) {
        this.clients = clients;
    }

    public Tontine clients(Set<Client> clients) {
        this.setClients(clients);
        return this;
    }

    public Tontine addClients(Client client) {
        this.clients.add(client);
        client.getTontines().add(this);
        return this;
    }

    public Tontine removeClients(Client client) {
        this.clients.remove(client);
        client.getTontines().remove(this);
        return this;
    }

    public Set<Transaction> getTransactions() {
        return this.transactions;
    }

    public void setTransactions(Set<Transaction> transactions) {
        if (this.transactions != null) {
            this.transactions.forEach(i -> i.setTontine(null));
        }
        if (transactions != null) {
            transactions.forEach(i -> i.setTontine(this));
        }
        this.transactions = transactions;
    }

    public Tontine transactions(Set<Transaction> transactions) {
        this.setTransactions(transactions);
        return this;
    }

    public Tontine addTransactions(Transaction transaction) {
        this.transactions.add(transaction);
        transaction.setTontine(this);
        return this;
    }

    public Tontine removeTransactions(Transaction transaction) {
        this.transactions.remove(transaction);
        transaction.setTontine(null);
        return this;
    }

    public Integer getNombreMaxParticipants() {
        return this.nombreMaxParticipants;
    }

    public Tontine nombreMaxParticipants(Integer nombreMaxParticipants) {
        this.setNombreMaxParticipants(nombreMaxParticipants);
        return this;
    }

    public void setNombreMaxParticipants(Integer nombreMaxParticipants) {
        this.nombreMaxParticipants = nombreMaxParticipants;
    }

    /**
     * Calcule le nombre de places restantes dans la tontine
     */
    public Integer getNombrePlacesRestantes() {
        if (this.nombreMaxParticipants == null) {
            return 0;
        }
        int nombreActuel = this.clients != null ? this.clients.size() : 0;
        return Math.max(0, this.nombreMaxParticipants - nombreActuel);
    }

    /**
     * Vérifie si la tontine est complète
     */
    public boolean estComplete() {
        return getNombrePlacesRestantes() == 0;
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

    public Gerant getGerantValidateur() {
        return gerantValidateur;
    }

    public void setGerantValidateur(Gerant gerantValidateur) {
        this.gerantValidateur = gerantValidateur;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Tontine)) {
            return false;
        }
        return getId() != null && getId().equals(((Tontine) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Tontine{" +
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
            "}";
    }
}

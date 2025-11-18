package com.memoire.miabefinance.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.memoire.miabefinance.domain.enumeration.StatutPret;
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
 * A Pret.
 */
@Entity
@Table(name = "pret")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "pret")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Pret implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "montant", precision = 21, scale = 2, nullable = false)
    private BigDecimal montant;

    @NotNull
    @Column(name = "datedemande", nullable = false)
    private LocalDate datedemande;

    @NotNull
    @Column(name = "date_approval", nullable = false)
    private LocalDate dateApproval;

    @NotNull
    @Column(name = "taux_interet", precision = 21, scale = 2, nullable = false)
    private BigDecimal tauxInteret;

    @NotNull
    @Min(value = 1)
    @Column(name = "duree", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer duree;

    @NotNull
    @Column(name = "raison", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String raison;

    @NotNull
    @Column(name = "garanties", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String garanties;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private StatutPret statut;

    @NotNull
    @Pattern(regexp = "^PRET-\\d{3,}$")
    @Column(name = "reference", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String reference;

    @Column(name = "justification", columnDefinition = "TEXT")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String justification;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "tontines", "prets", "transactions", "agent" }, allowSetters = true)
    private Client client;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "agence", "prets", "clients" }, allowSetters = true)
    private Agent agent;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "pret")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "client", "tontine", "pret" }, allowSetters = true)
    private Set<Transaction> transactions = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Pret id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getMontant() {
        return this.montant;
    }

    public Pret montant(BigDecimal montant) {
        this.setMontant(montant);
        return this;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public LocalDate getDatedemande() {
        return this.datedemande;
    }

    public Pret datedemande(LocalDate datedemande) {
        this.setDatedemande(datedemande);
        return this;
    }

    public void setDatedemande(LocalDate datedemande) {
        this.datedemande = datedemande;
    }

    public LocalDate getDateApproval() {
        return this.dateApproval;
    }

    public Pret dateApproval(LocalDate dateApproval) {
        this.setDateApproval(dateApproval);
        return this;
    }

    public void setDateApproval(LocalDate dateApproval) {
        this.dateApproval = dateApproval;
    }

    public BigDecimal getTauxInteret() {
        return this.tauxInteret;
    }

    public Pret tauxInteret(BigDecimal tauxInteret) {
        this.setTauxInteret(tauxInteret);
        return this;
    }

    public void setTauxInteret(BigDecimal tauxInteret) {
        this.tauxInteret = tauxInteret;
    }

    public Integer getDuree() {
        return this.duree;
    }

    public Pret duree(Integer duree) {
        this.setDuree(duree);
        return this;
    }

    public void setDuree(Integer duree) {
        this.duree = duree;
    }

    public String getRaison() {
        return this.raison;
    }

    public Pret raison(String raison) {
        this.setRaison(raison);
        return this;
    }

    public void setRaison(String raison) {
        this.raison = raison;
    }

    public String getGaranties() {
        return this.garanties;
    }

    public Pret garanties(String garanties) {
        this.setGaranties(garanties);
        return this;
    }

    public void setGaranties(String garanties) {
        this.garanties = garanties;
    }

    public StatutPret getStatut() {
        return this.statut;
    }

    public Pret statut(StatutPret statut) {
        this.setStatut(statut);
        return this;
    }

    public void setStatut(StatutPret statut) {
        this.statut = statut;
    }

    public String getReference() {
        return this.reference;
    }

    public Pret reference(String reference) {
        this.setReference(reference);
        return this;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public Client getClient() {
        return this.client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Pret client(Client client) {
        this.setClient(client);
        return this;
    }

    public Agent getAgent() {
        return this.agent;
    }

    public void setAgent(Agent agent) {
        this.agent = agent;
    }

    public Pret agent(Agent agent) {
        this.setAgent(agent);
        return this;
    }

    public Set<Transaction> getTransactions() {
        return this.transactions;
    }

    public void setTransactions(Set<Transaction> transactions) {
        if (this.transactions != null) {
            this.transactions.forEach(i -> i.setPret(null));
        }
        if (transactions != null) {
            transactions.forEach(i -> i.setPret(this));
        }
        this.transactions = transactions;
    }

    public Pret transactions(Set<Transaction> transactions) {
        this.setTransactions(transactions);
        return this;
    }

    public Pret addTransactions(Transaction transaction) {
        this.transactions.add(transaction);
        transaction.setPret(this);
        return this;
    }

    public Pret removeTransactions(Transaction transaction) {
        this.transactions.remove(transaction);
        transaction.setPret(null);
        return this;
    }

    public String getJustification() {
        return this.justification;
    }

    public Pret justification(String justification) {
        this.setJustification(justification);
        return this;
    }

    public void setJustification(String justification) {
        this.justification = justification;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Pret)) {
            return false;
        }
        return getId() != null && getId().equals(((Pret) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Pret{" +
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
            ", justification='" + getJustification() + "'" +
            "}";
    }
}

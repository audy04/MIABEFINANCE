package com.memoire.miabefinance.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Client.
 */
@Entity
@Table(name = "client")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "client")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Client implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "nom", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String nom;

    @NotNull
    @Column(name = "prenoms", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String prenoms;

    @NotNull
    @Column(name = "telephone", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String telephone;

    @NotNull
    @Column(name = "email", nullable = false, unique = true)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String email;

    @Column(name = "solde", precision = 21, scale = 2, nullable = true)
    private BigDecimal solde = BigDecimal.ZERO;

    @NotNull
    @Column(name = "adresse", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String adresse;

    @Column(name = "numero_compte", nullable = true, unique = true, length = 6)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private String numeroCompte;

    @Column(name = "actif", nullable = true)
    private Boolean actif = true;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "id")
    private User user;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rel_client__tontines",
        joinColumns = @JoinColumn(name = "client_id"),
        inverseJoinColumns = @JoinColumn(name = "tontines_id")
    )
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "agence", "clients", "transactions" }, allowSetters = true)
    private Set<Tontine> tontines = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "client")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "client", "agent", "transactions" }, allowSetters = true)
    private Set<Pret> prets = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "client")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "client", "tontine", "pret" }, allowSetters = true)
    private Set<Transaction> transactions = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "agence", "prets", "clients" }, allowSetters = true)
    private Agent agent;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Client id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return this.nom;
    }

    public Client nom(String nom) {
        this.setNom(nom);
        return this;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenoms() {
        return this.prenoms;
    }

    public Client prenoms(String prenoms) {
        this.setPrenoms(prenoms);
        return this;
    }

    public void setPrenoms(String prenoms) {
        this.prenoms = prenoms;
    }

    public String getTelephone() {
        return this.telephone;
    }

    public Client telephone(String telephone) {
        this.setTelephone(telephone);
        return this;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return this.email;
    }

    public Client email(String email) {
        this.setEmail(email);
        return this;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public BigDecimal getSolde() {
        return this.solde;
    }

    public Client solde(BigDecimal solde) {
        this.setSolde(solde);
        return this;
    }

    public void setSolde(BigDecimal solde) {
        this.solde = solde;
    }

    public String getAdresse() {
        return this.adresse;
    }

    public Client adresse(String adresse) {
        this.setAdresse(adresse);
        return this;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Client user(User user) {
        this.setUser(user);
        return this;
    }

    public Set<Tontine> getTontines() {
        return this.tontines;
    }

    public void setTontines(Set<Tontine> tontines) {
        this.tontines = tontines;
    }

    public Client tontines(Set<Tontine> tontines) {
        this.setTontines(tontines);
        return this;
    }

    public Client addTontines(Tontine tontine) {
        this.tontines.add(tontine);
        return this;
    }

    public Client removeTontines(Tontine tontine) {
        this.tontines.remove(tontine);
        return this;
    }

    public Set<Pret> getPrets() {
        return this.prets;
    }

    public void setPrets(Set<Pret> prets) {
        if (this.prets != null) {
            this.prets.forEach(i -> i.setClient(null));
        }
        if (prets != null) {
            prets.forEach(i -> i.setClient(this));
        }
        this.prets = prets;
    }

    public Client prets(Set<Pret> prets) {
        this.setPrets(prets);
        return this;
    }

    public Client addPrets(Pret pret) {
        this.prets.add(pret);
        pret.setClient(this);
        return this;
    }

    public Client removePrets(Pret pret) {
        this.prets.remove(pret);
        pret.setClient(null);
        return this;
    }

    public Set<Transaction> getTransactions() {
        return this.transactions;
    }

    public void setTransactions(Set<Transaction> transactions) {
        if (this.transactions != null) {
            this.transactions.forEach(i -> i.setClient(null));
        }
        if (transactions != null) {
            transactions.forEach(i -> i.setClient(this));
        }
        this.transactions = transactions;
    }

    public Client transactions(Set<Transaction> transactions) {
        this.setTransactions(transactions);
        return this;
    }

    public Client addTransactions(Transaction transaction) {
        this.transactions.add(transaction);
        transaction.setClient(this);
        return this;
    }

    public Client removeTransactions(Transaction transaction) {
        this.transactions.remove(transaction);
        transaction.setClient(null);
        return this;
    }

    public Agent getAgent() {
        return this.agent;
    }

    public void setAgent(Agent agent) {
        this.agent = agent;
    }

    public Client agent(Agent agent) {
        this.setAgent(agent);
        return this;
    }

    public String getNumeroCompte() {
        return this.numeroCompte;
    }

    public Client numeroCompte(String numeroCompte) {
        this.setNumeroCompte(numeroCompte);
        return this;
    }

    public void setNumeroCompte(String numeroCompte) {
        this.numeroCompte = numeroCompte;
    }

    public Boolean getActif() {
        return this.actif;
    }

    public Client actif(Boolean actif) {
        this.setActif(actif);
        return this;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Client)) {
            return false;
        }
        return getId() != null && getId().equals(((Client) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Client{" +
            "id=" + getId() +
            ", nom='" + getNom() + "'" +
            ", prenoms='" + getPrenoms() + "'" +
            ", telephone='" + getTelephone() + "'" +
            ", email='" + getEmail() + "'" +
            ", solde=" + getSolde() +
            ", adresse='" + getAdresse() + "'" +
            ", numeroCompte='" + getNumeroCompte() + "'" +
            ", actif='" + getActif() + "'" +
            "}";
    }
}

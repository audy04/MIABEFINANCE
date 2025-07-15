package com.memoire.miabefinance.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Agence.
 */
@Entity
@Table(name = "agence")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "agence")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Agence implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "nom", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String nom;

    @NotNull
    @Column(name = "localisation", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String localisation;

    @NotNull
    @Column(name = "code_agence", nullable = false, unique = true)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String codeAgence;

    @NotNull
    @Column(name = "contact", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String contact;

    @NotNull
    @Column(name = "ville", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String ville;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "agence")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "user", "agence", "prets", "clients" }, allowSetters = true)
    private Set<Agent> agents = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "agences" }, allowSetters = true)
    private Gerant gerant;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "agence")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "agence", "clients", "transactions" }, allowSetters = true)
    private Set<Tontine> tontines = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Agence id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return this.nom;
    }

    public Agence nom(String nom) {
        this.setNom(nom);
        return this;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getLocalisation() {
        return this.localisation;
    }

    public Agence localisation(String localisation) {
        this.setLocalisation(localisation);
        return this;
    }

    public void setLocalisation(String localisation) {
        this.localisation = localisation;
    }

    public String getCodeAgence() {
        return this.codeAgence;
    }

    public Agence codeAgence(String codeAgence) {
        this.setCodeAgence(codeAgence);
        return this;
    }

    public void setCodeAgence(String codeAgence) {
        this.codeAgence = codeAgence;
    }

    public String getContact() {
        return this.contact;
    }

    public Agence contact(String contact) {
        this.setContact(contact);
        return this;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getVille() {
        return this.ville;
    }

    public Agence ville(String ville) {
        this.setVille(ville);
        return this;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public Set<Agent> getAgents() {
        return this.agents;
    }

    public void setAgents(Set<Agent> agents) {
        if (this.agents != null) {
            this.agents.forEach(i -> i.setAgence(null));
        }
        if (agents != null) {
            agents.forEach(i -> i.setAgence(this));
        }
        this.agents = agents;
    }

    public Agence agents(Set<Agent> agents) {
        this.setAgents(agents);
        return this;
    }

    public Agence addAgents(Agent agent) {
        this.agents.add(agent);
        agent.setAgence(this);
        return this;
    }

    public Agence removeAgents(Agent agent) {
        this.agents.remove(agent);
        agent.setAgence(null);
        return this;
    }

    public Gerant getGerant() {
        return this.gerant;
    }

    public void setGerant(Gerant gerant) {
        this.gerant = gerant;
    }

    public Agence gerant(Gerant gerant) {
        this.setGerant(gerant);
        return this;
    }

    public Set<Tontine> getTontines() {
        return this.tontines;
    }

    public void setTontines(Set<Tontine> tontines) {
        if (this.tontines != null) {
            this.tontines.forEach(i -> i.setAgence(null));
        }
        if (tontines != null) {
            tontines.forEach(i -> i.setAgence(this));
        }
        this.tontines = tontines;
    }

    public Agence tontines(Set<Tontine> tontines) {
        this.setTontines(tontines);
        return this;
    }

    public Agence addTontines(Tontine tontine) {
        this.tontines.add(tontine);
        tontine.setAgence(this);
        return this;
    }

    public Agence removeTontines(Tontine tontine) {
        this.tontines.remove(tontine);
        tontine.setAgence(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Agence)) {
            return false;
        }
        return getId() != null && getId().equals(((Agence) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Agence{" +
            "id=" + getId() +
            ", nom='" + getNom() + "'" +
            ", localisation='" + getLocalisation() + "'" +
            ", codeAgence='" + getCodeAgence() + "'" +
            ", contact='" + getContact() + "'" +
            ", ville='" + getVille() + "'" +
            "}";
    }
}

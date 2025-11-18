package com.memoire.miabefinance.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.memoire.miabefinance.domain.enumeration.TypeModificationAgence;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A HistoriqueAgence.
 */
@Entity
@Table(name = "historique_agence")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "historiqueagence")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class HistoriqueAgence implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "date_modification", nullable = false)
    private LocalDate dateModification;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type_modification", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private TypeModificationAgence typeModification;

    @NotNull
    @Column(name = "details", nullable = false, columnDefinition = "TEXT")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String details;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "agents", "gerant", "tontines" }, allowSetters = true)
    private Agence agence;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "login", "firstName", "lastName", "email", "authorities" }, allowSetters = true)
    private User utilisateur;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public HistoriqueAgence id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDateModification() {
        return this.dateModification;
    }

    public HistoriqueAgence dateModification(LocalDate dateModification) {
        this.setDateModification(dateModification);
        return this;
    }

    public void setDateModification(LocalDate dateModification) {
        this.dateModification = dateModification;
    }

    public TypeModificationAgence getTypeModification() {
        return this.typeModification;
    }

    public HistoriqueAgence typeModification(TypeModificationAgence typeModification) {
        this.setTypeModification(typeModification);
        return this;
    }

    public void setTypeModification(TypeModificationAgence typeModification) {
        this.typeModification = typeModification;
    }

    public String getDetails() {
        return this.details;
    }

    public HistoriqueAgence details(String details) {
        this.setDetails(details);
        return this;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public Agence getAgence() {
        return this.agence;
    }

    public void setAgence(Agence agence) {
        this.agence = agence;
    }

    public HistoriqueAgence agence(Agence agence) {
        this.setAgence(agence);
        return this;
    }

    public User getUtilisateur() {
        return this.utilisateur;
    }

    public void setUtilisateur(User user) {
        this.utilisateur = user;
    }

    public HistoriqueAgence utilisateur(User user) {
        this.setUtilisateur(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof HistoriqueAgence)) {
            return false;
        }
        return getId() != null && getId().equals(((HistoriqueAgence) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "HistoriqueAgence{" +
            "id=" + getId() +
            ", dateModification='" + getDateModification() + "'" +
            ", typeModification='" + getTypeModification() + "'" +
            ", details='" + getDetails() + "'" +
            "}";
    }
}

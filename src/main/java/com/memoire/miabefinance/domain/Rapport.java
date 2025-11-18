package com.memoire.miabefinance.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.memoire.miabefinance.domain.enumeration.TypeRapport;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Rapport.
 */
@Entity
@Table(name = "rapport")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "rapport")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Rapport implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "date_generation", nullable = false)
    private LocalDate dateGeneration;

    @NotNull
    @Column(name = "date_periode_debut", nullable = false)
    private LocalDate datePeriodeDebut;

    @NotNull
    @Column(name = "date_periode_fin", nullable = false)
    private LocalDate datePeriodeFin;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private TypeRapport type;

    @NotNull
    @Lob
    @Column(name = "contenu", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String contenu;

    @NotNull
    @Column(name = "genere_automatiquement", nullable = false)
    private Boolean genereAutomatiquement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "agences" }, allowSetters = true)
    private Gerant gerant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "agence", "prets", "clients" }, allowSetters = true)
    private Agent agent;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Rapport id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDateGeneration() {
        return this.dateGeneration;
    }

    public Rapport dateGeneration(LocalDate dateGeneration) {
        this.setDateGeneration(dateGeneration);
        return this;
    }

    public void setDateGeneration(LocalDate dateGeneration) {
        this.dateGeneration = dateGeneration;
    }

    public LocalDate getDatePeriodeDebut() {
        return this.datePeriodeDebut;
    }

    public Rapport datePeriodeDebut(LocalDate datePeriodeDebut) {
        this.setDatePeriodeDebut(datePeriodeDebut);
        return this;
    }

    public void setDatePeriodeDebut(LocalDate datePeriodeDebut) {
        this.datePeriodeDebut = datePeriodeDebut;
    }

    public LocalDate getDatePeriodeFin() {
        return this.datePeriodeFin;
    }

    public Rapport datePeriodeFin(LocalDate datePeriodeFin) {
        this.setDatePeriodeFin(datePeriodeFin);
        return this;
    }

    public void setDatePeriodeFin(LocalDate datePeriodeFin) {
        this.datePeriodeFin = datePeriodeFin;
    }

    public TypeRapport getType() {
        return this.type;
    }

    public Rapport type(TypeRapport type) {
        this.setType(type);
        return this;
    }

    public void setType(TypeRapport type) {
        this.type = type;
    }

    public String getContenu() {
        return this.contenu;
    }

    public Rapport contenu(String contenu) {
        this.setContenu(contenu);
        return this;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public Boolean getGenereAutomatiquement() {
        return this.genereAutomatiquement;
    }

    public Rapport genereAutomatiquement(Boolean genereAutomatiquement) {
        this.setGenereAutomatiquement(genereAutomatiquement);
        return this;
    }

    public void setGenereAutomatiquement(Boolean genereAutomatiquement) {
        this.genereAutomatiquement = genereAutomatiquement;
    }

    public Gerant getGerant() {
        return this.gerant;
    }

    public void setGerant(Gerant gerant) {
        this.gerant = gerant;
    }

    public Rapport gerant(Gerant gerant) {
        this.setGerant(gerant);
        return this;
    }

    public Agent getAgent() {
        return this.agent;
    }

    public void setAgent(Agent agent) {
        this.agent = agent;
    }

    public Rapport agent(Agent agent) {
        this.setAgent(agent);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Rapport)) {
            return false;
        }
        return getId() != null && getId().equals(((Rapport) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Rapport{" +
            "id=" + getId() +
            ", dateGeneration='" + getDateGeneration() + "'" +
            ", datePeriodeDebut='" + getDatePeriodeDebut() + "'" +
            ", datePeriodeFin='" + getDatePeriodeFin() + "'" +
            ", type='" + getType() + "'" +
            ", contenu='" + getContenu() + "'" +
            ", genereAutomatiquement='" + getGenereAutomatiquement() + "'" +
            "}";
    }
}

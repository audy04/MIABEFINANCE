package com.memoire.miabefinance.service.criteria;

import com.memoire.miabefinance.domain.enumeration.Frequence;
import com.memoire.miabefinance.domain.enumeration.StatutTontine;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.memoire.miabefinance.domain.Tontine} entity. This class is used
 * in {@link com.memoire.miabefinance.web.rest.TontineResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /tontines?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TontineCriteria implements Serializable, Criteria {

    /**
     * Class for filtering Frequence
     */
    public static class FrequenceFilter extends Filter<Frequence> {

        public FrequenceFilter() {}

        public FrequenceFilter(FrequenceFilter filter) {
            super(filter);
        }

        @Override
        public FrequenceFilter copy() {
            return new FrequenceFilter(this);
        }
    }

    /**
     * Class for filtering StatutTontine
     */
    public static class StatutTontineFilter extends Filter<StatutTontine> {

        public StatutTontineFilter() {}

        public StatutTontineFilter(StatutTontineFilter filter) {
            super(filter);
        }

        @Override
        public StatutTontineFilter copy() {
            return new StatutTontineFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter codeTontine;

    private StringFilter nom;

    private StringFilter description;

    private BigDecimalFilter montantCotisation;

    private FrequenceFilter frequence;

    private LocalDateFilter dateDebut;

    private LocalDateFilter dateFin;

    private StatutTontineFilter statut;

    private LongFilter agenceId;

    private LongFilter clientsId;

    private LongFilter transactionsId;

    private Boolean distinct;

    public TontineCriteria() {}

    public TontineCriteria(TontineCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.codeTontine = other.optionalCodeTontine().map(StringFilter::copy).orElse(null);
        this.nom = other.optionalNom().map(StringFilter::copy).orElse(null);
        this.description = other.optionalDescription().map(StringFilter::copy).orElse(null);
        this.montantCotisation = other.optionalMontantCotisation().map(BigDecimalFilter::copy).orElse(null);
        this.frequence = other.optionalFrequence().map(FrequenceFilter::copy).orElse(null);
        this.dateDebut = other.optionalDateDebut().map(LocalDateFilter::copy).orElse(null);
        this.dateFin = other.optionalDateFin().map(LocalDateFilter::copy).orElse(null);
        this.statut = other.optionalStatut().map(StatutTontineFilter::copy).orElse(null);
        this.agenceId = other.optionalAgenceId().map(LongFilter::copy).orElse(null);
        this.clientsId = other.optionalClientsId().map(LongFilter::copy).orElse(null);
        this.transactionsId = other.optionalTransactionsId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public TontineCriteria copy() {
        return new TontineCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getCodeTontine() {
        return codeTontine;
    }

    public Optional<StringFilter> optionalCodeTontine() {
        return Optional.ofNullable(codeTontine);
    }

    public StringFilter codeTontine() {
        if (codeTontine == null) {
            setCodeTontine(new StringFilter());
        }
        return codeTontine;
    }

    public void setCodeTontine(StringFilter codeTontine) {
        this.codeTontine = codeTontine;
    }

    public StringFilter getNom() {
        return nom;
    }

    public Optional<StringFilter> optionalNom() {
        return Optional.ofNullable(nom);
    }

    public StringFilter nom() {
        if (nom == null) {
            setNom(new StringFilter());
        }
        return nom;
    }

    public void setNom(StringFilter nom) {
        this.nom = nom;
    }

    public StringFilter getDescription() {
        return description;
    }

    public Optional<StringFilter> optionalDescription() {
        return Optional.ofNullable(description);
    }

    public StringFilter description() {
        if (description == null) {
            setDescription(new StringFilter());
        }
        return description;
    }

    public void setDescription(StringFilter description) {
        this.description = description;
    }

    public BigDecimalFilter getMontantCotisation() {
        return montantCotisation;
    }

    public Optional<BigDecimalFilter> optionalMontantCotisation() {
        return Optional.ofNullable(montantCotisation);
    }

    public BigDecimalFilter montantCotisation() {
        if (montantCotisation == null) {
            setMontantCotisation(new BigDecimalFilter());
        }
        return montantCotisation;
    }

    public void setMontantCotisation(BigDecimalFilter montantCotisation) {
        this.montantCotisation = montantCotisation;
    }

    public FrequenceFilter getFrequence() {
        return frequence;
    }

    public Optional<FrequenceFilter> optionalFrequence() {
        return Optional.ofNullable(frequence);
    }

    public FrequenceFilter frequence() {
        if (frequence == null) {
            setFrequence(new FrequenceFilter());
        }
        return frequence;
    }

    public void setFrequence(FrequenceFilter frequence) {
        this.frequence = frequence;
    }

    public LocalDateFilter getDateDebut() {
        return dateDebut;
    }

    public Optional<LocalDateFilter> optionalDateDebut() {
        return Optional.ofNullable(dateDebut);
    }

    public LocalDateFilter dateDebut() {
        if (dateDebut == null) {
            setDateDebut(new LocalDateFilter());
        }
        return dateDebut;
    }

    public void setDateDebut(LocalDateFilter dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDateFilter getDateFin() {
        return dateFin;
    }

    public Optional<LocalDateFilter> optionalDateFin() {
        return Optional.ofNullable(dateFin);
    }

    public LocalDateFilter dateFin() {
        if (dateFin == null) {
            setDateFin(new LocalDateFilter());
        }
        return dateFin;
    }

    public void setDateFin(LocalDateFilter dateFin) {
        this.dateFin = dateFin;
    }

    public StatutTontineFilter getStatut() {
        return statut;
    }

    public Optional<StatutTontineFilter> optionalStatut() {
        return Optional.ofNullable(statut);
    }

    public StatutTontineFilter statut() {
        if (statut == null) {
            setStatut(new StatutTontineFilter());
        }
        return statut;
    }

    public void setStatut(StatutTontineFilter statut) {
        this.statut = statut;
    }

    public LongFilter getAgenceId() {
        return agenceId;
    }

    public Optional<LongFilter> optionalAgenceId() {
        return Optional.ofNullable(agenceId);
    }

    public LongFilter agenceId() {
        if (agenceId == null) {
            setAgenceId(new LongFilter());
        }
        return agenceId;
    }

    public void setAgenceId(LongFilter agenceId) {
        this.agenceId = agenceId;
    }

    public LongFilter getClientsId() {
        return clientsId;
    }

    public Optional<LongFilter> optionalClientsId() {
        return Optional.ofNullable(clientsId);
    }

    public LongFilter clientsId() {
        if (clientsId == null) {
            setClientsId(new LongFilter());
        }
        return clientsId;
    }

    public void setClientsId(LongFilter clientsId) {
        this.clientsId = clientsId;
    }

    public LongFilter getTransactionsId() {
        return transactionsId;
    }

    public Optional<LongFilter> optionalTransactionsId() {
        return Optional.ofNullable(transactionsId);
    }

    public LongFilter transactionsId() {
        if (transactionsId == null) {
            setTransactionsId(new LongFilter());
        }
        return transactionsId;
    }

    public void setTransactionsId(LongFilter transactionsId) {
        this.transactionsId = transactionsId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final TontineCriteria that = (TontineCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(codeTontine, that.codeTontine) &&
            Objects.equals(nom, that.nom) &&
            Objects.equals(description, that.description) &&
            Objects.equals(montantCotisation, that.montantCotisation) &&
            Objects.equals(frequence, that.frequence) &&
            Objects.equals(dateDebut, that.dateDebut) &&
            Objects.equals(dateFin, that.dateFin) &&
            Objects.equals(statut, that.statut) &&
            Objects.equals(agenceId, that.agenceId) &&
            Objects.equals(clientsId, that.clientsId) &&
            Objects.equals(transactionsId, that.transactionsId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            codeTontine,
            nom,
            description,
            montantCotisation,
            frequence,
            dateDebut,
            dateFin,
            statut,
            agenceId,
            clientsId,
            transactionsId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TontineCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalCodeTontine().map(f -> "codeTontine=" + f + ", ").orElse("") +
            optionalNom().map(f -> "nom=" + f + ", ").orElse("") +
            optionalDescription().map(f -> "description=" + f + ", ").orElse("") +
            optionalMontantCotisation().map(f -> "montantCotisation=" + f + ", ").orElse("") +
            optionalFrequence().map(f -> "frequence=" + f + ", ").orElse("") +
            optionalDateDebut().map(f -> "dateDebut=" + f + ", ").orElse("") +
            optionalDateFin().map(f -> "dateFin=" + f + ", ").orElse("") +
            optionalStatut().map(f -> "statut=" + f + ", ").orElse("") +
            optionalAgenceId().map(f -> "agenceId=" + f + ", ").orElse("") +
            optionalClientsId().map(f -> "clientsId=" + f + ", ").orElse("") +
            optionalTransactionsId().map(f -> "transactionsId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}

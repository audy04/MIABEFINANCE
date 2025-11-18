package com.memoire.miabefinance.service.criteria;

import com.memoire.miabefinance.domain.enumeration.StatutDemande;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.memoire.miabefinance.domain.DemandeAdhesion} entity. This class is used
 * in {@link com.memoire.miabefinance.web.rest.DemandeAdhesionResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /demande-adhesions?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DemandeAdhesionCriteria implements Serializable, Criteria {

    /**
     * Class for filtering StatutDemande
     */
    public static class StatutDemandeFilter extends Filter<StatutDemande> {

        public StatutDemandeFilter() {}

        public StatutDemandeFilter(StatutDemandeFilter filter) {
            super(filter);
        }

        @Override
        public StatutDemandeFilter copy() {
            return new StatutDemandeFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private LocalDateFilter dateDemande;

    private LocalDateFilter dateTraitement;

    private StatutDemandeFilter statut;

    private LongFilter clientId;

    private LongFilter tontineId;

    private LongFilter agentTraitantId;

    private Boolean distinct;

    public DemandeAdhesionCriteria() {}

    public DemandeAdhesionCriteria(DemandeAdhesionCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.dateDemande = other.optionalDateDemande().map(LocalDateFilter::copy).orElse(null);
        this.dateTraitement = other.optionalDateTraitement().map(LocalDateFilter::copy).orElse(null);
        this.statut = other.optionalStatut().map(StatutDemandeFilter::copy).orElse(null);
        this.clientId = other.optionalClientId().map(LongFilter::copy).orElse(null);
        this.tontineId = other.optionalTontineId().map(LongFilter::copy).orElse(null);
        this.agentTraitantId = other.optionalAgentTraitantId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public DemandeAdhesionCriteria copy() {
        return new DemandeAdhesionCriteria(this);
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

    public LocalDateFilter getDateDemande() {
        return dateDemande;
    }

    public Optional<LocalDateFilter> optionalDateDemande() {
        return Optional.ofNullable(dateDemande);
    }

    public LocalDateFilter dateDemande() {
        if (dateDemande == null) {
            setDateDemande(new LocalDateFilter());
        }
        return dateDemande;
    }

    public void setDateDemande(LocalDateFilter dateDemande) {
        this.dateDemande = dateDemande;
    }

    public LocalDateFilter getDateTraitement() {
        return dateTraitement;
    }

    public Optional<LocalDateFilter> optionalDateTraitement() {
        return Optional.ofNullable(dateTraitement);
    }

    public LocalDateFilter dateTraitement() {
        if (dateTraitement == null) {
            setDateTraitement(new LocalDateFilter());
        }
        return dateTraitement;
    }

    public void setDateTraitement(LocalDateFilter dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public StatutDemandeFilter getStatut() {
        return statut;
    }

    public Optional<StatutDemandeFilter> optionalStatut() {
        return Optional.ofNullable(statut);
    }

    public StatutDemandeFilter statut() {
        if (statut == null) {
            setStatut(new StatutDemandeFilter());
        }
        return statut;
    }

    public void setStatut(StatutDemandeFilter statut) {
        this.statut = statut;
    }

    public LongFilter getClientId() {
        return clientId;
    }

    public Optional<LongFilter> optionalClientId() {
        return Optional.ofNullable(clientId);
    }

    public LongFilter clientId() {
        if (clientId == null) {
            setClientId(new LongFilter());
        }
        return clientId;
    }

    public void setClientId(LongFilter clientId) {
        this.clientId = clientId;
    }

    public LongFilter getTontineId() {
        return tontineId;
    }

    public Optional<LongFilter> optionalTontineId() {
        return Optional.ofNullable(tontineId);
    }

    public LongFilter tontineId() {
        if (tontineId == null) {
            setTontineId(new LongFilter());
        }
        return tontineId;
    }

    public void setTontineId(LongFilter tontineId) {
        this.tontineId = tontineId;
    }

    public LongFilter getAgentTraitantId() {
        return agentTraitantId;
    }

    public Optional<LongFilter> optionalAgentTraitantId() {
        return Optional.ofNullable(agentTraitantId);
    }

    public LongFilter agentTraitantId() {
        if (agentTraitantId == null) {
            setAgentTraitantId(new LongFilter());
        }
        return agentTraitantId;
    }

    public void setAgentTraitantId(LongFilter agentTraitantId) {
        this.agentTraitantId = agentTraitantId;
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
        final DemandeAdhesionCriteria that = (DemandeAdhesionCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(dateDemande, that.dateDemande) &&
            Objects.equals(dateTraitement, that.dateTraitement) &&
            Objects.equals(statut, that.statut) &&
            Objects.equals(clientId, that.clientId) &&
            Objects.equals(tontineId, that.tontineId) &&
            Objects.equals(agentTraitantId, that.agentTraitantId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, dateDemande, dateTraitement, statut, clientId, tontineId, agentTraitantId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DemandeAdhesionCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalDateDemande().map(f -> "dateDemande=" + f + ", ").orElse("") +
            optionalDateTraitement().map(f -> "dateTraitement=" + f + ", ").orElse("") +
            optionalStatut().map(f -> "statut=" + f + ", ").orElse("") +
            optionalClientId().map(f -> "clientId=" + f + ", ").orElse("") +
            optionalTontineId().map(f -> "tontineId=" + f + ", ").orElse("") +
            optionalAgentTraitantId().map(f -> "agentTraitantId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}

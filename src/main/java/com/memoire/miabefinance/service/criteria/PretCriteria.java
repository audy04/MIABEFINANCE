package com.memoire.miabefinance.service.criteria;

import com.memoire.miabefinance.domain.enumeration.StatutPret;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.memoire.miabefinance.domain.Pret} entity. This class is used
 * in {@link com.memoire.miabefinance.web.rest.PretResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /prets?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PretCriteria implements Serializable, Criteria {

    /**
     * Class for filtering StatutPret
     */
    public static class StatutPretFilter extends Filter<StatutPret> {

        public StatutPretFilter() {}

        public StatutPretFilter(StatutPretFilter filter) {
            super(filter);
        }

        @Override
        public StatutPretFilter copy() {
            return new StatutPretFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private BigDecimalFilter montant;

    private LocalDateFilter datedemande;

    private LocalDateFilter dateApproval;

    private BigDecimalFilter tauxInteret;

    private IntegerFilter duree;

    private StringFilter raison;

    private StringFilter garanties;

    private StatutPretFilter statut;

    private StringFilter reference;

    private LongFilter clientId;

    private LongFilter agentId;

    private LongFilter transactionsId;

    private Boolean distinct;

    public PretCriteria() {}

    public PretCriteria(PretCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.montant = other.optionalMontant().map(BigDecimalFilter::copy).orElse(null);
        this.datedemande = other.optionalDatedemande().map(LocalDateFilter::copy).orElse(null);
        this.dateApproval = other.optionalDateApproval().map(LocalDateFilter::copy).orElse(null);
        this.tauxInteret = other.optionalTauxInteret().map(BigDecimalFilter::copy).orElse(null);
        this.duree = other.optionalDuree().map(IntegerFilter::copy).orElse(null);
        this.raison = other.optionalRaison().map(StringFilter::copy).orElse(null);
        this.garanties = other.optionalGaranties().map(StringFilter::copy).orElse(null);
        this.statut = other.optionalStatut().map(StatutPretFilter::copy).orElse(null);
        this.reference = other.optionalReference().map(StringFilter::copy).orElse(null);
        this.clientId = other.optionalClientId().map(LongFilter::copy).orElse(null);
        this.agentId = other.optionalAgentId().map(LongFilter::copy).orElse(null);
        this.transactionsId = other.optionalTransactionsId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public PretCriteria copy() {
        return new PretCriteria(this);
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

    public BigDecimalFilter getMontant() {
        return montant;
    }

    public Optional<BigDecimalFilter> optionalMontant() {
        return Optional.ofNullable(montant);
    }

    public BigDecimalFilter montant() {
        if (montant == null) {
            setMontant(new BigDecimalFilter());
        }
        return montant;
    }

    public void setMontant(BigDecimalFilter montant) {
        this.montant = montant;
    }

    public LocalDateFilter getDatedemande() {
        return datedemande;
    }

    public Optional<LocalDateFilter> optionalDatedemande() {
        return Optional.ofNullable(datedemande);
    }

    public LocalDateFilter datedemande() {
        if (datedemande == null) {
            setDatedemande(new LocalDateFilter());
        }
        return datedemande;
    }

    public void setDatedemande(LocalDateFilter datedemande) {
        this.datedemande = datedemande;
    }

    public LocalDateFilter getDateApproval() {
        return dateApproval;
    }

    public Optional<LocalDateFilter> optionalDateApproval() {
        return Optional.ofNullable(dateApproval);
    }

    public LocalDateFilter dateApproval() {
        if (dateApproval == null) {
            setDateApproval(new LocalDateFilter());
        }
        return dateApproval;
    }

    public void setDateApproval(LocalDateFilter dateApproval) {
        this.dateApproval = dateApproval;
    }

    public BigDecimalFilter getTauxInteret() {
        return tauxInteret;
    }

    public Optional<BigDecimalFilter> optionalTauxInteret() {
        return Optional.ofNullable(tauxInteret);
    }

    public BigDecimalFilter tauxInteret() {
        if (tauxInteret == null) {
            setTauxInteret(new BigDecimalFilter());
        }
        return tauxInteret;
    }

    public void setTauxInteret(BigDecimalFilter tauxInteret) {
        this.tauxInteret = tauxInteret;
    }

    public IntegerFilter getDuree() {
        return duree;
    }

    public Optional<IntegerFilter> optionalDuree() {
        return Optional.ofNullable(duree);
    }

    public IntegerFilter duree() {
        if (duree == null) {
            setDuree(new IntegerFilter());
        }
        return duree;
    }

    public void setDuree(IntegerFilter duree) {
        this.duree = duree;
    }

    public StringFilter getRaison() {
        return raison;
    }

    public Optional<StringFilter> optionalRaison() {
        return Optional.ofNullable(raison);
    }

    public StringFilter raison() {
        if (raison == null) {
            setRaison(new StringFilter());
        }
        return raison;
    }

    public void setRaison(StringFilter raison) {
        this.raison = raison;
    }

    public StringFilter getGaranties() {
        return garanties;
    }

    public Optional<StringFilter> optionalGaranties() {
        return Optional.ofNullable(garanties);
    }

    public StringFilter garanties() {
        if (garanties == null) {
            setGaranties(new StringFilter());
        }
        return garanties;
    }

    public void setGaranties(StringFilter garanties) {
        this.garanties = garanties;
    }

    public StatutPretFilter getStatut() {
        return statut;
    }

    public Optional<StatutPretFilter> optionalStatut() {
        return Optional.ofNullable(statut);
    }

    public StatutPretFilter statut() {
        if (statut == null) {
            setStatut(new StatutPretFilter());
        }
        return statut;
    }

    public void setStatut(StatutPretFilter statut) {
        this.statut = statut;
    }

    public StringFilter getReference() {
        return reference;
    }

    public Optional<StringFilter> optionalReference() {
        return Optional.ofNullable(reference);
    }

    public StringFilter reference() {
        if (reference == null) {
            setReference(new StringFilter());
        }
        return reference;
    }

    public void setReference(StringFilter reference) {
        this.reference = reference;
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

    public LongFilter getAgentId() {
        return agentId;
    }

    public Optional<LongFilter> optionalAgentId() {
        return Optional.ofNullable(agentId);
    }

    public LongFilter agentId() {
        if (agentId == null) {
            setAgentId(new LongFilter());
        }
        return agentId;
    }

    public void setAgentId(LongFilter agentId) {
        this.agentId = agentId;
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
        final PretCriteria that = (PretCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(montant, that.montant) &&
            Objects.equals(datedemande, that.datedemande) &&
            Objects.equals(dateApproval, that.dateApproval) &&
            Objects.equals(tauxInteret, that.tauxInteret) &&
            Objects.equals(duree, that.duree) &&
            Objects.equals(raison, that.raison) &&
            Objects.equals(garanties, that.garanties) &&
            Objects.equals(statut, that.statut) &&
            Objects.equals(reference, that.reference) &&
            Objects.equals(clientId, that.clientId) &&
            Objects.equals(agentId, that.agentId) &&
            Objects.equals(transactionsId, that.transactionsId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            montant,
            datedemande,
            dateApproval,
            tauxInteret,
            duree,
            raison,
            garanties,
            statut,
            reference,
            clientId,
            agentId,
            transactionsId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PretCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalMontant().map(f -> "montant=" + f + ", ").orElse("") +
            optionalDatedemande().map(f -> "datedemande=" + f + ", ").orElse("") +
            optionalDateApproval().map(f -> "dateApproval=" + f + ", ").orElse("") +
            optionalTauxInteret().map(f -> "tauxInteret=" + f + ", ").orElse("") +
            optionalDuree().map(f -> "duree=" + f + ", ").orElse("") +
            optionalRaison().map(f -> "raison=" + f + ", ").orElse("") +
            optionalGaranties().map(f -> "garanties=" + f + ", ").orElse("") +
            optionalStatut().map(f -> "statut=" + f + ", ").orElse("") +
            optionalReference().map(f -> "reference=" + f + ", ").orElse("") +
            optionalClientId().map(f -> "clientId=" + f + ", ").orElse("") +
            optionalAgentId().map(f -> "agentId=" + f + ", ").orElse("") +
            optionalTransactionsId().map(f -> "transactionsId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}

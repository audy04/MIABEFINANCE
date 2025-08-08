package com.memoire.miabefinance.service.criteria;

import com.memoire.miabefinance.domain.enumeration.ModePaiement;
import com.memoire.miabefinance.domain.enumeration.TransactionType;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.memoire.miabefinance.domain.Transaction} entity. This class is used
 * in {@link com.memoire.miabefinance.web.rest.TransactionResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /transactions?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TransactionCriteria implements Serializable, Criteria {

    /**
     * Class for filtering TransactionType
     */
    public static class TransactionTypeFilter extends Filter<TransactionType> {

        public TransactionTypeFilter() {}

        public TransactionTypeFilter(TransactionTypeFilter filter) {
            super(filter);
        }

        @Override
        public TransactionTypeFilter copy() {
            return new TransactionTypeFilter(this);
        }
    }

    /**
     * Class for filtering ModePaiement
     */
    public static class ModePaiementFilter extends Filter<ModePaiement> {

        public ModePaiementFilter() {}

        public ModePaiementFilter(ModePaiementFilter filter) {
            super(filter);
        }

        @Override
        public ModePaiementFilter copy() {
            return new ModePaiementFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter montant;

    private TransactionTypeFilter typeTransaction;

    private ModePaiementFilter modePaiement;

    private LongFilter clientId;

    private LongFilter tontineId;

    private LongFilter pretId;

    private Boolean distinct;

    public TransactionCriteria() {}

    public TransactionCriteria(TransactionCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.montant = other.optionalMontant().map(StringFilter::copy).orElse(null);
        this.typeTransaction = other.optionalTypeTransaction().map(TransactionTypeFilter::copy).orElse(null);
        this.modePaiement = other.optionalModePaiement().map(ModePaiementFilter::copy).orElse(null);
        this.clientId = other.optionalClientId().map(LongFilter::copy).orElse(null);
        this.tontineId = other.optionalTontineId().map(LongFilter::copy).orElse(null);
        this.pretId = other.optionalPretId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public TransactionCriteria copy() {
        return new TransactionCriteria(this);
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

    public StringFilter getMontant() {
        return montant;
    }

    public Optional<StringFilter> optionalMontant() {
        return Optional.ofNullable(montant);
    }

    public StringFilter montant() {
        if (montant == null) {
            setMontant(new StringFilter());
        }
        return montant;
    }

    public void setMontant(StringFilter montant) {
        this.montant = montant;
    }

    public TransactionTypeFilter getTypeTransaction() {
        return typeTransaction;
    }

    public Optional<TransactionTypeFilter> optionalTypeTransaction() {
        return Optional.ofNullable(typeTransaction);
    }

    public TransactionTypeFilter typeTransaction() {
        if (typeTransaction == null) {
            setTypeTransaction(new TransactionTypeFilter());
        }
        return typeTransaction;
    }

    public void setTypeTransaction(TransactionTypeFilter typeTransaction) {
        this.typeTransaction = typeTransaction;
    }

    public ModePaiementFilter getModePaiement() {
        return modePaiement;
    }

    public Optional<ModePaiementFilter> optionalModePaiement() {
        return Optional.ofNullable(modePaiement);
    }

    public ModePaiementFilter modePaiement() {
        if (modePaiement == null) {
            setModePaiement(new ModePaiementFilter());
        }
        return modePaiement;
    }

    public void setModePaiement(ModePaiementFilter modePaiement) {
        this.modePaiement = modePaiement;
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

    public LongFilter getPretId() {
        return pretId;
    }

    public Optional<LongFilter> optionalPretId() {
        return Optional.ofNullable(pretId);
    }

    public LongFilter pretId() {
        if (pretId == null) {
            setPretId(new LongFilter());
        }
        return pretId;
    }

    public void setPretId(LongFilter pretId) {
        this.pretId = pretId;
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
        final TransactionCriteria that = (TransactionCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(montant, that.montant) &&
            Objects.equals(typeTransaction, that.typeTransaction) &&
            Objects.equals(modePaiement, that.modePaiement) &&
            Objects.equals(clientId, that.clientId) &&
            Objects.equals(tontineId, that.tontineId) &&
            Objects.equals(pretId, that.pretId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, montant, typeTransaction, modePaiement, clientId, tontineId, pretId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TransactionCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalMontant().map(f -> "montant=" + f + ", ").orElse("") +
            optionalTypeTransaction().map(f -> "typeTransaction=" + f + ", ").orElse("") +
            optionalModePaiement().map(f -> "modePaiement=" + f + ", ").orElse("") +
            optionalClientId().map(f -> "clientId=" + f + ", ").orElse("") +
            optionalTontineId().map(f -> "tontineId=" + f + ", ").orElse("") +
            optionalPretId().map(f -> "pretId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}

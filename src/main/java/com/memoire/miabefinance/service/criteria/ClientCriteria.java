package com.memoire.miabefinance.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.memoire.miabefinance.domain.Client} entity. This class is used
 * in {@link com.memoire.miabefinance.web.rest.ClientResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /clients?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ClientCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter nom;

    private StringFilter prenoms;

    private StringFilter telephone;

    private StringFilter email;

    private BigDecimalFilter solde;

    private StringFilter adresse;

    private LongFilter userId;

    private LongFilter tontinesId;

    private LongFilter pretsId;

    private LongFilter transactionsId;

    private LongFilter agentId;

    private Boolean distinct;

    public ClientCriteria() {}

    public ClientCriteria(ClientCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.nom = other.optionalNom().map(StringFilter::copy).orElse(null);
        this.prenoms = other.optionalPrenoms().map(StringFilter::copy).orElse(null);
        this.telephone = other.optionalTelephone().map(StringFilter::copy).orElse(null);
        this.email = other.optionalEmail().map(StringFilter::copy).orElse(null);
        this.solde = other.optionalSolde().map(BigDecimalFilter::copy).orElse(null);
        this.adresse = other.optionalAdresse().map(StringFilter::copy).orElse(null);
        this.userId = other.optionalUserId().map(LongFilter::copy).orElse(null);
        this.tontinesId = other.optionalTontinesId().map(LongFilter::copy).orElse(null);
        this.pretsId = other.optionalPretsId().map(LongFilter::copy).orElse(null);
        this.transactionsId = other.optionalTransactionsId().map(LongFilter::copy).orElse(null);
        this.agentId = other.optionalAgentId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public ClientCriteria copy() {
        return new ClientCriteria(this);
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

    public StringFilter getPrenoms() {
        return prenoms;
    }

    public Optional<StringFilter> optionalPrenoms() {
        return Optional.ofNullable(prenoms);
    }

    public StringFilter prenoms() {
        if (prenoms == null) {
            setPrenoms(new StringFilter());
        }
        return prenoms;
    }

    public void setPrenoms(StringFilter prenoms) {
        this.prenoms = prenoms;
    }

    public StringFilter getTelephone() {
        return telephone;
    }

    public Optional<StringFilter> optionalTelephone() {
        return Optional.ofNullable(telephone);
    }

    public StringFilter telephone() {
        if (telephone == null) {
            setTelephone(new StringFilter());
        }
        return telephone;
    }

    public void setTelephone(StringFilter telephone) {
        this.telephone = telephone;
    }

    public StringFilter getEmail() {
        return email;
    }

    public Optional<StringFilter> optionalEmail() {
        return Optional.ofNullable(email);
    }

    public StringFilter email() {
        if (email == null) {
            setEmail(new StringFilter());
        }
        return email;
    }

    public void setEmail(StringFilter email) {
        this.email = email;
    }

    public BigDecimalFilter getSolde() {
        return solde;
    }

    public Optional<BigDecimalFilter> optionalSolde() {
        return Optional.ofNullable(solde);
    }

    public BigDecimalFilter solde() {
        if (solde == null) {
            setSolde(new BigDecimalFilter());
        }
        return solde;
    }

    public void setSolde(BigDecimalFilter solde) {
        this.solde = solde;
    }

    public StringFilter getAdresse() {
        return adresse;
    }

    public Optional<StringFilter> optionalAdresse() {
        return Optional.ofNullable(adresse);
    }

    public StringFilter adresse() {
        if (adresse == null) {
            setAdresse(new StringFilter());
        }
        return adresse;
    }

    public void setAdresse(StringFilter adresse) {
        this.adresse = adresse;
    }

    public LongFilter getUserId() {
        return userId;
    }

    public Optional<LongFilter> optionalUserId() {
        return Optional.ofNullable(userId);
    }

    public LongFilter userId() {
        if (userId == null) {
            setUserId(new LongFilter());
        }
        return userId;
    }

    public void setUserId(LongFilter userId) {
        this.userId = userId;
    }

    public LongFilter getTontinesId() {
        return tontinesId;
    }

    public Optional<LongFilter> optionalTontinesId() {
        return Optional.ofNullable(tontinesId);
    }

    public LongFilter tontinesId() {
        if (tontinesId == null) {
            setTontinesId(new LongFilter());
        }
        return tontinesId;
    }

    public void setTontinesId(LongFilter tontinesId) {
        this.tontinesId = tontinesId;
    }

    public LongFilter getPretsId() {
        return pretsId;
    }

    public Optional<LongFilter> optionalPretsId() {
        return Optional.ofNullable(pretsId);
    }

    public LongFilter pretsId() {
        if (pretsId == null) {
            setPretsId(new LongFilter());
        }
        return pretsId;
    }

    public void setPretsId(LongFilter pretsId) {
        this.pretsId = pretsId;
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
        final ClientCriteria that = (ClientCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(nom, that.nom) &&
            Objects.equals(prenoms, that.prenoms) &&
            Objects.equals(telephone, that.telephone) &&
            Objects.equals(email, that.email) &&
            Objects.equals(solde, that.solde) &&
            Objects.equals(adresse, that.adresse) &&
            Objects.equals(userId, that.userId) &&
            Objects.equals(tontinesId, that.tontinesId) &&
            Objects.equals(pretsId, that.pretsId) &&
            Objects.equals(transactionsId, that.transactionsId) &&
            Objects.equals(agentId, that.agentId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            nom,
            prenoms,
            telephone,
            email,
            solde,
            adresse,
            userId,
            tontinesId,
            pretsId,
            transactionsId,
            agentId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ClientCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalNom().map(f -> "nom=" + f + ", ").orElse("") +
            optionalPrenoms().map(f -> "prenoms=" + f + ", ").orElse("") +
            optionalTelephone().map(f -> "telephone=" + f + ", ").orElse("") +
            optionalEmail().map(f -> "email=" + f + ", ").orElse("") +
            optionalSolde().map(f -> "solde=" + f + ", ").orElse("") +
            optionalAdresse().map(f -> "adresse=" + f + ", ").orElse("") +
            optionalUserId().map(f -> "userId=" + f + ", ").orElse("") +
            optionalTontinesId().map(f -> "tontinesId=" + f + ", ").orElse("") +
            optionalPretsId().map(f -> "pretsId=" + f + ", ").orElse("") +
            optionalTransactionsId().map(f -> "transactionsId=" + f + ", ").orElse("") +
            optionalAgentId().map(f -> "agentId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}

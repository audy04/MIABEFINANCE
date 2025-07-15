package com.memoire.miabefinance.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.memoire.miabefinance.domain.Agence} entity. This class is used
 * in {@link com.memoire.miabefinance.web.rest.AgenceResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /agences?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AgenceCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter nom;

    private StringFilter localisation;

    private StringFilter codeAgence;

    private StringFilter contact;

    private StringFilter ville;

    private LongFilter agentsId;

    private LongFilter gerantId;

    private LongFilter tontinesId;

    private Boolean distinct;

    public AgenceCriteria() {}

    public AgenceCriteria(AgenceCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.nom = other.optionalNom().map(StringFilter::copy).orElse(null);
        this.localisation = other.optionalLocalisation().map(StringFilter::copy).orElse(null);
        this.codeAgence = other.optionalCodeAgence().map(StringFilter::copy).orElse(null);
        this.contact = other.optionalContact().map(StringFilter::copy).orElse(null);
        this.ville = other.optionalVille().map(StringFilter::copy).orElse(null);
        this.agentsId = other.optionalAgentsId().map(LongFilter::copy).orElse(null);
        this.gerantId = other.optionalGerantId().map(LongFilter::copy).orElse(null);
        this.tontinesId = other.optionalTontinesId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public AgenceCriteria copy() {
        return new AgenceCriteria(this);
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

    public StringFilter getLocalisation() {
        return localisation;
    }

    public Optional<StringFilter> optionalLocalisation() {
        return Optional.ofNullable(localisation);
    }

    public StringFilter localisation() {
        if (localisation == null) {
            setLocalisation(new StringFilter());
        }
        return localisation;
    }

    public void setLocalisation(StringFilter localisation) {
        this.localisation = localisation;
    }

    public StringFilter getCodeAgence() {
        return codeAgence;
    }

    public Optional<StringFilter> optionalCodeAgence() {
        return Optional.ofNullable(codeAgence);
    }

    public StringFilter codeAgence() {
        if (codeAgence == null) {
            setCodeAgence(new StringFilter());
        }
        return codeAgence;
    }

    public void setCodeAgence(StringFilter codeAgence) {
        this.codeAgence = codeAgence;
    }

    public StringFilter getContact() {
        return contact;
    }

    public Optional<StringFilter> optionalContact() {
        return Optional.ofNullable(contact);
    }

    public StringFilter contact() {
        if (contact == null) {
            setContact(new StringFilter());
        }
        return contact;
    }

    public void setContact(StringFilter contact) {
        this.contact = contact;
    }

    public StringFilter getVille() {
        return ville;
    }

    public Optional<StringFilter> optionalVille() {
        return Optional.ofNullable(ville);
    }

    public StringFilter ville() {
        if (ville == null) {
            setVille(new StringFilter());
        }
        return ville;
    }

    public void setVille(StringFilter ville) {
        this.ville = ville;
    }

    public LongFilter getAgentsId() {
        return agentsId;
    }

    public Optional<LongFilter> optionalAgentsId() {
        return Optional.ofNullable(agentsId);
    }

    public LongFilter agentsId() {
        if (agentsId == null) {
            setAgentsId(new LongFilter());
        }
        return agentsId;
    }

    public void setAgentsId(LongFilter agentsId) {
        this.agentsId = agentsId;
    }

    public LongFilter getGerantId() {
        return gerantId;
    }

    public Optional<LongFilter> optionalGerantId() {
        return Optional.ofNullable(gerantId);
    }

    public LongFilter gerantId() {
        if (gerantId == null) {
            setGerantId(new LongFilter());
        }
        return gerantId;
    }

    public void setGerantId(LongFilter gerantId) {
        this.gerantId = gerantId;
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
        final AgenceCriteria that = (AgenceCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(nom, that.nom) &&
            Objects.equals(localisation, that.localisation) &&
            Objects.equals(codeAgence, that.codeAgence) &&
            Objects.equals(contact, that.contact) &&
            Objects.equals(ville, that.ville) &&
            Objects.equals(agentsId, that.agentsId) &&
            Objects.equals(gerantId, that.gerantId) &&
            Objects.equals(tontinesId, that.tontinesId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nom, localisation, codeAgence, contact, ville, agentsId, gerantId, tontinesId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AgenceCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalNom().map(f -> "nom=" + f + ", ").orElse("") +
            optionalLocalisation().map(f -> "localisation=" + f + ", ").orElse("") +
            optionalCodeAgence().map(f -> "codeAgence=" + f + ", ").orElse("") +
            optionalContact().map(f -> "contact=" + f + ", ").orElse("") +
            optionalVille().map(f -> "ville=" + f + ", ").orElse("") +
            optionalAgentsId().map(f -> "agentsId=" + f + ", ").orElse("") +
            optionalGerantId().map(f -> "gerantId=" + f + ", ").orElse("") +
            optionalTontinesId().map(f -> "tontinesId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}

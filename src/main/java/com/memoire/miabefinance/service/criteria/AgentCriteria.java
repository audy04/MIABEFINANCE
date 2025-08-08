package com.memoire.miabefinance.service.criteria;

import com.memoire.miabefinance.domain.enumeration.SituationMatrimoniale;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.memoire.miabefinance.domain.Agent} entity. This class is used
 * in {@link com.memoire.miabefinance.web.rest.AgentResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /agents?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AgentCriteria implements Serializable, Criteria {

    /**
     * Class for filtering SituationMatrimoniale
     */
    public static class SituationMatrimonialeFilter extends Filter<SituationMatrimoniale> {

        public SituationMatrimonialeFilter() {}

        public SituationMatrimonialeFilter(SituationMatrimonialeFilter filter) {
            super(filter);
        }

        @Override
        public SituationMatrimonialeFilter copy() {
            return new SituationMatrimonialeFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter nom;

    private StringFilter prenoms;

    private StringFilter telephone;

    private StringFilter email;

    private StringFilter adresse;

    private SituationMatrimonialeFilter situationMatrimoniale;

    private StringFilter lieuNaissance;

    private LocalDateFilter dateNaissance;

    private LongFilter userId;

    private LongFilter agenceId;

    private LongFilter pretsId;

    private LongFilter clientsId;

    private Boolean distinct;

    public AgentCriteria() {}

    public AgentCriteria(AgentCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.nom = other.optionalNom().map(StringFilter::copy).orElse(null);
        this.prenoms = other.optionalPrenoms().map(StringFilter::copy).orElse(null);
        this.telephone = other.optionalTelephone().map(StringFilter::copy).orElse(null);
        this.email = other.optionalEmail().map(StringFilter::copy).orElse(null);
        this.adresse = other.optionalAdresse().map(StringFilter::copy).orElse(null);
        this.situationMatrimoniale = other.optionalSituationMatrimoniale().map(SituationMatrimonialeFilter::copy).orElse(null);
        this.lieuNaissance = other.optionalLieuNaissance().map(StringFilter::copy).orElse(null);
        this.dateNaissance = other.optionalDateNaissance().map(LocalDateFilter::copy).orElse(null);
        this.userId = other.optionalUserId().map(LongFilter::copy).orElse(null);
        this.agenceId = other.optionalAgenceId().map(LongFilter::copy).orElse(null);
        this.pretsId = other.optionalPretsId().map(LongFilter::copy).orElse(null);
        this.clientsId = other.optionalClientsId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public AgentCriteria copy() {
        return new AgentCriteria(this);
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

    public SituationMatrimonialeFilter getSituationMatrimoniale() {
        return situationMatrimoniale;
    }

    public Optional<SituationMatrimonialeFilter> optionalSituationMatrimoniale() {
        return Optional.ofNullable(situationMatrimoniale);
    }

    public SituationMatrimonialeFilter situationMatrimoniale() {
        if (situationMatrimoniale == null) {
            setSituationMatrimoniale(new SituationMatrimonialeFilter());
        }
        return situationMatrimoniale;
    }

    public void setSituationMatrimoniale(SituationMatrimonialeFilter situationMatrimoniale) {
        this.situationMatrimoniale = situationMatrimoniale;
    }

    public StringFilter getLieuNaissance() {
        return lieuNaissance;
    }

    public Optional<StringFilter> optionalLieuNaissance() {
        return Optional.ofNullable(lieuNaissance);
    }

    public StringFilter lieuNaissance() {
        if (lieuNaissance == null) {
            setLieuNaissance(new StringFilter());
        }
        return lieuNaissance;
    }

    public void setLieuNaissance(StringFilter lieuNaissance) {
        this.lieuNaissance = lieuNaissance;
    }

    public LocalDateFilter getDateNaissance() {
        return dateNaissance;
    }

    public Optional<LocalDateFilter> optionalDateNaissance() {
        return Optional.ofNullable(dateNaissance);
    }

    public LocalDateFilter dateNaissance() {
        if (dateNaissance == null) {
            setDateNaissance(new LocalDateFilter());
        }
        return dateNaissance;
    }

    public void setDateNaissance(LocalDateFilter dateNaissance) {
        this.dateNaissance = dateNaissance;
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
        final AgentCriteria that = (AgentCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(nom, that.nom) &&
            Objects.equals(prenoms, that.prenoms) &&
            Objects.equals(telephone, that.telephone) &&
            Objects.equals(email, that.email) &&
            Objects.equals(adresse, that.adresse) &&
            Objects.equals(situationMatrimoniale, that.situationMatrimoniale) &&
            Objects.equals(lieuNaissance, that.lieuNaissance) &&
            Objects.equals(dateNaissance, that.dateNaissance) &&
            Objects.equals(userId, that.userId) &&
            Objects.equals(agenceId, that.agenceId) &&
            Objects.equals(pretsId, that.pretsId) &&
            Objects.equals(clientsId, that.clientsId) &&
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
            adresse,
            situationMatrimoniale,
            lieuNaissance,
            dateNaissance,
            userId,
            agenceId,
            pretsId,
            clientsId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AgentCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalNom().map(f -> "nom=" + f + ", ").orElse("") +
            optionalPrenoms().map(f -> "prenoms=" + f + ", ").orElse("") +
            optionalTelephone().map(f -> "telephone=" + f + ", ").orElse("") +
            optionalEmail().map(f -> "email=" + f + ", ").orElse("") +
            optionalAdresse().map(f -> "adresse=" + f + ", ").orElse("") +
            optionalSituationMatrimoniale().map(f -> "situationMatrimoniale=" + f + ", ").orElse("") +
            optionalLieuNaissance().map(f -> "lieuNaissance=" + f + ", ").orElse("") +
            optionalDateNaissance().map(f -> "dateNaissance=" + f + ", ").orElse("") +
            optionalUserId().map(f -> "userId=" + f + ", ").orElse("") +
            optionalAgenceId().map(f -> "agenceId=" + f + ", ").orElse("") +
            optionalPretsId().map(f -> "pretsId=" + f + ", ").orElse("") +
            optionalClientsId().map(f -> "clientsId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}

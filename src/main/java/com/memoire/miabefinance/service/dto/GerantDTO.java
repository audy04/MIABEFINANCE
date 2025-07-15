package com.memoire.miabefinance.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.memoire.miabefinance.domain.Gerant} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GerantDTO implements Serializable {

    private Long id;

    @NotNull
    private String nom;

    @NotNull
    private String prenoms;

    @NotNull
    private String email;

    @NotNull
    private String telephone;

    private UserDTO user;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenoms() {
        return prenoms;
    }

    public void setPrenoms(String prenoms) {
        this.prenoms = prenoms;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GerantDTO)) {
            return false;
        }

        GerantDTO gerantDTO = (GerantDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, gerantDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GerantDTO{" +
            "id=" + getId() +
            ", nom='" + getNom() + "'" +
            ", prenoms='" + getPrenoms() + "'" +
            ", email='" + getEmail() + "'" +
            ", telephone='" + getTelephone() + "'" +
            ", user=" + getUser() +
            "}";
    }
}

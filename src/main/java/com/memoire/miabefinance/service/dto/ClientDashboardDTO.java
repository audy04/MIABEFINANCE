package com.memoire.miabefinance.service.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A DTO for the Client Dashboard.
 */
public class ClientDashboardDTO implements Serializable {

    private Long clientId;

    private String nom;

    private String prenoms;

    private String email;

    private String telephone;

    private BigDecimal solde;

    private List<TontineDisponibleDTO> tontinesDisponibles = new ArrayList<>();

    private List<TontineDTO> mesTontines = new ArrayList<>();

    private Integer nombreTontinesInscrit;

    private Integer nombreDemandesEnAttente;

    private List<DemandeAdhesionDTO> mesDemandesAdhesion = new ArrayList<>();

    private List<PretDTO> mesPrets = new ArrayList<>();

    private Integer nombrePretsEnAttente;

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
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

    public BigDecimal getSolde() {
        return solde;
    }

    public void setSolde(BigDecimal solde) {
        this.solde = solde;
    }

    public List<TontineDisponibleDTO> getTontinesDisponibles() {
        return tontinesDisponibles;
    }

    public void setTontinesDisponibles(List<TontineDisponibleDTO> tontinesDisponibles) {
        this.tontinesDisponibles = tontinesDisponibles;
    }

    public List<TontineDTO> getMesTontines() {
        return mesTontines;
    }

    public void setMesTontines(List<TontineDTO> mesTontines) {
        this.mesTontines = mesTontines;
    }

    public Integer getNombreTontinesInscrit() {
        return nombreTontinesInscrit;
    }

    public void setNombreTontinesInscrit(Integer nombreTontinesInscrit) {
        this.nombreTontinesInscrit = nombreTontinesInscrit;
    }

    public Integer getNombreDemandesEnAttente() {
        return nombreDemandesEnAttente;
    }

    public void setNombreDemandesEnAttente(Integer nombreDemandesEnAttente) {
        this.nombreDemandesEnAttente = nombreDemandesEnAttente;
    }

    public List<DemandeAdhesionDTO> getMesDemandesAdhesion() {
        return mesDemandesAdhesion;
    }

    public void setMesDemandesAdhesion(List<DemandeAdhesionDTO> mesDemandesAdhesion) {
        this.mesDemandesAdhesion = mesDemandesAdhesion;
    }

    public List<PretDTO> getMesPrets() {
        return mesPrets;
    }

    public void setMesPrets(List<PretDTO> mesPrets) {
        this.mesPrets = mesPrets;
    }

    public Integer getNombrePretsEnAttente() {
        return nombrePretsEnAttente;
    }

    public void setNombrePretsEnAttente(Integer nombrePretsEnAttente) {
        this.nombrePretsEnAttente = nombrePretsEnAttente;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ClientDashboardDTO)) {
            return false;
        }

        ClientDashboardDTO clientDashboardDTO = (ClientDashboardDTO) o;
        if (this.clientId == null) {
            return false;
        }
        return Objects.equals(this.clientId, clientDashboardDTO.clientId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.clientId);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ClientDashboardDTO{" +
            "clientId=" + getClientId() +
            ", nom='" + getNom() + "'" +
            ", prenoms='" + getPrenoms() + "'" +
            ", email='" + getEmail() + "'" +
            ", telephone='" + getTelephone() + "'" +
            ", solde=" + getSolde() +
            ", nombreTontinesInscrit=" + getNombreTontinesInscrit() +
            ", nombreDemandesEnAttente=" + getNombreDemandesEnAttente() +
            ", tontinesDisponibles=" + getTontinesDisponibles().size() +
            "}";
    }
}

package com.memoire.miabefinance.service.dto;

import com.memoire.miabefinance.domain.enumeration.StatutPaiement;
import java.io.Serializable;

/**
 * DTO pour un participant d'une tontine avec son statut de paiement.
 */
public class ParticipantTontineDTO implements Serializable {

    private Long clientId;
    private String nom;
    private String prenoms;
    private String numeroCompte;
    private StatutPaiement statutPaiementCourant;
    private Integer nombrePaiementsEnRetard;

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

    public String getNumeroCompte() {
        return numeroCompte;
    }

    public void setNumeroCompte(String numeroCompte) {
        this.numeroCompte = numeroCompte;
    }

    public StatutPaiement getStatutPaiementCourant() {
        return statutPaiementCourant;
    }

    public void setStatutPaiementCourant(StatutPaiement statutPaiementCourant) {
        this.statutPaiementCourant = statutPaiementCourant;
    }

    public Integer getNombrePaiementsEnRetard() {
        return nombrePaiementsEnRetard;
    }

    public void setNombrePaiementsEnRetard(Integer nombrePaiementsEnRetard) {
        this.nombrePaiementsEnRetard = nombrePaiementsEnRetard;
    }
}

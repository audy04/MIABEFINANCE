package com.memoire.miabefinance.service.dto;

import com.memoire.miabefinance.domain.enumeration.StatutPret;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.memoire.miabefinance.domain.Pret} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PretDTO implements Serializable {

    private Long id;

    @NotNull
    private BigDecimal montant;

    @NotNull
    private LocalDate datedemande;

    @NotNull
    private LocalDate dateApproval;

    @NotNull
    private BigDecimal tauxInteret;

    @NotNull
    @Min(value = 1)
    private Integer duree;

    @NotNull
    private String raison;

    @NotNull
    private String garanties;

    @NotNull
    private StatutPret statut;

    @NotNull
    @Pattern(regexp = "^PRET-\\d{3,}$")
    private String reference;

    private String justification;

    // Documents d'identité
    private String pieceIdentite;

    private String photoIdentite;

    // Plan de remboursement
    private String planRemboursement;

    // Informations professionnelles
    private String profession;

    private String employeur;

    private String documentProfessionnel;

    private BigDecimal revenusMensuels;

    private String documentsRevenus;

    private String autresRevenus;

    // Garanties et garants
    private String nomGarant1;

    private String photoGarant1;

    private String cniGarant1;

    private String telephoneGarant1;

    private String emailGarant1;

    private String nomGarant2;

    private String photoGarant2;

    private String cniGarant2;

    private String telephoneGarant2;

    private String emailGarant2;

    private String engagementGarants;

    private String collateral;

    @NotNull
    private ClientDTO client;

    @NotNull
    private AgentDTO agent;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public LocalDate getDatedemande() {
        return datedemande;
    }

    public void setDatedemande(LocalDate datedemande) {
        this.datedemande = datedemande;
    }

    public LocalDate getDateApproval() {
        return dateApproval;
    }

    public void setDateApproval(LocalDate dateApproval) {
        this.dateApproval = dateApproval;
    }

    public BigDecimal getTauxInteret() {
        return tauxInteret;
    }

    public void setTauxInteret(BigDecimal tauxInteret) {
        this.tauxInteret = tauxInteret;
    }

    public Integer getDuree() {
        return duree;
    }

    public void setDuree(Integer duree) {
        this.duree = duree;
    }

    public String getRaison() {
        return raison;
    }

    public void setRaison(String raison) {
        this.raison = raison;
    }

    public String getGaranties() {
        return garanties;
    }

    public void setGaranties(String garanties) {
        this.garanties = garanties;
    }

    public StatutPret getStatut() {
        return statut;
    }

    public void setStatut(StatutPret statut) {
        this.statut = statut;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public ClientDTO getClient() {
        return client;
    }

    public void setClient(ClientDTO client) {
        this.client = client;
    }

    public AgentDTO getAgent() {
        return agent;
    }

    public void setAgent(AgentDTO agent) {
        this.agent = agent;
    }

    public String getJustification() {
        return justification;
    }

    public void setJustification(String justification) {
        this.justification = justification;
    }

    public String getPieceIdentite() {
        return pieceIdentite;
    }

    public void setPieceIdentite(String pieceIdentite) {
        this.pieceIdentite = pieceIdentite;
    }

    public String getPhotoIdentite() {
        return photoIdentite;
    }

    public void setPhotoIdentite(String photoIdentite) {
        this.photoIdentite = photoIdentite;
    }

    public String getPlanRemboursement() {
        return planRemboursement;
    }

    public void setPlanRemboursement(String planRemboursement) {
        this.planRemboursement = planRemboursement;
    }

    public String getProfession() {
        return profession;
    }

    public void setProfession(String profession) {
        this.profession = profession;
    }

    public String getEmployeur() {
        return employeur;
    }

    public void setEmployeur(String employeur) {
        this.employeur = employeur;
    }

    public String getDocumentProfessionnel() {
        return documentProfessionnel;
    }

    public void setDocumentProfessionnel(String documentProfessionnel) {
        this.documentProfessionnel = documentProfessionnel;
    }

    public BigDecimal getRevenusMensuels() {
        return revenusMensuels;
    }

    public void setRevenusMensuels(BigDecimal revenusMensuels) {
        this.revenusMensuels = revenusMensuels;
    }

    public String getDocumentsRevenus() {
        return documentsRevenus;
    }

    public void setDocumentsRevenus(String documentsRevenus) {
        this.documentsRevenus = documentsRevenus;
    }

    public String getAutresRevenus() {
        return autresRevenus;
    }

    public void setAutresRevenus(String autresRevenus) {
        this.autresRevenus = autresRevenus;
    }

    public String getNomGarant1() {
        return nomGarant1;
    }

    public void setNomGarant1(String nomGarant1) {
        this.nomGarant1 = nomGarant1;
    }

    public String getPhotoGarant1() {
        return photoGarant1;
    }

    public void setPhotoGarant1(String photoGarant1) {
        this.photoGarant1 = photoGarant1;
    }

    public String getNomGarant2() {
        return nomGarant2;
    }

    public void setNomGarant2(String nomGarant2) {
        this.nomGarant2 = nomGarant2;
    }

    public String getPhotoGarant2() {
        return photoGarant2;
    }

    public void setPhotoGarant2(String photoGarant2) {
        this.photoGarant2 = photoGarant2;
    }

    public String getCniGarant1() {
        return cniGarant1;
    }

    public void setCniGarant1(String cniGarant1) {
        this.cniGarant1 = cniGarant1;
    }

    public String getTelephoneGarant1() {
        return telephoneGarant1;
    }

    public void setTelephoneGarant1(String telephoneGarant1) {
        this.telephoneGarant1 = telephoneGarant1;
    }

    public String getEmailGarant1() {
        return emailGarant1;
    }

    public void setEmailGarant1(String emailGarant1) {
        this.emailGarant1 = emailGarant1;
    }

    public String getCniGarant2() {
        return cniGarant2;
    }

    public void setCniGarant2(String cniGarant2) {
        this.cniGarant2 = cniGarant2;
    }

    public String getTelephoneGarant2() {
        return telephoneGarant2;
    }

    public void setTelephoneGarant2(String telephoneGarant2) {
        this.telephoneGarant2 = telephoneGarant2;
    }

    public String getEmailGarant2() {
        return emailGarant2;
    }

    public void setEmailGarant2(String emailGarant2) {
        this.emailGarant2 = emailGarant2;
    }

    public String getEngagementGarants() {
        return engagementGarants;
    }

    public void setEngagementGarants(String engagementGarants) {
        this.engagementGarants = engagementGarants;
    }

    public String getCollateral() {
        return collateral;
    }

    public void setCollateral(String collateral) {
        this.collateral = collateral;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PretDTO)) {
            return false;
        }

        PretDTO pretDTO = (PretDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, pretDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PretDTO{" +
            "id=" + getId() +
            ", montant=" + getMontant() +
            ", datedemande='" + getDatedemande() + "'" +
            ", dateApproval='" + getDateApproval() + "'" +
            ", tauxInteret=" + getTauxInteret() +
            ", duree=" + getDuree() +
            ", raison='" + getRaison() + "'" +
            ", garanties='" + getGaranties() + "'" +
            ", statut='" + getStatut() + "'" +
            ", reference='" + getReference() + "'" +
            ", justification='" + getJustification() + "'" +
            ", pieceIdentite='" + getPieceIdentite() + "'" +
            ", photoIdentite='" + getPhotoIdentite() + "'" +
            ", planRemboursement='" + getPlanRemboursement() + "'" +
            ", profession='" + getProfession() + "'" +
            ", employeur='" + getEmployeur() + "'" +
            ", documentProfessionnel='" + getDocumentProfessionnel() + "'" +
            ", revenusMensuels=" + getRevenusMensuels() +
            ", documentsRevenus='" + getDocumentsRevenus() + "'" +
            ", autresRevenus='" + getAutresRevenus() + "'" +
            ", nomGarant1='" + getNomGarant1() + "'" +
            ", photoGarant1='" + getPhotoGarant1() + "'" +
            ", cniGarant1='" + getCniGarant1() + "'" +
            ", telephoneGarant1='" + getTelephoneGarant1() + "'" +
            ", emailGarant1='" + getEmailGarant1() + "'" +
            ", nomGarant2='" + getNomGarant2() + "'" +
            ", photoGarant2='" + getPhotoGarant2() + "'" +
            ", cniGarant2='" + getCniGarant2() + "'" +
            ", telephoneGarant2='" + getTelephoneGarant2() + "'" +
            ", emailGarant2='" + getEmailGarant2() + "'" +
            ", engagementGarants='" + getEngagementGarants() + "'" +
            ", collateral='" + getCollateral() + "'" +
            ", client=" + getClient() +
            ", agent=" + getAgent() +
            "}";
    }
}

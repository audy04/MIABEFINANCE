package com.memoire.miabefinance.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.memoire.miabefinance.domain.enumeration.StatutPret;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Pret.
 */
@Entity
@Table(name = "pret")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "pret")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Pret implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "montant", precision = 21, scale = 2, nullable = false)
    private BigDecimal montant;

    @NotNull
    @Column(name = "datedemande", nullable = false)
    private LocalDate datedemande;

    @NotNull
    @Column(name = "date_approval", nullable = false)
    private LocalDate dateApproval;

    @NotNull
    @Column(name = "taux_interet", precision = 21, scale = 2, nullable = false)
    private BigDecimal tauxInteret;

    @NotNull
    @Min(value = 1)
    @Column(name = "duree", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer duree;

    @NotNull
    @Column(name = "raison", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String raison;

    @NotNull
    @Column(name = "garanties", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String garanties;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private StatutPret statut;

    @NotNull
    @Pattern(regexp = "^PRET-\\d{3,}$")
    @Column(name = "reference", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String reference;

    @Column(name = "justification", columnDefinition = "TEXT")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String justification;

    // Documents d'identité (stockés en base64, nécessitent LONGTEXT)
    @Column(name = "piece_identite", columnDefinition = "LONGTEXT")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String pieceIdentite;

    @Column(name = "photo_identite", columnDefinition = "LONGTEXT")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String photoIdentite;

    // Plan de remboursement
    @Column(name = "plan_remboursement", columnDefinition = "TEXT")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String planRemboursement;

    // Informations professionnelles
    @Column(name = "profession")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String profession;

    @Column(name = "employeur")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String employeur;

    @Column(name = "document_professionnel", columnDefinition = "LONGTEXT")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String documentProfessionnel;

    @Column(name = "revenus_mensuels", precision = 21, scale = 2)
    private BigDecimal revenusMensuels;

    @Column(name = "documents_revenus", columnDefinition = "LONGTEXT")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String documentsRevenus;

    @Column(name = "autres_revenus", columnDefinition = "TEXT")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String autresRevenus;

    // Garanties et garants
    @Column(name = "nom_garant1")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String nomGarant1;

    @Column(name = "photo_garant1", columnDefinition = "LONGTEXT")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String photoGarant1;

    @Column(name = "nom_garant2")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String nomGarant2;

    @Column(name = "photo_garant2", columnDefinition = "LONGTEXT")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String photoGarant2;

    @Column(name = "cni_garant1", columnDefinition = "LONGTEXT")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String cniGarant1;

    @Column(name = "telephone_garant1")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String telephoneGarant1;

    @Column(name = "email_garant1")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String emailGarant1;

    @Column(name = "cni_garant2", columnDefinition = "LONGTEXT")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String cniGarant2;

    @Column(name = "telephone_garant2")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String telephoneGarant2;

    @Column(name = "email_garant2")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String emailGarant2;

    @Column(name = "engagement_garants", columnDefinition = "TEXT")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String engagementGarants;

    @Column(name = "collateral", columnDefinition = "TEXT")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String collateral;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "tontines", "prets", "transactions", "agent" }, allowSetters = true)
    private Client client;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "agence", "prets", "clients" }, allowSetters = true)
    private Agent agent;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "pret")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "client", "tontine", "pret" }, allowSetters = true)
    private Set<Transaction> transactions = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Pret id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getMontant() {
        return this.montant;
    }

    public Pret montant(BigDecimal montant) {
        this.setMontant(montant);
        return this;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public LocalDate getDatedemande() {
        return this.datedemande;
    }

    public Pret datedemande(LocalDate datedemande) {
        this.setDatedemande(datedemande);
        return this;
    }

    public void setDatedemande(LocalDate datedemande) {
        this.datedemande = datedemande;
    }

    public LocalDate getDateApproval() {
        return this.dateApproval;
    }

    public Pret dateApproval(LocalDate dateApproval) {
        this.setDateApproval(dateApproval);
        return this;
    }

    public void setDateApproval(LocalDate dateApproval) {
        this.dateApproval = dateApproval;
    }

    public BigDecimal getTauxInteret() {
        return this.tauxInteret;
    }

    public Pret tauxInteret(BigDecimal tauxInteret) {
        this.setTauxInteret(tauxInteret);
        return this;
    }

    public void setTauxInteret(BigDecimal tauxInteret) {
        this.tauxInteret = tauxInteret;
    }

    public Integer getDuree() {
        return this.duree;
    }

    public Pret duree(Integer duree) {
        this.setDuree(duree);
        return this;
    }

    public void setDuree(Integer duree) {
        this.duree = duree;
    }

    public String getRaison() {
        return this.raison;
    }

    public Pret raison(String raison) {
        this.setRaison(raison);
        return this;
    }

    public void setRaison(String raison) {
        this.raison = raison;
    }

    public String getGaranties() {
        return this.garanties;
    }

    public Pret garanties(String garanties) {
        this.setGaranties(garanties);
        return this;
    }

    public void setGaranties(String garanties) {
        this.garanties = garanties;
    }

    public StatutPret getStatut() {
        return this.statut;
    }

    public Pret statut(StatutPret statut) {
        this.setStatut(statut);
        return this;
    }

    public void setStatut(StatutPret statut) {
        this.statut = statut;
    }

    public String getReference() {
        return this.reference;
    }

    public Pret reference(String reference) {
        this.setReference(reference);
        return this;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public Client getClient() {
        return this.client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Pret client(Client client) {
        this.setClient(client);
        return this;
    }

    public Agent getAgent() {
        return this.agent;
    }

    public void setAgent(Agent agent) {
        this.agent = agent;
    }

    public Pret agent(Agent agent) {
        this.setAgent(agent);
        return this;
    }

    public Set<Transaction> getTransactions() {
        return this.transactions;
    }

    public void setTransactions(Set<Transaction> transactions) {
        if (this.transactions != null) {
            this.transactions.forEach(i -> i.setPret(null));
        }
        if (transactions != null) {
            transactions.forEach(i -> i.setPret(this));
        }
        this.transactions = transactions;
    }

    public Pret transactions(Set<Transaction> transactions) {
        this.setTransactions(transactions);
        return this;
    }

    public Pret addTransactions(Transaction transaction) {
        this.transactions.add(transaction);
        transaction.setPret(this);
        return this;
    }

    public Pret removeTransactions(Transaction transaction) {
        this.transactions.remove(transaction);
        transaction.setPret(null);
        return this;
    }

    public String getJustification() {
        return this.justification;
    }

    public Pret justification(String justification) {
        this.setJustification(justification);
        return this;
    }

    public void setJustification(String justification) {
        this.justification = justification;
    }

    public String getPieceIdentite() {
        return this.pieceIdentite;
    }

    public Pret pieceIdentite(String pieceIdentite) {
        this.setPieceIdentite(pieceIdentite);
        return this;
    }

    public void setPieceIdentite(String pieceIdentite) {
        this.pieceIdentite = pieceIdentite;
    }

    public String getPhotoIdentite() {
        return this.photoIdentite;
    }

    public Pret photoIdentite(String photoIdentite) {
        this.setPhotoIdentite(photoIdentite);
        return this;
    }

    public void setPhotoIdentite(String photoIdentite) {
        this.photoIdentite = photoIdentite;
    }

    public String getPlanRemboursement() {
        return this.planRemboursement;
    }

    public Pret planRemboursement(String planRemboursement) {
        this.setPlanRemboursement(planRemboursement);
        return this;
    }

    public void setPlanRemboursement(String planRemboursement) {
        this.planRemboursement = planRemboursement;
    }

    public String getProfession() {
        return this.profession;
    }

    public Pret profession(String profession) {
        this.setProfession(profession);
        return this;
    }

    public void setProfession(String profession) {
        this.profession = profession;
    }

    public String getEmployeur() {
        return this.employeur;
    }

    public Pret employeur(String employeur) {
        this.setEmployeur(employeur);
        return this;
    }

    public void setEmployeur(String employeur) {
        this.employeur = employeur;
    }

    public String getDocumentProfessionnel() {
        return this.documentProfessionnel;
    }

    public Pret documentProfessionnel(String documentProfessionnel) {
        this.setDocumentProfessionnel(documentProfessionnel);
        return this;
    }

    public void setDocumentProfessionnel(String documentProfessionnel) {
        this.documentProfessionnel = documentProfessionnel;
    }

    public BigDecimal getRevenusMensuels() {
        return this.revenusMensuels;
    }

    public Pret revenusMensuels(BigDecimal revenusMensuels) {
        this.setRevenusMensuels(revenusMensuels);
        return this;
    }

    public void setRevenusMensuels(BigDecimal revenusMensuels) {
        this.revenusMensuels = revenusMensuels;
    }

    public String getDocumentsRevenus() {
        return this.documentsRevenus;
    }

    public Pret documentsRevenus(String documentsRevenus) {
        this.setDocumentsRevenus(documentsRevenus);
        return this;
    }

    public void setDocumentsRevenus(String documentsRevenus) {
        this.documentsRevenus = documentsRevenus;
    }

    public String getAutresRevenus() {
        return this.autresRevenus;
    }

    public Pret autresRevenus(String autresRevenus) {
        this.setAutresRevenus(autresRevenus);
        return this;
    }

    public void setAutresRevenus(String autresRevenus) {
        this.autresRevenus = autresRevenus;
    }

    public String getNomGarant1() {
        return this.nomGarant1;
    }

    public Pret nomGarant1(String nomGarant1) {
        this.setNomGarant1(nomGarant1);
        return this;
    }

    public void setNomGarant1(String nomGarant1) {
        this.nomGarant1 = nomGarant1;
    }

    public String getPhotoGarant1() {
        return this.photoGarant1;
    }

    public Pret photoGarant1(String photoGarant1) {
        this.setPhotoGarant1(photoGarant1);
        return this;
    }

    public void setPhotoGarant1(String photoGarant1) {
        this.photoGarant1 = photoGarant1;
    }

    public String getNomGarant2() {
        return this.nomGarant2;
    }

    public Pret nomGarant2(String nomGarant2) {
        this.setNomGarant2(nomGarant2);
        return this;
    }

    public void setNomGarant2(String nomGarant2) {
        this.nomGarant2 = nomGarant2;
    }

    public String getPhotoGarant2() {
        return this.photoGarant2;
    }

    public Pret photoGarant2(String photoGarant2) {
        this.setPhotoGarant2(photoGarant2);
        return this;
    }

    public void setPhotoGarant2(String photoGarant2) {
        this.photoGarant2 = photoGarant2;
    }

    public String getCniGarant1() {
        return this.cniGarant1;
    }

    public Pret cniGarant1(String cniGarant1) {
        this.setCniGarant1(cniGarant1);
        return this;
    }

    public void setCniGarant1(String cniGarant1) {
        this.cniGarant1 = cniGarant1;
    }

    public String getTelephoneGarant1() {
        return this.telephoneGarant1;
    }

    public Pret telephoneGarant1(String telephoneGarant1) {
        this.setTelephoneGarant1(telephoneGarant1);
        return this;
    }

    public void setTelephoneGarant1(String telephoneGarant1) {
        this.telephoneGarant1 = telephoneGarant1;
    }

    public String getEmailGarant1() {
        return this.emailGarant1;
    }

    public Pret emailGarant1(String emailGarant1) {
        this.setEmailGarant1(emailGarant1);
        return this;
    }

    public void setEmailGarant1(String emailGarant1) {
        this.emailGarant1 = emailGarant1;
    }

    public String getCniGarant2() {
        return this.cniGarant2;
    }

    public Pret cniGarant2(String cniGarant2) {
        this.setCniGarant2(cniGarant2);
        return this;
    }

    public void setCniGarant2(String cniGarant2) {
        this.cniGarant2 = cniGarant2;
    }

    public String getTelephoneGarant2() {
        return this.telephoneGarant2;
    }

    public Pret telephoneGarant2(String telephoneGarant2) {
        this.setTelephoneGarant2(telephoneGarant2);
        return this;
    }

    public void setTelephoneGarant2(String telephoneGarant2) {
        this.telephoneGarant2 = telephoneGarant2;
    }

    public String getEmailGarant2() {
        return this.emailGarant2;
    }

    public Pret emailGarant2(String emailGarant2) {
        this.setEmailGarant2(emailGarant2);
        return this;
    }

    public void setEmailGarant2(String emailGarant2) {
        this.emailGarant2 = emailGarant2;
    }

    public String getEngagementGarants() {
        return this.engagementGarants;
    }

    public Pret engagementGarants(String engagementGarants) {
        this.setEngagementGarants(engagementGarants);
        return this;
    }

    public void setEngagementGarants(String engagementGarants) {
        this.engagementGarants = engagementGarants;
    }

    public String getCollateral() {
        return this.collateral;
    }

    public Pret collateral(String collateral) {
        this.setCollateral(collateral);
        return this;
    }

    public void setCollateral(String collateral) {
        this.collateral = collateral;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Pret)) {
            return false;
        }
        return getId() != null && getId().equals(((Pret) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Pret{" +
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
            "}";
    }
}

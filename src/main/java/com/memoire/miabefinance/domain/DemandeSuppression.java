package com.memoire.miabefinance.domain;

import com.memoire.miabefinance.domain.enumeration.StatutDemandeSuppression;
import com.memoire.miabefinance.domain.enumeration.TypeEntiteSuppression;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity
@Table(name = "demande_suppression")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class DemandeSuppression implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type_entite", nullable = false)
    private TypeEntiteSuppression typeEntite;

    @NotNull
    @Column(name = "entite_id", nullable = false)
    private Long entiteId;

    @Column(name = "nom_entite")
    private String nomEntite;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutDemandeSuppression statut;

    @NotNull
    @Column(name = "date_demande", nullable = false)
    private LocalDate dateDemande;

    @Column(name = "date_traitement")
    private LocalDate dateTraitement;

    @Column(name = "motif_demande")
    private String motifDemande;

    @Column(name = "motif_refus")
    private String motifRefus;

    @ManyToOne
    @JoinColumn(name = "agent_demandeur_id")
    private Agent agentDemandeur;

    @ManyToOne
    @JoinColumn(name = "gerant_id")
    private User gerant;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TypeEntiteSuppression getTypeEntite() {
        return typeEntite;
    }

    public void setTypeEntite(TypeEntiteSuppression typeEntite) {
        this.typeEntite = typeEntite;
    }

    public Long getEntiteId() {
        return entiteId;
    }

    public void setEntiteId(Long entiteId) {
        this.entiteId = entiteId;
    }

    public String getNomEntite() {
        return nomEntite;
    }

    public void setNomEntite(String nomEntite) {
        this.nomEntite = nomEntite;
    }

    public StatutDemandeSuppression getStatut() {
        return statut;
    }

    public void setStatut(StatutDemandeSuppression statut) {
        this.statut = statut;
    }

    public LocalDate getDateDemande() {
        return dateDemande;
    }

    public void setDateDemande(LocalDate dateDemande) {
        this.dateDemande = dateDemande;
    }

    public LocalDate getDateTraitement() {
        return dateTraitement;
    }

    public void setDateTraitement(LocalDate dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public String getMotifDemande() {
        return motifDemande;
    }

    public void setMotifDemande(String motifDemande) {
        this.motifDemande = motifDemande;
    }

    public String getMotifRefus() {
        return motifRefus;
    }

    public void setMotifRefus(String motifRefus) {
        this.motifRefus = motifRefus;
    }

    public Agent getAgentDemandeur() {
        return agentDemandeur;
    }

    public void setAgentDemandeur(Agent agentDemandeur) {
        this.agentDemandeur = agentDemandeur;
    }

    public User getGerant() {
        return gerant;
    }

    public void setGerant(User gerant) {
        this.gerant = gerant;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DemandeSuppression)) return false;
        return id != null && id.equals(((DemandeSuppression) o).id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return (
            "DemandeSuppression{" +
            "id=" +
            getId() +
            ", typeEntite='" +
            getTypeEntite() +
            "'" +
            ", entiteId=" +
            getEntiteId() +
            ", statut='" +
            getStatut() +
            "'" +
            ", dateDemande='" +
            getDateDemande() +
            "'" +
            "}"
        );
    }
}

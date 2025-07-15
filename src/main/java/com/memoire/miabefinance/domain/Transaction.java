package com.memoire.miabefinance.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.memoire.miabefinance.domain.enumeration.ModePaiement;
import com.memoire.miabefinance.domain.enumeration.StatutTransaction;
import com.memoire.miabefinance.domain.enumeration.TransactionType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Transaction.
 */
@Entity
@Table(name = "transaction")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "transaction")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Transaction implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "montant", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String montant;

    @NotNull
    @Column(name = "date_transaction", nullable = false, unique = true)
    private LocalDate dateTransaction;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type_transaction", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private TransactionType typeTransaction;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private StatutTransaction statut;

    @NotNull
    @Column(name = "frais", precision = 21, scale = 2, nullable = false)
    private BigDecimal frais;

    @NotNull
    @Column(name = "reference", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String reference;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "mode_paiement", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private ModePaiement modePaiement;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "tontines", "prets", "transactions", "agent" }, allowSetters = true)
    private Client client;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "agence", "clients", "transactions" }, allowSetters = true)
    private Tontine tontine;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "client", "agent", "transactions" }, allowSetters = true)
    private Pret pret;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Transaction id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMontant() {
        return this.montant;
    }

    public Transaction montant(String montant) {
        this.setMontant(montant);
        return this;
    }

    public void setMontant(String montant) {
        this.montant = montant;
    }

    public LocalDate getDateTransaction() {
        return this.dateTransaction;
    }

    public Transaction dateTransaction(LocalDate dateTransaction) {
        this.setDateTransaction(dateTransaction);
        return this;
    }

    public void setDateTransaction(LocalDate dateTransaction) {
        this.dateTransaction = dateTransaction;
    }

    public TransactionType getTypeTransaction() {
        return this.typeTransaction;
    }

    public Transaction typeTransaction(TransactionType typeTransaction) {
        this.setTypeTransaction(typeTransaction);
        return this;
    }

    public void setTypeTransaction(TransactionType typeTransaction) {
        this.typeTransaction = typeTransaction;
    }

    public StatutTransaction getStatut() {
        return this.statut;
    }

    public Transaction statut(StatutTransaction statut) {
        this.setStatut(statut);
        return this;
    }

    public void setStatut(StatutTransaction statut) {
        this.statut = statut;
    }

    public BigDecimal getFrais() {
        return this.frais;
    }

    public Transaction frais(BigDecimal frais) {
        this.setFrais(frais);
        return this;
    }

    public void setFrais(BigDecimal frais) {
        this.frais = frais;
    }

    public String getReference() {
        return this.reference;
    }

    public Transaction reference(String reference) {
        this.setReference(reference);
        return this;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public ModePaiement getModePaiement() {
        return this.modePaiement;
    }

    public Transaction modePaiement(ModePaiement modePaiement) {
        this.setModePaiement(modePaiement);
        return this;
    }

    public void setModePaiement(ModePaiement modePaiement) {
        this.modePaiement = modePaiement;
    }

    public Client getClient() {
        return this.client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Transaction client(Client client) {
        this.setClient(client);
        return this;
    }

    public Tontine getTontine() {
        return this.tontine;
    }

    public void setTontine(Tontine tontine) {
        this.tontine = tontine;
    }

    public Transaction tontine(Tontine tontine) {
        this.setTontine(tontine);
        return this;
    }

    public Pret getPret() {
        return this.pret;
    }

    public void setPret(Pret pret) {
        this.pret = pret;
    }

    public Transaction pret(Pret pret) {
        this.setPret(pret);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Transaction)) {
            return false;
        }
        return getId() != null && getId().equals(((Transaction) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Transaction{" +
            "id=" + getId() +
            ", montant='" + getMontant() + "'" +
            ", dateTransaction='" + getDateTransaction() + "'" +
            ", typeTransaction='" + getTypeTransaction() + "'" +
            ", statut='" + getStatut() + "'" +
            ", frais=" + getFrais() +
            ", reference='" + getReference() + "'" +
            ", modePaiement='" + getModePaiement() + "'" +
            "}";
    }
}

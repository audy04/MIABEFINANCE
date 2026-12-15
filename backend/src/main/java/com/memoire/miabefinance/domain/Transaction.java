package com.memoire.miabefinance.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.memoire.miabefinance.domain.enumeration.ModePaiement;
import com.memoire.miabefinance.domain.enumeration.TransactionType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;

/**
 * A Transaction.
 */
@Entity
@Table(name = "transaction")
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
    private String montant;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type_transaction", nullable = false)
    private TransactionType typeTransaction;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "mode_paiement", nullable = false)
    private ModePaiement modePaiement;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "tontines", "prets", "transactions", "agent" }, allowSetters = true)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "agence", "clients", "transactions" }, allowSetters = true)
    private Tontine tontine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "client", "agent", "transactions" }, allowSetters = true)
    private Pret pret;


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
            ", typeTransaction='" + getTypeTransaction() + "'" +
            ", modePaiement='" + getModePaiement() + "'" +
            "}";
    }
}

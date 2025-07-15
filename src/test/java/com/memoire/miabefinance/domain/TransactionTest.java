package com.memoire.miabefinance.domain;

import static com.memoire.miabefinance.domain.ClientTestSamples.*;
import static com.memoire.miabefinance.domain.PretTestSamples.*;
import static com.memoire.miabefinance.domain.TontineTestSamples.*;
import static com.memoire.miabefinance.domain.TransactionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.memoire.miabefinance.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class TransactionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Transaction.class);
        Transaction transaction1 = getTransactionSample1();
        Transaction transaction2 = new Transaction();
        assertThat(transaction1).isNotEqualTo(transaction2);

        transaction2.setId(transaction1.getId());
        assertThat(transaction1).isEqualTo(transaction2);

        transaction2 = getTransactionSample2();
        assertThat(transaction1).isNotEqualTo(transaction2);
    }

    @Test
    void clientTest() {
        Transaction transaction = getTransactionRandomSampleGenerator();
        Client clientBack = getClientRandomSampleGenerator();

        transaction.setClient(clientBack);
        assertThat(transaction.getClient()).isEqualTo(clientBack);

        transaction.client(null);
        assertThat(transaction.getClient()).isNull();
    }

    @Test
    void tontineTest() {
        Transaction transaction = getTransactionRandomSampleGenerator();
        Tontine tontineBack = getTontineRandomSampleGenerator();

        transaction.setTontine(tontineBack);
        assertThat(transaction.getTontine()).isEqualTo(tontineBack);

        transaction.tontine(null);
        assertThat(transaction.getTontine()).isNull();
    }

    @Test
    void pretTest() {
        Transaction transaction = getTransactionRandomSampleGenerator();
        Pret pretBack = getPretRandomSampleGenerator();

        transaction.setPret(pretBack);
        assertThat(transaction.getPret()).isEqualTo(pretBack);

        transaction.pret(null);
        assertThat(transaction.getPret()).isNull();
    }
}

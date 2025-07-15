package com.memoire.miabefinance.domain;

import static com.memoire.miabefinance.domain.AgenceTestSamples.*;
import static com.memoire.miabefinance.domain.ClientTestSamples.*;
import static com.memoire.miabefinance.domain.TontineTestSamples.*;
import static com.memoire.miabefinance.domain.TransactionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.memoire.miabefinance.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TontineTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Tontine.class);
        Tontine tontine1 = getTontineSample1();
        Tontine tontine2 = new Tontine();
        assertThat(tontine1).isNotEqualTo(tontine2);

        tontine2.setId(tontine1.getId());
        assertThat(tontine1).isEqualTo(tontine2);

        tontine2 = getTontineSample2();
        assertThat(tontine1).isNotEqualTo(tontine2);
    }

    @Test
    void agenceTest() {
        Tontine tontine = getTontineRandomSampleGenerator();
        Agence agenceBack = getAgenceRandomSampleGenerator();

        tontine.setAgence(agenceBack);
        assertThat(tontine.getAgence()).isEqualTo(agenceBack);

        tontine.agence(null);
        assertThat(tontine.getAgence()).isNull();
    }

    @Test
    void clientsTest() {
        Tontine tontine = getTontineRandomSampleGenerator();
        Client clientBack = getClientRandomSampleGenerator();

        tontine.addClients(clientBack);
        assertThat(tontine.getClients()).containsOnly(clientBack);

        tontine.removeClients(clientBack);
        assertThat(tontine.getClients()).doesNotContain(clientBack);

        tontine.clients(new HashSet<>(Set.of(clientBack)));
        assertThat(tontine.getClients()).containsOnly(clientBack);

        tontine.setClients(new HashSet<>());
        assertThat(tontine.getClients()).doesNotContain(clientBack);
    }

    @Test
    void transactionsTest() {
        Tontine tontine = getTontineRandomSampleGenerator();
        Transaction transactionBack = getTransactionRandomSampleGenerator();

        tontine.addTransactions(transactionBack);
        assertThat(tontine.getTransactions()).containsOnly(transactionBack);
        assertThat(transactionBack.getTontine()).isEqualTo(tontine);

        tontine.removeTransactions(transactionBack);
        assertThat(tontine.getTransactions()).doesNotContain(transactionBack);
        assertThat(transactionBack.getTontine()).isNull();

        tontine.transactions(new HashSet<>(Set.of(transactionBack)));
        assertThat(tontine.getTransactions()).containsOnly(transactionBack);
        assertThat(transactionBack.getTontine()).isEqualTo(tontine);

        tontine.setTransactions(new HashSet<>());
        assertThat(tontine.getTransactions()).doesNotContain(transactionBack);
        assertThat(transactionBack.getTontine()).isNull();
    }
}

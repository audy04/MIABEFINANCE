package com.memoire.miabefinance.domain;

import static com.memoire.miabefinance.domain.AgentTestSamples.*;
import static com.memoire.miabefinance.domain.ClientTestSamples.*;
import static com.memoire.miabefinance.domain.PretTestSamples.*;
import static com.memoire.miabefinance.domain.TransactionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.memoire.miabefinance.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PretTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Pret.class);
        Pret pret1 = getPretSample1();
        Pret pret2 = new Pret();
        assertThat(pret1).isNotEqualTo(pret2);

        pret2.setId(pret1.getId());
        assertThat(pret1).isEqualTo(pret2);

        pret2 = getPretSample2();
        assertThat(pret1).isNotEqualTo(pret2);
    }

    @Test
    void clientTest() {
        Pret pret = getPretRandomSampleGenerator();
        Client clientBack = getClientRandomSampleGenerator();

        pret.setClient(clientBack);
        assertThat(pret.getClient()).isEqualTo(clientBack);

        pret.client(null);
        assertThat(pret.getClient()).isNull();
    }

    @Test
    void agentTest() {
        Pret pret = getPretRandomSampleGenerator();
        Agent agentBack = getAgentRandomSampleGenerator();

        pret.setAgent(agentBack);
        assertThat(pret.getAgent()).isEqualTo(agentBack);

        pret.agent(null);
        assertThat(pret.getAgent()).isNull();
    }

    @Test
    void transactionsTest() {
        Pret pret = getPretRandomSampleGenerator();
        Transaction transactionBack = getTransactionRandomSampleGenerator();

        pret.addTransactions(transactionBack);
        assertThat(pret.getTransactions()).containsOnly(transactionBack);
        assertThat(transactionBack.getPret()).isEqualTo(pret);

        pret.removeTransactions(transactionBack);
        assertThat(pret.getTransactions()).doesNotContain(transactionBack);
        assertThat(transactionBack.getPret()).isNull();

        pret.transactions(new HashSet<>(Set.of(transactionBack)));
        assertThat(pret.getTransactions()).containsOnly(transactionBack);
        assertThat(transactionBack.getPret()).isEqualTo(pret);

        pret.setTransactions(new HashSet<>());
        assertThat(pret.getTransactions()).doesNotContain(transactionBack);
        assertThat(transactionBack.getPret()).isNull();
    }
}

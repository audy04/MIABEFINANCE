package com.memoire.miabefinance.domain;

import static com.memoire.miabefinance.domain.AgentTestSamples.*;
import static com.memoire.miabefinance.domain.ClientTestSamples.*;
import static com.memoire.miabefinance.domain.PretTestSamples.*;
import static com.memoire.miabefinance.domain.TontineTestSamples.*;
import static com.memoire.miabefinance.domain.TransactionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.memoire.miabefinance.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ClientTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Client.class);
        Client client1 = getClientSample1();
        Client client2 = new Client();
        assertThat(client1).isNotEqualTo(client2);

        client2.setId(client1.getId());
        assertThat(client1).isEqualTo(client2);

        client2 = getClientSample2();
        assertThat(client1).isNotEqualTo(client2);
    }

    @Test
    void tontinesTest() {
        Client client = getClientRandomSampleGenerator();
        Tontine tontineBack = getTontineRandomSampleGenerator();

        client.addTontines(tontineBack);
        assertThat(client.getTontines()).containsOnly(tontineBack);

        client.removeTontines(tontineBack);
        assertThat(client.getTontines()).doesNotContain(tontineBack);

        client.tontines(new HashSet<>(Set.of(tontineBack)));
        assertThat(client.getTontines()).containsOnly(tontineBack);

        client.setTontines(new HashSet<>());
        assertThat(client.getTontines()).doesNotContain(tontineBack);
    }

    @Test
    void pretsTest() {
        Client client = getClientRandomSampleGenerator();
        Pret pretBack = getPretRandomSampleGenerator();

        client.addPrets(pretBack);
        assertThat(client.getPrets()).containsOnly(pretBack);
        assertThat(pretBack.getClient()).isEqualTo(client);

        client.removePrets(pretBack);
        assertThat(client.getPrets()).doesNotContain(pretBack);
        assertThat(pretBack.getClient()).isNull();

        client.prets(new HashSet<>(Set.of(pretBack)));
        assertThat(client.getPrets()).containsOnly(pretBack);
        assertThat(pretBack.getClient()).isEqualTo(client);

        client.setPrets(new HashSet<>());
        assertThat(client.getPrets()).doesNotContain(pretBack);
        assertThat(pretBack.getClient()).isNull();
    }

    @Test
    void transactionsTest() {
        Client client = getClientRandomSampleGenerator();
        Transaction transactionBack = getTransactionRandomSampleGenerator();

        client.addTransactions(transactionBack);
        assertThat(client.getTransactions()).containsOnly(transactionBack);
        assertThat(transactionBack.getClient()).isEqualTo(client);

        client.removeTransactions(transactionBack);
        assertThat(client.getTransactions()).doesNotContain(transactionBack);
        assertThat(transactionBack.getClient()).isNull();

        client.transactions(new HashSet<>(Set.of(transactionBack)));
        assertThat(client.getTransactions()).containsOnly(transactionBack);
        assertThat(transactionBack.getClient()).isEqualTo(client);

        client.setTransactions(new HashSet<>());
        assertThat(client.getTransactions()).doesNotContain(transactionBack);
        assertThat(transactionBack.getClient()).isNull();
    }

    @Test
    void agentTest() {
        Client client = getClientRandomSampleGenerator();
        Agent agentBack = getAgentRandomSampleGenerator();

        client.setAgent(agentBack);
        assertThat(client.getAgent()).isEqualTo(agentBack);

        client.agent(null);
        assertThat(client.getAgent()).isNull();
    }
}

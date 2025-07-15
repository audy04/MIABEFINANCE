package com.memoire.miabefinance.domain;

import static com.memoire.miabefinance.domain.AgenceTestSamples.*;
import static com.memoire.miabefinance.domain.AgentTestSamples.*;
import static com.memoire.miabefinance.domain.ClientTestSamples.*;
import static com.memoire.miabefinance.domain.PretTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.memoire.miabefinance.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AgentTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Agent.class);
        Agent agent1 = getAgentSample1();
        Agent agent2 = new Agent();
        assertThat(agent1).isNotEqualTo(agent2);

        agent2.setId(agent1.getId());
        assertThat(agent1).isEqualTo(agent2);

        agent2 = getAgentSample2();
        assertThat(agent1).isNotEqualTo(agent2);
    }

    @Test
    void agenceTest() {
        Agent agent = getAgentRandomSampleGenerator();
        Agence agenceBack = getAgenceRandomSampleGenerator();

        agent.setAgence(agenceBack);
        assertThat(agent.getAgence()).isEqualTo(agenceBack);

        agent.agence(null);
        assertThat(agent.getAgence()).isNull();
    }

    @Test
    void pretsTest() {
        Agent agent = getAgentRandomSampleGenerator();
        Pret pretBack = getPretRandomSampleGenerator();

        agent.addPrets(pretBack);
        assertThat(agent.getPrets()).containsOnly(pretBack);
        assertThat(pretBack.getAgent()).isEqualTo(agent);

        agent.removePrets(pretBack);
        assertThat(agent.getPrets()).doesNotContain(pretBack);
        assertThat(pretBack.getAgent()).isNull();

        agent.prets(new HashSet<>(Set.of(pretBack)));
        assertThat(agent.getPrets()).containsOnly(pretBack);
        assertThat(pretBack.getAgent()).isEqualTo(agent);

        agent.setPrets(new HashSet<>());
        assertThat(agent.getPrets()).doesNotContain(pretBack);
        assertThat(pretBack.getAgent()).isNull();
    }

    @Test
    void clientsTest() {
        Agent agent = getAgentRandomSampleGenerator();
        Client clientBack = getClientRandomSampleGenerator();

        agent.addClients(clientBack);
        assertThat(agent.getClients()).containsOnly(clientBack);
        assertThat(clientBack.getAgent()).isEqualTo(agent);

        agent.removeClients(clientBack);
        assertThat(agent.getClients()).doesNotContain(clientBack);
        assertThat(clientBack.getAgent()).isNull();

        agent.clients(new HashSet<>(Set.of(clientBack)));
        assertThat(agent.getClients()).containsOnly(clientBack);
        assertThat(clientBack.getAgent()).isEqualTo(agent);

        agent.setClients(new HashSet<>());
        assertThat(agent.getClients()).doesNotContain(clientBack);
        assertThat(clientBack.getAgent()).isNull();
    }
}

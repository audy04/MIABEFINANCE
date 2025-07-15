package com.memoire.miabefinance.domain;

import static com.memoire.miabefinance.domain.AgenceTestSamples.*;
import static com.memoire.miabefinance.domain.AgentTestSamples.*;
import static com.memoire.miabefinance.domain.GerantTestSamples.*;
import static com.memoire.miabefinance.domain.TontineTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.memoire.miabefinance.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AgenceTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Agence.class);
        Agence agence1 = getAgenceSample1();
        Agence agence2 = new Agence();
        assertThat(agence1).isNotEqualTo(agence2);

        agence2.setId(agence1.getId());
        assertThat(agence1).isEqualTo(agence2);

        agence2 = getAgenceSample2();
        assertThat(agence1).isNotEqualTo(agence2);
    }

    @Test
    void agentsTest() {
        Agence agence = getAgenceRandomSampleGenerator();
        Agent agentBack = getAgentRandomSampleGenerator();

        agence.addAgents(agentBack);
        assertThat(agence.getAgents()).containsOnly(agentBack);
        assertThat(agentBack.getAgence()).isEqualTo(agence);

        agence.removeAgents(agentBack);
        assertThat(agence.getAgents()).doesNotContain(agentBack);
        assertThat(agentBack.getAgence()).isNull();

        agence.agents(new HashSet<>(Set.of(agentBack)));
        assertThat(agence.getAgents()).containsOnly(agentBack);
        assertThat(agentBack.getAgence()).isEqualTo(agence);

        agence.setAgents(new HashSet<>());
        assertThat(agence.getAgents()).doesNotContain(agentBack);
        assertThat(agentBack.getAgence()).isNull();
    }

    @Test
    void gerantTest() {
        Agence agence = getAgenceRandomSampleGenerator();
        Gerant gerantBack = getGerantRandomSampleGenerator();

        agence.setGerant(gerantBack);
        assertThat(agence.getGerant()).isEqualTo(gerantBack);

        agence.gerant(null);
        assertThat(agence.getGerant()).isNull();
    }

    @Test
    void tontinesTest() {
        Agence agence = getAgenceRandomSampleGenerator();
        Tontine tontineBack = getTontineRandomSampleGenerator();

        agence.addTontines(tontineBack);
        assertThat(agence.getTontines()).containsOnly(tontineBack);
        assertThat(tontineBack.getAgence()).isEqualTo(agence);

        agence.removeTontines(tontineBack);
        assertThat(agence.getTontines()).doesNotContain(tontineBack);
        assertThat(tontineBack.getAgence()).isNull();

        agence.tontines(new HashSet<>(Set.of(tontineBack)));
        assertThat(agence.getTontines()).containsOnly(tontineBack);
        assertThat(tontineBack.getAgence()).isEqualTo(agence);

        agence.setTontines(new HashSet<>());
        assertThat(agence.getTontines()).doesNotContain(tontineBack);
        assertThat(tontineBack.getAgence()).isNull();
    }
}

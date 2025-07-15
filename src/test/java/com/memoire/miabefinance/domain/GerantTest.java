package com.memoire.miabefinance.domain;

import static com.memoire.miabefinance.domain.AgenceTestSamples.*;
import static com.memoire.miabefinance.domain.GerantTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.memoire.miabefinance.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GerantTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Gerant.class);
        Gerant gerant1 = getGerantSample1();
        Gerant gerant2 = new Gerant();
        assertThat(gerant1).isNotEqualTo(gerant2);

        gerant2.setId(gerant1.getId());
        assertThat(gerant1).isEqualTo(gerant2);

        gerant2 = getGerantSample2();
        assertThat(gerant1).isNotEqualTo(gerant2);
    }

    @Test
    void agenceTest() {
        Gerant gerant = getGerantRandomSampleGenerator();
        Agence agenceBack = getAgenceRandomSampleGenerator();

        gerant.addAgence(agenceBack);
        assertThat(gerant.getAgences()).containsOnly(agenceBack);
        assertThat(agenceBack.getGerant()).isEqualTo(gerant);

        gerant.removeAgence(agenceBack);
        assertThat(gerant.getAgences()).doesNotContain(agenceBack);
        assertThat(agenceBack.getGerant()).isNull();

        gerant.agences(new HashSet<>(Set.of(agenceBack)));
        assertThat(gerant.getAgences()).containsOnly(agenceBack);
        assertThat(agenceBack.getGerant()).isEqualTo(gerant);

        gerant.setAgences(new HashSet<>());
        assertThat(gerant.getAgences()).doesNotContain(agenceBack);
        assertThat(agenceBack.getGerant()).isNull();
    }
}

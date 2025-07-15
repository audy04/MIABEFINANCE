package com.memoire.miabefinance.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AgenceTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Agence getAgenceSample1() {
        return new Agence().id(1L).nom("nom1").localisation("localisation1").codeAgence("codeAgence1").contact("contact1").ville("ville1");
    }

    public static Agence getAgenceSample2() {
        return new Agence().id(2L).nom("nom2").localisation("localisation2").codeAgence("codeAgence2").contact("contact2").ville("ville2");
    }

    public static Agence getAgenceRandomSampleGenerator() {
        return new Agence()
            .id(longCount.incrementAndGet())
            .nom(UUID.randomUUID().toString())
            .localisation(UUID.randomUUID().toString())
            .codeAgence(UUID.randomUUID().toString())
            .contact(UUID.randomUUID().toString())
            .ville(UUID.randomUUID().toString());
    }
}

package com.memoire.miabefinance.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AgentTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Agent getAgentSample1() {
        return new Agent()
            .id(1L)
            .nom("nom1")
            .prenoms("prenoms1")
            .telephone("telephone1")
            .email("email1")
            .adresse("adresse1")
            .lieuNaissance("lieuNaissance1");
    }

    public static Agent getAgentSample2() {
        return new Agent()
            .id(2L)
            .nom("nom2")
            .prenoms("prenoms2")
            .telephone("telephone2")
            .email("email2")
            .adresse("adresse2")
            .lieuNaissance("lieuNaissance2");
    }

    public static Agent getAgentRandomSampleGenerator() {
        return new Agent()
            .id(longCount.incrementAndGet())
            .nom(UUID.randomUUID().toString())
            .prenoms(UUID.randomUUID().toString())
            .telephone(UUID.randomUUID().toString())
            .email(UUID.randomUUID().toString())
            .adresse(UUID.randomUUID().toString())
            .lieuNaissance(UUID.randomUUID().toString());
    }
}

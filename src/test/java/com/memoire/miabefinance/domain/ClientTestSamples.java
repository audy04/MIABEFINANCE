package com.memoire.miabefinance.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ClientTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Client getClientSample1() {
        return new Client().id(1L).nom("nom1").prenoms("prenoms1").telephone("telephone1").email("email1").adresse("adresse1");
    }

    public static Client getClientSample2() {
        return new Client().id(2L).nom("nom2").prenoms("prenoms2").telephone("telephone2").email("email2").adresse("adresse2");
    }

    public static Client getClientRandomSampleGenerator() {
        return new Client()
            .id(longCount.incrementAndGet())
            .nom(UUID.randomUUID().toString())
            .prenoms(UUID.randomUUID().toString())
            .telephone(UUID.randomUUID().toString())
            .email(UUID.randomUUID().toString())
            .adresse(UUID.randomUUID().toString());
    }
}

package com.memoire.miabefinance.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class PretTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Pret getPretSample1() {
        return new Pret().id(1L).duree(1).raison("raison1").garanties("garanties1").reference("reference1");
    }

    public static Pret getPretSample2() {
        return new Pret().id(2L).duree(2).raison("raison2").garanties("garanties2").reference("reference2");
    }

    public static Pret getPretRandomSampleGenerator() {
        return new Pret()
            .id(longCount.incrementAndGet())
            .duree(intCount.incrementAndGet())
            .raison(UUID.randomUUID().toString())
            .garanties(UUID.randomUUID().toString())
            .reference(UUID.randomUUID().toString());
    }
}

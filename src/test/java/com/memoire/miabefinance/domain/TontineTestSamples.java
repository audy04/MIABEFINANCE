package com.memoire.miabefinance.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class TontineTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Tontine getTontineSample1() {
        return new Tontine().id(1L).codeTontine("codeTontine1").nom("nom1").description("description1");
    }

    public static Tontine getTontineSample2() {
        return new Tontine().id(2L).codeTontine("codeTontine2").nom("nom2").description("description2");
    }

    public static Tontine getTontineRandomSampleGenerator() {
        return new Tontine()
            .id(longCount.incrementAndGet())
            .codeTontine(UUID.randomUUID().toString())
            .nom(UUID.randomUUID().toString())
            .description(UUID.randomUUID().toString());
    }
}

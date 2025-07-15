package com.memoire.miabefinance.service.mapper;

import static com.memoire.miabefinance.domain.TontineAsserts.*;
import static com.memoire.miabefinance.domain.TontineTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TontineMapperTest {

    private TontineMapper tontineMapper;

    @BeforeEach
    void setUp() {
        tontineMapper = new TontineMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getTontineSample1();
        var actual = tontineMapper.toEntity(tontineMapper.toDto(expected));
        assertTontineAllPropertiesEquals(expected, actual);
    }
}

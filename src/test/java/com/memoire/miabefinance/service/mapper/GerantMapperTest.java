package com.memoire.miabefinance.service.mapper;

import static com.memoire.miabefinance.domain.GerantAsserts.*;
import static com.memoire.miabefinance.domain.GerantTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GerantMapperTest {

    private GerantMapper gerantMapper;

    @BeforeEach
    void setUp() {
        gerantMapper = new GerantMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getGerantSample1();
        var actual = gerantMapper.toEntity(gerantMapper.toDto(expected));
        assertGerantAllPropertiesEquals(expected, actual);
    }
}

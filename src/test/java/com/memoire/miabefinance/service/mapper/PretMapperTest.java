package com.memoire.miabefinance.service.mapper;

import static com.memoire.miabefinance.domain.PretAsserts.*;
import static com.memoire.miabefinance.domain.PretTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PretMapperTest {

    private PretMapper pretMapper;

    @BeforeEach
    void setUp() {
        pretMapper = new PretMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getPretSample1();
        var actual = pretMapper.toEntity(pretMapper.toDto(expected));
        assertPretAllPropertiesEquals(expected, actual);
    }
}

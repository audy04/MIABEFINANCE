package com.memoire.miabefinance.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.memoire.miabefinance.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PretDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(PretDTO.class);
        PretDTO pretDTO1 = new PretDTO();
        pretDTO1.setId(1L);
        PretDTO pretDTO2 = new PretDTO();
        assertThat(pretDTO1).isNotEqualTo(pretDTO2);
        pretDTO2.setId(pretDTO1.getId());
        assertThat(pretDTO1).isEqualTo(pretDTO2);
        pretDTO2.setId(2L);
        assertThat(pretDTO1).isNotEqualTo(pretDTO2);
        pretDTO1.setId(null);
        assertThat(pretDTO1).isNotEqualTo(pretDTO2);
    }
}

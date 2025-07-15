package com.memoire.miabefinance.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class AgenceCriteriaTest {

    @Test
    void newAgenceCriteriaHasAllFiltersNullTest() {
        var agenceCriteria = new AgenceCriteria();
        assertThat(agenceCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void agenceCriteriaFluentMethodsCreatesFiltersTest() {
        var agenceCriteria = new AgenceCriteria();

        setAllFilters(agenceCriteria);

        assertThat(agenceCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void agenceCriteriaCopyCreatesNullFilterTest() {
        var agenceCriteria = new AgenceCriteria();
        var copy = agenceCriteria.copy();

        assertThat(agenceCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(agenceCriteria)
        );
    }

    @Test
    void agenceCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var agenceCriteria = new AgenceCriteria();
        setAllFilters(agenceCriteria);

        var copy = agenceCriteria.copy();

        assertThat(agenceCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(agenceCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var agenceCriteria = new AgenceCriteria();

        assertThat(agenceCriteria).hasToString("AgenceCriteria{}");
    }

    private static void setAllFilters(AgenceCriteria agenceCriteria) {
        agenceCriteria.id();
        agenceCriteria.nom();
        agenceCriteria.localisation();
        agenceCriteria.codeAgence();
        agenceCriteria.contact();
        agenceCriteria.ville();
        agenceCriteria.agentsId();
        agenceCriteria.gerantId();
        agenceCriteria.tontinesId();
        agenceCriteria.distinct();
    }

    private static Condition<AgenceCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getNom()) &&
                condition.apply(criteria.getLocalisation()) &&
                condition.apply(criteria.getCodeAgence()) &&
                condition.apply(criteria.getContact()) &&
                condition.apply(criteria.getVille()) &&
                condition.apply(criteria.getAgentsId()) &&
                condition.apply(criteria.getGerantId()) &&
                condition.apply(criteria.getTontinesId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<AgenceCriteria> copyFiltersAre(AgenceCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getNom(), copy.getNom()) &&
                condition.apply(criteria.getLocalisation(), copy.getLocalisation()) &&
                condition.apply(criteria.getCodeAgence(), copy.getCodeAgence()) &&
                condition.apply(criteria.getContact(), copy.getContact()) &&
                condition.apply(criteria.getVille(), copy.getVille()) &&
                condition.apply(criteria.getAgentsId(), copy.getAgentsId()) &&
                condition.apply(criteria.getGerantId(), copy.getGerantId()) &&
                condition.apply(criteria.getTontinesId(), copy.getTontinesId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}

package com.memoire.miabefinance.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class GerantCriteriaTest {

    @Test
    void newGerantCriteriaHasAllFiltersNullTest() {
        var gerantCriteria = new GerantCriteria();
        assertThat(gerantCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void gerantCriteriaFluentMethodsCreatesFiltersTest() {
        var gerantCriteria = new GerantCriteria();

        setAllFilters(gerantCriteria);

        assertThat(gerantCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void gerantCriteriaCopyCreatesNullFilterTest() {
        var gerantCriteria = new GerantCriteria();
        var copy = gerantCriteria.copy();

        assertThat(gerantCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(gerantCriteria)
        );
    }

    @Test
    void gerantCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var gerantCriteria = new GerantCriteria();
        setAllFilters(gerantCriteria);

        var copy = gerantCriteria.copy();

        assertThat(gerantCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(gerantCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var gerantCriteria = new GerantCriteria();

        assertThat(gerantCriteria).hasToString("GerantCriteria{}");
    }

    private static void setAllFilters(GerantCriteria gerantCriteria) {
        gerantCriteria.id();
        gerantCriteria.nom();
        gerantCriteria.prenoms();
        gerantCriteria.email();
        gerantCriteria.telephone();
        gerantCriteria.userId();
        gerantCriteria.agenceId();
        gerantCriteria.distinct();
    }

    private static Condition<GerantCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getNom()) &&
                condition.apply(criteria.getPrenoms()) &&
                condition.apply(criteria.getEmail()) &&
                condition.apply(criteria.getTelephone()) &&
                condition.apply(criteria.getUserId()) &&
                condition.apply(criteria.getAgenceId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<GerantCriteria> copyFiltersAre(GerantCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getNom(), copy.getNom()) &&
                condition.apply(criteria.getPrenoms(), copy.getPrenoms()) &&
                condition.apply(criteria.getEmail(), copy.getEmail()) &&
                condition.apply(criteria.getTelephone(), copy.getTelephone()) &&
                condition.apply(criteria.getUserId(), copy.getUserId()) &&
                condition.apply(criteria.getAgenceId(), copy.getAgenceId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}

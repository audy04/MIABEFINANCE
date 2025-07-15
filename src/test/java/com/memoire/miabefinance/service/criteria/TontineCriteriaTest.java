package com.memoire.miabefinance.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class TontineCriteriaTest {

    @Test
    void newTontineCriteriaHasAllFiltersNullTest() {
        var tontineCriteria = new TontineCriteria();
        assertThat(tontineCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void tontineCriteriaFluentMethodsCreatesFiltersTest() {
        var tontineCriteria = new TontineCriteria();

        setAllFilters(tontineCriteria);

        assertThat(tontineCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void tontineCriteriaCopyCreatesNullFilterTest() {
        var tontineCriteria = new TontineCriteria();
        var copy = tontineCriteria.copy();

        assertThat(tontineCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(tontineCriteria)
        );
    }

    @Test
    void tontineCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var tontineCriteria = new TontineCriteria();
        setAllFilters(tontineCriteria);

        var copy = tontineCriteria.copy();

        assertThat(tontineCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(tontineCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var tontineCriteria = new TontineCriteria();

        assertThat(tontineCriteria).hasToString("TontineCriteria{}");
    }

    private static void setAllFilters(TontineCriteria tontineCriteria) {
        tontineCriteria.id();
        tontineCriteria.codeTontine();
        tontineCriteria.nom();
        tontineCriteria.description();
        tontineCriteria.montantCotisation();
        tontineCriteria.frequence();
        tontineCriteria.dateDebut();
        tontineCriteria.dateFin();
        tontineCriteria.statut();
        tontineCriteria.agenceId();
        tontineCriteria.clientsId();
        tontineCriteria.transactionsId();
        tontineCriteria.distinct();
    }

    private static Condition<TontineCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getCodeTontine()) &&
                condition.apply(criteria.getNom()) &&
                condition.apply(criteria.getDescription()) &&
                condition.apply(criteria.getMontantCotisation()) &&
                condition.apply(criteria.getFrequence()) &&
                condition.apply(criteria.getDateDebut()) &&
                condition.apply(criteria.getDateFin()) &&
                condition.apply(criteria.getStatut()) &&
                condition.apply(criteria.getAgenceId()) &&
                condition.apply(criteria.getClientsId()) &&
                condition.apply(criteria.getTransactionsId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<TontineCriteria> copyFiltersAre(TontineCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getCodeTontine(), copy.getCodeTontine()) &&
                condition.apply(criteria.getNom(), copy.getNom()) &&
                condition.apply(criteria.getDescription(), copy.getDescription()) &&
                condition.apply(criteria.getMontantCotisation(), copy.getMontantCotisation()) &&
                condition.apply(criteria.getFrequence(), copy.getFrequence()) &&
                condition.apply(criteria.getDateDebut(), copy.getDateDebut()) &&
                condition.apply(criteria.getDateFin(), copy.getDateFin()) &&
                condition.apply(criteria.getStatut(), copy.getStatut()) &&
                condition.apply(criteria.getAgenceId(), copy.getAgenceId()) &&
                condition.apply(criteria.getClientsId(), copy.getClientsId()) &&
                condition.apply(criteria.getTransactionsId(), copy.getTransactionsId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}

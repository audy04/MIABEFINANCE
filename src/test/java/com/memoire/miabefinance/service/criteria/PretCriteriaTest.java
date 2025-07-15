package com.memoire.miabefinance.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class PretCriteriaTest {

    @Test
    void newPretCriteriaHasAllFiltersNullTest() {
        var pretCriteria = new PretCriteria();
        assertThat(pretCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void pretCriteriaFluentMethodsCreatesFiltersTest() {
        var pretCriteria = new PretCriteria();

        setAllFilters(pretCriteria);

        assertThat(pretCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void pretCriteriaCopyCreatesNullFilterTest() {
        var pretCriteria = new PretCriteria();
        var copy = pretCriteria.copy();

        assertThat(pretCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(pretCriteria)
        );
    }

    @Test
    void pretCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var pretCriteria = new PretCriteria();
        setAllFilters(pretCriteria);

        var copy = pretCriteria.copy();

        assertThat(pretCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(pretCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var pretCriteria = new PretCriteria();

        assertThat(pretCriteria).hasToString("PretCriteria{}");
    }

    private static void setAllFilters(PretCriteria pretCriteria) {
        pretCriteria.id();
        pretCriteria.montant();
        pretCriteria.datedemande();
        pretCriteria.dateApproval();
        pretCriteria.tauxInteret();
        pretCriteria.duree();
        pretCriteria.raison();
        pretCriteria.garanties();
        pretCriteria.statut();
        pretCriteria.reference();
        pretCriteria.clientId();
        pretCriteria.agentId();
        pretCriteria.transactionsId();
        pretCriteria.distinct();
    }

    private static Condition<PretCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getMontant()) &&
                condition.apply(criteria.getDatedemande()) &&
                condition.apply(criteria.getDateApproval()) &&
                condition.apply(criteria.getTauxInteret()) &&
                condition.apply(criteria.getDuree()) &&
                condition.apply(criteria.getRaison()) &&
                condition.apply(criteria.getGaranties()) &&
                condition.apply(criteria.getStatut()) &&
                condition.apply(criteria.getReference()) &&
                condition.apply(criteria.getClientId()) &&
                condition.apply(criteria.getAgentId()) &&
                condition.apply(criteria.getTransactionsId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<PretCriteria> copyFiltersAre(PretCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getMontant(), copy.getMontant()) &&
                condition.apply(criteria.getDatedemande(), copy.getDatedemande()) &&
                condition.apply(criteria.getDateApproval(), copy.getDateApproval()) &&
                condition.apply(criteria.getTauxInteret(), copy.getTauxInteret()) &&
                condition.apply(criteria.getDuree(), copy.getDuree()) &&
                condition.apply(criteria.getRaison(), copy.getRaison()) &&
                condition.apply(criteria.getGaranties(), copy.getGaranties()) &&
                condition.apply(criteria.getStatut(), copy.getStatut()) &&
                condition.apply(criteria.getReference(), copy.getReference()) &&
                condition.apply(criteria.getClientId(), copy.getClientId()) &&
                condition.apply(criteria.getAgentId(), copy.getAgentId()) &&
                condition.apply(criteria.getTransactionsId(), copy.getTransactionsId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}

/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ConceptSetFilterComponentAccessorR4B_getOp_Test {

    /**
     * Shared, stateless collaborator required by the accessor's constructor.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR element (test double).
     */
    private ConceptSetFilterComponent filter;

    /**
     * The object under test.
     */
    private ConceptSetFilterComponentAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The cache is stateless for this method under test, therefore one single
        // instance can be reused for all test cases of this class.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a wrapped concept set filter component plus the accessor under test
        filter = mock(ConceptSetFilterComponent.class);
        accessor = new ConceptSetFilterComponentAccessorR4B(cache, filter);
    }

    @AfterEach
    void teardownAfterEach() {
        // release the references so that no test double leaks into another test
        accessor = null;
        filter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Every {@code FilterOperator} known to the FHIR model must be mapped onto the
     * corresponding accessor {@code FilterOperator}, whereas {@code NULL} (and a
     * missing {@code op}) must result in an empty {@code Optional}.
     */
    @ParameterizedTest
    @CsvSource(value = { "EQUAL          , EQUAL          ", "ISA            , ISA            ", "DESCENDENTOF   , DESCENDENTOF   ", "ISNOTA         , ISNOTA         ", "REGEX          , REGEX          ", "IN             , IN             ", "NOTIN          , NOTIN          ", "GENERALIZES    , GENERALIZES    ", "EXISTS         , EXISTS         ", "NULL           , (empty)        ", "(null)         , (empty)        " }, nullValues = { "(null)", "(empty)" })
    void test_GetOp(org.hl7.fhir.r4b.model.Enumerations.FilterOperator modelOperator, de.fhlintstone.accessors.model.FilterOperator mappedOperator) {
        // GIVEN
        if (modelOperator == null) {
            when(filter.hasOp()).thenReturn(false);
        } else {
            when(filter.hasOp()).thenReturn(true);
            when(filter.getOp()).thenReturn(modelOperator);
        }
        // WHEN
        final Optional<de.fhlintstone.accessors.model.FilterOperator> actual = accessor.getOp();
        // THEN
        if (mappedOperator == null) {
            assertThat(actual).isEmpty();
        } else {
            assertThat(actual).contains(mappedOperator);
        }
    }

    /**
     * Explicit check for the "no op present" branch.
     */
    @Test
    void test_GetOp_WithoutOp() {
        // GIVEN
        when(filter.hasOp()).thenReturn(false);
        // WHEN
        final Optional<de.fhlintstone.accessors.model.FilterOperator> actual = accessor.getOp();
        // THEN
        assertThat(actual).isEmpty();
    }

    /**
     * The result must be stable, i.e. repeated invocations deliver the same value.
     */
    @Test
    void test_GetOp_IsIdempotent() {
        // GIVEN
        when(filter.hasOp()).thenReturn(true);
        when(filter.getOp()).thenReturn(org.hl7.fhir.r4b.model.Enumerations.FilterOperator.REGEX);
        // WHEN
        final Optional<de.fhlintstone.accessors.model.FilterOperator> first = accessor.getOp();
        final Optional<de.fhlintstone.accessors.model.FilterOperator> second = accessor.getOp();
        // THEN
        assertThat(first).contains(de.fhlintstone.accessors.model.FilterOperator.REGEX);
        assertThat(second).isEqualTo(first);
    }

    /**
     * CASE 1: A freshly created component whose mandatory {@code op} element was never
     * assigned ({@code hasOp() == false}). The accessor must short-circuit into the
     * {@code else} branch and return an empty {@code Optional} instead of throwing a
     * {@link NullPointerException}.
     */
    @Test
    void testGetOpReturnsEmptyWhenOpIsNotSet() {
        // GIVEN: the wrapped component does not report an operator
        when(filter.hasOp()).thenReturn(false);
        // WHEN
        final Optional<FilterOperator> result = accessor.getOp();
        // THEN: empty optional, no value at all
        assertThat(result.isPresent()).isFalse();
        assertThat(result.orElse(null)).isNull();
        assertThat(result).isEmpty();
        // AND: the accessor must not even try to read the (absent) operator
        verify(filter, never()).getOp();
    }

    /**
     * CASE 2 (boundary): the component initially carried an operator which has been
     * removed/reset afterwards, i.e. {@code hasOp()} reports {@code false} again.
     * {@code getOp()} must reflect the <em>current</em> state and must not deliver a
     * stale/cached operator.
     */
    @Test
    void testGetOpReturnsEmptyWhenOpIsRemovedAfterHavingBeenSet() {
        // GIVEN: first invocation sees an operator, the second one sees none anymore
        when(filter.hasOp()).thenReturn(true, false);
        when(filter.getOp()).thenReturn(org.hl7.fhir.r4b.model.Enumerations.FilterOperator.ISA);
        // WHEN the operator is still present ...
        final Optional<FilterOperator> beforeRemoval = accessor.getOp();
        // THEN ... it is delivered
        assertThat(beforeRemoval).contains(FilterOperator.ISA);
        // WHEN the operator has been removed/reset in the meantime ...
        final Optional<FilterOperator> afterRemoval = accessor.getOp();
        // THEN ... nothing is returned any more (no stale caching!)
        assertThat(afterRemoval).isEmpty();
        assertThat(afterRemoval.isPresent()).isFalse();
    }

    /**
     * Every {@code FilterOperator} known to the FHIR R4B model must be mapped onto the
     * corresponding accessor {@code FilterOperator}, whereas {@code NULL} (and a
     * completely missing {@code op}) must result in an empty {@code Optional}.
     *
     * <table>
     *   <caption>FHIR code &rarr; enum constant</caption>
     *   <tr><td>equal</td><td>EQUAL</td></tr>
     *   <tr><td>isa</td><td>ISA</td></tr>
     *   <tr><td>descendant-of</td><td>DESCENDENTOF</td></tr>
     *   <tr><td>is-a</td><td>ISNOTA</td></tr>
     *   <tr><td>regex</td><td>REGEX</td></tr>
     *   <tr><td>in</td><td>IN</td></tr>
     *   <tr><td>not-in</td><td>NOTIN</td></tr>
     *   <tr><td>generalizes</td><td>GENERALIZES</td></tr>
     *   <tr><td>exists</td><td>EXISTS</td></tr>
     * </table>
     */
    @ParameterizedTest(name = "[{index}] model op ''{0}'' -> accessor op ''{1}''")
    @CsvSource(value = { "EQUAL          , EQUAL          ", "ISA            , ISA            ", "DESCENDENTOF   , DESCENDENTOF   ", "ISNOTA         , ISNOTA         ", "REGEX          , REGEX          ", "IN             , IN             ", "NOTIN          , NOTIN          ", "GENERALIZES    , GENERALIZES    ", "EXISTS         , EXISTS         ", "NULL           , (empty)        ", "(null)         , (empty)        " }, nullValues = { "(null)", "(empty)" })
    void testGetOpReturnsMappedOperatorForEverySupportedOpCode(org.hl7.fhir.r4b.model.Enumerations.FilterOperator modelOperator, FilterOperator mappedOperator) {
        // GIVEN
        if (modelOperator == null) {
            // no operator element present at all -> else branch
            when(filter.hasOp()).thenReturn(false);
        } else {
            when(filter.hasOp()).thenReturn(true);
            when(filter.getOp()).thenReturn(modelOperator);
        }
        // WHEN
        final Optional<FilterOperator> actual = accessor.getOp();
        // THEN
        if (mappedOperator == null) {
            assertThat(actual).isEmpty();
            assertThat(actual.isPresent()).isFalse();
            assertThat(actual.orElse(null)).isNull();
        } else {
            assertThat(actual).isPresent();
            assertThat(actual.get()).isEqualTo(mappedOperator);
            assertThat(actual).contains(mappedOperator);
        }
    }

    /**
     * Same mapping contract as above, but exercised against a <em>real</em>
     * {@link ConceptSetFilterComponent} (instead of a mock) to prove that the accessor
     * really works with the genuine HAPI model behaviour of {@code hasOp()}/{@code getOp()}.
     */
    @ParameterizedTest(name = "[real component] {0} -> {1}")
    @CsvSource(value = { "EQUAL          , EQUAL          ", "ISA            , ISA            ", "DESCENDENTOF   , DESCENDENTOF   ", "ISNOTA         , ISNOTA         ", "REGEX          , REGEX          ", "IN             , IN             ", "NOTIN          , NOTIN          ", "GENERALIZES    , GENERALIZES    ", "EXISTS         , EXISTS         ", "NULL           , (empty)        ", "(null)         , (empty)        " }, nullValues = { "(null)", "(empty)" })
    void testGetOpReturnsMappedOperatorForRealFhirComponent(org.hl7.fhir.r4b.model.Enumerations.FilterOperator modelOperator, FilterOperator mappedOperator) {
        // GIVEN a genuine FHIR component; leaving 'op' unset simulates hasOp() == false
        final ConceptSetFilterComponent realComponent = new ConceptSetFilterComponent();
        if (modelOperator != null) {
            realComponent.setOp(modelOperator);
        }
        final ConceptSetFilterComponentAccessorR4B realAccessor = new ConceptSetFilterComponentAccessorR4B(cache, realComponent);
        // WHEN
        final Optional<FilterOperator> actual = realAccessor.getOp();
        // THEN
        if (mappedOperator == null) {
            assertThat(actual).isEmpty();
        } else {
            assertThat(actual).contains(mappedOperator);
        }
    }

    /**
     * Regression guard for confusable operators: {@code is-a} must map to
     * {@code ISNOTA} (and not to {@code ISA}), {@code not-in} must map to {@code NOTIN}
     * (and not to {@code IN}) and the hyphenated {@code descendant-of} must map to the
     * (intentionally misspelled) constant {@code DESCENDENTOF}.
     */
    @Test
    void testGetOpDistinguishesConfusableOperators() {
        // GIVEN the component answers successively with the different operators
        when(filter.hasOp()).thenReturn(true);
        // "is-a"
        when(filter.getOp()).// "is-a"
        thenReturn(// "isa"
        org.hl7.fhir.r4b.model.Enumerations.FilterOperator.ISNOTA, // "not-in"
        org.hl7.fhir.r4b.model.Enumerations.FilterOperator.ISA, // "in"
        org.hl7.fhir.r4b.model.Enumerations.FilterOperator.NOTIN, // "descendant-of"
        org.hl7.fhir.r4b.model.Enumerations.FilterOperator.IN, org.hl7.fhir.r4b.model.Enumerations.FilterOperator.DESCENDENTOF);
        // WHEN / THEN: every switch arm delivers its very own constant
        final Optional<FilterOperator> isaResult = accessor.getOp();
        assertThat(isaResult).contains(FilterOperator.ISNOTA);
        assertThat(isaResult).isNotEqualTo(Optional.of(FilterOperator.ISA));
        final Optional<FilterOperator> isaShortResult = accessor.getOp();
        assertThat(isaShortResult).contains(FilterOperator.ISA);
        assertThat(isaShortResult).isNotEqualTo(Optional.of(FilterOperator.ISNOTA));
        final Optional<FilterOperator> notInResult = accessor.getOp();
        assertThat(notInResult).contains(FilterOperator.NOTIN);
        assertThat(notInResult).isNotEqualTo(Optional.of(FilterOperator.IN));
        final Optional<FilterOperator> inResult = accessor.getOp();
        assertThat(inResult).contains(FilterOperator.IN);
        assertThat(inResult).isNotEqualTo(Optional.of(FilterOperator.NOTIN));
        final Optional<FilterOperator> descendantOfResult = accessor.getOp();
        assertThat(descendantOfResult).contains(FilterOperator.DESCENDENTOF);
    }

    /**
     * Exhaustive check over <em>all</em> constants declared by the FHIR model enum:
     * no switch arm may be forgotten. {@code NULL} yields an empty {@code Optional},
     * every other constant yields a present {@code Optional}.
     */
    @Test
    void testGetOpIsDefinedForEveryDeclaredModelOperator() {
        for (final org.hl7.fhir.r4b.model.Enumerations.FilterOperator modelOperator : org.hl7.fhir.r4b.model.Enumerations.FilterOperator.values()) {
            // GIVEN a real component carrying exactly this operator
            final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
            component.setOp(modelOperator);
            final ConceptSetFilterComponentAccessorR4B realAccessor = new ConceptSetFilterComponentAccessorR4B(cache, component);
            // WHEN
            final Optional<FilterOperator> result = realAccessor.getOp();
            // THEN
            if (modelOperator == org.hl7.fhir.r4b.model.Enumerations.FilterOperator.NULL) {
                assertThat(result).as("NULL must not be mapped").isEmpty();
            } else {
                assertThat(result).as("operator %s must be mapped", modelOperator).isPresent();
            }
        }
    }

    /**
     * The result must be stable, i.e. repeated invocations deliver the same value.
     */
    @Test
    void testGetOp_IsIdempotent() {
        // GIVEN
        when(filter.hasOp()).thenReturn(true);
        when(filter.getOp()).thenReturn(org.hl7.fhir.r4b.model.Enumerations.FilterOperator.REGEX);
        // WHEN
        final Optional<FilterOperator> first = accessor.getOp();
        final Optional<FilterOperator> second = accessor.getOp();
        // THEN
        assertThat(first).contains(FilterOperator.REGEX);
        assertThat(second).isEqualTo(first);
    }
}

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import org.hl7.fhir.r5.model.Enumerations;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MockitoExtension.class)
class ConceptSetFilterComponentAccessorR5_getOp_Test {

    /**
     * Shared (immutable) fixtures created once for all test methods.
     */
    private static IAccessorCache sharedCache;

    /**
     * Per-test collaborators and the object under test.
     */
    @Mock
    private IAccessorCache cache;

    @Mock
    private ConceptSetFilterComponent filter;

    private ConceptSetFilterComponentAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only passed through to the super class and is never
        // consulted by getOp(), so a single shared instance is sufficient.
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh mocks for every test to guarantee isolation (no state leaking between tests).
        assertNotNull(sharedCache);
        accessor = new ConceptSetFilterComponentAccessorR5(cache, filter);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    // ---------------------------------------------------------------------
    @Test
    void test_GetOp_WithoutOp_ReturnsEmpty() {
        // GIVEN
        when(filter.hasOp()).thenReturn(false);
        // WHEN
        final Optional<FilterOperator> result = accessor.getOp();
        // THEN
        assertNotNull(result, "getOp() must never return a null Optional");
        assertTrue(result.isEmpty(), "getOp() must be empty when the wrapped element has no op");
        assertNull(result.orElse(null), "No operator may be carried by the returned Optional");
        verify(filter).hasOp();
        // The raw value must not be read at all when hasOp() is false.
        verify(filter, never()).getOp();
        verifyNoMoreInteractions(filter);
    }

    // ---------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] model op = {0} -> accessor op = {1}")
    @CsvSource(value = { "EQUAL          , EQUAL          ", "ISA            , ISA            ", "DESCENDENTOF   , DESCENDENTOF   ", "ISNOTA         , ISNOTA         ", "REGEX          , REGEX          ", "IN             , IN             ", "NOTIN          , NOTIN          ", "GENERALIZES    , GENERALIZES    ", "EXISTS         , EXISTS         ", "CHILDOF        , CHILDOF        ", "DESCENDENTLEAF , DESCENDENTLEAF ", "NULL           , (empty)        " }, nullValues = { "(empty)" })
    void test_GetOp_MapsEveryModelOperator(final org.hl7.fhir.r5.model.Enumerations.FilterOperator modelOperator, final FilterOperator mappedOperator) {
        // GIVEN
        when(filter.hasOp()).thenReturn(true);
        when(filter.getOp()).thenReturn(modelOperator);
        // WHEN
        final Optional<FilterOperator> result = accessor.getOp();
        // THEN
        assertNotNull(result, "getOp() must never return a null Optional");
        if (mappedOperator == null) {
            assertTrue(result.isEmpty(), "Model operator '" + modelOperator + "' must map to an empty Optional");
        } else {
            assertTrue(result.isPresent(), "Model operator '" + modelOperator + "' must be mapped");
            assertEquals(mappedOperator, result.orElseThrow());
        }
        verify(filter).hasOp();
        verify(filter).getOp();
        verifyNoMoreInteractions(filter);
    }

    // ---------------------------------------------------------------------
    @Test
    void test_GetOp_WithIsAOperator() {
        // GIVEN
        when(filter.hasOp()).thenReturn(true);
        when(filter.getOp()).thenReturn(org.hl7.fhir.r5.model.Enumerations.FilterOperator.ISA);
        // WHEN
        final Optional<FilterOperator> result = accessor.getOp();
        // THEN
        assertTrue(result.isPresent());
        assertEquals(FilterOperator.ISA, result.get());
    }

    @Test
    void test_GetOp_WithNullModelOperator_ReturnsEmpty() {
        // GIVEN - defensive case: hasOp() is true but the raw value is null
        when(filter.hasOp()).thenReturn(true);
        when(filter.getOp()).thenReturn(null);
        // WHEN
        final Optional<FilterOperator> result = accessor.getOp();
        // THEN
        assertNotNull(result);
        assertTrue(result.isEmpty(), "A null model operator must result in an empty Optional");
    }

    // ---------------------------------------------------------------------
    @Test
    void test_GetOp_IsIdempotent() {
        // GIVEN
        when(filter.hasOp()).thenReturn(true);
        when(filter.getOp()).thenReturn(Enumerations.FilterOperator.REGEX);
        // WHEN
        final Optional<FilterOperator> first = accessor.getOp();
        final Optional<FilterOperator> second = accessor.getOp();
        // THEN
        assertTrue(first.isPresent());
        assertTrue(second.isPresent());
        assertEquals(first, second, "Repeated calls must deliver the same result");
        assertSame(first.get(), second.get(), "The mapped enum constant must be identical");
        assertEquals(FilterOperator.REGEX, first.get());
    }

    @Test
    void test_GetOp_DoesNotTouchTheAccessorCache() {
        // GIVEN
        when(filter.hasOp()).thenReturn(false);
        // WHEN
        accessor.getOp();
        // THEN - the cache is a pure pass-through dependency for this method
        verify(filter).hasOp();
        verifyNoMoreInteractions(filter);
    }

    // ---------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] model op = {0}")
    @EnumSource(Enumerations.FilterOperator.class)
    @DisplayName("getOp() handles every value of the FHIR R5 FilterOperator enum")
    void test_GetOp_HandlesEveryModelOperatorValue(final Enumerations.FilterOperator modelOperator) {
        // GIVEN
        when(filter.hasOp()).thenReturn(true);
        when(filter.getOp()).thenReturn(modelOperator);
        // WHEN
        final Optional<FilterOperator> result = accessor.getOp();
        // THEN
        assertNotNull(result, "getOp() must never return a null Optional");
        if (modelOperator == Enumerations.FilterOperator.NULL) {
            // "NULL" is the FHIR way of expressing "no operation" -> empty Optional
            assertTrue(result.isEmpty(), "Model operator NULL must map to an empty Optional");
        } else {
            assertTrue(result.isPresent(), "Model operator " + modelOperator + " must be mapped");
            assertEquals(FilterOperator.valueOf(modelOperator.name()), result.orElseThrow(), "The accessor operator must carry the same name as the model operator");
        }
        verify(filter).hasOp();
        verify(filter).getOp();
    }

    @Test
    @DisplayName("getOp() maps the model operator NULL to an empty Optional")
    void test_GetOp_WithModelOperatorNull_ReturnsEmpty() {
        // GIVEN - hasOp() is true but the model value is the explicit "NULL" operator
        when(filter.hasOp()).thenReturn(true);
        when(filter.getOp()).thenReturn(Enumerations.FilterOperator.NULL);
        // WHEN
        final Optional<FilterOperator> result = accessor.getOp();
        // THEN
        assertNotNull(result);
        assertTrue(result.isEmpty(), "The model operator NULL must result in an empty Optional");
        verify(filter).hasOp();
        verify(filter).getOp();
    }

    // ---------------------------------------------------------------------
    @Test
    @DisplayName("getOp() propagates a NullPointerException for an inconsistent (hasOp=true, op=null) state")
    void test_GetOp_WithNullModelOperator_ThrowsNullPointerException() {
        // GIVEN
        when(filter.hasOp()).thenReturn(true);
        when(filter.getOp()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> accessor.getOp(), "Switching on a null enum value must fail fast instead of silently returning a wrong operator");
        verify(filter).hasOp();
        verify(filter).getOp();
    }
}

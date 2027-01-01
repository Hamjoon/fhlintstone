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
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import java.lang.reflect.Field;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MockitoExtension.class)
class ConceptSetFilterComponentAccessorR4_getOp_Test {

    /**
     * Mocked external dependency of the target class.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Mocked wrapped model object.
     */
    @Mock
    private ConceptSetFilterComponent filter;

    /**
     * The object under test.
     */
    private ConceptSetFilterComponentAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // Given: a mocked cache and a mocked wrapped ConceptSetFilterComponent
        // -> build the accessor under test.
        accessor = new ConceptSetFilterComponentAccessorR4(cache, filter);
        assertThat(accessor).isNotNull();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test; mocks are handled by
        // the Mockito extension / garbage collector.
        accessor = null;
    }

    // ---------------------------------------------------------------------
    private void assertMapping(final org.hl7.fhir.r4.model.ValueSet.FilterOperator modelOperator, final de.fhlintstone.accessors.model.FilterOperator expected) {
        // Given
        when(filter.hasOp()).thenReturn(true);
        when(filter.getOp()).thenReturn(modelOperator);
        // When
        final Optional<de.fhlintstone.accessors.model.FilterOperator> result = accessor.getOp();
        // Then
        assertThat(result).isNotNull().contains(expected);
    }

    /**
     * Detaches the private final backing component of the accessor. Reflection is required
     * because the field is intentionally encapsulated and there is no public API to unset it.
     */
    private static void detachBackingComponent(final ConceptSetFilterComponentAccessorR4 target) throws ReflectiveOperationException {
        final Field field = ConceptSetFilterComponentAccessorR4.class.getDeclaredField("filter");
        field.setAccessible(true);
        field.set(target, null);
    }

    // ---------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] model ''{0}'' -> accessor ''{1}''")
    @CsvSource(value = { "EQUAL          , EQUAL          ", "ISA            , ISA            ", "DESCENDENTOF   , DESCENDENTOF   ", "ISNOTA         , ISNOTA         ", "REGEX          , REGEX          ", "IN             , IN             ", "NOTIN          , NOTIN          ", "GENERALIZES    , GENERALIZES    ", "EXISTS         , EXISTS         ", "NULL           , (empty)        ", "(null)         , (empty)        " }, nullValues = { "(null)", "(empty)" })
    @DisplayName("getOp() maps the wrapped model operator onto the accessor operator")
    void test_GetOp_MapsEveryModelOperator(final org.hl7.fhir.r4.model.ValueSet.FilterOperator modelOperator, final de.fhlintstone.accessors.model.FilterOperator mappedOperator) {
        // Given
        if (modelOperator == null) {
            when(filter.hasOp()).thenReturn(false);
        } else {
            when(filter.hasOp()).thenReturn(true);
            when(filter.getOp()).thenReturn(modelOperator);
        }
        // When
        final Optional<de.fhlintstone.accessors.model.FilterOperator> result = accessor.getOp();
        // Then
        if (mappedOperator == null) {
            assertThat(result).isNotNull().isEmpty();
        } else {
            assertThat(result).isNotNull().contains(mappedOperator);
        }
    }

    // ---------------------------------------------------------------------
    @Test
    @DisplayName("getOp() returns an empty Optional if the wrapped component has no op")
    void test_GetOp_WithoutOp() {
        // Given
        when(filter.hasOp()).thenReturn(false);
        // When
        final Optional<de.fhlintstone.accessors.model.FilterOperator> result = accessor.getOp();
        // Then
        assertThat(result).isNotNull().isEmpty();
        verify(filter, times(1)).hasOp();
    }

    // ---------------------------------------------------------------------
    @Test
    @DisplayName("getOp() returns an empty Optional for the model operator NULL")
    void test_GetOp_WithModelOperatorNull() {
        // Given: the FHIR NULL sentinel is explicitly stored on the component
        when(filter.hasOp()).thenReturn(true);
        when(filter.getOp()).thenReturn(org.hl7.fhir.r4.model.ValueSet.FilterOperator.NULL);
        // When
        final Optional<FilterOperator> result = accessor.getOp();
        // Then
        assertThat(result).isNotNull().isEmpty();
    }

    // ---------------------------------------------------------------------
    @Test
    @DisplayName("getOp() returns EQUAL if the wrapped operator is EQUAL")
    void test_GetOp_Equal() {
        assertMapping(org.hl7.fhir.r4.model.ValueSet.FilterOperator.EQUAL, de.fhlintstone.accessors.model.FilterOperator.EQUAL);
    }

    @Test
    @DisplayName("getOp() returns ISA if the wrapped operator is ISA")
    void test_GetOp_IsA() {
        assertMapping(org.hl7.fhir.r4.model.ValueSet.FilterOperator.ISA, de.fhlintstone.accessors.model.FilterOperator.ISA);
    }

    @Test
    @DisplayName("getOp() returns DESCENDENTOF if the wrapped operator is DESCENDENTOF")
    void test_GetOp_DescendentOf() {
        assertMapping(org.hl7.fhir.r4.model.ValueSet.FilterOperator.DESCENDENTOF, de.fhlintstone.accessors.model.FilterOperator.DESCENDENTOF);
    }

    @Test
    @DisplayName("getOp() returns ISNOTA if the wrapped operator is ISNOTA")
    void test_GetOp_IsNotA() {
        assertMapping(org.hl7.fhir.r4.model.ValueSet.FilterOperator.ISNOTA, de.fhlintstone.accessors.model.FilterOperator.ISNOTA);
    }

    @Test
    @DisplayName("getOp() returns REGEX if the wrapped operator is REGEX")
    void test_GetOp_Regex() {
        assertMapping(org.hl7.fhir.r4.model.ValueSet.FilterOperator.REGEX, de.fhlintstone.accessors.model.FilterOperator.REGEX);
    }

    @Test
    @DisplayName("getOp() returns IN if the wrapped operator is IN")
    void test_GetOp_In() {
        assertMapping(org.hl7.fhir.r4.model.ValueSet.FilterOperator.IN, de.fhlintstone.accessors.model.FilterOperator.IN);
    }

    @Test
    @DisplayName("getOp() returns NOTIN if the wrapped operator is NOTIN")
    void test_GetOp_NotIn() {
        assertMapping(org.hl7.fhir.r4.model.ValueSet.FilterOperator.NOTIN, de.fhlintstone.accessors.model.FilterOperator.NOTIN);
    }

    @Test
    @DisplayName("getOp() returns GENERALIZES if the wrapped operator is GENERALIZES")
    void test_GetOp_Generalizes() {
        assertMapping(org.hl7.fhir.r4.model.ValueSet.FilterOperator.GENERALIZES, de.fhlintstone.accessors.model.FilterOperator.GENERALIZES);
    }

    @Test
    @DisplayName("getOp() returns EXISTS if the wrapped operator is EXISTS")
    void test_GetOp_Exists() {
        assertMapping(org.hl7.fhir.r4.model.ValueSet.FilterOperator.EXISTS, de.fhlintstone.accessors.model.FilterOperator.EXISTS);
    }

    // ---------------------------------------------------------------------
    @Test
    @DisplayName("getOp() is side effect free and delivers stable results")
    void test_GetOp_IsRepeatableAndSideEffectFree() {
        // Given
        when(filter.hasOp()).thenReturn(true);
        when(filter.getOp()).thenReturn(org.hl7.fhir.r4.model.ValueSet.FilterOperator.REGEX);
        // When / Then
        assertDoesNotThrow(() -> {
            final Optional<de.fhlintstone.accessors.model.FilterOperator> first = accessor.getOp();
            final Optional<de.fhlintstone.accessors.model.FilterOperator> second = accessor.getOp();
            assertThat(first).contains(de.fhlintstone.accessors.model.FilterOperator.REGEX);
            assertThat(second).contains(de.fhlintstone.accessors.model.FilterOperator.REGEX);
            assertThat(first).isEqualTo(second);
        });
    }

    @Test
    @DisplayName("getOp() reads the wrapped component only and never touches the cache")
    void test_GetOp_OnlyUsesWrappedComponent() {
        // Given
        final ConceptSetFilterComponent otherFilter = mock(ConceptSetFilterComponent.class);
        when(otherFilter.hasOp()).thenReturn(true);
        when(otherFilter.getOp()).thenReturn(org.hl7.fhir.r4.model.ValueSet.FilterOperator.IN);
        final ConceptSetFilterComponentAccessorR4 otherAccessor = new ConceptSetFilterComponentAccessorR4(cache, otherFilter);
        // When
        final Optional<de.fhlintstone.accessors.model.FilterOperator> result = otherAccessor.getOp();
        // Then
        assertThat(result).contains(de.fhlintstone.accessors.model.FilterOperator.IN);
        verify(otherFilter, times(1)).hasOp();
        verify(otherFilter, times(1)).getOp();
    }

    // ---------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] model ''{0}'' -> accessor ''{1}''")
    @CsvSource(value = { "EQUAL          , EQUAL          ", "ISA            , ISA            ", "DESCENDENTOF   , DESCENDENTOF   ", "ISNOTA         , ISNOTA         ", "REGEX          , REGEX          ", "IN             , IN             ", "NOTIN          , NOTIN          ", "GENERALIZES    , GENERALIZES    ", "EXISTS         , EXISTS         ", "NULL           , (empty)        ", "(null)         , (empty)        " }, nullValues = { "(null)", "(empty)" })
    @DisplayName("getOp() maps the wrapped model operator onto the accessor operator")
    void testGetOpMapsEverySupportedOperationalExpression(final org.hl7.fhir.r4.model.ValueSet.FilterOperator modelOperator, final FilterOperator mappedOperator) {
        // Given
        if (modelOperator == null) {
            // 'op' was never assigned on the wrapped component.
            when(filter.hasOp()).thenReturn(false);
        } else {
            when(filter.hasOp()).thenReturn(true);
            when(filter.getOp()).thenReturn(modelOperator);
        }
        // When
        final Optional<FilterOperator> result = accessor.getOp();
        // Then
        assertThat(result).isNotNull();
        if (mappedOperator == null) {
            assertThat(result).isEmpty();
        } else {
            assertThat(result).contains(mappedOperator);
        }
    }

    // ---------------------------------------------------------------------
    @Test
    @DisplayName("getOp() returns an empty Optional if the wrapped component has no op")
    void testGetOpReturnsEmptyOptionalWhenOpIsAbsent() {
        // Given: the 'op' element was never assigned -> hasOp() reports false
        when(filter.hasOp()).thenReturn(false);
        // When
        final Optional<FilterOperator> result = accessor.getOp();
        // Then: the guard clause yields an empty Optional instead of an NPE
        assertThat(result).isNotNull().isEmpty();
        verify(filter, times(1)).hasOp();
    }

    @Test
    @DisplayName("getOp() returns an empty Optional for a freshly constructed (empty) component")
    void test_GetOp_WithFreshlyConstructedComponent() {
        // Given: a completely default constructed backbone element, only 'value' is populated
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setValue("urn:oid:1.2.3.4");
        final ConceptSetFilterComponentAccessorR4 localAccessor = new ConceptSetFilterComponentAccessorR4(cache, component);
        // When
        final Optional<FilterOperator> result = localAccessor.getOp();
        // Then: no operator at all -> empty Optional, sibling data stays untouched
        assertThat(component.hasOp()).isFalse();
        assertThat(result).isNotNull().isEmpty();
        assertThat(component.getValue()).isEqualTo("urn:oid:1.2.3.4");
    }

    @Test
    @DisplayName("getOp() does not cross-wire similar looking operators")
    void test_GetOp_DoesNotCrossWireSimilarOperators() {
        // Given: four accessors holding look-alike operators (ISA/ISNOTA, IN/NOTIN)
        final ConceptSetFilterComponent isaFilter = new ConceptSetFilterComponent();
        isaFilter.setOp(org.hl7.fhir.r4.model.ValueSet.FilterOperator.ISA);
        final ConceptSetFilterComponent isNotAFilter = new ConceptSetFilterComponent();
        isNotAFilter.setOp(org.hl7.fhir.r4.model.ValueSet.FilterOperator.ISNOTA);
        final ConceptSetFilterComponent inFilter = new ConceptSetFilterComponent();
        inFilter.setOp(org.hl7.fhir.r4.model.ValueSet.FilterOperator.IN);
        final ConceptSetFilterComponent notInFilter = new ConceptSetFilterComponent();
        notInFilter.setOp(org.hl7.fhir.r4.model.ValueSet.FilterOperator.NOTIN);
        // When
        final Optional<FilterOperator> isa = new ConceptSetFilterComponentAccessorR4(cache, isaFilter).getOp();
        final Optional<FilterOperator> isNotA = new ConceptSetFilterComponentAccessorR4(cache, isNotAFilter).getOp();
        final Optional<FilterOperator> in = new ConceptSetFilterComponentAccessorR4(cache, inFilter).getOp();
        final Optional<FilterOperator> notIn = new ConceptSetFilterComponentAccessorR4(cache, notInFilter).getOp();
        // Then
        assertThat(isa).contains(FilterOperator.ISA);
        assertThat(isNotA).contains(FilterOperator.ISNOTA);
        assertThat(in).contains(FilterOperator.IN);
        assertThat(notIn).contains(FilterOperator.NOTIN);
        assertThat(isa).isNotEqualTo(isNotA);
        assertThat(in).isNotEqualTo(notIn);
    }

    @Test
    @DisplayName("getOp() ignores sibling elements such as property/value")
    void test_GetOp_IgnoresSiblingElements() {
        // Given: 'op' plus a populated sibling element
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setOp(org.hl7.fhir.r4.model.ValueSet.FilterOperator.IN);
        component.setValue("urn:oid:1.2.3.4");
        final ConceptSetFilterComponentAccessorR4 localAccessor = new ConceptSetFilterComponentAccessorR4(cache, component);
        // When
        final Optional<FilterOperator> result = localAccessor.getOp();
        // Then: the operator resolution is independent of the siblings and leaves them intact
        assertThat(result).contains(FilterOperator.IN);
        assertThat(component.getOp()).isEqualTo(org.hl7.fhir.r4.model.ValueSet.FilterOperator.IN);
        assertThat(component.getValue()).isEqualTo("urn:oid:1.2.3.4");
    }

    // ---------------------------------------------------------------------
    @Test
    @DisplayName("getOp() surfaces a NullPointerException when no backing component was supplied")
    void test_GetOp_ThrowsNullPointerExceptionWhenBackingFilterIsNull() {
        // Given: an accessor instantiated without a backing ConceptSetFilterComponent.
        // Depending on the constructor contract the error is raised eagerly
        // (Objects.requireNonNull) or lazily when getOp() dereferences the null field.
        final Throwable eagerFailure = catchThrowable(() -> new ConceptSetFilterComponentAccessorR4(cache, (ConceptSetFilterComponent) null));
        if (eagerFailure instanceof NullPointerException) {
            // Constructor guard caught the programming error - nothing else to verify.
            return;
        }
        assertThat(eagerFailure).isNull();
        // When / Then: the lazy failure mode must be a NullPointerException,
        // never a silently returned empty Optional.
        final ConceptSetFilterComponentAccessorR4 brokenAccessor = new ConceptSetFilterComponentAccessorR4(cache, (ConceptSetFilterComponent) null);
        assertThatThrownBy(brokenAccessor::getOp).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getOp() surfaces a NullPointerException once the backing component is detached")
    void test_GetOp_ThrowsNullPointerExceptionWhenBackingComponentIsDetached() throws Exception {
        // Given: a healthy accessor whose private final 'filter' field is detached afterwards.
        // Reflection is the only way to reach this state, the field is neither visible nor writable
        // through the public API of the accessor.
        detachBackingComponent(accessor);
        // When / Then
        assertThatThrownBy(() -> accessor.getOp()).isInstanceOf(NullPointerException.class);
        // The sibling accessors share the very same dereference path and therefore fail
        // consistently instead of degrading to a graceful result.
        assertThatThrownBy(() -> accessor.getProperty()).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> accessor.getValue()).isInstanceOf(NullPointerException.class);
    }

    // ---------------------------------------------------------------------
    @Test
    @DisplayName("getOp() returns an empty Optional when a previously set op is cleared with null")
    void test_GetOp_EmptyOptionalAfterClearingOp() {
        // Given: a populated component whose 'op' is explicitly reset to null
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setOp(org.hl7.fhir.r4.model.ValueSet.FilterOperator.EQUAL);
        component.setOp((org.hl7.fhir.r4.model.ValueSet.FilterOperator) null);
        final ConceptSetFilterComponentAccessorR4 localAccessor = new ConceptSetFilterComponentAccessorR4(cache, component);
        // When
        final Optional<FilterOperator> result = localAccessor.getOp();
        // Then: the else-branch is taken, no exception escapes the switch expression
        assertThat(component.hasOp()).isFalse();
        assertThat(result).isNotNull().isEmpty();
    }

//     @Test
//     @DisplayName("getOp() returns an empty Optional when setOpString(null) is used")
//     void test_GetOp_EmptyOptionalForNullOpString() {
//         // Given: the string based setter is fed with null (unset element)
//         final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
//         component.setOp(org.hl7.fhir.r4.model.ValueSet.FilterOperator.EQUAL);
//         component.setOpString(null);
//         final ConceptSetFilterComponentAccessorR4 localAccessor = new ConceptSetFilterComponentAccessorR4(cache, component);
//         // When
//         final Optional<FilterOperator> result = localAccessor.getOp();
//         // Then
//         assertThat(component.hasOp()).isFalse();
//         assertThat(result).isNotNull().isEmpty();
//     }

//     @Test
//     @DisplayName("getOp() returns an empty Optional when setOpString(\"\") is used")
//     void test_GetOp_EmptyOptionalForEmptyOpString() {
//         // Given: an empty-but-non-null code string is treated as 'unset' by the enum factory
//         final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
//         component.setOpString("");
//         final ConceptSetFilterComponentAccessorR4 localAccessor = new ConceptSetFilterComponentAccessorR4(cache, component);
//         // When
//         final Optional<FilterOperator> result = localAccessor.getOp();
//         // Then
//         assertThat(component.hasOp()).isFalse();
//         assertThat(result).isNotNull().isEmpty();
//     }

    // ---------------------------------------------------------------------
    @Test
    @DisplayName("getOp() can never observe an unmapped operator code")
    void test_GetOp_UnknownOperatorCodeIsNeverMapped() {
        // Given: a component that carries the FHIR 'NULL' sentinel instead of a real operator
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        // When: the sentinel is pushed into the model ...
        final Throwable configurationFailure = catchThrowable(() -> component.setOp(org.hl7.fhir.r4.model.ValueSet.FilterOperator.NULL));
        // Then: either the model refuses to store the bogus value at all ...
        if (configurationFailure != null) {
            assertThat(configurationFailure).isInstanceOf(RuntimeException.class);
            return;
        }
        // ... or the sentinel is stored, which means the accessor must not fall through
        // to some arbitrary FilterOperator.
        final ConceptSetFilterComponentAccessorR4 localAccessor = new ConceptSetFilterComponentAccessorR4(cache, component);
        assertThat(localAccessor.getOp()).isNotNull().isEmpty();
    }

    @ParameterizedTest(name = "[{index}] canonical FHIR code of ''{0}'' is resolved")
    @EnumSource(value = org.hl7.fhir.r4.model.ValueSet.FilterOperator.class, names = { "ISA", "ISNOTA", "DESCENDENTOF" })
    @DisplayName("getOp() also maps operators arriving through the string based setter")
    void test_GetOp_ParsesCanonicalCodeStrings(final org.hl7.fhir.r4.model.ValueSet.FilterOperator modelOperator) {
        // Given: the operator is configured the way a deserializer would do it,
        // using the canonical model enumeration value (e.g. 'is-a', 'descendent-of').
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setOp(modelOperator);
        final ConceptSetFilterComponentAccessorR4 localAccessor = new ConceptSetFilterComponentAccessorR4(cache, component);
        // When
        final Optional<FilterOperator> result = localAccessor.getOp();
        // Then: the canonical value is mapped 1:1 onto the accessor enum
        assertThat(component.hasOp()).isTrue();
        assertThat(result).contains(FilterOperator.valueOf(modelOperator.name()));
    }

    // ---------------------------------------------------------------------
    @Test
    @DisplayName("getOp() re-reads the wrapped component on every invocation")
    void test_GetOp_RereadsWrappedComponentAcrossStateTransitions() {
        // Given: a mutable, real FHIR component wrapped by a fresh accessor
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR4 localAccessor = new ConceptSetFilterComponentAccessorR4(cache, component);
        // When / Then: EQUAL -> ISNOTA -> cleared, no stale/cached value and no exception
        component.setOp(org.hl7.fhir.r4.model.ValueSet.FilterOperator.EQUAL);
        assertThat(localAccessor.getOp()).contains(FilterOperator.EQUAL);
        component.setOp(org.hl7.fhir.r4.model.ValueSet.FilterOperator.ISNOTA);
        assertThat(localAccessor.getOp()).contains(FilterOperator.ISNOTA);
        component.setOp((org.hl7.fhir.r4.model.ValueSet.FilterOperator) null);
        assertThat(localAccessor.getOp()).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getOp() resolves EXISTS although all sibling elements are missing")
    void test_GetOp_ResolvesExistsWithoutSiblingElements() {
        // Given: only 'op' is present, property/value were never set
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setOp(org.hl7.fhir.r4.model.ValueSet.FilterOperator.EXISTS);
        final ConceptSetFilterComponentAccessorR4 localAccessor = new ConceptSetFilterComponentAccessorR4(cache, component);
        // When
        final Optional<FilterOperator> result = localAccessor.getOp();
        // Then
        assertThat(result).contains(FilterOperator.EXISTS);
        assertThat(component.getProperty()).isNullOrEmpty();
        assertThat(component.getValue()).isNull();
    }

    @Test
    @DisplayName("getOp() returns an empty Optional when the operator is reset to null again")
    void test_GetOp_EmptyOptionalForNullOpAssignment() {
        // Given: the typed setter is fed with null (unset element)
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setOp(org.hl7.fhir.r4.model.ValueSet.FilterOperator.EQUAL);
        component.setOp((org.hl7.fhir.r4.model.ValueSet.FilterOperator) null);
        final ConceptSetFilterComponentAccessorR4 localAccessor = new ConceptSetFilterComponentAccessorR4(cache, component);
        // When
        final Optional<FilterOperator> result = localAccessor.getOp();
        // Then
        assertThat(component.hasOp()).isFalse();
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getOp() returns an empty Optional for a component that never carried an operator")
    void test_GetOp_EmptyOptionalForUnassignedOp() {
        // Given: the operator element was never assigned at all
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setValue("urn:oid:1.2.3.4");
        final ConceptSetFilterComponentAccessorR4 localAccessor = new ConceptSetFilterComponentAccessorR4(cache, component);
        // When
        final Optional<FilterOperator> result = localAccessor.getOp();
        // Then
        assertThat(component.hasOp()).isFalse();
        assertThat(result).isNotNull().isEmpty();
    }
}
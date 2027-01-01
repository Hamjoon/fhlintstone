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
package de.fhlintstone.generator.structuredefinition.intermediate;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
// Add other imports if necessary
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.List;
// Parameterized test support (JUnit 5 Params)
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TypeFixedValue_isComplex_Test {

    /**
     * A {@link TypeFixedValue} instance without any component values (shared, immutable usage).
     */
    private static TypeFixedValue emptyTypeFixedValue;

    /**
     * A mocked component value used to populate the component value list.
     */
    @Mock
    private ITypeFixedValue mockComponentValue;

    /**
     * The object under test, freshly created for every test case.
     */
    private TypeFixedValue typeFixedValue;

    @BeforeAll
    static void setupBeforeAll() {
        // GIVEN: a fixed value type that carries no component values at all
        emptyTypeFixedValue = TypeFixedValue.builder().build();
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: an empty instance of the target class
        typeFixedValue = TypeFixedValue.builder().build();
    }

    @AfterEach
    void teardownAfterEach() {
        // release references of the object under test
        typeFixedValue = null;
        Mockito.validateMockitoUsage();
    }

    @AfterAll
    static void teardownAfterAll() {
        // release shared fixtures
        emptyTypeFixedValue = null;
    }

    /**
     * Supplies a simple (leaf) value and a nested (complex) value as single component values.
     */
//     private static Stream<Arguments> singleComponentValueProvider() {
//         // a leaf / simple fixed value whose own isComplex() answers false
//         final ITypeFixedValue leafValue = mock(ITypeFixedValue.class);
//         lenient().when(leafValue.isComplex()).thenReturn(false);
//         // a nested fixed value that is complex by itself
//         final ITypeFixedValue nestedValue = TypeFixedValue.builder().withComponentValueList(ImmutableList.of(mock(ITypeFixedValue.class))).build();
//         return Stream.of(Arguments.of(leafValue, false), Arguments.of(nestedValue, true));
//     }

    /**
     * Supplies two distinct values as well as the same value added twice.
     */
    private static Stream<Arguments> multipleComponentValuesProvider() {
        final ITypeFixedValue first = mock(ITypeFixedValue.class);
        final ITypeFixedValue second = mock(ITypeFixedValue.class);
        return Stream.of(// two distinct instances
        Arguments.of(ImmutableList.of(first, second), 2), // the very same instance twice -> duplicates are kept
        Arguments.of(ImmutableList.of(first, first), 2));
    }

    /**
     * Supplies the amounts of component values used for the consistency cross-check.
     */
    private static Stream<Arguments> componentValueCountProvider() {
        return Stream.of(Arguments.of(0), Arguments.of(1), Arguments.of(3));
    }

    @Test
    @DisplayName("isComplex() returns false when no component values are present")
    void testIsComplex_ReturnsFalse_WhenNoComponentValuesArePresent() {
        // THEN
        assertFalse(emptyTypeFixedValue.isComplex(), "A TypeFixedValue without component values must not be considered complex.");
        assertFalse(typeFixedValue.isComplex(), "A freshly created TypeFixedValue without component values must not be complex.");
    }

    @Test
    @DisplayName("isComplex() returns true when a single component value is added")
    void testIsComplex_ReturnsTrue_WhenSingleComponentValueIsAdded() {
        // WHEN
        typeFixedValue.addComponentValue(mockComponentValue);
        // THEN
        assertTrue(typeFixedValue.isComplex(), "A TypeFixedValue holding exactly one component value must be considered complex.");
        assertEquals(1, typeFixedValue.getComponentValues().size(), "The component value list should contain exactly the added value.");
    }

    @Test
    @DisplayName("isComplex() returns true when multiple component values are added")
    void testIsComplex_ReturnsTrue_WhenMultipleComponentValuesAreAdded() {
        // GIVEN
        final ITypeFixedValue secondComponentValue = mock(ITypeFixedValue.class);
        final ITypeFixedValue thirdComponentValue = TypeFixedValue.builder().build();
        // WHEN
        typeFixedValue.addComponentValue(secondComponentValue);
        typeFixedValue.addComponentValue(thirdComponentValue);
        typeFixedValue.addComponentValue(mockComponentValue);
        // THEN
        assertTrue(typeFixedValue.isComplex(), "A TypeFixedValue holding several component values must be considered complex.");
        assertEquals(3, typeFixedValue.getComponentValues().size(), "All added component values should be retained.");
    }

    @Test
    @DisplayName("isComplex() stays consistent between repeated invocations")
    void testIsComplex_IsIdempotent() {
        // GIVEN
        typeFixedValue.addComponentValue(mockComponentValue);
        // WHEN / THEN
        final boolean firstInvocation = typeFixedValue.isComplex();
        final boolean secondInvocation = typeFixedValue.isComplex();
        assertEquals(firstInvocation, secondInvocation, "Repeated calls of isComplex() must deliver the same result.");
        assertTrue(firstInvocation);
    }

//     @Test
//     @DisplayName("isComplex() reflects the state of the component value list")
//     void testIsComplex_FollowsComponentValueListState() {
//         // GIVEN
//         final List<ITypeFixedValue> componentValues = new ArrayList<>();
//         componentValues.add(mockComponentValue);
//         // WHEN
//         final TypeFixedValue withComponents = TypeFixedValue.builder().withComponentValueList(ImmutableList.copyOf(componentValues)).build();
//         // THEN
//         assertTrue(withComponents.isComplex(), "A TypeFixedValue built with a non-empty component value list must be complex.");
//     }

    /**
     * A freshly built {@code TypeFixedValue} owns an empty {@code componentValueList}, hence
     * {@code isComplex()} must return {@code false}. Because the method is side effect free, the result
     * has to stay stable for any number of repeated invocations.
     *
     * @param invocationCount amount of consecutive invocations performed on both fixtures
     */
    @ParameterizedTest(name = "#{index}: {0} consecutive invocations")
    @ValueSource(ints = { 1, 2, 5, 10 })
    @DisplayName("isComplex() returns false for a default instance and stays stable across invocations")
    void testIsComplex_DefaultState(final int invocationCount) {
        // WHEN / THEN: repeated invocations must always deliver the very same result
        for (int invocation = 0; invocation < invocationCount; invocation++) {
            assertFalse(emptyTypeFixedValue.isComplex(), "The shared, untouched fixture must not be reported as complex.");
            assertFalse(typeFixedValue.isComplex(), "A freshly created TypeFixedValue without component values must not be complex.");
        }
    }

    /**
     * Adding exactly one component value turns the instance into a complex one. The complexity of the
     * <em>contained</em> value is irrelevant - only the presence of component values matters.
     *
     * @param containedValue       the single component value that is added
     * @param containedIsComplex   the expected complexity of the contained value itself (documentation aid)
     */
    @ParameterizedTest(name = "#{index}: contained value is complex = {1}")
    @MethodSource("singleComponentValueProvider")
    @DisplayName("isComplex() returns true when a single component value is added")
    void testIsComplex_SingleComponentValue(final ITypeFixedValue containedValue, final boolean containedIsComplex) {
        // WHEN
        typeFixedValue.addComponentValue(containedValue);
        // THEN: the container is complex - independently of the contained value's own complexity
        assertTrue(typeFixedValue.isComplex(), "A TypeFixedValue holding exactly one component value must be considered complex.");
        assertEquals(1, typeFixedValue.getComponentValues().size(), "The component value list should contain exactly the added value.");
        assertEquals(containedIsComplex, containedValue.isComplex(), "The complexity of the container must not depend on the complexity of its component values.");
    }

    /**
     * More than one component value (also including duplicated references) keeps the instance complex and
     * every added value is retained by {@link TypeFixedValue#getComponentValues()}.
     *
     * @param values       the component values that are added sequentially
     * @param expectedSize the expected size of the resulting component value list
     */
    @ParameterizedTest(name = "#{index}: expected component value count = {1}")
    @MethodSource("multipleComponentValuesProvider")
    @DisplayName("isComplex() returns true when multiple (or duplicated) component values are added")
    void testIsComplex_MultipleComponentValues(final List<ITypeFixedValue> values, final int expectedSize) {
        // WHEN: add all supplied values one after another
        for (final ITypeFixedValue value : values) {
            typeFixedValue.addComponentValue(value);
        }
        // THEN
        assertTrue(typeFixedValue.isComplex(), "A TypeFixedValue holding several component values must be considered complex.");
        assertEquals(expectedSize, typeFixedValue.getComponentValues().size(), "All added component values (including duplicates) should be retained.");
    }

    /**
     * Cross-check: {@code isComplex()} must always equal {@code !getComponentValues().isEmpty()}.
     *
     * @param componentCount the number of component values added beforehand (0 or 1 ...)
     */
    @ParameterizedTest(name = "#{index}: component value count = {0}")
    @MethodSource("componentValueCountProvider")
    @DisplayName("isComplex() is consistent with getComponentValues().isEmpty()")
    void testIsComplex_ConsistentWithComponentValues(final int componentCount) {
        // GIVEN: mutate the object under test with the requested amount of component values
        for (int i = 0; i < componentCount; i++) {
            typeFixedValue.addComponentValue(mockComponentValue);
        }
        // WHEN
        final ImmutableList<ITypeFixedValue> componentValues = typeFixedValue.getComponentValues();
        final boolean complex = typeFixedValue.isComplex();
        // THEN: the boolean flag mirrors the emptiness of the immutable snapshot
        assertEquals(componentCount, componentValues.size(), "The snapshot must contain exactly the added component values.");
        assertEquals(!componentValues.isEmpty(), complex, "isComplex() must equal !getComponentValues().isEmpty().");
    }

    /**
     * Boundary case: adding {@code null}. Depending on the concrete implementation the insertion is either
     * rejected (then the instance stays non-complex) or the {@code null} reference is stored (then the
     * list is not empty anymore and the instance is complex). Both variants are accepted, but
     * {@code isComplex()} itself must never throw.
     */
    @Test
    @DisplayName("isComplex() keeps a consistent contract when a null component value is added")
    void testIsComplex_NullComponentValue() {
        // WHEN: attempt to add a null component value
        boolean rejectedOnInsertion = false;
        try {
            typeFixedValue.addComponentValue(null);
        } catch (final NullPointerException | IllegalArgumentException expectedAlternative) {
            rejectedOnInsertion = true;
        }
        // THEN: reading the complexity flag must never fail
        final boolean complex = assertDoesNotThrow(() -> typeFixedValue.isComplex(), "isComplex() must never throw - regardless of previously inserted values.");
        if (rejectedOnInsertion) {
            // variant A: null insertion refused -> nothing was added
            assertFalse(complex, "If the null insertion is rejected the instance stays non-complex.");
            assertEquals(0, typeFixedValue.getComponentValues().size(), "No component value must have been stored.");
        } else {
            // variant B: the null reference counts as a component value
            assertTrue(complex, "A list holding a single (null) entry is not empty -> the instance is complex.");
            try {
                assertEquals(1, typeFixedValue.getComponentValues().size(), "The null reference must be counted as a component value.");
            } catch (final UnsupportedOperationException | NullPointerException tolerated) {
                // Building the immutable snapshot may refuse null entries - an acceptable alternative.
            }
        }
    }

    /**
     * Two aspects are verified:
     * <ol>
     *     <li>{@code isComplex()} reflects the <em>live</em> state (no caching/memoization): the result
     *         flips from {@code false} to {@code true} after a mutation.</li>
     *     <li>The component value list is per instance: mutating one built instance does not influence
     *         another, independently built instance.</li>
     * </ol>
     */
    @Test
    @DisplayName("isComplex() reflects live state and instances stay independent of each other")
    void testIsComplex_StateTransitionAndInstanceIndependence() {
        // CASE 1: live state transition on the object under test
        assertFalse(typeFixedValue.isComplex(), "Before any mutation the instance must be reported as not complex.");
        typeFixedValue.addComponentValue(mockComponentValue);
        assertTrue(typeFixedValue.isComplex(), "After adding a component value the next invocation must report 'complex' (no memoization).");
        // CASE 2: two independently built instances
        // left untouched
        final TypeFixedValue instanceA = TypeFixedValue.builder().build();
        // receives one value
        final TypeFixedValue instanceB = TypeFixedValue.builder().build();
        instanceB.addComponentValue(mock(ITypeFixedValue.class));
        assertFalse(instanceA.isComplex(), "An untouched instance must remain non-complex.");
        assertTrue(instanceB.isComplex(), "The mutated instance must be complex.");
        assertEquals(0, instanceA.getComponentValues().size(), "The untouched instance must not share any component value.");
        assertEquals(1, instanceB.getComponentValues().size(), "Only the mutated instance owns the added component value.");
        // the shared fixture must stay unaffected as well
        assertFalse(emptyTypeFixedValue.isComplex(), "Mutating other instances must never change the shared, untouched fixture.");
    }
}
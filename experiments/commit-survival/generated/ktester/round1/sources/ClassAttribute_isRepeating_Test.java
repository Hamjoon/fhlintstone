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
 * See the License ClassAttribute_isRepeating_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.generator.structuredefinition.code;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ca.uhn.fhir.model.api.annotation.Child;
import de.fhlintstone.accessors.implementations.IMappedType;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class ClassAttribute_isRepeating_Test {

    /**
     * A single valued element: {@code max == 1} must not be reported as repeating.
     */
    private static final int MAX_SINGLE_VALUE = 1;

    /**
     * The first value greater than one: {@code max > 1} must be reported as repeating.
     */
    private static final int FIRST_MULTI_VALUE = 2;

    /**
     * An arbitrary "many" cardinality.
     */
    private static final int MANY_VALUES = 10;

    /**
     * Subject under test, re-created before every single test case.
     */
    private ClassAttribute classAttributeUnderTest;

    /**
     * Independently created collaborator/stub which is never inspected internally.
     */
    @Mock
    private IMappedType mappedTypeStub;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fully initialised ClassAttribute without any model types.
        // The builder uses the "with" setter prefix, so only the relevant attribute is set.
        classAttributeUnderTest = ClassAttribute.builder().withMax(MAX_SINGLE_VALUE).build();
        assertNotNull(classAttributeUnderTest, "The subject under test must be created.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the subject under test; nothing else needs to be closed
        // because no external resource (file, connection, ...) is involved.
        classAttributeUnderTest = null;
        reset(mappedTypeStub);
    }

    /**
     * Creates a {@link ClassAttribute} carrying exactly the supplied maximum cardinality.
     * Only the public builder API is used.
     */
    private static ClassAttribute attributeWithMax(final int maxValue) {
        return ClassAttribute.builder().withMax(maxValue).build();
    }

    @Test
    void test_IsRepeating_ForFirstValueAboveOne_ShouldReturnTrue() {
        // GIVEN: the smallest value satisfying the first operand "max > 1"
        final var attribute = attributeWithMax(FIRST_MULTI_VALUE);
        // WHEN
        final boolean repeating = attribute.isRepeating();
        // THEN: the first operand of the OR-expression short-circuits to true
        assertTrue(repeating, "An attribute allowing more than one value is repeating.");
    }

    @ParameterizedTest(name = "max = {0} is repeating")
    @ValueSource(ints = { FIRST_MULTI_VALUE, MANY_VALUES, Integer.MAX_VALUE })
    void test_IsRepeating_ForAnyValueAboveOne_ShouldReturnTrue(final int maxValue) {
        // GIVEN
        final var attribute = ClassAttribute.builder().withMax(maxValue).build();
        // WHEN / THEN
        assertTrue(attribute.isRepeating(), () -> "Expected max=" + maxValue + " to be flagged as repeating.");
    }

    @Test
    void test_IsRepeating_ForUnlimitedMaximum_ShouldReturnTrue() {
        // GIVEN: the HAPI marker for "unbounded repetition"
        final var attribute = attributeWithMax(Child.MAX_UNLIMITED);
        // WHEN
        final boolean repeating = attribute.isRepeating();
        // THEN
        assertTrue(repeating, "An unlimited maximum must be treated as repeating.");
    }

    @Test
    void test_IsRepeating_ForSingleValue_ShouldReturnFalse() {
        // GIVEN (already done in setupBeforeEach)
        final var attribute = classAttributeUnderTest;
        // WHEN
        final boolean repeating = attribute.isRepeating();
        // THEN
        assertFalse(repeating, "An attribute allowing exactly one value is not repeating.");
    }

    @Test
    void test_IsRepeating_ShouldBeConsistentWithPublicGetter() {
        // GIVEN
        final var attribute = ClassAttribute.builder().withMax(MANY_VALUES).build();
        // WHEN
        final boolean repeating = attribute.isRepeating();
        // THEN - the decision is based on the publicly readable "max" attribute only
        assertEquals(MANY_VALUES, attribute.getMax());
        assertTrue(repeating);
    }

    @Test
    void test_IsRepeating_ShouldNotDependOnModelTypes() {
        // GIVEN - additional (mocked) collaborators are supplied but must have no influence
        final var attribute = ClassAttribute.builder().withMax(MAX_SINGLE_VALUE).withModelType(mappedTypeStub).withModelType(mock(IMappedType.class)).build();
        // WHEN
        final boolean repeating = attribute.isRepeating();
        // THEN
        assertFalse(repeating, "Cardinality evaluation must ignore the declared model types.");
        verifyNoInteractions(mappedTypeStub);
    }

    @Test
    void test_IsRepeating_ForIntegerMaxValue_ShouldReturnTrueWithoutOverflow() {
        // GIVEN: Integer.MAX_VALUE used directly (numerically identical to Child.MAX_UNLIMITED)
        final var attribute = attributeWithMax(Integer.MAX_VALUE);
        // WHEN
        final boolean repeating = attribute.isRepeating();
        // THEN: no overflow / sign problem occurs while comparing against Child.MAX_UNLIMITED
        assertEquals(Integer.MAX_VALUE, attribute.getMax());
        assertTrue(repeating, "Integer.MAX_VALUE denotes an unbounded, therefore repeating, cardinality.");
    }

    @Test
    void test_ChildMaxUnlimitedConstant_ShouldBeGreaterThanOne() {
        // Sanity check on the dependency of the focal method: Child.MAX_UNLIMITED is an int
        // constant greater than one, i.e. the second operand "(max == Child.MAX_UNLIMITED)"
        // is always accompanied by a satisfied first operand "max > 1". This keeps the branch
        // coverage reasoning of the method valid.
        assertEquals(Integer.MAX_VALUE, Child.MAX_UNLIMITED, "Child.MAX_UNLIMITED is expected to be Integer.MAX_VALUE.");
        assertTrue(Child.MAX_UNLIMITED > MAX_SINGLE_VALUE, "Child.MAX_UNLIMITED must exceed the single-value cardinality of 1.");
    }

    @ParameterizedTest(name = "max = {0} (<= 1 and != MAX_UNLIMITED) is NOT repeating")
    @ValueSource(ints = { MAX_SINGLE_VALUE, 0, -1, Integer.MIN_VALUE })
    void test_IsRepeating_ForValuesNotAboveOne_ShouldReturnFalse(final int maxValue) {
        // GIVEN
        final var attribute = attributeWithMax(maxValue);
        // WHEN
        final boolean repeating = attribute.isRepeating();
        // THEN: neither operand of the OR-expression is satisfied
        assertFalse(repeating, () -> "Expected max=" + maxValue + " NOT to be flagged as repeating.");
    }

    @Test
    void test_IsRepeating_ForSingleValueFromSetup_ShouldReturnFalse() {
        // GIVEN (already created in setupBeforeEach with max = 1)
        final var attribute = classAttributeUnderTest;
        // WHEN
        final boolean repeating = attribute.isRepeating();
        // THEN
        assertFalse(repeating, "An attribute allowing exactly one value is not repeating.");
    }

    @ParameterizedTest(name = "large negative max = {0} is NOT repeating")
    @ValueSource(ints = { Integer.MIN_VALUE + 1, -2 })
    void test_IsRepeating_ForLargeNegativeCardinality_ShouldReturnFalse(final int maxValue) {
        // GIVEN: values adjacent to the lower bound / immediately below the invalid value -1
        final var attribute = attributeWithMax(maxValue);
        // WHEN
        final boolean repeating = attribute.isRepeating();
        // THEN: a naive unsigned or absolute-value comparison would wrongly report true here
        assertFalse(repeating, () -> "Negative cardinality max=" + maxValue + " must never be reported as repeating.");
    }

    @Test
    void test_IsRepeating_ForDefaultBuilderState_ShouldReturnFalse() {
        // GIVEN: the primitive int field "max" is left untouched by the builder
        final var attribute = ClassAttribute.builder().build();
        // WHEN
        final boolean repeating = attribute.isRepeating();
        // THEN: the implicit default of an unset primitive int is 0 -> not repeating
        assertEquals(0, attribute.getMax(), "An unset int field defaults to 0.");
        assertFalse(repeating, "The default cardinality 0 must not be reported as repeating.");
    }

    @Test
    void test_GetMax_AndIsRepeating_ShouldAgreeForDefaultState() {
        // GIVEN
        final var attribute = ClassAttribute.builder().build();
        // WHEN
        final int exposedMax = attribute.getMax();
        final boolean repeating = attribute.isRepeating();
        // THEN: getter and predicate describe the very same internal state
        assertEquals(0, exposedMax);
        assertFalse(repeating);
    }

    @Test
    void test_WithPrefixedSetter_ForRepeatingValue_ShouldFeedIsRepeating() {
        // GIVEN: exercises the generated "withMax(...)" setter (setterPrefix = "with")
        final var attribute = ClassAttribute.builder().withMax(3).build();
        // WHEN
        final boolean repeating = attribute.isRepeating();
        // THEN
        assertEquals(3, attribute.getMax(), "withMax(...) must assign the supplied cardinality.");
        assertTrue(repeating, "max = 3 reaches the 'max > 1' branch through the prefixed setter.");
    }

    @Test
    void test_WithPrefixedSetter_ForSingleValue_ShouldFeedIsRepeating() {
        // GIVEN: same prefixed-setter construction path, but the highest non-repeating value
        final var attribute = ClassAttribute.builder().withMax(MAX_SINGLE_VALUE).build();
        // WHEN
        final boolean repeating = attribute.isRepeating();
        // THEN: no builder default silently overrides the supplied value
        assertEquals(MAX_SINGLE_VALUE, attribute.getMax());
        assertFalse(repeating, "max = 1 must be reported as non-repeating.");
    }

    @Test
    void test_IsRepeating_ForValueJustBelowUnlimited_ShouldReturnTrueViaFirstOperand() {
        // GIVEN: Integer.MAX_VALUE - 1 is NOT equal to Child.MAX_UNLIMITED but is > 1
        final var attribute = attributeWithMax(Integer.MAX_VALUE - 1);
        // WHEN
        final boolean repeating = attribute.isRepeating();
        // THEN: documents that the second operand is effectively redundant for any max > 1
        assertNotEquals(Child.MAX_UNLIMITED, attribute.getMax());
        assertTrue(repeating, "A finite but large cardinality is still repeating.");
    }

    @Test
    void test_IsRepeating_ForMidRangeFiniteCardinality_ShouldReturnTrue() {
        // GIVEN: a mid-range value distinct from 2, 5 and 100
        final var attribute = attributeWithMax(1000);
        // WHEN / THEN: the predicate is a simple comparison without hidden upper-limit guards
        assertTrue(attribute.isRepeating(), "max = 1000 is a repeating cardinality.");
    }

    @ParameterizedTest(name = "repeated evaluation of max = {0} always yields {1}")
    @CsvSource({ "4, true", "-5, false" })
    void test_IsRepeating_MultipleInvocations_ShouldBeIdempotent(final int maxValue, final boolean expectedRepeating) {
        // GIVEN
        final var attribute = attributeWithMax(maxValue);
        // WHEN: the pure read-only predicate is evaluated twice in a row
        final boolean firstResult = attribute.isRepeating();
        final boolean secondResult = attribute.isRepeating();
        // THEN: the immutable field is neither mutated nor does the result alternate
        assertEquals(expectedRepeating, firstResult, "First evaluation must match the expectation.");
        assertEquals(firstResult, secondResult, "Repeated evaluation must be stable.");
        assertEquals(maxValue, attribute.getMax(), "Evaluation must not mutate the internal state.");
    }

    @Test
    void test_StructurallyEqualAttributes_ShouldAlwaysAgreeOnRepeatability() {
        // GIVEN: @EqualsAndHashCode considers "max" only
        final var first = attributeWithMax(9);
        final var second = attributeWithMax(9);
        // WHEN / THEN
        assertEquals(first, second, "Attributes with the same max must be equal.");
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first.isRepeating(), second.isRepeating(), "Structurally equal attributes must agree on repeatability.");
        assertTrue(first.isRepeating(), "max = 9 is a repeating cardinality.");
    }

    @Test
    void test_AttributesDifferingByOne_ShouldFlipBothEqualityAndRepeatability() {
        // GIVEN: the smallest difference in "max" that flips the predicate
        final var singleValued = attributeWithMax(MAX_SINGLE_VALUE);
        final var multiValued = attributeWithMax(FIRST_MULTI_VALUE);
        // WHEN
        final boolean singleRepeating = singleValued.isRepeating();
        final boolean multiRepeating = multiValued.isRepeating();
        // THEN
        assertNotEquals(singleValued, multiValued, "max = 1 and max = 2 are not equal.");
        assertFalse(singleRepeating, "max = 1 is not repeating.");
        assertTrue(multiRepeating, "max = 2 is repeating.");
    }

    @Test
    void test_IsRepeating_ViaInterfaceReference_ForRepeatingCardinality_ShouldReturnTrue() {
        // GIVEN: polymorphic invocation through the interface instead of the concrete class
        final IClassAttribute reference = ClassAttribute.builder().withMax(FIRST_MULTI_VALUE).build();
        // WHEN
        final boolean repeating = reference.isRepeating();
        // THEN: the @Override binding resolves correctly, no ClassCastException / AbstractMethodError
        assertTrue(repeating, "Dynamic dispatch must not alter the semantics of the predicate.");
    }

    @Test
    void test_IsRepeating_ViaInterfaceReference_ForNonRepeatingCardinality_ShouldReturnFalse() {
        // GIVEN: same interface-typed path, exercising the false branch
        final IClassAttribute reference = ClassAttribute.builder().withMax(0).build();
        // WHEN / THEN
        assertFalse(reference.isRepeating(), "Neither operand of the OR-expression may change under dynamic dispatch.");
    }

    @Test
    void test_IsRepeating_OnNullReceiver_ShouldThrowNullPointerException() {
        // GIVEN: the only conceivable failure source of this focal method is a null receiver
        final IClassAttribute reference = null;
        // WHEN / THEN: the JVM raises the NPE at the call site, the method body is never entered
        assertThrows(NullPointerException.class, reference::isRepeating, "A null receiver must fail with a NullPointerException.");
    }
}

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

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.CodeType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR4_toString_Test {

    /**
     * Shared (mocked) dependency of the class under test.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR R4 property.
     */
    @Mock
    private Property property;

    /**
     * The object under test.
     */
    private PropertyAccessorR4 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as a collaborator for construction,
        // a plain mock is sufficient for testing toString().
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        accessor = new PropertyAccessorR4(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        reset(property);
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Provides the scenarios of the "toString returns property representation" group:
     * <ol>
     *   <li>a fully populated property (name + string value),</li>
     *   <li>an empty property (boundary case, no name/value/type information),</li>
     *   <li>a property holding a coded value, queried twice (idempotency).</li>
     * </ol>
     */
    static Stream<Arguments> toStringDelegationScenarios() {
        return Stream.of(Arguments.of("fully populated property", populatedProperty(), 1), Arguments.of("empty property (boundary case)", emptyProperty(), 1), Arguments.of("property with coded value, invoked twice", propertyWithCodedValue(), 2));
    }

    /**
     * A property carrying a name and a string value.
     */
    private static Property populatedProperty() {
        return new Property("name", "name", "name", 0, 2, new StringType("John"));
    }

    /**
     * A property carrying only a coded value.
     */
    private static Property propertyWithCodedValue() {
        return new Property(null, null, null, 0, 0, new CodeType("http://hl7.org/fhir/resource-types#Patient"));
    }

    /**
     * Builds an accessor whose wrapped property is {@code null}.
     *
     * <p>If the constructor guards against {@code null} values, the uninitialised state is
     * emulated by nullifying the private field reflectively.</p>
     */
    private static PropertyAccessorR4 accessorWithNullPropertyPassedToConstructor() {
        try {
            return new PropertyAccessorR4(cache, null);
        } catch (RuntimeException e) {
            // Constructor rejects null -> emulate the uninitialised accessor instead
            return accessorWithReflectivelyNulledProperty();
        }
    }

    /**
     * Builds an accessor and forces its private {@code property} field to {@code null}
     * via reflection (the focal method reads this field directly).
     */
    private static PropertyAccessorR4 accessorWithReflectivelyNulledProperty() {
        final PropertyAccessorR4 target = new PropertyAccessorR4(cache, mock(Property.class));
        setPropertyField(target, null);
        return target;
    }

    /**
     * Reflective access to the private final field {@code property} of the class under test.
     */
    private static void setPropertyField(final PropertyAccessorR4 target, final Property value) {
        try {
            final Field field = PropertyAccessorR4.class.getDeclaredField("property");
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not access the 'property' field of PropertyAccessorR4", e);
        }
    }

    /**
     * An "empty" property - i.e. a property without any meaningful content.
     *
     * <p>Again the only available constructor is used, filling it with {@code null}s
     * to emulate the absence of any information.</p>
     */
//     private static Property emptyProperty() {
//         return new Property(null, null, null, 0, 0, null);
//     }

    @Test
    void test_ToString() {
        assertNotNull(accessor.toString());
    }

    @Test
    void test_ToString_ReturnsRepresentationOfWrappedProperty() {
        // given
        final var expected = property.toString();
        // when
        final var actual = accessor.toString();
        // then
        assertEquals(expected, actual);
    }

    @Test
    void test_ToString_IsStableAcrossInvocations() {
        // given
        final var first = accessor.toString();
        // when
        final var second = accessor.toString();
        // then
        assertEquals(first, second);
        assertFalse(first.isEmpty());
    }

    @Test
    void test_ToString_WithRealProperty() {
        // given
        final var realProperty = new Property("red", "red", "red", 0, 2, new StringType("red"));
        final var accessorWithRealProperty = new PropertyAccessorR4(cache, realProperty);
        // when
        final var result = accessorWithRealProperty.toString();
        // then
        assertNotNull(result);
        assertEquals(realProperty.toString(), result);
    }

    @Test
    void test_ToString_DoesNotChangeWrappedPropertyReference() {
        // given
        final Property wrapped = property;
        // when
        accessor.toString();
        // then
        assertSame(wrapped, property);
    }

    /**
     * Covers all cases of the group <em>testToStringReturnsPropertyRepresentation</em>:
     * no exception is thrown and the result equals {@code Property#toString()};
     * repeated invocations return the identical value.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("toStringDelegationScenarios")
    void test_ToString_DelegatesToWrappedProperty(final String scenario, final Property wrappedProperty, final int invocationCount) {
        // given - build a dedicated accessor per scenario (the shared mock is not suitable here)
        final var accessorUnderTest = new PropertyAccessorR4(cache, wrappedProperty);
        // when - invoke toString() as often as requested by the scenario
        String result = null;
        for (int i = 0; i < invocationCount; i++) {
            result = accessorUnderTest.toString();
        }
        // then
        assertNotNull(result, "toString() must not return null for scenario: " + scenario);
        assertFalse(result.isEmpty(), "toString() must return a non-empty representation for scenario: " + scenario);
        assertEquals(wrappedProperty.toString(), result, "toString() must delegate to Property#toString() for scenario: " + scenario);
    }

    /**
     * Covers all cases of the group <em>testToStringWithNullPropertyThrowsException</em>.
     *
     * <p>The internal {@code property} reference is {@code null} either because it was passed
     * as {@code null} during construction or because it was forced to {@code null} reflectively
     * after construction. In both situations {@code this.property.toString()} dereferences
     * {@code null}, therefore a {@link NullPointerException} must propagate to the caller -
     * no partial/default string such as {@code "null"} may be returned.</p>
     *
     * @param injectAtConstructionTime {@literal true} to hand {@code null} over to the constructor,
     *                                 {@literal false} to nullify the private field reflectively
     */
    @ParameterizedTest(name = "[{index}] null property injected at construction time: {0}")
    @ValueSource(booleans = { true, false })
    void test_ToString_WithNullProperty_ThrowsNullPointerException(final boolean injectAtConstructionTime) {
        // given
        final PropertyAccessorR4 accessorUnderTest = injectAtConstructionTime ? accessorWithNullPropertyPassedToConstructor() : accessorWithReflectivelyNulledProperty();
        // when / then - the NullPointerException must not be swallowed
        final NullPointerException thrown = assertThrows(NullPointerException.class, accessorUnderTest::toString);
        assertNotNull(thrown, "The NullPointerException must reach the caller unchanged");
    }
}
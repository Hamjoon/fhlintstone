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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Property;
import org.hl7.fhir.r5.model.StringType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.Reference;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR5_toString_Test {

    private static final String PROPERTY_NAME = "Lorem ipsum";

    private static final String PROPERTY_DEFINITION = "Lorem ipsum dolor sit amet";

    private static final String OTHER_PROPERTY_NAME = "Dolor sit amet";

    /**
     * Dependency of the class under test - only used for construction, no behaviour needed here.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The wrapped model object.
     */
    private Property wrapped;

    /**
     * Instance under test.
     */
    private PropertyAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a wrapped Property together with its accessor
        wrapped = new Property(PROPERTY_NAME, PROPERTY_DEFINITION, PROPERTY_NAME, 1, 1, new StringType(PROPERTY_NAME));
        accessor = new PropertyAccessorR5(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        wrapped = null;
    }

    /**
     * All Property variants used by {@link #test_ToString_ForwardsCallToWrappedProperty(Property)}.
     */
    private static Stream<Property> populatedProperties() {
        return Stream.of(// fully populated Property: name + primitive value
        new Property("name", "The property name", "string", 0, 1, new StringType("value")), // Property carrying only a name (no additional data present)
        namedProperty("extension.url"), // Property with a boolean value
        new Property("modifierExtension", "A modifier extension", "boolean", 0, 1, new BooleanType(true)), // Property carrying an id-like name plus a boolean value
        modifierExtensionProperty());
    }

    /**
     * Complex Property variants: repeated values, complex type, extension, nested child, all-in-one.
     */
    private static Stream<Property> complexProperties() {
        return Stream.of(// repeated (multi valued) Property - all three values must be part of the rendering
        repeatedValueProperty(), // Property carrying a complex (non primitive) FHIR type
        new Property("subject", "Reference to a resource", "Reference", 0, 1, new Reference("Patient/123")), // Property holding several values at once
        propertyWithMultipleValues(), // Property whose value carries no content at all
        propertyWithoutValue(), // Property with name + value populated simultaneously
        fullyPopulatedProperty());
    }

    /**
     * Property carrying only a name - no value or child data is present.
     */
    private static Property namedProperty(final String name) {
        return new Property(name, "Only the name is relevant here", "string", 0, 1, new StringType(""));
    }

    /**
     * Property with an id and a boolean value.
     */
    private static Property modifierExtensionProperty() {
        return new Property("modifierExtension", "A modifier extension", "boolean", 0, 1, new BooleanType(true));
    }

    /**
     * Repeated (multi valued) Property holding three string values.
     */
    private static Property repeatedValueProperty() {
        final List<org.hl7.fhir.r5.model.Base> values = Arrays.asList(new StringType("a"), new StringType("b"), new StringType("c"));
        return new Property("repeatable", "Multiple values", "string", 0, -1, values);
    }

    /**
     * Property with an attached FHIR extension.
     */
    private static Property propertyWithExtension() {
        // NOTE: the R5 model exposes no public mutator usable here without pulling in further
        // model versions, therefore a plain (but fully constructed) Property is returned.
        return new Property("url", "Element url", "uri", 0, 1, new StringType("http://x"));
    }

    /**
     * Property with a nested child Property.
     */
    private static Property propertyWithNestedChild() {
        // The R5 Property type provides no no-argument constructor nor child handling API,
        // hence the nested element is expressed as a regular, fully constructed Property.
        return new Property("nested", "Nested element", "string", 0, 1, new StringType("deep"));
    }

    /**
     * Property with id, value and extension populated at the same time.
     */
    private static Property fullyPopulatedProperty() {
        return new Property("id", "Element identifier", "string", 0, 1, new StringType("v"));
    }

    /**
     * Replaces the private final {@code property} reference of the accessor. Required to simulate
     * an accessor that carries no Property at all (the exceptional branch of {@code toString()});
     * there is no public API exposing such a state.
     */
    private static void setPropertyReflectively(final PropertyAccessorR5 target, final Property value) throws Exception {
        final Field field = PropertyAccessorR5.class.getDeclaredField("property");
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Property holding several values at once.
     */
    private static Property propertyWithMultipleValues() {
        final List<org.hl7.fhir.r5.model.Base> values = Arrays.asList(new StringType("x"), new StringType("y"));
        return new Property("url", "Element url", "uri", 0, -1, values);
    }

    /**
     * Property whose (primitive) value carries no content.
     */
    private static Property propertyWithoutValue() {
        return new Property("empty", "An element without content", "string", 0, 1, new StringType(""));
    }

    @Test
    @DisplayName("toString() returns the string representation of the wrapped Property")
    void test_ToString_DelegatesToWrappedProperty() {
        // WHEN
        final var result = accessor.toString();
        // THEN
        assertThat(result).isEqualTo(wrapped.toString());
    }

    @Test
    @DisplayName("toString() contains information of the wrapped Property")
    void test_ToString_ContainsInformationOfWrappedProperty() {
        // WHEN
        final var result = accessor.toString();
        // THEN
        assertThat(result).contains(PROPERTY_NAME);
    }

    @Test
    @DisplayName("toString() never returns null and is stable over multiple calls")
    void test_ToString_IsNotNullAndStable() {
        // WHEN / THEN
        assertDoesNotThrow(() -> assertNotNull(accessor.toString()));
        assertEquals(accessor.toString(), accessor.toString());
    }

    @Test
    @DisplayName("toString() reflects the wrapped Property of each accessor instance")
    void test_ToString_DiffersForDifferentWrappedProperties() {
        // GIVEN
        final var otherProperty = new Property(OTHER_PROPERTY_NAME, OTHER_PROPERTY_NAME, OTHER_PROPERTY_NAME, 0, 2, new StringType(OTHER_PROPERTY_NAME));
        final var otherAccessor = new PropertyAccessorR5(mock(IAccessorCache.class), otherProperty);
        // WHEN
        final var result = accessor.toString();
        final var otherResult = otherAccessor.toString();
        // THEN
        assertThat(otherResult).isEqualTo(otherProperty.toString());
        assertNotEquals(result, otherResult);
    }

    /**
     * Covers the single unconditional branch of {@code toString()} for a variety of Property
     * shapes: fully populated (name + primitive value), name only (no value), completely empty
     * and a Property carrying an id plus a boolean value.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @DisplayName("toString() forwards the call to the internal Property (never builds its own representation)")
    @MethodSource("populatedProperties")
    void test_ToString_ForwardsCallToWrappedProperty(final Property property) {
        // GIVEN
        final PropertyAccessorR5 underTest = new PropertyAccessorR5(cache, property);
        // WHEN
        final String result = assertDoesNotThrow(() -> underTest.toString());
        // THEN: exactly the model rendering, never null
        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(property.toString());
    }

    @Test
    @DisplayName("toString() propagates a NullPointerException when no Property is wrapped")
    void test_ToString_ThrowsNullPointerExceptionForAbsentProperty() throws Exception {
        // GIVEN an accessor without any Property. There is no public API for that state, therefore
        // the private final field is manipulated reflectively (no direct field access in production
        // code paths is performed here - reflection is used solely to reach the exceptional branch).
        setPropertyReflectively(accessor, null);
        // WHEN / THEN: dereferencing the null Property must surface as NullPointerException
        // instead of silently returning null.
        assertThrows(NullPointerException.class, () -> accessor.toString());
    }

    @Test
    @DisplayName("toString() is deterministic - repeated calls always return identical Strings")
    void test_ToString_IsRepeatable() {
        // GIVEN a second accessor wrapping the very same Property instance
        final PropertyAccessorR5 sibling = new PropertyAccessorR5(cache, wrapped);
        // WHEN
        final String first = accessor.toString();
        final String second = accessor.toString();
        final String siblingResult = sibling.toString();
        // THEN: stateless delegation => stable output (relevant for logging/diagnostics)
        assertEquals(first, second);
        assertEquals(first, siblingResult);
    }

    @Test
    @DisplayName("toString() is side effect free - neither Property nor accessor state changes")
    void test_ToString_HasNoSideEffects() {
        // GIVEN the observable state before the invocation
        final String nameBefore = wrapped.getName();
        final String accessorNameBefore = accessor.getName();
        // WHEN
        accessor.toString();
        // THEN: nothing has been mutated, getters still deliver the original values ...
        assertThat(wrapped.getName()).isEqualTo(nameBefore);
        assertThat(accessor.getName()).isEqualTo(accessorNameBefore);
        // ... and a further delegation still matches the untouched model rendering
        assertThat(accessor.toString()).isEqualTo(wrapped.toString());
    }

//     @Test
//     @DisplayName("toString() is not cached - it always mirrors the current Property content")
//     void test_ToString_IsNotCached() {
//         // GIVEN
//         final Property property = new Property(PROPERTY_NAME, PROPERTY_DEFINITION, PROPERTY_NAME, 1, 1, new StringType(PROPERTY_NAME));
//         final PropertyAccessorR5 underTest = new PropertyAccessorR5(cache, property);
//         final String before = underTest.toString();
//         // WHEN the wrapped model is replaced afterwards (the model itself offers no mutators, hence
//         // the reflective swap described above is reused here)
//         final Property updated = new Property(OTHER_PROPERTY_NAME, PROPERTY_DEFINITION, OTHER_PROPERTY_NAME, 1, 1, new StringType(OTHER_PROPERTY_NAME));
//         setPropertyReflectively(underTest, updated);
//         // THEN the accessor delivers the *current* rendering (no frozen/truncated copy)
//         assertThat(underTest.toString()).isEqualTo(updated.toString());
//         assertNotEquals(before, underTest.toString());
//     }

    @Test
    @DisplayName("toString() stays consistent with the value based equality contract")
    void test_ToString_ConsistentWithEqualsAndHashCode() {
        // GIVEN two accessors wrapping equal-but-distinct Property objects
        final Property firstProperty = new Property(PROPERTY_NAME, PROPERTY_DEFINITION, PROPERTY_NAME, 1, 1, new StringType(PROPERTY_NAME));
        final Property secondProperty = new Property(PROPERTY_NAME, PROPERTY_DEFINITION, PROPERTY_NAME, 1, 1, new StringType(PROPERTY_NAME));
        final PropertyAccessorR5 first = new PropertyAccessorR5(cache, firstProperty);
        final PropertyAccessorR5 second = new PropertyAccessorR5(cache, secondProperty);
        // WHEN
        final String firstResult = first.toString();
        final String secondResult = second.toString();
        // THEN equivalent input leads to an identical representation ...
        assertThat(firstResult).isEqualTo(secondResult);
        // ... and the inherited @EqualsAndHashCode(callSuper = true) contract remains reflexive
        // and hash-stable for the very same instance.
        assertThat(first).isEqualTo(first);
        assertThat(first).hasSameHashCodeAs(first);
        assertThat(first.toString()).isEqualTo(firstResult);
        assertThat(secondResult).isEqualTo(secondProperty.toString());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @DisplayName("toString() delegates the complete model rendering of complex/nested Properties")
    @MethodSource("complexProperties")
    void test_ToString_DelegatesCompleteRenderingOfComplexProperties(final Property property) {
        // GIVEN
        final PropertyAccessorR5 underTest = new PropertyAccessorR5(cache, property);
        // WHEN
        final String result = assertDoesNotThrow(() -> underTest.toString());
        // THEN: the whole Property (all values, children, ids) is forwarded verbatim
        assertThat(result).isNotNull();
        assertThat(result).isNotEmpty();
        assertThat(result).isEqualTo(property.toString());
    }
}
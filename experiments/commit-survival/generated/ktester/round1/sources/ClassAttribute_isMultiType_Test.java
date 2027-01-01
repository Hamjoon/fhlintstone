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
package de.fhlintstone.generator.structuredefinition.code;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.implementations.IMappedType;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class ClassAttribute_isMultiType_Test {

    /**
     * Mocked collaborator standing in for the first mapped model type.
     */
    private IMappedType firstModelType;

    /**
     * Mocked collaborator standing in for the second mapped model type.
     */
    private IMappedType secondModelType;

    /**
     * Mocked collaborator standing in for a third mapped model type.
     */
    private IMappedType thirdModelType;

    /**
     * Object under test - rebuilt for every scenario.
     */
    private ClassAttribute attributeUnderTest;

    @BeforeEach
    void setupBeforeEach() {
        // Given: independent mocks for every test case (no stubbing required, the focal
        // method only inspects the size of the collected model types).
        firstModelType = mock(IMappedType.class);
        secondModelType = mock(IMappedType.class);
        thirdModelType = mock(IMappedType.class);
        assertNotNull(firstModelType);
        assertNotNull(secondModelType);
        assertNotNull(thirdModelType);
        attributeUnderTest = null;
    }

    @AfterEach
    void teardownAfterEach() {
        attributeUnderTest = null;
        firstModelType = null;
        secondModelType = null;
        thirdModelType = null;
    }

    /**
     * Creates a list holding the requested amount of freshly mocked {@link IMappedType}
     * instances. Used by the parameterised scenarios where the number of registered model
     * types varies.
     *
     * @param amount desired amount of model types (may be {@code 0})
     * @return mutable list of mocks, never {@code null}
     */
    private static List<IMappedType> createMockedModelTypes(int amount) {
        final List<IMappedType> modelTypes = new ArrayList<>(Math.max(amount, 0));
        for (int i = 0; i < amount; i++) {
            modelTypes.add(mock(IMappedType.class));
        }
        return modelTypes;
    }

    @Test
    @DisplayName("isMultiType() is false if no model type was registered")
    void testIsMultiTypeWithoutAnyModelType() {
        // Given: no '@Singular' builder method is invoked at all -> empty ImmutableList
        attributeUnderTest = ClassAttribute.builder().build();
        // When
        final boolean actual = attributeUnderTest.isMultiType();
        // Then
        assertEquals(0, attributeUnderTest.getModelTypes().size(), "The default of a @Singular collection is an empty collection.");
        assertFalse(actual, "An attribute without any model type must not be treated as multi type.");
    }

    @Test
    @DisplayName("isMultiType() is false for exactly one model type")
    void testIsMultiTypeForSingleModelType() {
        // Given: singular builder API
        attributeUnderTest = ClassAttribute.builder().withModelType(firstModelType).build();
        // When
        final boolean actual = attributeUnderTest.isMultiType();
        // Then
        assertEquals(1, attributeUnderTest.getModelTypes().size());
        assertFalse(actual, "A single model type is not a multi type.");
    }

    @Test
    @DisplayName("isMultiType() is true for two model types")
    void testIsMultiTypeForTwoModelTypes() {
        // Given: two distinct instances via the singular builder method
        attributeUnderTest = ClassAttribute.builder().withModelType(firstModelType).withModelType(secondModelType).build();
        // When
        final boolean actual = attributeUnderTest.isMultiType();
        // Then
        assertEquals(2, attributeUnderTest.getModelTypes().size());
        assertTrue(actual, "Two model types represent a multi type.");
    }

    @Test
    @DisplayName("isMultiType() is true for more than two model types")
    void testIsMultiTypeForSeveralModelTypes() {
        // Given: three elements passed as a collection
        attributeUnderTest = ClassAttribute.builder().withModelTypes(Arrays.asList(firstModelType, secondModelType, thirdModelType)).build();
        // When
        final boolean actual = attributeUnderTest.isMultiType();
        // Then
        assertEquals(3, attributeUnderTest.getModelTypes().size());
        assertTrue(actual, "Any size greater than one results in true, not only the boundary value two.");
    }

    @Test
    @DisplayName("isMultiType() stays stable for repeated invocations")
    void testIsMultiTypeIsIdempotent() {
        // Given
        final ClassAttribute singleTypeAttribute = ClassAttribute.builder().withModelType(firstModelType).build();
        final ClassAttribute multiTypeAttribute = ClassAttribute.builder().withModelType(firstModelType).withModelType(secondModelType).build();
        final int singleSizeBeforeCall = singleTypeAttribute.getModelTypes().size();
        final int multiSizeBeforeCall = multiTypeAttribute.getModelTypes().size();
        // When / Then: pure query - repeated calls return the same result and mutate nothing
        assertFalse(singleTypeAttribute.isMultiType());
        assertFalse(singleTypeAttribute.isMultiType());
        assertTrue(multiTypeAttribute.isMultiType());
        assertTrue(multiTypeAttribute.isMultiType());
        assertEquals(singleSizeBeforeCall, singleTypeAttribute.getModelTypes().size(), "The internal collection must not be altered by the query.");
        assertEquals(multiSizeBeforeCall, multiTypeAttribute.getModelTypes().size(), "The internal collection must not be altered by the query.");
        assertSame(firstModelType, multiTypeAttribute.getModelTypes().iterator().next(), "The registered instances are preserved in registration order.");
    }

    @Test
    @DisplayName("isMultiType() is false when an explicitly empty collection is passed to the builder")
    void testIsMultiTypeWithExplicitlyEmptyCollection() {
        // Given: the plural setter receives an empty collection instead of being left unset
        attributeUnderTest = ClassAttribute.builder().withModelTypes(Collections.<IMappedType>emptyList()).build();
        // When
        final boolean actual = attributeUnderTest.isMultiType();
        // Then
        assertEquals(0, attributeUnderTest.getModelTypes().size());
        assertFalse(actual, "An explicitly initialised empty collection is still 'size() > 1' == false.");
    }

    @Test
    @DisplayName("isMultiType() is false for a single element collection handed to the plural setter")
    void testIsMultiTypeForSingleElementCollection() {
        // Given: plural builder API carrying exactly one element
        attributeUnderTest = ClassAttribute.builder().withModelTypes(Collections.singletonList(firstModelType)).build();
        // When
        final boolean actual = attributeUnderTest.isMultiType();
        // Then
        assertEquals(1, attributeUnderTest.getModelTypes().size());
        assertFalse(actual, "The result must not depend on which builder flavour was used.");
    }

    @Test
    @DisplayName("isMultiType() is true even if the very same instance is registered twice")
    void testIsMultiTypeForDuplicatedModelTypeInstance() {
        // Given: the backing collection does not de-duplicate its entries
        attributeUnderTest = ClassAttribute.builder().withModelTypes(Arrays.asList(firstModelType, firstModelType)).build();
        // When
        final boolean actual = attributeUnderTest.isMultiType();
        // Then
        assertEquals(2, attributeUnderTest.getModelTypes().size(), "Identical references are kept, therefore the size is two.");
        assertTrue(actual, "The decision is purely size based, duplicates are still counted.");
    }

    @ParameterizedTest(name = "[{index}] {0} model type(s) registered -> isMultiType() == {1}")
    @CsvSource({ "0,  false", "1,  false", "2,  true", "3,  true", "10, true" })
    @DisplayName("isMultiType() mirrors the number of registered model types")
    void testIsMultiTypeForVaryingAmountOfModelTypes(int amountOfModelTypes, boolean expectedMultiType) {
        // Given
        final List<IMappedType> modelTypes = createMockedModelTypes(amountOfModelTypes);
        attributeUnderTest = ClassAttribute.builder().withModelTypes(modelTypes).build();
        // When
        final boolean actual = attributeUnderTest.isMultiType();
        // Then
        assertEquals(amountOfModelTypes, attributeUnderTest.getModelTypes().size(), "All registered model types must be retained.");
        assertEquals(expectedMultiType, actual, "isMultiType() must be true only if more than one model type is registered.");
    }

    @Test
    @DisplayName("separately built attributes report independently and keep their value semantics")
    void testIndependenceOfSeparatelyBuiltAttributes() {
        // Given
        final ClassAttribute singleTypeAttribute = ClassAttribute.builder().withModelType(firstModelType).build();
        final ClassAttribute multiTypeAttribute = ClassAttribute.builder().withModelType(firstModelType).withModelType(secondModelType).build();
        final ClassAttribute anotherSingleTypeAttribute = ClassAttribute.builder().withModelType(firstModelType).build();
        // When / Then: the flag is derived purely from the size of 'modelTypes'
        assertFalse(singleTypeAttribute.isMultiType());
        assertTrue(multiTypeAttribute.isMultiType());
        // Sanity check on the generated value semantics (@EqualsAndHashCode on 'modelTypes')
        assertEquals(singleTypeAttribute, anotherSingleTypeAttribute);
        assertEquals(singleTypeAttribute.hashCode(), anotherSingleTypeAttribute.hashCode());
        assertNotEquals(singleTypeAttribute, multiTypeAttribute);
    }

    @Test
    @DisplayName("a null entry can never end up in the model types collection")
    void testNullModelTypeEntryIsRejected() {
        // Given: a collection containing a single null element
        final List<IMappedType> typesContainingNull = Arrays.asList((IMappedType) null);
        // When / Then
        // The immutable backing collection created by lombok's @Singular refuses null elements,
        // hence the NullPointerException is raised while the instance is constructed and the
        // size based logic of the focal method is never operated on a null containing collection.
        assertThrows(NullPointerException.class, () -> {
            final ClassAttribute nullContainingAttribute = ClassAttribute.builder().withModelTypes(typesContainingNull).build();
            nullContainingAttribute.isMultiType();
        }, "Null entries must be rejected before isMultiType() could evaluate them.");
    }

    @Test
    @DisplayName("singular call followed by a plural call accumulates into the same collection")
    void testMixedBuilderApisSingularFirst() {
        // Given
        attributeUnderTest = ClassAttribute.builder().withModelType(firstModelType).withModelTypes(Arrays.asList(secondModelType, thirdModelType)).build();
        // When
        final boolean actual = attributeUnderTest.isMultiType();
        // Then
        assertEquals(3, attributeUnderTest.getModelTypes().size(), "Both builder flavours append to the same backing collection.");
        assertTrue(actual, "The combined size of three drives the '> 1' comparison to true.");
    }

    @Test
    @DisplayName("plural call followed by a singular call accumulates symmetrically")
    void testMixedBuilderApisPluralFirst() {
        // Given: reverse ordering compared to the previous scenario
        attributeUnderTest = ClassAttribute.builder().withModelTypes(Arrays.asList(firstModelType, secondModelType)).withModelType(thirdModelType).build();
        // When
        final boolean actual = attributeUnderTest.isMultiType();
        // Then
        assertEquals(3, attributeUnderTest.getModelTypes().size());
        assertTrue(actual, "Accumulation is order independent with respect to the result.");
    }

    @Test
    @DisplayName("an empty plural call after a singular element does not change the result")
    void testSingularElementFollowedByEmptyCollection() {
        // Given
        attributeUnderTest = ClassAttribute.builder().withModelType(firstModelType).withModelTypes(Collections.<IMappedType>emptyList()).build();
        // When
        final boolean actual = attributeUnderTest.isMultiType();
        // Then
        assertEquals(1, attributeUnderTest.getModelTypes().size(), "A no-op plural call must not alter the accumulated size.");
        assertFalse(actual, "The false branch is preserved when mixing a no-op plural call.");
    }

    @Test
    @DisplayName("isMultiType() throws a NullPointerException if the backing collection is null")
    void testIsMultiTypeThrowsWhenModelTypesFieldIsNull() throws NoSuchFieldException, IllegalAccessException {
        // Given: an instance whose collection is removed reflectively, simulating frameworks
        // that bypass the generated builder (deserialisation, Unsafe.allocateInstance, ...)
        final ClassAttribute instanceBypassingTheBuilder = ClassAttribute.builder().withModelType(firstModelType).build();
        final Field modelTypesField = ClassAttribute.class.getDeclaredField("modelTypes");
        modelTypesField.setAccessible(true);
        modelTypesField.set(instanceBypassingTheBuilder, null);
        assertNull(modelTypesField.get(instanceBypassingTheBuilder), "Precondition: the backing collection has been nulled out.");
        // When / Then: dereferencing the null collection to read its size fails
        assertThrows(NullPointerException.class, instanceBypassingTheBuilder::isMultiType, "this.modelTypes.size() dereferences a null reference.");
    }

    @Test
    @DisplayName("the regular builder path can never produce a null collection")
    void testBuilderPathNeverProducesNullCollection() {
        // Given: positive control for the reflective failure mode above
        final ClassAttribute emptyAttribute = ClassAttribute.builder().build();
        final ClassAttribute populatedAttribute = ClassAttribute.builder().withModelType(firstModelType).build();
        // When / Then
        assertNotNull(emptyAttribute.getModelTypes(), "An unset @Singular collection defaults to an empty immutable collection.");
        assertTrue(emptyAttribute.getModelTypes().isEmpty());
        assertDoesNotThrow(emptyAttribute::isMultiType);
        assertFalse(emptyAttribute.isMultiType());
        assertDoesNotThrow(populatedAttribute::isMultiType);
        assertFalse(populatedAttribute.isMultiType());
    }
}

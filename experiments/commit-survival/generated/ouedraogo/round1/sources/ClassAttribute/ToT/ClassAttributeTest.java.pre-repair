/*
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
 */
package de.fhlintstone.generator.structuredefinition.code;

import ca.uhn.fhir.model.api.annotation.Child;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.generator.structuredefinition.code.AccessorGenerationMode;
import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.IClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ClassAttribute}.
 *
 * <p>The class under test is a pure Lombok-assembled value object: the hand written logic is limited to
 * {@link ClassAttribute#toString()}, {@link ClassAttribute#isRepeating()} and
 * {@link ClassAttribute#isMultiType()}. Everything else (builder, getters, {@code equals}/{@code hashCode})
 * is generated, so the suite additionally pins down the generated contract: builder defaults,
 * {@code @Builder.Default} optionals, {@code @Singular} collections, defensive copying and immutability.
 */
public class ClassAttributeTest {

    private static final String NAME = "Patient.name";
    private static final String FHIR_NAME = "name";
    private static final String ELEMENT_ID = "Patient.name";
    private static final String EXTENSION_URL = "http://hl7.org/fhir/StructureDefinition/patient-name";
    private static final String DESCRIPTION = "The name of the patient";
    private static final String DEFINITION = "Patient.name defines the name of a patient";
    private static final String BASE_CASTING_METHOD = "(StringType) castValue";

    private static final TypeName ATTRIBUTE_TYPE = TypeName.get("java.lang.String");
    private static final TypeName ACTUAL_TYPE = TypeName.get("org.hl7.fhir.r4.model.StringType");
    private static final TypeName CREATION_TYPE = TypeName.get("java.lang.String");

    /**
     * A fully populated builder. Every test starts from this baseline and mutates exactly the properties
     * it cares about, so a failing assertion always points at a single property.
     */
    private static ClassAttribute.ClassAttributeBuilder baseline() {
        return ClassAttribute.builder()
                .withName(NAME)
                .withFhirName(FHIR_NAME)
                .withElementId(ELEMENT_ID)
                .withExtensionUrl(Optional.of(EXTENSION_URL))
                .withExtension(true)
                .withModifierExtension(false)
                .withDescription(Optional.of(DESCRIPTION))
                .withAttributeType(ATTRIBUTE_TYPE)
                .withActualType(ACTUAL_TYPE)
                .withCreationType(CREATION_TYPE)
                .withPrimitiveType(Optional.empty())
                .withBaseCastingMethod(Optional.of(BASE_CASTING_METHOD))
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE)
                .withMin(0)
                .withMax(1)
                .withDerivedFromPrimitiveType(true)
                .withDefinition(Optional.of(DEFINITION));
    }

    /**
     * {@code IMappedType} and {@code IClassAttributeAnnotation} are library abstractions without any public
     * implementation in scope. They are only used here as inert members of the singular collections; no
     * behaviour of them is stubbed nor verified.
     */
    private static IMappedType mappedType() {
        return Mockito.mock(IMappedType.class);
    }

    private static IClassAttributeAnnotation attributeAnnotation() {
        return Mockito.mock(IClassAttributeAnnotation.class);
    }

    private interface Mutation {
        void run();
    }

    private static void assertRejected(Mutation mutation) {
        try {
            mutation.run();
            fail("Expected the exposed collection to reject modification");
        } catch (UnsupportedOperationException expected) {
            // expected: the attribute hands out immutable collections
        }
    }

    // ------------------------------------------------------------------
    // Builder / generated accessors
    // ------------------------------------------------------------------

    @Test
    public void gettersExposeEveryConfiguredProperty() {
        ClassAttribute attribute = baseline().build();

        assertEquals(NAME, attribute.getName());
        assertEquals(FHIR_NAME, attribute.getFhirName());
        assertEquals(ELEMENT_ID, attribute.getElementId());
        assertEquals(Optional.of(EXTENSION_URL), attribute.getExtensionUrl());
        assertTrue(attribute.isExtension());
        assertFalse(attribute.isModifierExtension());
        assertEquals(Optional.of(DESCRIPTION), attribute.getDescription());
        assertSame(ATTRIBUTE_TYPE, attribute.getAttributeType());
        assertSame(ACTUAL_TYPE, attribute.getActualType());
        assertSame(CREATION_TYPE, attribute.getCreationType());
        assertEquals(Optional.empty(), attribute.getPrimitiveType());
        assertEquals(Optional.of(BASE_CASTING_METHOD), attribute.getBaseCastingMethod());
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                attribute.getAccessorGenerationMode());
        assertEquals(0, attribute.getMin());
        assertEquals(1, attribute.getMax());
        assertTrue(attribute.isDerivedFromPrimitiveType());
        assertEquals(Optional.of(DEFINITION), attribute.getDefinition());
    }

    @Test
    public void builderProvidesNeutralDefaultsForScalarsAndFlags() {
        ClassAttribute attribute = ClassAttribute.builder().build();

        assertEquals(0, attribute.getMin());
        assertEquals(0, attribute.getMax());
        assertFalse(attribute.isExtension());
        assertFalse(attribute.isModifierExtension());
        assertFalse(attribute.isDerivedFromPrimitiveType());
        assertNull(attribute.getName());
        assertNull(attribute.getFhirName());
        assertNull(attribute.getElementId());
        assertNull(attribute.getAttributeType());
        assertNull(attribute.getActualType());
        assertNull(attribute.getCreationType());
        assertNull(attribute.getAccessorGenerationMode());
    }

    @Test
    public void builderDefaultsDeclaredOptionalsToEmpty() {
        ClassAttribute attribute = ClassAttribute.builder().build();

        assertEquals(Optional.empty(), attribute.getPrimitiveType());
        assertEquals(Optional.empty(), attribute.getDefinition());
    }

    @Test
    public void builderDefaultsSingularCollectionsToEmptyImmutableCollections() {
        ClassAttribute attribute = ClassAttribute.builder().build();

        assertNotNull(attribute.getModelTypes());
        assertTrue(attribute.getModelTypes().isEmpty());
        assertNotNull(attribute.getPropertyTypes());
        assertTrue(attribute.getPropertyTypes().isEmpty());
        assertNotNull(attribute.getAnnotations());
        assertTrue(attribute.getAnnotations().isEmpty());
    }

    @Test
    public void attributeCanBeConsumedThroughItsInterface() {
        IClassAttribute attribute = baseline().build();

        assertNotNull(attribute);
        assertEquals(NAME, attribute.getName());
        assertEquals(ELEMENT_ID, attribute.getElementId());
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                attribute.getAccessorGenerationMode());
        assertFalse(attribute.isRepeating());
        assertFalse(attribute.isMultiType());
        assertTrue(attribute.getModelTypes().isEmpty());
        assertTrue(attribute.getPropertyTypes().isEmpty());
    }

    // ------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------

    @Test
    public void toStringRendersNameElementAndAttributeType() {
        ClassAttribute attribute = baseline().build();
        String rendered = attribute.toString();

        // The literal skeleton of the message must not drift ...
        assertTrue(rendered, rendered.startsWith("ClassAttribute [name=" + NAME + ", element=" + ELEMENT_ID
                + ", attributeType="));
        assertTrue(rendered, rendered.endsWith("]"));
        // ... but the rendering of the TypeName itself is delegated to Poet, so it is not hard coded here.
        assertEquals("ClassAttribute [name=" + attribute.getName()
                + ", element=" + attribute.getElementId()
                + ", attributeType=" + attribute.getAttributeType() + "]", rendered);
    }

    @Test
    public void toStringRendersLiteralNullForUnsetProperty() {
        ClassAttribute attribute = ClassAttribute.builder().build();

        assertEquals("ClassAttribute [name=null, element=null, attributeType=null]", attribute.toString());
    }

    @Test
    public void toStringIgnoresAllOtherProperties() {
        ClassAttribute minimal = ClassAttribute.builder()
                .withName(NAME)
                .withElementId(ELEMENT_ID)
                .withAttributeType(ATTRIBUTE_TYPE)
                .build();
        ClassAttribute decorated = baseline()
                .withDescription(Optional.of(DESCRIPTION))
                .withMax(Child.MAX_UNLIMITED)
                .withModelTypes(mappedType(), mappedType())
                .build();

        assertEquals(minimal.toString(), decorated.toString());
    }

    // ------------------------------------------------------------------
    // isRepeating()
    // ------------------------------------------------------------------

    @Test
    public void isRepeatingIsFalseForAtMostOneOccurrence() {
        assertFalse(baseline().withMax(0).build().isRepeating());
        assertFalse(baseline().withMax(1).build().isRepeating());
    }

    @Test
    public void isRepeatingIsTrueForMoreThanOneOccurrence() {
        assertTrue(baseline().withMax(2).build().isRepeating());
        assertTrue(baseline().withMax(42).build().isRepeating());
    }

    @Test
    public void isRepeatingIsTrueForUnlimitedCardinality() {
        ClassAttribute attribute = baseline().withMax(Child.MAX_UNLIMITED).build();

        assertEquals(Child.MAX_UNLIMITED, attribute.getMax());
        assertTrue(attribute.isRepeating());
    }

    @Test
    public void isRepeatingOnlyDependsOnTheMaximum() {
        // min is irrelevant for repetition ...
        assertFalse(baseline().withMin(7).withMax(1).build().isRepeating());
        // ... and neither is a "repeating" accessor generation mode ...
        assertFalse(baseline()
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT)
                .withMax(1)
                .build()
                .isRepeating());
        // ... while a maximum above one always wins.
        assertTrue(baseline().withMin(0).withMax(2).build().isRepeating());
    }

    // ------------------------------------------------------------------
    // isMultiType()
    // ------------------------------------------------------------------

    @Test
    public void isMultiTypeIsFalseWithoutModelTypes() {
        assertFalse(baseline().build().isMultiType());
    }

    @Test
    public void isMultiTypeIsFalseForASingleModelType() {
        ClassAttribute attribute = baseline().withModelTypes(mappedType()).build();

        assertEquals(1, attribute.getModelTypes().size());
        assertFalse(attribute.isMultiType());
    }

    @Test
    public void isMultiTypeIsTrueForMultipleModelTypes() {
        ClassAttribute attribute = baseline().withModelTypes(mappedType(), mappedType()).build();

        assertEquals(2, attribute.getModelTypes().size());
        assertTrue(attribute.isMultiType());
    }

    @Test
    public void isMultiTypeIgnoresPropertyTypesAndCardinality() {
        ClassAttribute attribute = baseline()
                .withPropertyTypes("java.lang.String", "java.lang.Integer")
                .withMax(Child.MAX_UNLIMITED)
                .build();

        assertEquals(2, attribute.getPropertyTypes().size());
        assertFalse(attribute.isMultiType());

        assertTrue(baseline()
                .withMax(Child.MAX_UNLIMITED)
                .withModelTypes(mappedType(), mappedType())
                .build()
                .isMultiType());
    }

    // ------------------------------------------------------------------
    // Singular collections: order, immutability, defensive copying
    // ------------------------------------------------------------------

    @Test
    public void modelTypesKeepTheirInsertionOrder() {
        IMappedType firstName = mappedType();
        IMappedType secondName = mappedType();

        ClassAttribute attribute = baseline().withModelTypes(firstName, secondName).build();

        assertEquals(ImmutableList.of(firstName, secondName), ImmutableList.copyOf(attribute.getModelTypes()));
    }

    @Test
    public void propertyTypesKeepTheirInsertionOrder() {
        ClassAttribute attribute = baseline().withPropertyTypes("String", "integer", "base64Binary").build();

        assertEquals(ImmutableList.of("String", "integer", "base64Binary"),
                ImmutableList.copyOf(attribute.getPropertyTypes()));
    }

    @Test
    public void annotationsKeepTheirInsertionOrder() {
        IClassAttributeAnnotation first = attributeAnnotation();
        IClassAttributeAnnotation second = attributeAnnotation();

        ClassAttribute attribute = baseline().withAnnotations(first, second).build();

        assertEquals(ImmutableList.of(first, second), ImmutableList.copyOf(attribute.getAnnotations()));
    }

    @Test
    public void exposedCollectionsCannotBeModified() {
        ClassAttribute attribute = baseline()
                .withModelTypes(mappedType())
                .withPropertyTypes("String")
                .withAnnotations(attributeAnnotation())
                .build();

        assertRejected(() -> attribute.getModelTypes().add(mappedType()));
        assertRejected(() -> attribute.getPropertyTypes().add("Integer"));
        assertRejected(() -> attribute.getAnnotations().add(attributeAnnotation()));
    }

    @Test
    public void builderCopiesMutableInputsDefensively() {
        IMappedType mapped = mappedType();
        List<IMappedType> mutableModelTypes = new ArrayList<>();
        mutableModelTypes.add(mapped);

        List<String> mutablePropertyTypes = new ArrayList<>();
        mutablePropertyTypes.add("String");

        ClassAttribute attribute = ClassAttribute.builder()
                .withName(NAME)
                .withModelTypes(mutableModelTypes)
                .withPropertyTypes(mutablePropertyTypes)
                .build();

        mutableModelTypes.clear();
        mutablePropertyTypes.add("Integer");

        assertEquals(ImmutableList.of(mapped), ImmutableList.copyOf(attribute.getModelTypes()));
        assertEquals(ImmutableList.of("String"), ImmutableList.copyOf(attribute.getPropertyTypes()));
    }

    // ------------------------------------------------------------------
    // equals() / hashCode()
    // ------------------------------------------------------------------

    @Test
    public void equallyConfiguredAttributesAreEqualAndShareTheHashCode() {
        ClassAttribute first = baseline().build();
        ClassAttribute second = baseline().build();

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void everyPropertyTakesPartInEquality() {
        ClassAttribute reference = baseline().build();

        assertNotEquals(reference, baseline().withName("Other.name").build());
        assertNotEquals(reference, baseline().withFhirName("other").build());
        assertNotEquals(reference, baseline().withElementId("Other.elementId").build());
        assertNotEquals(reference, baseline().withExtensionUrl(Optional.of("http://example.org")).build());
        assertNotEquals(reference, baseline().withExtension(false).build());
        assertNotEquals(reference, baseline().withModifierExtension(true).build());
        assertNotEquals(reference, baseline().withDescription(Optional.of("Other")).build());
        assertNotEquals(reference, baseline().withAttributeType(TypeName.get("java.lang.Integer")).build());
        assertNotEquals(reference, baseline().withActualType(TypeName.get("java.lang.Integer")).build());
        assertNotEquals(reference, baseline().withCreationType(TypeName.get("java.lang.Integer")).build());
        assertNotEquals(reference,
                baseline().withPrimitiveType(Optional.of(TypeName.get("java.lang.String"))).build());
        assertNotEquals(reference, baseline().withBaseCastingMethod(Optional.of("other")).build());
        assertNotEquals(reference,
                baseline().withAccessorGenerationMode(AccessorGenerationMode.MULTI_TYPE_NON_REPEATING).build());
        assertNotEquals(reference, baseline().withMin(1).build());
        assertNotEquals(reference, baseline().withMax(2).build());
        assertNotEquals(reference, baseline().withDerivedFromPrimitiveType(false).build());
        assertNotEquals(reference, baseline().withDefinition(Optional.of("Other")).build());
        assertNotEquals(reference, baseline().withModelTypes(mappedType()).build());
        assertNotEquals(reference, baseline().withPropertyTypes("String").build());
        assertNotEquals(reference, baseline().withAnnotations(attributeAnnotation()).build());
    }

    @Test
    public void equalityRejectsNullAndForeignTypes() {
        ClassAttribute attribute = baseline().build();

        assertFalse(attribute.equals(null));
        assertFalse(attribute.equals(NAME));
        assertFalse(attribute.equals(new Object()));
        assertFalse(attribute.equals(Optional.of(NAME)));
    }

    @Test
    public void modelTypesAreComparedAsAnOrderInsensitiveMultiset() {
        IMappedType first = mappedType();
        IMappedType second = mappedType();

        ClassAttribute ordered = baseline().withModelTypes(first, second).build();
        ClassAttribute reordered = baseline().withModelTypes(second, first).build();
        ClassAttribute duplicated = baseline().withModelTypes(first, first).build();

        // Guava's ImmutableCollection#equals is order insensitive ...
        assertEquals(ordered, reordered);
        assertEquals(ordered.hashCode(), reordered.hashCode());
        // ... but multiplicity still matters.
        assertNotEquals(ordered, duplicated);
    }

    // ------------------------------------------------------------------
    // Error scenarios / robustness of the generated builder
    // ------------------------------------------------------------------

    @Test
    public void builderDoesNotValidateCardinalityRanges() {
        ClassAttribute attribute = baseline().withMin(5).withMax(1).build();

        assertEquals(5, attribute.getMin());
        assertEquals(1, attribute.getMax());
        assertFalse(attribute.isRepeating());
    }

    @Test
    public void builderDoesNotValidateRequiredMetadata() {
        ClassAttribute attribute = ClassAttribute.builder().withMax(3).build();

        assertNull(attribute.getName());
        assertNull(attribute.getAttributeType());
        assertTrue(attribute.isRepeating());
    }

    @Test
    public void explicitlyProvidedNullsAreNotRejected() {
        ClassAttribute attribute = baseline()
                .withExtensionUrl(null)
                .withDescription(null)
                .withPrimitiveType(null)
                .build();

        // Characterisation: the builder stores nulls verbatim, callers of the getters must cope with them.
        assertNull(attribute.getExtensionUrl());
        assertNull(attribute.getDescription());
        assertNull(attribute.getPrimitiveType());
    }

    @Test
    public void builderSnapshotsAreIndependent() {
        ClassAttribute.ClassAttributeBuilder builder = baseline().withModelTypes(mappedType());

        ClassAttribute first = builder.build();
        ClassAttribute second = builder.withModelTypes(mappedType()).build();

        assertEquals(1, first.getModelTypes().size());
        assertEquals(2, second.getModelTypes().size());
        assertFalse(first.isMultiType());
        assertTrue(second.isMultiType());
        assertNotEquals(first, second);
    }
}

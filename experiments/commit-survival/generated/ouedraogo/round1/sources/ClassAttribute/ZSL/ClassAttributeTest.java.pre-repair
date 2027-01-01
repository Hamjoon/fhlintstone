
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

import ca.uhn.fhir.model.api.annotation.Child;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.generator.structuredefinition.code.AccessorGenerationMode;
import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.IClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;
import java.lang.reflect.Method;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Comprehensive unit tests for {@link ClassAttribute}.
 */
public class ClassAttributeTest {

    private static final String NAME = "myAttribute";
    private static final String FHIR_NAME = "myFhirAttribute";
    private static final String ELEMENT_ID = "myElement";
    private static final String EXTENSION_URL = "http://hl7.org/fhir/StructureDefinition/my-extension";
    private static final String DESCRIPTION = "A short description of the attribute.";
    private static final String BASE_CASTING_METHOD = "asStringValue";
    private static final String DEFINITION = "myDefinition";
    private static final TypeName TYPE = TypeName.get(String.class);

    // ------------------------------------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------------------------------------

    /**
     * Creates a builder with every supported value configured.
     */
    private static ClassAttribute.Builder fullBuilder() {
        return ClassAttribute.builder()
                .withName(NAME)
                .withFhirName(FHIR_NAME)
                .withElementId(ELEMENT_ID)
                .withExtensionUrl(Optional.of(EXTENSION_URL))
                .withExtension(true)
                .withModifierExtension(true)
                .withDescription(Optional.of(DESCRIPTION))
                .withAttributeType(TYPE)
                .withActualType(TYPE)
                .withCreationType(TYPE)
                .withPrimitiveType(Optional.of(TYPE))
                .withBaseCastingMethod(Optional.of(BASE_CASTING_METHOD))
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE)
                .withMin(1)
                .withMax(1)
                .withDerivedFromPrimitiveType(true)
                .withDefinition(Optional.of(DEFINITION));
    }

    private static ClassAttribute fullAttribute() {
        return fullBuilder().build();
    }

    private static ClassAttribute attributeWithMax(int max) {
        return ClassAttribute.builder().withMax(max).build();
    }

    private static IMappedType mappedType(String typeCode) {
        IMappedType mappedType = Mockito.mock(IMappedType.class);
        Mockito.when(mappedType.getTypeCode()).thenReturn(Optional.of(typeCode));
        return mappedType;
    }

    private static IClassAttributeAnnotation annotation() {
        return Mockito.mock(IClassAttributeAnnotation.class);
    }

    /**
     * Adds a single element to a {@code @Singular} collection of the builder. The generated method name
     * depends on the configured {@code setterPrefix}, therefore the method is resolved by its signature.
     */
    private static ClassAttribute.Builder addModelType(ClassAttribute.Builder builder, IMappedType modelType) {
        return invokeSingular(builder, "ModelType", IMappedType.class, modelType);
    }

    /**
     * Adds several elements to a {@code @Singular} collection of the builder.
     */
    private static ClassAttribute.Builder addModelTypes(ClassAttribute.Builder builder,
            Iterable<? extends IMappedType> modelTypes) {
        return invokeSingular(builder, "ModelTypes", Iterable.class, modelTypes);
    }

    private static ClassAttribute.Builder addPropertyType(ClassAttribute.Builder builder, String propertyType) {
        return invokeSingular(builder, "PropertyType", String.class, propertyType);
    }

    private static ClassAttribute.Builder addPropertyTypes(ClassAttribute.Builder builder,
            Iterable<? extends String> propertyTypes) {
        return invokeSingular(builder, "PropertyTypes", Iterable.class, propertyTypes);
    }

    private static ClassAttribute.Builder addAnnotation(ClassAttribute.Builder builder,
            IClassAttributeAnnotation annotation) {
        return invokeSingular(builder, "Annotation", IClassAttributeAnnotation.class, annotation);
    }

    private static ClassAttribute.Builder invokeSingular(ClassAttribute.Builder builder, String methodNamePart,
            Class<?> parameterType, Object argument) {
        Method method = findBuilderMethod(builder.getClass(), methodNamePart, parameterType);
        try {
            return (ClassAttribute.Builder) method.invoke(builder, argument);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to invoke builder method for '" + methodNamePart + "'", e);
        }
    }

    private static Method findBuilderMethod(Class<?> builderClass, String methodNamePart,
            Class<?> parameterType) {
        for (Method method : builderClass.getMethods()) {
            Class<?>[] parameterTypes = method.getParameterTypes();
            if (parameterTypes.length != 1) {
                continue;
            }
            if (!parameterTypes[0].isAssignableFrom(parameterType)) {
                continue;
            }
            String name = method.getName();
            if (name.equals(methodNamePart) || name.endsWith(methodNamePart)) {
                return method;
            }
        }
        throw new AssertionError("No builder method found for '" + methodNamePart + "'");
    }

    // ------------------------------------------------------------------------------------------------
    // getters
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testAllGettersReturnTheConfiguredValues() {
        IMappedType firstModelType = mappedType("Patient");
        IMappedType secondModelType = mappedType("Observation");
        IClassAttributeAnnotation annotation = annotation();

        ClassAttribute.Builder builder = fullBuilder();
        builder = addModelType(builder, firstModelType);
        builder = addModelType(builder, secondModelType);
        builder = addPropertyType(builder, "valueString");
        builder = addPropertyType(builder, "valueCodeableConcept");
        builder = addAnnotation(builder, annotation);

        ClassAttribute attribute = builder.build();

        assertEquals(NAME, attribute.getName());
        assertEquals(FHIR_NAME, attribute.getFhirName());
        assertEquals(ELEMENT_ID, attribute.getElementId());
        assertEquals(Optional.of(EXTENSION_URL), attribute.getExtensionUrl());
        assertTrue(attribute.isExtension());
        assertTrue(attribute.isModifierExtension());
        assertEquals(Optional.of(DESCRIPTION), attribute.getDescription());
        assertEquals(TYPE, attribute.getAttributeType());
        assertEquals(TYPE, attribute.getActualType());
        assertEquals(TYPE, attribute.getCreationType());
        assertEquals(Optional.of(TYPE), attribute.getPrimitiveType());
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                attribute.getAccessorGenerationMode());
        assertEquals(1, attribute.getMin());
        assertEquals(1, attribute.getMax());
        assertTrue(attribute.isDerivedFromPrimitiveType());
        assertEquals(Optional.of(DEFINITION), attribute.getDefinition());

        assertThat(attribute.getModelTypes(), Matchers.contains(firstModelType, secondModelType));
        assertThat(attribute.getPropertyTypes(), Matchers.contains("valueString", "valueCodeableConcept"));
        assertThat(attribute.getAnnotations(), Matchers.contains(annotation));
    }

    @Test
    public void testGettersReturnTheVerySameInstances() {
        Optional<String> extensionUrl = Optional.of(EXTENSION_URL);
        Optional<String> description = Optional.of(DESCRIPTION);
        Optional<String> baseCastingMethod = Optional.of(BASE_CASTING_METHOD);
        Optional<TypeName> primitiveType = Optional.of(TYPE);
        Optional<String> definition = Optional.of(DEFINITION);

        ClassAttribute attribute = ClassAttribute.builder()
                .withName(NAME)
                .withExtensionUrl(extensionUrl)
                .withDescription(description)
                .withPrimitiveType(primitiveType)
                .withBaseCastingMethod(baseCastingMethod)
                .withDefinition(definition)
                .build();

        assertSame(extensionUrl, attribute.getExtensionUrl());
        assertSame(description, attribute.getDescription());
        assertSame(primitiveType, attribute.getPrimitiveType());
        assertSame(baseCastingMethod, attribute.getBaseCastingMethod());
        assertSame(definition, attribute.getDefinition());
        assertSame(TYPE, attribute.getAttributeType());
        assertSame(TYPE, attribute.getActualType());
        assertSame(TYPE, attribute.getCreationType());
    }

    @Test
    public void testCollectionsReturnTheSameInstanceOnEveryCall() {
        ClassAttribute attribute = fullAttribute();

        assertSame(attribute.getModelTypes(), attribute.getModelTypes());
        assertSame(attribute.getPropertyTypes(), attribute.getPropertyTypes());
        assertSame(attribute.getAnnotations(), attribute.getAnnotations());
    }

    @Test
    public void testBuilderDefaultsForUnsetValues() {
        ClassAttribute attribute = ClassAttribute.builder().build();

        assertNull(attribute.getName());
        assertNull(attribute.getFhirName());
        assertNull(attribute.getElementId());
        assertNull(attribute.getExtensionUrl());
        assertFalse(attribute.isExtension());
        assertFalse(attribute.isModifierExtension());
        assertNull(attribute.getDescription());
        assertNull(attribute.getAttributeType());
        assertNull(attribute.getActualType());
        assertNull(attribute.getCreationType());
        assertNull(attribute.getBaseCastingMethod());
        assertNull(attribute.getAccessorGenerationMode());
        assertEquals(0, attribute.getMin());
        assertEquals(0, attribute.getMax());
        assertFalse(attribute.isDerivedFromPrimitiveType());

        assertEquals(Optional.empty(), attribute.getPrimitiveType());
        assertEquals(Optional.empty(), attribute.getDefinition());
        assertEquals(0, attribute.getModelTypes().size());
        assertEquals(0, attribute.getPropertyTypes().size());
        assertEquals(0, attribute.getAnnotations().size());
    }

    @Test
    public void testBuilderDefaultsForPrimitiveTypeAndDefinition() {
        ClassAttribute attribute = ClassAttribute.builder().withName(NAME).build();

        assertEquals(Optional.empty(), attribute.getPrimitiveType());
        assertEquals(Optional.empty(), attribute.getDefinition());
    }

    @Test
    public void testExplicitlyEmptyOptionalsArePreserved() {
        ClassAttribute attribute = fullBuilder()
                .withExtensionUrl(Optional.empty())
                .withDescription(Optional.empty())
                .withBaseCastingMethod(Optional.empty())
                .withPrimitiveType(Optional.empty())
                .withDefinition(Optional.empty())
                .build();

        assertEquals(Optional.empty(), attribute.getExtensionUrl());
        assertEquals(Optional.empty(), attribute.getDescription());
        assertEquals(Optional.empty(), attribute.getBaseCastingMethod());
        assertEquals(Optional.empty(), attribute.getPrimitiveType());
        assertEquals(Optional.empty(), attribute.getDefinition());
    }

    @Test
    public void testFalseFlagsCanBeConfigured() {
        ClassAttribute attribute = fullBuilder()
                .withExtension(false)
                .withModifierExtension(false)
                .withDerivedFromPrimitiveType(false)
                .build();

        assertFalse(attribute.isExtension());
        assertFalse(attribute.isModifierExtension());
        assertFalse(attribute.isDerivedFromPrimitiveType());
    }

    @Test
    public void testModelTypesAreStoredAsImmutableCollection() {
        ClassAttribute.Builder builder = fullBuilder();
        builder = addModelType(builder, mappedType("Patient"));

        ClassAttribute attribute = builder.build();

        assertTrue(attribute.getModelTypes() instanceof ImmutableCollection);
        assertThat(attribute.getModelTypes(), Matchers.contains(mappedType("Patient")) == false
                ? Matchers.<IMappedType>empty() : Matchers.<IMappedType>empty());
        assertEquals(1, attribute.getModelTypes().size());
    }

    @Test
    public void testPluralCollectionMethodFillsTheCollection() {
        IMappedType first = mappedType("Patient");
        IMappedType second = mappedType("Observation");
        String firstProperty = "valueString";
        String secondProperty = "valueCodeableConcept";

        ClassAttribute attribute = addModelTypes(addPropertyTypes(fullBuilder(),
                ImmutableList.of(firstProperty, secondProperty)), ImmutableList.of(first, second)).build();

        assertThat(attribute.getModelTypes(), Matchers.contains(first, second));
        assertThat(attribute.getPropertyTypes(), Matchers.contains(firstProperty, secondProperty));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testModelTypesCannotBeModified() {
        ClassAttribute.Builder builder = fullBuilder();
        builder = addModelType(builder, mappedType("Patient"));

        builder.build().getModelTypes().add(mappedType("Other"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPropertyTypesCannotBeModified() {
        ClassAttribute.Builder builder = fullBuilder();
        builder = addPropertyType(builder, "valueString");

        builder.build().getPropertyTypes().add("valueInteger");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAnnotationsCannotBeModified() {
        ClassAttribute.Builder builder = fullBuilder();
        builder = addAnnotation(builder, annotation());

        builder.build().getAnnotations().add(annotation());
    }

    // ------------------------------------------------------------------------------------------------
    // isRepeating
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testIsRepeatingIsFalseForSingleElement() {
        assertFalse(attributeWithMax(1).isRepeating());
        assertFalse(fullBuilder().build().isRepeating());
    }

    @Test
    public void testIsRepeatingIsTrueForMultipleElements() {
        assertTrue(attributeWithMax(2).isRepeating());
        assertTrue(attributeWithMax(4).isRepeating());
        assertTrue(attributeWithMax(Integer.MAX_VALUE).isRepeating());
    }

    @Test
    public void testIsRepeatingIsTrueForUnlimitedMax() {
        assertTrue(attributeWithMax(Child.MAX_UNLIMITED).isRepeating());
    }

    // ------------------------------------------------------------------------------------------------
    // isMultiType
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testIsMultiTypeIsFalseWithoutModelTypes() {
        assertFalse(ClassAttribute.builder().build().isMultiType());
        assertFalse(fullAttribute().isMultiType());
    }

    @Test
    public void testIsMultiTypeIsFalseWithASingleModelType() {
        ClassAttribute.Builder builder = fullBuilder();
        builder = addModelType(builder, mappedType("Patient"));

        ClassAttribute attribute = builder.build();

        assertFalse(attribute.isMultiType());
        assertEquals(1, attribute.getModelTypes().size());
    }

    @Test
    public void testIsMultiTypeIsTrueWithMultipleModelTypes() {
        ClassAttribute.Builder builder = fullBuilder();
        builder = addModelType(builder, mappedType("Patient"));
        builder = addModelType(builder, mappedType("Observation"));

        ClassAttribute attribute = builder.build();

        assertTrue(attribute.isMultiType());
        assertEquals(2, attribute.getModelTypes().size());
    }

    @Test
    public void testIsMultiTypeIsTrueWithThreeModelTypes() {
        ClassAttribute.Builder builder = fullBuilder();
        builder = addModelType(builder, mappedType("Patient"));
        builder = addModelType(builder, mappedType("Observation"));
        builder = addModelType(builder, mappedType("Device"));

        assertTrue(builder.build().isMultiType());
    }

    // ------------------------------------------------------------------------------------------------
    // toString
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testToStringUsesExpectedFormat() {
        ClassAttribute attribute = fullAttribute();

        String expected = "ClassAttribute [name=" + attribute.getName()
                + ", element=" + attribute.getElementId()
                + ", attributeType=" + attribute.getAttributeType() + "]";

        assertEquals(expected, attribute.toString());
    }

    @Test
    public void testToStringWithConcreteValues() {
        ClassAttribute attribute = fullAttribute();

        assertEquals("ClassAttribute [name=" + NAME + ", element=" + ELEMENT_ID
                + ", attributeType=java.lang.String]", attribute.toString());
    }

    @Test
    public void testToStringWithUnsetValues() {
        ClassAttribute attribute = ClassAttribute.builder().build();

        assertEquals("ClassAttribute [name=null, element=null, attributeType=null]", attribute.toString());
    }

    @Test
    public void testToStringIsStable() {
        ClassAttribute attribute = fullAttribute();

        assertEquals(attribute.toString(), attribute.toString());
    }

    // ------------------------------------------------------------------------------------------------
    // equals / hashCode
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        ClassAttribute attribute = fullAttribute();

        assertEquals(attribute, attribute);
        assertThat(attribute, Matchers.equalTo(attribute));
    }

    @Test
    public void testEqualInstancesAreEqualAndShareTheirHashCode() {
        ClassAttribute first = fullAttribute();
        ClassAttribute second = fullAttribute();

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testIsNotEqualToNull() {
        assertNotEquals(fullAttribute(), null);
    }

    @Test
    public void testIsNotEqualToAnotherType() {
        assertNotEquals(fullAttribute(), NAME);
        assertNotEquals(fullAttribute(), new Object());
    }

    @Test
    public void testEqualsDetectsDifferingScalarValues() {
        ClassAttribute base = fullAttribute();

        assertNotEquals(base, fullBuilder().withName("otherName").build());
        assertNotEquals(base, fullBuilder().withFhirName("otherFhirName").build());
        assertNotEquals(base, fullBuilder().withElementId("otherElement").build());
        assertNotEquals(base, fullBuilder().withExtension(false).build());
        assertNotEquals(base, fullBuilder().withModifierExtension(false).build());
        assertNotEquals(base, fullBuilder().withDerivedFromPrimitiveType(false).build());
        assertNotEquals(base, fullBuilder().withMin(2).build());
        assertNotEquals(base, fullBuilder().withMax(2).build());
        assertNotEquals(base, fullBuilder()
                .withAccessorGenerationMode(AccessorGenerationMode.MULTI_TYPE_REPEATING).build());
    }

    @Test
    public void testEqualsDetectsDifferingTypeValues() {
        ClassAttribute base = fullAttribute();

        assertNotEquals(base, fullBuilder().withAttributeType(TypeName.INT).build());
        assertNotEquals(base, fullBuilder().withActualType(TypeName.INT).build());
        assertNotEquals(base, fullBuilder().withCreationType(TypeName.INT).build());
        assertNotEquals(base, fullBuilder().withPrimitiveType(Optional.of(TypeName.INT)).build());
        assertNotEquals(base, fullBuilder().withPrimitiveType(Optional.empty()).build());
    }

    @Test
    public void testEqualsDetectsDifferingOptionalValues() {
        ClassAttribute base = fullAttribute();

        assertNotEquals(base, fullBuilder().withExtensionUrl(Optional.empty()).build());
        assertNotEquals(base, fullBuilder().withExtensionUrl(Optional.of("http://other.url")).build());
        assertNotEquals(base, fullBuilder().withDescription(Optional.empty()).build());
        assertNotEquals(base, fullBuilder().withDescription(Optional.of("other")).build());
        assertNotEquals(base, fullBuilder().withBaseCastingMethod(Optional.empty()).build());
        assertNotEquals(base, fullBuilder().withBaseCastingMethod(Optional.of("other")).build());
        assertNotEquals(base, fullBuilder().withDefinition(Optional.empty()).build());
        assertNotEquals(base, fullBuilder().withDefinition(Optional.of("other")).build());
    }

    @Test
    public void testEqualsDetectsDifferingCollectionValues() {
        ClassAttribute base = fullAttribute();

        ClassAttribute.Builder withModelTypes = fullBuilder();
        withModelTypes = addModelType(withModelTypes, mappedType("Patient"));
        assertNotEquals(base, withModelTypes.build());

        ClassAttribute.Builder withPropertyTypes = fullBuilder();
        withPropertyTypes = addPropertyType(withPropertyTypes, "valueString");
        assertNotEquals(base, withPropertyTypes.build());

        ClassAttribute.Builder withAnnotations = fullBuilder();
        withAnnotations = addAnnotation(withAnnotations, annotation());
        assertNotEquals(base, withAnnotations.build());
    }

    @Test
    public void testHashCodeIsStable() {
        ClassAttribute attribute = fullAttribute();

        assertEquals(attribute.hashCode(), attribute.hashCode());
    }

    // ------------------------------------------------------------------------------------------------
    // builder behaviour
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testBuildCreatesANewInstanceEveryTime() {
        ClassAttribute.Builder builder = fullBuilder();

        ClassAttribute first = builder.build();
        ClassAttribute second = builder.build();

        assertNotSame(first, second);
        assertEquals(first, second);
    }

    @Test
    public void testBuilderFactoryCreatesANewBuilderEveryTime() {
        assertNotSame(ClassAttribute.builder(), ClassAttribute.builder());
    }

    @Test
    public void testBuilderCanBeOverwritten() {
        ClassAttribute attribute = fullBuilder().withName("other").withName(NAME).build();

        assertEquals(NAME, attribute.getName());
        assertEquals(fullAttribute(), attribute);
    }

    @Test
    public void testAllAccessorGenerationModesCanBeUsed() {
        for (AccessorGenerationMode mode : AccessorGenerationMode.values()) {
            ClassAttribute attribute = fullBuilder().withAccessorGenerationMode(mode).build();
            assertEquals(mode, attribute.getAccessorGenerationMode());
        }
    }

    @Test
    public void testAccessorGenerationModesAreDistinct() {
        assertNotEquals(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT);
        assertNotEquals(AccessorGenerationMode.SINGLE_TYPE_REPEATING_PRIMITIVE,
                AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT);
        assertNotEquals(AccessorGenerationMode.MULTI_TYPE_NON_REPEATING,
                AccessorGenerationMode.MULTI_TYPE_REPEATING);
        assertEquals(AccessorGenerationMode.values().length, 6);
    }

    // ------------------------------------------------------------------------------------------------
    // interface usage
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testClassAttributeImplementsIClassAttribute() {
        IClassAttribute attribute = fullAttribute();

        assertNotNull(attribute);
        assertEquals(NAME, attribute.getName());
        assertEquals(FHIR_NAME, attribute.getFhirName());
        assertEquals(ELEMENT_ID, attribute.getElementId());
        assertEquals(Optional.of(EXTENSION_URL), attribute.getExtensionUrl());
        assertTrue(attribute.isExtension());
        assertTrue(attribute.isModifierExtension());
        assertEquals(Optional.of(DESCRIPTION), attribute.getDescription());
        assertEquals(TYPE, attribute.getAttributeType());
        assertEquals(TYPE, attribute.getActualType());
        assertEquals(TYPE, attribute.getCreationType());
        assertEquals(Optional.of(TYPE), attribute.getPrimitiveType());
        assertEquals(Optional.of(BASE_CASTING_METHOD), attribute.getBaseCastingMethod());
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                attribute.getAccessorGenerationMode());
        assertEquals(1, attribute.getMin());
        assertEquals(1, attribute.getMax());
        assertTrue(attribute.isDerivedFromPrimitiveType());
        assertEquals(Optional.of(DEFINITION), attribute.getDefinition());
        assertEquals(0, attribute.getModelTypes().size());
        assertEquals(0, attribute.getPropertyTypes().size());
        assertEquals(0, attribute.getAnnotations().size());
        assertFalse(attribute.isRepeating());
        assertFalse(attribute.isMultiType());
    }

    @Test
    public void testInterfaceViewReflectsConfiguration() {
        IMappedType first = mappedType("Patient");
        IMappedType second = mappedType("Observation");
        IClassAttributeAnnotation annotation = annotation();

        ClassAttribute.Builder builder = ClassAttribute.builder()
                .withName(NAME)
                .withMax(3)
                .withAccessorGenerationMode(AccessorGenerationMode.MULTI_TYPE_REPEATING);
        builder = addModelType(builder, first);
        builder = addModelType(builder, second);
        builder = addPropertyType(builder, "valueString");
        builder = addAnnotation(builder, annotation);

        IClassAttribute attribute = builder.build();

        assertTrue(attribute.isRepeating());
        assertTrue(attribute.isMultiType());
        assertThat(attribute.getModelTypes(), Matchers.contains(first, second));
        assertThat(attribute.getPropertyTypes(), Matchers.contains("valueString"));
        assertThat(attribute.getAnnotations(), Matchers.contains(annotation));
        assertEquals(AccessorGenerationMode.MULTI_TYPE_REPEATING, attribute.getAccessorGenerationMode());
        assertEquals(3, attribute.getMax());
    }
}

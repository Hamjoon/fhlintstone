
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

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.fhir.ClassAnnotation;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link TypeInformation}.
 */
public class TypeInformationTest {

    private static final URI PATIENT_URI = URI.create("http://hl7.org/fhir/StructureDefinition/patient");
    private static final URI OBSERVATION_URI = URI.create("http://hl7.org/fhir/StructureDefinition/observation");
    private static final String DEFINITION_NAME = "Patient";

    /** Shared resource instance so that equals()/hashCode() based tests can be deterministic. */
    private static final IBaseResource SHARED_RESOURCE = Mockito.mock(IBaseResource.class);

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ITypeAttribute newAttribute(final String javaName, final String fhirName) {
        final ITypeAttribute attribute = Mockito.mock(ITypeAttribute.class);
        Mockito.when(attribute.getJavaName()).thenReturn(javaName);
        Mockito.when(attribute.getFhirName()).thenReturn(fhirName);
        return attribute;
    }

    private static ITypeFixedValue newFixedValue(final String elementId, final String path, final String localName) {
        final ITypeFixedValue fixedValue = Mockito.mock(ITypeFixedValue.class);
        Mockito.when(fixedValue.getElementId()).thenReturn(elementId);
        Mockito.when(fixedValue.getElementPath()).thenReturn(path);
        Mockito.when(fixedValue.getLocalName()).thenReturn(localName);
        return fixedValue;
    }

    private static TypeInformation minimalTypeInformation() {
        return TypeInformation.builder()
                .withResourceURI(PATIENT_URI)
                .withDefinitionName(DEFINITION_NAME)
                .withGenerated(false)
                .withTypeName(TypeName.get(String.class))
                .build();
    }

    private static TypeInformation fullyPopulated(final IBaseResource resource) {
        return TypeInformation.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(resource)
                .withElementId(Optional.of(DEFINITION_NAME))
                .withGenerated(true)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName(DEFINITION_NAME)
                .withDescription(Optional.of("The patient resource"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withParentTypeName(Optional.of(TypeName.get(Object.class)))
                .build();
    }

    private static void assertCannotAdd(final List<?> list, final Object element) {
        try {
            list.add(element);
            fail("Expected an UnsupportedOperationException for an immutable list.");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // builder / scalar properties
    // ------------------------------------------------------------------

    @Test
    public void builderSetsAllScalarProperties() {
        final TypeInformation typeInformation = fullyPopulated(SHARED_RESOURCE);

        assertEquals(PATIENT_URI, typeInformation.getResourceURI());
        assertSame(SHARED_RESOURCE, typeInformation.getResource());
        assertEquals(Optional.of(DEFINITION_NAME), typeInformation.getElementId());
        assertTrue(typeInformation.isGenerated());
        assertEquals(TypeName.get(String.class), typeInformation.getTypeName());
        assertEquals(DEFINITION_NAME, typeInformation.getDefinitionName());
        assertEquals(Optional.of("The patient resource"), typeInformation.getDescription());
        assertEquals(Optional.of(ClassAnnotation.RESOURCE), typeInformation.getClassAnnotation());
        assertEquals(Optional.of(TypeName.get(Object.class)), typeInformation.getParentTypeName());
    }

    @Test
    public void builderDefaultsAreEmptyOptionalsAndNotGenerated() {
        final TypeInformation typeInformation = TypeInformation.builder().build();

        assertNull(typeInformation.getResourceURI());
        assertNull(typeInformation.getResource());
        assertEquals(Optional.empty(), typeInformation.getElementId());
        assertFalse(typeInformation.isGenerated());
        assertNull(typeInformation.getTypeName());
        assertNull(typeInformation.getDefinitionName());
        assertEquals(Optional.empty(), typeInformation.getDescription());
        assertEquals(Optional.empty(), typeInformation.getClassAnnotation());
        assertEquals(Optional.empty(), typeInformation.getTopLevelConfiguration());
        assertEquals(Optional.empty(), typeInformation.getNestedConfiguration());
        assertEquals(Optional.empty(), typeInformation.getParentTypeName());
    }

    @Test
    public void fluentSettersAllowOverwritingPreviouslySetValues() {
        final TypeInformation typeInformation = TypeInformation.builder()
                .withResourceURI(OBSERVATION_URI)
                .withResourceURI(PATIENT_URI)
                .withDefinitionName("Observation")
                .withDefinitionName(DEFINITION_NAME)
                .withGenerated(true)
                .withGenerated(false)
                .withElementId(Optional.of("first"))
                .withElementId(Optional.of("second"))
                .build();

        assertEquals(PATIENT_URI, typeInformation.getResourceURI());
        assertEquals(DEFINITION_NAME, typeInformation.getDefinitionName());
        assertFalse(typeInformation.isGenerated());
        assertEquals(Optional.of("second"), typeInformation.getElementId());
    }

    @Test
    public void getResourceReturnsNullIfNothingWasProvided() {
        final TypeInformation typeInformation = TypeInformation.builder()
                .withDefinitionName(DEFINITION_NAME)
                .build();

        assertNull(typeInformation.getResource());
    }

    @Test
    public void getElementIdSupportsExplicitEmptyOptional() {
        final TypeInformation typeInformation = TypeInformation.builder()
                .withElementId(Optional.empty())
                .build();

        assertEquals(Optional.empty(), typeInformation.getElementId());
        assertFalse(typeInformation.getElementId().isPresent());
    }

    @Test
    public void getDescriptionSupportsExplicitEmptyOptional() {
        final TypeInformation typeInformation = TypeInformation.builder()
                .withDescription(Optional.empty())
                .build();

        assertEquals(Optional.empty(), typeInformation.getDescription());
    }

    @Test
    public void classAnnotationGetterReturnsEveryEnumConstant() {
        for (final ClassAnnotation annotation : ClassAnnotation.values()) {
            final TypeInformation typeInformation = TypeInformation.builder()
                    .withClassAnnotation(Optional.of(annotation))
                    .build();

            assertEquals(Optional.of(annotation), typeInformation.getClassAnnotation());
            assertThat(typeInformation.getClassAnnotation(), Matchers.contains(annotation));
        }
    }

    @Test
    public void topLevelConfigurationIsEmptyByDefault() {
        final TypeInformation typeInformation = minimalTypeInformation();

        assertEquals(Optional.empty(), typeInformation.getTopLevelConfiguration());
        assertFalse(typeInformation.getTopLevelConfiguration().isPresent());
    }

    @Test
    public void nestedConfigurationIsEmptyByDefault() {
        final TypeInformation typeInformation = minimalTypeInformation();

        assertEquals(Optional.empty(), typeInformation.getNestedConfiguration());
        assertFalse(typeInformation.getNestedConfiguration().isPresent());
    }

    @Test
    public void parentTypeNameSupportsExplicitEmptyOptional() {
        final TypeInformation typeInformation = TypeInformation.builder()
                .withParentTypeName(Optional.empty())
                .build();

        assertEquals(Optional.empty(), typeInformation.getParentTypeName());
    }

    @Test
    public void typeNameGetterReturnsProvidedTypeName() {
        final TypeInformation typeInformation = TypeInformation.builder()
                .withTypeName(TypeName.get(Integer.class))
                .build();

        assertEquals(TypeName.get(Integer.class), typeInformation.getTypeName());
        assertEquals("java.lang.Integer", typeInformation.getTypeName().toString());
    }

    @Test
    public void generatedFlagCanBeEnabled() {
        final TypeInformation typeInformation = TypeInformation.builder()
                .withGenerated(true)
                .build();

        assertTrue(typeInformation.isGenerated());
    }

    // ------------------------------------------------------------------
    // attributes
    // ------------------------------------------------------------------

    @Test
    public void attributesAreEmptyByDefault() {
        final TypeInformation typeInformation = minimalTypeInformation();

        assertEquals(0, typeInformation.getAttributes().size());
        assertThat(typeInformation.getAttributes(), Matchers.instanceOf(ImmutableList.class));
        assertThat(typeInformation.getAttributes(), Matchers.empty());
    }

    @Test
    public void addAttributeMakesAttributeAvailable() {
        final TypeInformation typeInformation = minimalTypeInformation();
        final ITypeAttribute attribute = newAttribute("name", "Patient.name");

        typeInformation.addAttribute(attribute);

        assertEquals(1, typeInformation.getAttributes().size());
        assertSame(attribute, typeInformation.getAttributes().get(0));
        assertEquals("name", typeInformation.getAttributes().get(0).getJavaName());
        assertEquals("Patient.name", typeInformation.getAttributes().get(0).getFhirName());
    }

    @Test
    public void addAttributesKeepsInsertionOrder() {
        final TypeInformation typeInformation = minimalTypeInformation();
        final ITypeAttribute first = newAttribute("id", "Patient.id");
        final ITypeAttribute second = newAttribute("gender", "Patient.gender");
        final ITypeAttribute third = newAttribute("birthDate", "Patient.birthDate");

        typeInformation.addAttribute(first);
        typeInformation.addAttribute(second);
        typeInformation.addAttribute(third);

        assertThat(typeInformation.getAttributes(),
                Matchers.contains(first, second, third));
    }

    @Test
    public void attributeListIsImmutable() {
        final TypeInformation typeInformation = minimalTypeInformation();
        typeInformation.addAttribute(newAttribute("name", "Patient.name"));

        assertCannotAdd(typeInformation.getAttributes(), newAttribute("other", "Patient.other"));
    }

    @Test
    public void getAttributesReturnsADefensiveCopy() {
        final TypeInformation typeInformation = minimalTypeInformation();
        final ITypeAttribute attribute = newAttribute("name", "Patient.name");
        typeInformation.addAttribute(attribute);

        final ImmutableList<ITypeAttribute> snapshot = typeInformation.getAttributes();
        typeInformation.addAttribute(newAttribute("gender", "Patient.gender"));

        assertEquals(1, snapshot.size());
        assertEquals(2, typeInformation.getAttributes().size());
    }

    // ------------------------------------------------------------------
    // fixed values
    // ------------------------------------------------------------------

    @Test
    public void fixedValuesAreEmptyByDefault() {
        final TypeInformation typeInformation = minimalTypeInformation();

        assertEquals(0, typeInformation.getFixedValues().size());
        assertThat(typeInformation.getFixedValues(), Matchers.instanceOf(ImmutableList.class));
    }

    @Test
    public void addFixedValueMakesFixedValueAvailable() {
        final TypeInformation typeInformation = minimalTypeInformation();
        final ITypeFixedValue fixedValue = newFixedValue("Patient.name.family", "Patient.name.family", "family");

        typeInformation.addFixedValue(fixedValue);

        assertEquals(1, typeInformation.getFixedValues().size());
        assertSame(fixedValue, typeInformation.getFixedValues().get(0));
        assertEquals("Patient.name.family", typeInformation.getFixedValues().get(0).getElementPath());
    }

    @Test
    public void addFixedValuesKeepsInsertionOrder() {
        final TypeInformation typeInformation = minimalTypeInformation();
        final ITypeFixedValue first = newFixedValue("a", "a.path", "a");
        final ITypeFixedValue second = newFixedValue("b", "b.path", "b");

        typeInformation.addFixedValue(first);
        typeInformation.addFixedValue(second);

        assertThat(typeInformation.getFixedValues(), Matchers.contains(first, second));
    }

    @Test
    public void fixedValueListIsImmutable() {
        final TypeInformation typeInformation = minimalTypeInformation();
        typeInformation.addFixedValue(newFixedValue("a", "a.path", "a"));

        assertCannotAdd(typeInformation.getFixedValues(), newFixedValue("b", "b.path", "b"));
    }

    @Test
    public void getFixedValuesReturnsADefensiveCopy() {
        final TypeInformation typeInformation = minimalTypeInformation();
        typeInformation.addFixedValue(newFixedValue("a", "a.path", "a"));

        final ImmutableList<ITypeFixedValue> snapshot = typeInformation.getFixedValues();
        typeInformation.addFixedValue(newFixedValue("b", "b.path", "b"));

        assertEquals(1, snapshot.size());
        assertEquals(2, typeInformation.getFixedValues().size());
    }

    // ------------------------------------------------------------------
    // nested types
    // ------------------------------------------------------------------

    @Test
    public void nestedTypesAreEmptyByDefault() {
        final TypeInformation typeInformation = minimalTypeInformation();

        assertEquals(0, typeInformation.getNestedTypes().size());
        assertThat(typeInformation.getNestedTypes(), Matchers.instanceOf(ImmutableList.class));
    }

    @Test
    public void addNestedTypeMakesNestedTypeAvailable() {
        final TypeInformation parent = minimalTypeInformation();
        final TypeInformation child = TypeInformation.builder()
                .withResourceURI(OBSERVATION_URI)
                .withDefinitionName("HumanName")
                .withTypeName(TypeName.get(String.class))
                .withGenerated(true)
                .build();
        child.addAttribute(newAttribute("family", "HumanName.family"));

        parent.addNestedType(child);

        assertEquals(1, parent.getNestedTypes().size());
        assertSame(child, parent.getNestedTypes().get(0));
        assertEquals("HumanName", parent.getNestedTypes().get(0).getDefinitionName());
        assertEquals(1, parent.getNestedTypes().get(0).getAttributes().size());
    }

    @Test
    public void addNestedTypesKeepsInsertionOrder() {
        final TypeInformation parent = minimalTypeInformation();
        final TypeInformation first = TypeInformation.builder().withDefinitionName("First").build();
        final TypeInformation second = TypeInformation.builder().withDefinitionName("Second").build();

        parent.addNestedType(first);
        parent.addNestedType(second);

        assertThat(parent.getNestedTypes(), Matchers.contains(first, second));
    }

    @Test
    public void nestedTypeListIsImmutable() {
        final TypeInformation parent = minimalTypeInformation();
        parent.addNestedType(TypeInformation.builder().withDefinitionName("First").build());

        assertCannotAdd(parent.getNestedTypes(),
                TypeInformation.builder().withDefinitionName("Second").build());
    }

    @Test
    public void getNestedTypesReturnsADefensiveCopy() {
        final TypeInformation parent = minimalTypeInformation();
        parent.addNestedType(TypeInformation.builder().withDefinitionName("First").build());

        final ImmutableList<ITypeInformation> snapshot = parent.getNestedTypes();
        parent.addNestedType(TypeInformation.builder().withDefinitionName("Second").build());

        assertEquals(1, snapshot.size());
        assertEquals(2, parent.getNestedTypes().size());
    }

    // ------------------------------------------------------------------
    // independence of the collections
    // ------------------------------------------------------------------

    @Test
    public void allCollectionsAreIndependentlyMaintained() {
        final TypeInformation typeInformation = minimalTypeInformation();

        typeInformation.addAttribute(newAttribute("name", "Patient.name"));
        typeInformation.addFixedValue(newFixedValue("a", "a.path", "a"));
        typeInformation.addNestedType(TypeInformation.builder().withDefinitionName("Nested").build());

        assertEquals(1, typeInformation.getAttributes().size());
        assertEquals(1, typeInformation.getFixedValues().size());
        assertEquals(1, typeInformation.getNestedTypes().size());
    }

    @Test
    public void emptyCollectionsStayEmptyWithoutAnyModification() {
        final TypeInformation typeInformation = minimalTypeInformation();

        assertThat(typeInformation.getAttributes(), Matchers.empty());
        assertThat(typeInformation.getFixedValues(), Matchers.empty());
        assertThat(typeInformation.getNestedTypes(), Matchers.empty());
        assertThat(typeInformation.getAttributes(), Matchers.not(Matchers.sameInstance(
                typeInformation.getFixedValues())));
    }

    // ------------------------------------------------------------------
    // access through the interface
    // ------------------------------------------------------------------

    @Test
    public void typeInformationIsAccessibleThroughItsInterface() {
        final ITypeInformation typeInformation = minimalTypeInformation();
        final ITypeAttribute attribute = newAttribute("name", "Patient.name");
        final ITypeFixedValue fixedValue = newFixedValue("a", "a.path", "a");
        final TypeInformation nested = TypeInformation.builder().withDefinitionName("Nested").build();

        ((TypeInformation) typeInformation).addAttribute(attribute);
        ((TypeInformation) typeInformation).addFixedValue(fixedValue);
        ((TypeInformation) typeInformation).addNestedType(nested);

        assertEquals(PATIENT_URI, typeInformation.getResourceURI());
        assertEquals(DEFINITION_NAME, typeInformation.getDefinitionName());
        assertEquals(TypeName.get(String.class), typeInformation.getTypeName());
        assertFalse(typeInformation.isGenerated());
        assertEquals(Optional.empty(), typeInformation.getElementId());
        assertEquals(Optional.empty(), typeInformation.getDescription());
        assertEquals(Optional.empty(), typeInformation.getClassAnnotation());
        assertEquals(Optional.empty(), typeInformation.getTopLevelConfiguration());
        assertEquals(Optional.empty(), typeInformation.getNestedConfiguration());
        assertEquals(Optional.empty(), typeInformation.getParentTypeName());
        assertThat(typeInformation.getAttributes(), Matchers.contains(attribute));
        assertThat(typeInformation.getFixedValues(), Matchers.contains(fixedValue));
        assertThat(typeInformation.getNestedTypes(), Matchers.contains((ITypeInformation) nested));
    }

    // ------------------------------------------------------------------
    // equals / hashCode
    // ------------------------------------------------------------------

    @Test
    public void equalsIsReflexive() {
        final TypeInformation typeInformation = fullyPopulated(SHARED_RESOURCE);

        assertEquals(typeInformation, typeInformation);
        assertEquals(typeInformation, fullyPopulated(SHARED_RESOURCE));
        assertEquals(typeInformation.hashCode(), fullyPopulated(SHARED_RESOURCE).hashCode());
    }

    @Test
    public void equalsIsFalseForNullAndForeignTypes() {
        final TypeInformation typeInformation = fullyPopulated(SHARED_RESOURCE);

        assertNotEquals(typeInformation, null);
        assertNotEquals(typeInformation, "Patient");
    }

    @Test
    public void equalsIsFalseForADifferentDefinitionName() {
        final TypeInformation left = fullyPopulated(SHARED_RESOURCE);
        final TypeInformation right = TypeInformation.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(SHARED_RESOURCE)
                .withElementId(Optional.of(DEFINITION_NAME))
                .withGenerated(true)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName("Observation")
                .withDescription(Optional.of("The patient resource"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withParentTypeName(Optional.of(TypeName.get(Object.class)))
                .build();

        assertNotEquals(left, right);
    }

    @Test
    public void equalsIsFalseForADifferentResourceURI() {
        final TypeInformation left = fullyPopulated(SHARED_RESOURCE);
        final TypeInformation right = TypeInformation.builder()
                .withResourceURI(OBSERVATION_URI)
                .withResource(SHARED_RESOURCE)
                .withElementId(Optional.of(DEFINITION_NAME))
                .withGenerated(true)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName(DEFINITION_NAME)
                .withDescription(Optional.of("The patient resource"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withParentTypeName(Optional.of(TypeName.get(Object.class)))
                .build();

        assertNotEquals(left, right);
    }

    @Test
    public void equalsIsFalseForADifferentResource() {
        final TypeInformation left = fullyPopulated(SHARED_RESOURCE);
        final TypeInformation right = fullyPopulated(Mockito.mock(IBaseResource.class));

        assertNotEquals(left, right);
    }

    @Test
    public void equalsIsFalseForADifferentGeneratedFlag() {
        final TypeInformation left = fullyPopulated(SHARED_RESOURCE);
        final TypeInformation right = TypeInformation.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(SHARED_RESOURCE)
                .withElementId(Optional.of(DEFINITION_NAME))
                .withGenerated(false)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName(DEFINITION_NAME)
                .withDescription(Optional.of("The patient resource"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withParentTypeName(Optional.of(TypeName.get(Object.class)))
                .build();

        assertNotEquals(left, right);
    }

    @Test
    public void equalsIsFalseForADifferentTypeName() {
        final TypeInformation left = fullyPopulated(SHARED_RESOURCE);
        final TypeInformation right = TypeInformation.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(SHARED_RESOURCE)
                .withElementId(Optional.of(DEFINITION_NAME))
                .withGenerated(true)
                .withTypeName(TypeName.get(Integer.class))
                .withDefinitionName(DEFINITION_NAME)
                .withDescription(Optional.of("The patient resource"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withParentTypeName(Optional.of(TypeName.get(Object.class)))
                .build();

        assertNotEquals(left, right);
    }

    @Test
    public void equalsIsFalseForADifferentElementId() {
        final TypeInformation left = fullyPopulated(SHARED_RESOURCE);
        final TypeInformation right = TypeInformation.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(SHARED_RESOURCE)
                .withElementId(Optional.of("Other"))
                .withGenerated(true)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName(DEFINITION_NAME)
                .withDescription(Optional.of("The patient resource"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withParentTypeName(Optional.of(TypeName.get(Object.class)))
                .build();

        assertNotEquals(left, right);
    }

    @Test
    public void equalsIsFalseForADifferentDescription() {
        final TypeInformation left = fullyPopulated(SHARED_RESOURCE);
        final TypeInformation right = TypeInformation.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(SHARED_RESOURCE)
                .withElementId(Optional.of(DEFINITION_NAME))
                .withGenerated(true)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName(DEFINITION_NAME)
                .withDescription(Optional.of("Another description"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withParentTypeName(Optional.of(TypeName.get(Object.class)))
                .build();

        assertNotEquals(left, right);
    }

    @Test
    public void equalsIsFalseForADifferentClassAnnotation() {
        final TypeInformation left = fullyPopulated(SHARED_RESOURCE);
        final TypeInformation right = TypeInformation.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(SHARED_RESOURCE)
                .withElementId(Optional.of(DEFINITION_NAME))
                .withGenerated(true)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName(DEFINITION_NAME)
                .withDescription(Optional.of("The patient resource"))
                .withClassAnnotation(Optional.of(ClassAnnotation.DATATYPE))
                .withParentTypeName(Optional.of(TypeName.get(Object.class)))
                .build();

        assertNotEquals(left, right);
    }

    @Test
    public void equalsIsFalseForADifferentParentTypeName() {
        final TypeInformation left = fullyPopulated(SHARED_RESOURCE);
        final TypeInformation right = TypeInformation.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(SHARED_RESOURCE)
                .withElementId(Optional.of(DEFINITION_NAME))
                .withGenerated(true)
                .withTypeName(TypeName.get(String.class))
                .withDefinitionName(DEFINITION_NAME)
                .withDescription(Optional.of("The patient resource"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withParentTypeName(Optional.of(TypeName.get(String.class)))
                .build();

        assertNotEquals(left, right);
    }

    @Test
    public void hashCodeIsStableForUnmodifiedInstances() {
        final TypeInformation first = minimalTypeInformation();
        final TypeInformation second = minimalTypeInformation();

        final int firstHash = first.hashCode();
        final int secondHash = second.hashCode();

        assertEquals(firstHash, secondHash);
        assertEquals(firstHash, first.hashCode());
    }

    @Test
    public void toStringIsAvailable() {
        final TypeInformation typeInformation = minimalTypeInformation();

        assertNotNull(typeInformation.toString());
    }
}

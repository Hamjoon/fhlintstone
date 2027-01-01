package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.fhir.ClassAnnotation;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link TypeInformation}.
 */
public class TypeInformationTest {

    private static final URI PATIENT_URI =
            URI.create("https://www.fhir.org/guides/ragent/StructureDefinition-de-patient");

    private static TypeInformation.Builder minimalBuilder() {
        return TypeInformation.builder();
    }

    @Test
    public void testBuilderWithoutAnyValuesUsesDefaults() {
        TypeInformation typeInformation = minimalBuilder().build();

        assertNull(typeInformation.getResourceURI());
        assertNull(typeInformation.getResource());
        assertNull(typeInformation.getTypeName());
        assertNull(typeInformation.getDefinitionName());
        assertFalse(typeInformation.isGenerated());

        assertEquals(Optional.empty(), typeInformation.getElementId());
        assertEquals(Optional.empty(), typeInformation.getDescription());
        assertEquals(Optional.empty(), typeInformation.getClassAnnotation());
        assertEquals(Optional.empty(), typeInformation.getTopLevelConfiguration());
        assertEquals(Optional.empty(), typeInformation.getNestedConfiguration());
        assertEquals(Optional.empty(), typeInformation.getParentTypeName());

        assertNotNull(typeInformation.getAttributes());
        assertTrue(typeInformation.getAttributes().isEmpty());
        assertNotNull(typeInformation.getFixedValues());
        assertTrue(typeInformation.getFixedValues().isEmpty());
        assertNotNull(typeInformation.getNestedTypes());
        assertTrue(typeInformation.getNestedTypes().isEmpty());
    }

    @Test
    public void testGettersReturnConfiguredValues() {
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        TypeName typeName = Mockito.mock(TypeName.class);
        TypeName parentTypeName = Mockito.mock(TypeName.class);

        TypeInformation typeInformation = TypeInformation.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(resource)
                .withElementId(Optional.of("Patient"))
                .withGenerated(true)
                .withTypeName(typeName)
                .withDefinitionName("Patient")
                .withDescription(Optional.of("The patient resource"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withParentTypeName(Optional.of(parentTypeName))
                .build();

        assertEquals(PATIENT_URI, typeInformation.getResourceURI());
        assertSame(resource, typeInformation.getResource());
        assertEquals(Optional.of("Patient"), typeInformation.getElementId());
        assertTrue(typeInformation.isGenerated());
        assertSame(typeName, typeInformation.getTypeName());
        assertEquals("Patient", typeInformation.getDefinitionName());
        assertEquals(Optional.of("The patient resource"), typeInformation.getDescription());
        assertEquals(Optional.of(ClassAnnotation.RESOURCE), typeInformation.getClassAnnotation());
        assertEquals(Optional.of(parentTypeName), typeInformation.getParentTypeName());

        // never configured -> stays empty
        assertEquals(Optional.empty(), typeInformation.getTopLevelConfiguration());
        assertEquals(Optional.empty(), typeInformation.getNestedConfiguration());
    }

    @Test
    public void testClassAnnotationValuesAreExposed() {
        TypeInformation resourceType = TypeInformation.builder()
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .build();
        TypeInformation dataType = TypeInformation.builder()
                .withClassAnnotation(Optional.of(ClassAnnotation.DATATYPE))
                .build();
        TypeInformation blockType = TypeInformation.builder()
                .withClassAnnotation(Optional.of(ClassAnnotation.BLOCK))
                .build();

        assertEquals(Optional.of(ClassAnnotation.RESOURCE), resourceType.getClassAnnotation());
        assertEquals(Optional.of(ClassAnnotation.DATATYPE), dataType.getClassAnnotation());
        assertEquals(Optional.of(ClassAnnotation.BLOCK), blockType.getClassAnnotation());
        assertEquals(ClassAnnotation.RESOURCE, resourceType.getClassAnnotation().orElse(null));
        assertEquals(ClassAnnotation.DATATYPE, dataType.getClassAnnotation().get());
        assertEquals(ClassAnnotation.BLOCK, blockType.getClassAnnotation().get());
    }

    @Test
    public void testEmptyElementIdAndDescriptionCanBeOverridden() {
        TypeInformation typeInformation = TypeInformation.builder()
                .withElementId(Optional.of(""))
                .withDescription(Optional.of(""))
                .build();

        assertEquals(Optional.of(""), typeInformation.getElementId());
        assertTrue(typeInformation.getElementId().isPresent());
        assertEquals(Optional.of(""), typeInformation.getDescription());
        assertTrue(typeInformation.getDescription().isPresent());
    }

    @Test
    public void testGetAttributesIsEmptyByDefault() {
        TypeInformation typeInformation = minimalBuilder().build();

        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();

        assertThat(attributes, Matchers.<ITypeAttribute>empty());
        assertEquals(0, attributes.size());
    }

    @Test
    public void testAddAttributeKeepsInsertionOrder() {
        TypeInformation typeInformation = TypeInformation.builder()
                .withDefinitionName("Patient")
                .build();
        ITypeAttribute idAttribute = Mockito.mock(ITypeAttribute.class);
        ITypeAttribute nameAttribute = Mockito.mock(ITypeAttribute.class);

        assertTrue(typeInformation.getAttributes().isEmpty());

        typeInformation.addAttribute(idAttribute);
        typeInformation.addAttribute(nameAttribute);

        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        assertEquals(2, attributes.size());
        assertSame(idAttribute, attributes.get(0));
        assertSame(nameAttribute, attributes.get(1));
        assertThat(attributes, Matchers.contains(idAttribute, nameAttribute));
    }

    @Test
    public void testGetAttributesReturnsDefensiveCopy() {
        TypeInformation typeInformation = minimalBuilder().build();
        typeInformation.addAttribute(Mockito.mock(ITypeAttribute.class));

        ImmutableList<ITypeAttribute> firstCall = typeInformation.getAttributes();
        ImmutableList<ITypeAttribute> secondCall = typeInformation.getAttributes();

        assertNotSame(firstCall, secondCall);
        assertEquals(firstCall, secondCall);
        assertEquals(1, firstCall.size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAttributesListIsImmutable() {
        TypeInformation typeInformation = minimalBuilder().build();
        typeInformation.addAttribute(Mockito.mock(ITypeAttribute.class));

        typeInformation.getAttributes().add(Mockito.mock(ITypeAttribute.class));
    }

    @Test
    public void testGetFixedValuesIsEmptyByDefault() {
        TypeInformation typeInformation = minimalBuilder().build();

        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();

        assertThat(fixedValues, Matchers.<ITypeFixedValue>empty());
        assertEquals(0, fixedValues.size());
    }

    @Test
    public void testAddFixedValueKeepsInsertionOrder() {
        TypeInformation typeInformation = TypeInformation.builder()
                .withDefinitionName("Identifier")
                .build();
        ITypeFixedValue systemValue = Mockito.mock(ITypeFixedValue.class);
        ITypeFixedValue useValue = Mockito.mock(ITypeFixedValue.class);

        assertTrue(typeInformation.getFixedValues().isEmpty());

        typeInformation.addFixedValue(systemValue);
        typeInformation.addFixedValue(useValue);

        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        assertEquals(2, fixedValues.size());
        assertSame(systemValue, fixedValues.get(0));
        assertSame(useValue, fixedValues.get(1));
        assertThat(fixedValues, Matchers.contains(systemValue, useValue));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testFixedValuesListIsImmutable() {
        TypeInformation typeInformation = minimalBuilder().build();
        typeInformation.addFixedValue(Mockito.mock(ITypeFixedValue.class));

        typeInformation.getFixedValues().add(Mockito.mock(ITypeFixedValue.class));
    }

    @Test
    public void testGetNestedTypesIsEmptyByDefault() {
        TypeInformation typeInformation = minimalBuilder().build();

        ImmutableList<ITypeInformation> nestedTypes = typeInformation.getNestedTypes();

        assertThat(nestedTypes, Matchers.<ITypeInformation>empty());
        assertEquals(0, nestedTypes.size());
    }

    @Test
    public void testAddNestedTypeKeepsInsertionOrder() {
        TypeInformation parent = TypeInformation.builder()
                .withDefinitionName("Bundle")
                .build();
        ITypeInformation entryType = TypeInformation.builder()
                .withDefinitionName("Entry")
                .build();
        ITypeInformation linkType = TypeInformation.builder()
                .withDefinitionName("Link")
                .build();

        parent.addNestedType(entryType);
        parent.addNestedType(linkType);

        ImmutableList<ITypeInformation> nestedTypes = parent.getNestedTypes();
        assertEquals(2, nestedTypes.size());
        assertSame(entryType, nestedTypes.get(0));
        assertSame(linkType, nestedTypes.get(1));
        assertThat(nestedTypes, Matchers.contains(entryType, linkType));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testNestedTypesListIsImmutable() {
        TypeInformation typeInformation = minimalBuilder().build();
        typeInformation.addNestedType(TypeInformation.builder().build());

        typeInformation.getNestedTypes().add(TypeInformation.builder().build());
    }

    @Test
    public void testAllCollectionsAreIndependent() {
        TypeInformation typeInformation = TypeInformation.builder()
                .withDefinitionName("Outer")
                .build();

        typeInformation.addAttribute(Mockito.mock(ITypeAttribute.class));
        typeInformation.addAttribute(Mockito.mock(ITypeAttribute.class));
        typeInformation.addFixedValue(Mockito.mock(ITypeFixedValue.class));
        typeInformation.addNestedType(TypeInformation.builder().withDefinitionName("Inner").build());

        assertEquals(2, typeInformation.getAttributes().size());
        assertEquals(1, typeInformation.getFixedValues().size());
        assertEquals(1, typeInformation.getNestedTypes().size());
        assertEquals("Inner", typeInformation.getNestedTypes().get(0).getDefinitionName());
    }

    @Test
    public void testEqualInstancesHaveEqualHashCodes() {
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        TypeName typeName = Mockito.mock(TypeName.class);
        TypeName parentTypeName = Mockito.mock(TypeName.class);

        TypeInformation left = TypeInformation.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(resource)
                .withElementId(Optional.of("Patient"))
                .withGenerated(true)
                .withTypeName(typeName)
                .withDefinitionName("Patient")
                .withDescription(Optional.of("description"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withParentTypeName(Optional.of(parentTypeName))
                .build();
        TypeInformation right = TypeInformation.builder()
                .withResourceURI(PATIENT_URI)
                .withResource(resource)
                .withElementId(Optional.of("Patient"))
                .withGenerated(true)
                .withTypeName(typeName)
                .withDefinitionName("Patient")
                .withDescription(Optional.of("description"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .withParentTypeName(Optional.of(parentTypeName))
                .build();

        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left, left);
        assertEquals(left.hashCode(), right.hashCode());
    }

    @Test
    public void testNotEqualToNullForeignObjectOrDifferentValues() {
        TypeInformation base = TypeInformation.builder()
                .withDefinitionName("Patient")
                .build();

        assertNotEquals(base, null);
        assertNotEquals(base, new Object());
        assertNotEquals(base, TypeInformation.builder().withDefinitionName("Observation").build());
        assertNotEquals(base, TypeInformation.builder()
                .withDefinitionName("Patient")
                .withGenerated(true)
                .build());
        assertNotEquals(TypeInformation.builder().withElementId(Optional.of("a")).build(),
                TypeInformation.builder().withElementId(Optional.of("b")).build());
        assertNotEquals(TypeInformation.builder()
                        .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE)).build(),
                TypeInformation.builder()
                        .withClassAnnotation(Optional.of(ClassAnnotation.DATATYPE)).build());
    }

    @Test
    public void testCollectionsParticipateInEquality() {
        TypeInformation left = TypeInformation.builder().withDefinitionName("Patient").build();
        TypeInformation right = TypeInformation.builder().withDefinitionName("Patient").build();

        assertEquals(left, right);
        assertEquals(left.hashCode(), right.hashCode());

        left.addAttribute(Mockito.mock(ITypeAttribute.class));
        assertNotEquals(left, right);
        assertNotEquals(right, left);

        TypeInformation withFixedValue = TypeInformation.builder()
                .withDefinitionName("Patient").build();
        withFixedValue.addFixedValue(Mockito.mock(ITypeFixedValue.class));
        assertNotEquals(withFixedValue, right);

        TypeInformation withNestedType = TypeInformation.builder()
                .withDefinitionName("Patient").build();
        withNestedType.addNestedType(TypeInformation.builder().build());
        assertNotEquals(withNestedType, right);
    }
}

package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.fhir.ClassAnnotation;
import java.net.URI;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.junit.Test;

/**
 * Tests for {@link TypeInformation}.
 *
 * <p>Note: the public API of the library under test provides no factory and no concrete
 * implementation for {@link ITypeAttribute} / {@link ITypeFixedValue}, and {@code TypeName},
 * {@code IBaseResource}, {@code StructureDefinitionClassConfiguration} and
 * {@code NestedClassConfiguration} offer no callable member in the allowed API surface.
 * Therefore those collaborators are verified in their "not set" state, while the collection
 * handling owned by the class under test is exercised with placeholder references.</p>
 */
public class TypeInformationTest {

    private static final URI PATIENT_STRUCTURE_DEFINITION_URI =
        URI.create("http://hl7.org/fhir/StructureDefinition/Patient");

    private static final URI OBSERVATION_STRUCTURE_DEFINITION_URI =
        URI.create("http://hl7.org/fhir/StructureDefinition/Observation");

    private static TypeInformation.TypeInformationBuilder patientBuilder() {
        return TypeInformation.builder()
            .withResourceURI(PATIENT_STRUCTURE_DEFINITION_URI)
            .withDefinitionName("Patient")
            .withGenerated(true);
    }

    private static TypeInformation newPatientType() {
        return patientBuilder().build();
    }

    private static TypeInformation named(final String definitionName) {
        return TypeInformation.builder()
            .withDefinitionName(definitionName)
            .build();
    }

    // ------------------------------------------------------------------
    // Typical use cases: builder defaults and configured values
    // ------------------------------------------------------------------

    @Test
    public void buildWithoutAnyConfigurationProducesNullScalarsAndEmptyCollections() {
        final TypeInformation info = TypeInformation.builder().build();

        assertNull(info.getResourceURI());
        assertNull(info.getResource());
        assertNull(info.getTypeName());
        assertNull(info.getDefinitionName());
        assertFalse(info.isGenerated());

        assertNotNull(info.getAttributes());
        assertNotNull(info.getFixedValues());
        assertNotNull(info.getNestedTypes());
        assertTrue(info.getAttributes().isEmpty());
        assertTrue(info.getFixedValues().isEmpty());
        assertTrue(info.getNestedTypes().isEmpty());
    }

    @Test
    public void configuredScalarsAreExposedThroughTheirGetters() {
        final TypeInformation info = TypeInformation.builder()
            .withResourceURI(OBSERVATION_STRUCTURE_DEFINITION_URI)
            .withDefinitionName("Observation")
            .withGenerated(false)
            .withElementId(Optional.of("Observation.value[x]"))
            .withDescription(Optional.of("A diagnostic study"))
            .withClassAnnotation(Optional.of(ClassAnnotation.DATATYPE))
            .build();

        assertSame(OBSERVATION_STRUCTURE_DEFINITION_URI, info.getResourceURI());
        assertEquals("Observation", info.getDefinitionName());
        assertFalse(info.isGenerated());
        assertEquals(Optional.of("Observation.value[x]"), info.getElementId());
        assertEquals(Optional.of("A diagnostic study"), info.getDescription());
        assertEquals(Optional.of(ClassAnnotation.DATATYPE), info.getClassAnnotation());

        // collaborators that cannot be produced from the allowed API stay unset
        assertNull(info.getResource());
        assertNull(info.getTypeName());
        assertEquals(Optional.empty(), info.getTopLevelConfiguration());
        assertEquals(Optional.empty(), info.getNestedConfiguration());
    }

    @Test
    public void classAnnotationRoundTripsForEveryEnumConstant() {
        for (final ClassAnnotation annotation : ClassAnnotation.values()) {
            final TypeInformation info = TypeInformation.builder()
                .withDefinitionName(annotation.name())
                .withClassAnnotation(Optional.of(annotation))
                .build();

            assertEquals(Optional.of(annotation), info.getClassAnnotation());
            assertSame(annotation, info.getClassAnnotation().get());
        }
    }

    @Test
    public void optionalPropertiesDefaultToEmptyInsteadOfNull() {
        final TypeInformation info = TypeInformation.builder().build();

        assertNotNull(info.getElementId());
        assertNotNull(info.getDescription());
        assertNotNull(info.getClassAnnotation());
        assertNotNull(info.getTopLevelConfiguration());
        assertNotNull(info.getNestedConfiguration());
        assertNotNull(info.getParentTypeName());

        assertFalse(info.getElementId().isPresent());
        assertFalse(info.getDescription().isPresent());
        assertFalse(info.getClassAnnotation().isPresent());
        assertFalse(info.getTopLevelConfiguration().isPresent());
        assertFalse(info.getNestedConfiguration().isPresent());
        assertFalse(info.getParentTypeName().isPresent());
    }

    @Test
    public void explicitlyClearedOptionalsStayEmpty() {
        final TypeInformation info = TypeInformation.builder()
            .withElementId(Optional.empty())
            .withDescription(Optional.empty())
            .withClassAnnotation(Optional.empty())
            .withParentTypeName(Optional.empty())
            .build();

        assertEquals(Optional.empty(), info.getElementId());
        assertEquals(Optional.empty(), info.getDescription());
        assertEquals(Optional.empty(), info.getClassAnnotation());
        assertEquals(Optional.empty(), info.getParentTypeName());
    }

    @Test
    public void typeInformationIsUsableAsITypeInformation() {
        final ITypeInformation information = newPatientType();

        information.addAttribute(null);
        information.addFixedValue(null);
        information.addNestedType(named("Patient.name"));

        assertEquals(1, information.getAttributes().size());
        assertEquals(1, information.getFixedValues().size());
        assertEquals(1, information.getNestedTypes().size());
        assertEquals(PATIENT_STRUCTURE_DEFINITION_URI, information.getResourceURI());
        assertEquals("Patient", information.getDefinitionName());
        assertTrue(information.isGenerated());
    }

    // ------------------------------------------------------------------
    // Mutable state: the three add* methods
    // ------------------------------------------------------------------

    @Test
    public void addAttributeAppendsToAnInitiallyEmptyList() {
        final TypeInformation info = newPatientType();

        assertTrue(info.getAttributes().isEmpty());

        info.addAttribute(null);
        info.addAttribute(null);

        final ImmutableList<ITypeAttribute> attributes = info.getAttributes();
        assertEquals(2, attributes.size());
        assertNull(attributes.get(0));
        assertNull(attributes.get(1));
    }

    @Test
    public void addFixedValueAppendsToAnInitiallyEmptyList() {
        final TypeInformation info = newPatientType();

        assertTrue(info.getFixedValues().isEmpty());

        info.addFixedValue(null);
        info.addFixedValue(null);

        final ImmutableList<ITypeFixedValue> fixedValues = info.getFixedValues();
        assertEquals(2, fixedValues.size());
        assertNull(fixedValues.get(0));
        assertNull(fixedValues.get(1));
    }

    @Test
    public void addNestedTypeKeepsInsertionOrder() {
        final TypeInformation first = named("Patient.identifier");
        final TypeInformation second = named("Patient.active");
        final TypeInformation third = named("Patient.birthDate");

        final TypeInformation info = newPatientType();
        assertTrue(info.getNestedTypes().isEmpty());

        info.addNestedType(first);
        info.addNestedType(second);
        info.addNestedType(third);

        assertThat(info.getNestedTypes(), Matchers.contains(first, second, third));
        assertSame(first, info.getNestedTypes().get(0));
        assertSame(third, info.getNestedTypes().get(2));
    }

    @Test
    public void repeatedAdditionsAreAllowedAndPreserveDuplicates() {
        final TypeInformation info = newPatientType();

        info.addAttribute(null);
        info.addAttribute(null);
        info.addAttribute(null);

        info.addFixedValue(null);
        info.addFixedValue(null);

        info.addNestedType(named("same"));
        info.addNestedType(named("same"));

        assertEquals(3, info.getAttributes().size());
        assertEquals(2, info.getFixedValues().size());
        assertEquals(2, info.getNestedTypes().size());
        assertEquals(info.getNestedTypes().get(0), info.getNestedTypes().get(1));
        assertThat(info.getNestedTypes(), Matchers.contains(named("same"), named("same")));
    }

    @Test
    public void nestedTypeCollectionsAreIndependentFromTheirChildren() {
        final TypeInformation child = named("Patient.name");
        final TypeInformation grandChild = named("Patient.name.family");

        final TypeInformation root = newPatientType();
        root.addNestedType(child);

        child.addNestedType(grandChild);

        assertEquals(1, root.getNestedTypes().size());
        assertSame(child, root.getNestedTypes().get(0));
        assertEquals(1, child.getNestedTypes().size());
        assertSame(grandChild, child.getNestedTypes().get(0));
        assertTrue(grandChild.getNestedTypes().isEmpty());
        assertNotEquals(root, child);
    }

    @Test
    public void deeplyNestedStructuresRemainIntact() {
        final TypeInformation leaf = named("leaf");
        final TypeInformation middle = named("middle");
        middle.addNestedType(leaf);

        final TypeInformation root = newPatientType();
        root.addNestedType(middle);

        assertEquals(1, root.getNestedTypes().size());
        assertSame(middle, root.getNestedTypes().get(0));
        assertEquals(1, middle.getNestedTypes().size());
        assertSame(leaf, middle.getNestedTypes().get(0));
        assertEquals("leaf", middle.getNestedTypes().get(0).getDefinitionName());
    }

    @Test
    public void manyAddedElementsAreRetainedInOrder() {
        final TypeInformation info = newPatientType();
        final int count = 64;

        for (int index = 0; index < count; index++) {
            info.addAttribute(null);
            info.addFixedValue(null);
            info.addNestedType(named("Element" + index));
        }

        assertEquals(count, info.getAttributes().size());
        assertEquals(count, info.getFixedValues().size());
        assertEquals(count, info.getNestedTypes().size());

        for (int index = 0; index < count; index++) {
            assertEquals("Element" + index, info.getNestedTypes().get(index).getDefinitionName());
        }
    }

    // ------------------------------------------------------------------
    // Returned collections: snapshot + immutability
    // ------------------------------------------------------------------

    @Test
    public void returnedCollectionsAreDefensiveCopies() {
        final TypeInformation info = newPatientType();
        final ImmutableList<ITypeInformation> before = info.getNestedTypes();
        final TypeInformation child = named("Patient.name");

        info.addNestedType(child);

        assertTrue(before.isEmpty());
        assertEquals(1, info.getNestedTypes().size());
        assertSame(child, info.getNestedTypes().get(0));
        assertEquals(info.getNestedTypes(), info.getNestedTypes());
    }

    @Test
    public void returnedCollectionsAreUnmodifiable() {
        final TypeInformation info = newPatientType();
        final ImmutableList<ITypeAttribute> attributes = info.getAttributes();
        final ImmutableList<ITypeFixedValue> fixedValues = info.getFixedValues();
        final ImmutableList<ITypeInformation> nestedTypes = info.getNestedTypes();

        try {
            attributes.add(null);
            fail("Adding an attribute to the returned list must not be supported.");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }

        try {
            fixedValues.add(null);
            fail("Adding a fixed value to the returned list must not be supported.");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }

        try {
            nestedTypes.add(named("Patient.name"));
            fail("Adding a nested type to the returned list must not be supported.");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }

        assertTrue(attributes.isEmpty());
        assertTrue(fixedValues.isEmpty());
        assertTrue(nestedTypes.isEmpty());
        assertTrue(info.getAttributes().isEmpty());
        assertTrue(info.getFixedValues().isEmpty());
        assertTrue(info.getNestedTypes().isEmpty());
    }

    // ------------------------------------------------------------------
    // Value semantics (@EqualsAndHashCode)
    // ------------------------------------------------------------------

    @Test
    public void equalsAndHashCodeReflectConfiguration() {
        final TypeInformation left = newPatientType();
        final TypeInformation right = newPatientType();

        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left, left);
        assertEquals(left.hashCode(), right.hashCode());

        final TypeInformation sameDataDifferentInstance = TypeInformation.builder()
            .withResourceURI(PATIENT_STRUCTURE_DEFINITION_URI)
            .withDefinitionName("Patient")
            .withGenerated(true)
            .build();

        assertEquals(left, sameDataDifferentInstance);
        assertEquals(left.hashCode(), sameDataDifferentInstance.hashCode());
    }

    @Test
    public void collectedElementsParticipateInEquality() {
        final TypeInformation left = newPatientType();
        final TypeInformation right = newPatientType();

        left.addAttribute(null);
        assertNotEquals("collected attributes must take part in equality", left, right);

        right.addAttribute(null);
        assertEquals(left, right);
        assertEquals(left.hashCode(), right.hashCode());

        final TypeInformation withNestedType = newPatientType();
        withNestedType.addNestedType(named("Patient.name"));
        assertNotEquals(newPatientType(), withNestedType);

        final TypeInformation withFixedValue = newPatientType();
        withFixedValue.addFixedValue(null);
        assertNotEquals(newPatientType(), withFixedValue);
    }

    @Test
    public void equalityDistinguishesUriNameAndGeneratedFlag() {
        final TypeInformation base = newPatientType();

        assertNotEquals(base, TypeInformation.builder()
            .withResourceURI(OBSERVATION_STRUCTURE_DEFINITION_URI)
            .withDefinitionName("Patient")
            .withGenerated(true)
            .build());

        assertNotEquals(base, TypeInformation.builder()
            .withResourceURI(PATIENT_STRUCTURE_DEFINITION_URI)
            .withDefinitionName("Observation")
            .withGenerated(true)
            .build());

        assertNotEquals(base, TypeInformation.builder()
            .withResourceURI(PATIENT_STRUCTURE_DEFINITION_URI)
            .withDefinitionName("Patient")
            .withGenerated(false)
            .build());

        assertNotEquals(base, TypeInformation.builder()
            .withResourceURI(PATIENT_STRUCTURE_DEFINITION_URI)
            .withDefinitionName("Patient")
            .withGenerated(true)
            .withElementId(Optional.of("Patient.id"))
            .build());

        assertEquals(base, TypeInformation.builder()
            .withResourceURI(PATIENT_STRUCTURE_DEFINITION_URI)
            .withDefinitionName("Patient")
            .withGenerated(true)
            .withElementId(Optional.empty())
            .build());
    }

    @Test
    public void equalsHandlesNullAndForeignTypes() {
        final TypeInformation info = newPatientType();

        assertFalse(info.equals(null));
        assertNotEquals(info, null);
        assertFalse(info.equals("Patient"));
        assertFalse(info.equals(new Object()));
        assertEquals(info, info);
    }

    // ------------------------------------------------------------------
    // Builder lifecycle edge case
    // ------------------------------------------------------------------

    @Test
    public void builderCanBeReusedToProduceIndependentInstances() {
        final TypeInformation.TypeInformationBuilder builder = TypeInformation.builder()
            .withDefinitionName("Patient");

        final TypeInformation first = builder.build();

        builder.withDefinitionName("Observation").withGenerated(false);
        final TypeInformation second = builder.build();

        assertEquals("Patient", first.getDefinitionName());
        assertTrue(first.isGenerated());
        assertEquals("Observation", second.getDefinitionName());
        assertFalse(second.isGenerated());
        assertNotEquals(first, second);

        assertTrue(first.getAttributes().isEmpty());
        assertTrue(second.getAttributes().isEmpty());
    }
}

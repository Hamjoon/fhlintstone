/*
 * Tests for {@link TypeInformation}.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
package de.fhlintstone.generator.structuredefinition.intermediate;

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
import org.junit.Test;

/**
 * Unit tests for {@link TypeInformation}.
 *
 * <p>The tests deliberately avoid mocking any type of this library: nested types are represented
 * by real {@link TypeInformation} instances produced through the Lombok builder, and the
 * attribute / fixed value accessors are exercised through their null-rejecting defensive copy.</p>
 */
public class TypeInformationTest {

    private static final URI PATIENT_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/patient");

    /* ------------------------------------------------------------------ */
    /* helpers                                                            */
    /* ------------------------------------------------------------------ */

    /** Minimal instance: only the definition name is configured. */
    private static TypeInformation simpleType(String definitionName) {
        return TypeInformation.builder()
                .withDefinitionName(definitionName)
                .build();
    }

    /** Instance with every scalar/optional property that can be built here configured. */
    private static TypeInformation fullyConfigured() {
        return TypeInformation.builder()
                .withResourceURI(PATIENT_URI)
                .withDefinitionName("Patient")
                .withGenerated(true)
                .withElementId(Optional.of("Patient"))
                .withDescription(Optional.of("The patient resource"))
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .build();
    }

    private static void assertUnsupported(Runnable operation) {
        try {
            operation.run();
            fail("Expected an UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // the handed out collection is an ImmutableList and must stay immutable
        }
    }

    private static void assertNullPointer(Runnable operation) {
        try {
            operation.run();
            fail("Expected a NullPointerException");
        } catch (NullPointerException expected) {
            // ImmutableList.copyOf rejects null elements
        }
    }

    /* ------------------------------------------------------------------ */
    /* typical use cases                                                  */
    /* ------------------------------------------------------------------ */

    @Test
    public void builderStoresScalarProperties() {
        TypeInformation info = TypeInformation.builder()
                .withResourceURI(PATIENT_URI)
                .withDefinitionName("Patient")
                .withGenerated(true)
                .build();

        assertSame(PATIENT_URI, info.getResourceURI());
        assertEquals("Patient", info.getDefinitionName());
        assertTrue(info.isGenerated());
        // an independently created but equivalent URI must still compare equal
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/patient"),
                info.getResourceURI());
    }

    @Test
    public void builderAppliesDocumentedDefaults() {
        TypeInformation info = TypeInformation.builder().build();

        assertNull(info.getResourceURI());
        assertNull(info.getResource());
        assertNull(info.getDefinitionName());
        assertNull(info.getTypeName());
        assertFalse(info.isGenerated());

        assertEquals(Optional.empty(), info.getElementId());
        assertEquals(Optional.empty(), info.getDescription());
        assertEquals(Optional.empty(), info.getClassAnnotation());
        assertEquals(Optional.empty(), info.getTopLevelConfiguration());
        assertEquals(Optional.empty(), info.getNestedConfiguration());
        assertEquals(Optional.empty(), info.getParentTypeName());
    }

    @Test
    public void getResourceStaysNullUnlessAResourceIsSupplied() {
        assertNull(simpleType("Patient").getResource());
        assertNull(TypeInformation.builder().build().getResource());
    }

    @Test
    public void optionalPropertiesKeepTheExactInstancesThatWereSupplied() {
        Optional<String> elementId = Optional.of("Patient-1");
        Optional<String> description = Optional.of("A human being");
        Optional<ClassAnnotation> annotation = Optional.of(ClassAnnotation.DATATYPE);

        TypeInformation info = TypeInformation.builder()
                .withElementId(elementId)
                .withDescription(description)
                .withClassAnnotation(annotation)
                .build();

        assertSame(elementId, info.getElementId());
        assertSame(description, info.getDescription());
        assertSame(annotation, info.getClassAnnotation());
    }

    @Test
    public void everyClassAnnotationConstantCanBeCarried() {
        for (ClassAnnotation annotation : ClassAnnotation.values()) {
            TypeInformation info = TypeInformation.builder()
                    .withDefinitionName(annotation.name())
                    .withClassAnnotation(Optional.of(annotation))
                    .build();

            assertEquals(Optional.of(annotation), info.getClassAnnotation());
        }
    }

    @Test
    public void typeNameRelatedAccessorsAreUnsetWhenNothingWasConfigured() {
        TypeInformation info = simpleType("Observation");

        assertNull(info.getTypeName());
        assertEquals(Optional.empty(), info.getParentTypeName());
    }

    @Test
    public void collectionAccessorsAreNeverNullAndStartOutEmpty() {
        TypeInformation info = simpleType("Observation");

        assertNotNull(info.getAttributes());
        assertNotNull(info.getFixedValues());
        assertNotNull(info.getNestedTypes());

        assertTrue(info.getAttributes().isEmpty());
        assertTrue(info.getFixedValues().isEmpty());
        assertTrue(info.getNestedTypes().isEmpty());
    }

    @Test
    public void addNestedTypeAppendsInInsertionOrder() {
        TypeInformation root = simpleType("Observation");
        TypeInformation first = simpleType("Observation.hasValue");
        TypeInformation second = simpleType("Observation.value");

        root.addNestedType(first);
        root.addNestedType(second);

        ImmutableList<ITypeInformation> nested = root.getNestedTypes();
        assertEquals(2, nested.size());
        assertSame(first, nested.get(0));
        assertSame(second, nested.get(1));
    }

    /* ------------------------------------------------------------------ */
    /* edge cases                                                         */
    /* ------------------------------------------------------------------ */

    @Test
    public void addNestedTypeMayStoreTheSameChildMoreThanOnce() {
        TypeInformation root = simpleType("Questionnaire");
        TypeInformation child = simpleType("Questionnaire.item");

        root.addNestedType(child);
        root.addNestedType(child);

        ImmutableList<ITypeInformation> nested = root.getNestedTypes();
        assertEquals(2, nested.size());
        assertSame(child, nested.get(0));
        assertSame(child, nested.get(1));
    }

    @Test
    public void nestedTypeListsOfSeparateParentsAreIndependent() {
        TypeInformation left = simpleType("left");
        TypeInformation right = simpleType("right");
        TypeInformation sharedChild = simpleType("shared");

        left.addNestedType(sharedChild);

        assertEquals(1, left.getNestedTypes().size());
        assertSame(sharedChild, left.getNestedTypes().get(0));
        assertTrue(right.getNestedTypes().isEmpty());
    }

    @Test
    public void previouslyHandedOutSnapshotsAreNotModifiedByLaterAdditions() {
        TypeInformation info = simpleType("Observation");
        ImmutableList<ITypeInformation> snapshot = info.getNestedTypes();

        info.addNestedType(simpleType("Observation.component"));

        assertTrue("the defensive copy must stay untouched", snapshot.isEmpty());
        assertEquals(1, info.getNestedTypes().size());
        assertEquals(info.getNestedTypes(), info.getNestedTypes());
    }

    @Test
    public void handedOutCollectionsCannotBeModified() {
        TypeInformation info = simpleType("Observation");
        info.addNestedType(simpleType("Observation.component"));

        ImmutableList<ITypeInformation> nested = info.getNestedTypes();
        ImmutableList<ITypeAttribute> attributes = info.getAttributes();
        ImmutableList<ITypeFixedValue> fixedValues = info.getFixedValues();

        assertUnsupported(() -> nested.add(null));
        assertUnsupported(() -> attributes.add(null));
        assertUnsupported(() -> fixedValues.add(null));

        // the failed mutations must not have corrupted the state
        assertEquals(1, info.getNestedTypes().size());
        assertTrue(info.getAttributes().isEmpty());
        assertTrue(info.getFixedValues().isEmpty());
    }

    @Test
    public void aTypeMayReferenceItselfAsNestedType() {
        TypeInformation info = simpleType("BackboneElement");

        info.addNestedType(info);

        assertEquals(1, info.getNestedTypes().size());
        assertSame(info, info.getNestedTypes().get(0));
    }

    /* ------------------------------------------------------------------ */
    /* error scenarios                                                    */
    /* ------------------------------------------------------------------ */

    @Test
    public void addingANullAttributeIsRejectedWhenTheListIsRead() {
        TypeInformation info = simpleType("Patient");

        info.addAttribute(null); // the mutable backing list accepts it ...

        assertNullPointer(info::getAttributes); // ... but the defensive copy does not
    }

    @Test
    public void addingANullFixedValueIsRejectedWhenTheListIsRead() {
        TypeInformation info = simpleType("Patient");

        info.addFixedValue(null);

        assertNullPointer(info::getFixedValues);
    }

    /* ------------------------------------------------------------------ */
    /* value semantics                                                    */
    /* ------------------------------------------------------------------ */

    @Test
    public void identicalStateProducesEqualObjectsAndHashCode() {
        TypeInformation left = fullyConfigured();
        TypeInformation right = fullyConfigured();

        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left, left);
        assertEquals(left.hashCode(), right.hashCode());
    }

    @Test
    public void equalsIsSensitiveToEveryConfiguredProperty() {
        TypeInformation base = fullyConfigured();

        assertNotEquals(base, simpleType("Patient"));

        assertNotEquals(base, TypeInformation.builder()
                .withResourceURI(PATIENT_URI)
                .withDefinitionName("Patient")
                .withGenerated(true)
                .withElementId(Optional.of("Patient"))
                .withDescription(Optional.of("The patient resource"))
                .withClassAnnotation(Optional.of(ClassAnnotation.DATATYPE))
                .build());

        assertNotEquals(base, TypeInformation.builder()
                .withResourceURI(PATIENT_URI)
                .withDefinitionName("Patient")
                .withGenerated(false)
                .build());
    }

    @Test
    public void equalsIsSensitiveToMutableState() {
        TypeInformation left = fullyConfigured();
        TypeInformation right = fullyConfigured();
        assertEquals(left, right);

        right.addNestedType(simpleType("Patient.child"));

        assertNotEquals(left, right);
        assertNotEquals(right, left);
    }

    @Test
    public void equalsCopesWithNullAndForeignTypes() {
        TypeInformation info = fullyConfigured();

        assertFalse(info.equals(null));
        assertFalse(info.equals("Patient"));
        assertFalse(info.equals(new Object()));
        assertEquals(info, info);
    }

    @Test
    public void toStringProvidesDiagnosticInformation() {
        String rendered = fullyConfigured().toString();

        assertNotNull(rendered);
        assertTrue(rendered.contains("Patient"));
    }
}

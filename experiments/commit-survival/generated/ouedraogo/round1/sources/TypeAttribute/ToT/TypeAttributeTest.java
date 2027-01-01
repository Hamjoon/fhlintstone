/*
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableCollection;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import java.util.Optional;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link TypeAttribute}.
 *
 * <p>The collaborators of this value object ({@link IElementDefinitionAccessor},
 * {@link IMappedType}) are library interfaces without any visible concrete implementation, so they are
 * neither mocked nor instantiated here; the tests concentrate on the contract that the class itself owns:
 * builder wiring, documented defaults, the singular collection contract, value equality, hashing and
 * {@code toString()} rendering.
 */
public class TypeAttributeTest {

    private static final String JAVA_NAME = "Patient.telecom";
    private static final String FHIR_NAME = "Patient.telecom";
    private static final String ELEMENT_ID = "Patient.telecom";
    private static final String EXTENSION_URL =
            "http://hl7.org/fhir/StructureDefinition/datatypes-ContactPoint-system";
    private static final String DEFINITION = "The contact details for the patient.";
    private static final String SHORT_DEFINITION = "Contact details for a message source";
    private static final String VALUE_SET = "http://hl7.org/fhir/ValueSet/contact-point-system";

    private static final TypeName STRING_TYPE = TypeName.get(String.class);
    private static final TypeName BOOLEAN_TYPE = TypeName.get(boolean.class);

    /** A builder in which every scalar and every optional component is populated. */
    private static TypeAttribute.TypeAttributeBuilder populatedBuilder() {
        return TypeAttribute.builder()
                .withJavaName(JAVA_NAME)
                .withFhirName(FHIR_NAME)
                .withElementId(ELEMENT_ID)
                .withMin(0)
                .withMax(1)
                .withAttributeType(STRING_TYPE)
                .withExtension(true)
                .withModifier(false)
                .withExtensionUrl(EXTENSION_URL)
                .withDefinition(DEFINITION)
                .withShortDefinition(SHORT_DEFINITION)
                .withBindingValueSet(VALUE_SET);
    }

    private static void assertDistinguishable(TypeAttribute left, TypeAttribute right) {
        assertFalse("differing attributes must not be equal: " + left + " / " + right,
                left.equals(right));
        assertFalse(right.equals(left));
        assertTrue("differing attributes should hash differently: " + left.hashCode()
                        + " / " + right.hashCode(),
                left.hashCode() != right.hashCode());
    }

    // ------------------------------------------------------------------ typical use case

    @Test
    public void populatedBuilderExposesEveryScalarProperty() {
        TypeAttribute attribute = populatedBuilder().build();

        assertEquals(JAVA_NAME, attribute.getJavaName());
        assertEquals(FHIR_NAME, attribute.getFhirName());
        assertEquals(ELEMENT_ID, attribute.getElementId());
        assertEquals(0, attribute.getMin());
        assertEquals(1, attribute.getMax());
        assertSame(STRING_TYPE, attribute.getAttributeType());
        assertTrue(attribute.isExtension());
        assertFalse(attribute.isModifier());
    }

    @Test
    public void populatedBuilderExposesEveryOptionalProperty() {
        TypeAttribute attribute = populatedBuilder().build();

        assertThat(attribute.getExtensionUrl(), is(Optional.of(EXTENSION_URL)));
        assertThat(attribute.getDefinition(), is(Optional.of(DEFINITION)));
        assertThat(attribute.getShortDefinition(), is(Optional.of(SHORT_DEFINITION)));
        assertThat(attribute.getBindingValueSet(), is(Optional.of(VALUE_SET)));
    }

    @Test
    public void everythingIsReadableThroughTheITypeAttributeContract() {
        ITypeAttribute attribute = populatedBuilder().build();

        assertTrue(attribute instanceof TypeAttribute);
        assertEquals(JAVA_NAME, attribute.getJavaName());
        assertEquals(FHIR_NAME, attribute.getFhirName());
        assertEquals(ELEMENT_ID, attribute.getElementId());
        assertEquals(0, attribute.getMin());
        assertEquals(1, attribute.getMax());
        assertSame(STRING_TYPE, attribute.getAttributeType());
        assertTrue(attribute.isExtension());
        assertFalse(attribute.isModifier());
        assertThat(attribute.getExtensionUrl(), is(Optional.of(EXTENSION_URL)));
        assertThat(attribute.getDefinition(), is(Optional.of(DEFINITION)));
        assertThat(attribute.getShortDefinition(), is(Optional.of(SHORT_DEFINITION)));
        assertThat(attribute.getBindingValueSet(), is(Optional.of(VALUE_SET)));
        assertThat(attribute.getModelTypes().size(), is(0));
    }

    @Test
    public void theAttributeTypeIsKeptExactlyAsGiven() {
        TypeAttribute flag = populatedBuilder()
                .withJavaName("Observation.hasValue")
                .withAttributeType(BOOLEAN_TYPE)
                .build();

        assertSame(BOOLEAN_TYPE, flag.getAttributeType());
        assertEquals(BOOLEAN_TYPE, flag.getAttributeType());
        assertThat(flag.getAttributeType(), not(equalTo(STRING_TYPE)));
    }

    // ------------------------------------------------------------------ defaults / boundaries

    @Test
    public void aFreshlyBuiltAttributeCarriesTheDocumentedDefaults() {
        TypeAttribute attribute = TypeAttribute.builder().build();

        assertNull(attribute.getJavaName());
        assertNull(attribute.getFhirName());
        assertNull(attribute.getElementId());
        assertNull(attribute.getElement());
        assertNull(attribute.getAttributeType());
        assertEquals(0, attribute.getMin());
        assertEquals(0, attribute.getMax());
        assertFalse(attribute.isExtension());
        assertFalse(attribute.isModifier());
        assertThat(attribute.getExtensionUrl(), is(Optional.<String>empty()));
        assertThat(attribute.getDefinition(), is(Optional.<String>empty()));
        assertThat(attribute.getShortDefinition(), is(Optional.<String>empty()));
        assertThat(attribute.getBindingValueSet(), is(Optional.<String>empty()));
        assertTrue(attribute.getModelTypes().isEmpty());
    }

    @Test
    public void modelTypesAreNeverNullAndAlwaysUnmodifiable() {
        TypeAttribute attribute = TypeAttribute.builder().build();
        ImmutableCollection<IMappedType> modelTypes = attribute.getModelTypes();

        assertNotNull("@Singular must default to an empty collection, never to null", modelTypes);
        assertTrue("a freshly built attribute carries no mapped types", modelTypes.isEmpty());
        assertSame("the exposed collection must be stable", modelTypes, attribute.getModelTypes());

        try {
            modelTypes.add(null);
            fail("getModelTypes() must hand out an unmodifiable collection");
        } catch (UnsupportedOperationException expected) {
            // the only acceptable outcome: the value object stays immutable
        }
    }

    @Test
    public void elementAccessorIsNotMaterialisedWhenNoneWasSupplied() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName(JAVA_NAME)
                .withElementId(ELEMENT_ID)
                .build();

        IElementDefinitionAccessor element = attribute.getElement();
        assertNull("no accessor was supplied, so none may be invented", element);
        assertEquals(ELEMENT_ID, attribute.getElementId());
    }

    @Test
    public void builtInstancesAreSnapshotsUnaffectedByBuilderReuse() {
        TypeAttribute.TypeAttributeBuilder builder = populatedBuilder();
        TypeAttribute snapshot = builder.build();

        builder.withJavaName("OtherName")
                .withMin(7)
                .withMax(7)
                .withExtension(false)
                .withModifier(true)
                .withDefinition("Overwritten definition")
                .withExtensionUrl("urn:other:url");
        TypeAttribute next = builder.build();

        assertEquals(JAVA_NAME, snapshot.getJavaName());
        assertEquals(0, snapshot.getMin());
        assertEquals(1, snapshot.getMax());
        assertTrue(snapshot.isExtension());
        assertFalse(snapshot.isModifier());
        assertThat(snapshot.getDefinition(), is(Optional.of(DEFINITION)));
        assertThat(snapshot.getExtensionUrl(), is(Optional.of(EXTENSION_URL)));

        assertEquals("OtherName", next.getJavaName());
        assertEquals(7, next.getMin());
        assertEquals(7, next.getMax());
        assertFalse(next.isExtension());
        assertTrue(next.isModifier());
        assertThat(next.getDefinition(), is(Optional.of("Overwritten definition")));
        assertThat(next.getExtensionUrl(), is(Optional.of("urn:other:url")));

        assertDistinguishable(snapshot, next);
    }

    // ------------------------------------------------------------------ equals / hashCode

    @Test
    public void equalsHonoursTheObjectContract() {
        TypeAttribute attribute = populatedBuilder().build();
        TypeAttribute twin = populatedBuilder().build();

        assertTrue("reflexive", attribute.equals(attribute));
        assertTrue("symmetric", attribute.equals(twin));
        assertTrue("symmetric the other way round", twin.equals(attribute));
        assertEquals("equal values must share a hash code", attribute.hashCode(), twin.hashCode());

        assertFalse("must not be equal to null", attribute.equals(null));
        assertFalse("must not be equal to a foreign object", attribute.equals(new Object()));
        assertFalse("must not be equal to its own textual representation",
                attribute.equals(attribute.toString()));
    }

    @Test
    public void everySingleComponentParticipatesInEquality() {
        TypeAttribute base = populatedBuilder().build();

        assertDistinguishable(base, populatedBuilder().withJavaName("Other").build());
        assertDistinguishable(base, populatedBuilder().withFhirName("Other").build());
        assertDistinguishable(base, populatedBuilder().withElementId("Other").build());
        assertDistinguishable(base, populatedBuilder().withMin(1).build());
        assertDistinguishable(base, populatedBuilder().withMax(2).build());
        assertDistinguishable(base, populatedBuilder().withAttributeType(BOOLEAN_TYPE).build());
        assertDistinguishable(base, populatedBuilder().withExtension(false).build());
        assertDistinguishable(base, populatedBuilder().withModifier(true).build());
        assertDistinguishable(base, populatedBuilder().withExtensionUrl("urn:other").build());
        assertDistinguishable(base, populatedBuilder().withDefinition("Other").build());
        assertDistinguishable(base, populatedBuilder().withShortDefinition("Other").build());
        assertDistinguishable(base, populatedBuilder().withBindingValueSet("urn:other").build());

        // rebuilding the very same configuration still yields an equal value object
        assertEquals(base, populatedBuilder().build());
        assertEquals(base.hashCode(), populatedBuilder().build().hashCode());
    }

    // ------------------------------------------------------------------ toString

    @Test
    public void toStringRendersTheClassNameTheNamesAndTheDefinition() {
        TypeAttribute attribute = TypeAttribute.builder()
                .withJavaName(JAVA_NAME)
                .withFhirName(FHIR_NAME)
                .withDefinition(DEFINITION)
                .build();

        assertEquals("TypeAttribute [javaName=" + JAVA_NAME
                        + ", fhirName=" + FHIR_NAME
                        + ", definition=Optional[" + DEFINITION + "]]",
                attribute.toString());
    }

    @Test
    public void toStringStillWorksWhenNothingWasConfigured() {
        String rendered = TypeAttribute.builder().build().toString();

        assertThat(rendered, is("TypeAttribute [javaName=null, fhirName=null, definition=Optional.empty]"));
    }

    @Test
    public void toStringNeverLeaksTheRemainingComponents() {
        String rendered = populatedBuilder().build().toString();

        assertThat(rendered, startsWith("TypeAttribute [javaName=" + JAVA_NAME));
        assertThat(rendered, endsWith("]"));
        assertThat(rendered, containsString("fhirName=" + FHIR_NAME));
        assertThat(rendered, containsString("definition=Optional[" + DEFINITION + "]"));
        assertThat(rendered, not(containsString("elementId=")));
        assertThat(rendered, not(containsString("min=")));
        assertThat(rendered, not(containsString("max=")));
        assertThat(rendered, not(containsString("extensionUrl=")));
        assertThat(rendered, not(containsString("shortDefinition=")));
        assertThat(rendered, not(containsString("bindingValueSet=")));
    }
}

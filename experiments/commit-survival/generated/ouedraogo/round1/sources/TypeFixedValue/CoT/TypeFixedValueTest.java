/*
 * Tests for {@link TypeFixedValue}.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.StringifiedValue;
import java.util.Optional;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit tests for {@link TypeFixedValue}, the default implementation of {@link ITypeFixedValue}.
 */
public class TypeFixedValueTest {

    private static final String ELEMENT_ID = "Patient.name";
    private static final String ELEMENT_PATH = "Patient.name";
    private static final String LOCAL_NAME = "name";
    private static final TypeName TYPE = TypeName.get(String.class);

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /** Builds a fully configured value with an explicitly empty {@code value}. */
    private static TypeFixedValue newFullyConfiguredValue() {
        return TypeFixedValue.builder()
                .withElementId(ELEMENT_ID)
                .withElementPath(ELEMENT_PATH)
                .withLocalName(LOCAL_NAME)
                .withType(TYPE)
                .withValue(Optional.<StringifiedValue>empty())
                .build();
    }

    /** Builds a minimal value that only carries an element id. */
    private static TypeFixedValue newValueWithId(String elementId) {
        return TypeFixedValue.builder()
                .withElementId(elementId)
                .withElementPath(elementId)
                .withLocalName(elementId)
                .withType(TYPE)
                .build();
    }

    // ------------------------------------------------------------------
    // builder / construction
    // ------------------------------------------------------------------

    @Test
    public void testBuilderBuildsInstanceWithoutAnyMandatoryField() {
        TypeFixedValue value = TypeFixedValue.builder().build();

        assertNotNull(value);
        assertNull("elementId must default to null", value.getElementId());
        assertNull("elementPath must default to null", value.getElementPath());
        assertNull("localName must default to null", value.getLocalName());
        assertNull("type must default to null", value.getType());
        assertEquals("value must default to an empty Optional", Optional.empty(), value.getValue());
        assertTrue("component values must be empty by default", value.getComponentValues().isEmpty());
        assertFalse(value.isComplex());
    }

    @Test
    public void testBuilderSettersAreChainableAndProduceConfiguredInstance() {
        TypeFixedValue value = TypeFixedValue.builder()
                .withElementId(ELEMENT_ID)
                .withElementPath(ELEMENT_PATH)
                .withLocalName(LOCAL_NAME)
                .withType(TYPE)
                .withValue(Optional.<StringifiedValue>empty())
                .build();

        assertEquals(ELEMENT_ID, value.getElementId());
        assertEquals(ELEMENT_PATH, value.getElementPath());
        assertEquals(LOCAL_NAME, value.getLocalName());
        assertEquals(TYPE, value.getType());
        assertNotNull(value.getValue());
        assertFalse(value.getValue().isPresent());
    }

    @Test
    public void testGettersReturnConfiguredValues() {
        TypeFixedValue value = newFullyConfiguredValue();

        assertEquals(ELEMENT_ID, value.getElementId());
        assertEquals(ELEMENT_PATH, value.getElementPath());
        assertEquals(LOCAL_NAME, value.getLocalName());
        assertEquals(TYPE, value.getType());
    }

    @Test
    public void testGetValueIsEmptyByDefault() {
        TypeFixedValue value = TypeFixedValue.builder().withElementId("any").build();

        Optional<StringifiedValue> actual = value.getValue();

        assertNotNull("@Builder.Default must provide a non-null Optional", actual);
        assertTrue(actual.isEmpty());
        assertEquals(Optional.empty(), actual);
    }

    @Test
    public void testGetValueReturnsExplicitlyConfiguredEmptyOptional() {
        TypeFixedValue value = TypeFixedValue.builder()
                .withElementId("any")
                .withValue(Optional.<StringifiedValue>empty())
                .build();

        assertEquals(Optional.empty(), value.getValue());
        assertFalse(value.getValue().isPresent());
    }

    // ------------------------------------------------------------------
    // isComplex / getComponentValues / addComponentValue
    // ------------------------------------------------------------------

    @Test
    public void testGetComponentValuesIsEmptyByDefault() {
        TypeFixedValue value = newFullyConfiguredValue();

        ImmutableList<ITypeFixedValue> components = value.getComponentValues();

        assertNotNull(components);
        assertTrue(components.isEmpty());
        assertEquals(ImmutableList.of(), components);
    }

    @Test
    public void testIsComplexIsFalseWhenNoComponentValuesExist() {
        TypeFixedValue value = newFullyConfiguredValue();

        assertFalse(value.isComplex());
    }

    @Test
    public void testIsComplexIsTrueAfterAddingAComponentValue() {
        TypeFixedValue value = newValueWithId("root");
        assertFalse("must not be complex before adding a component", value.isComplex());

        value.addComponentValue(newValueWithId("child"));

        assertTrue("must be complex after adding a component", value.isComplex());
    }

    @Test
    public void testGetComponentValuesPreservesInsertionOrder() {
        TypeFixedValue root = newValueWithId("root");
        TypeFixedValue first = newValueWithId("first");
        TypeFixedValue second = newValueWithId("second");

        root.addComponentValue(first);
        root.addComponentValue(second);

        ImmutableList<ITypeFixedValue> components = root.getComponentValues();

        assertEquals(2, components.size());
        assertSame(first, components.get(0));
        assertSame(second, components.get(1));
        assertEquals(ImmutableList.of(first, second), components);
    }

    @Test
    public void testGetComponentValuesReturnsImmutableList() {
        TypeFixedValue root = newValueWithId("root");
        root.addComponentValue(newValueWithId("child"));

        ImmutableList<ITypeFixedValue> components = root.getComponentValues();

        try {
            components.add(newValueWithId("another"));
            fail("Expected the returned component list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected: ImmutableList does not support modification
        }

        assertEquals("internal state must stay untouched", 1, root.getComponentValues().size());
    }

    @Test
    public void testGetComponentValuesReturnsDefensiveCopy() {
        TypeFixedValue root = newValueWithId("root");
        TypeFixedValue child = newValueWithId("child");
        root.addComponentValue(child);

        ImmutableList<ITypeFixedValue> snapshot = root.getComponentValues();
        assertEquals(ImmutableList.of(child), snapshot);

        root.addComponentValue(newValueWithId("other"));

        assertEquals("previously returned snapshot must not change", ImmutableList.of(child), snapshot);
        assertEquals(2, root.getComponentValues().size());
        assertNotSame("every call must return a fresh list", snapshot, root.getComponentValues());
    }

    @Test
    public void testComponentValuesAreNotSharedBetweenInstances() {
        TypeFixedValue first = newValueWithId("first");
        TypeFixedValue second = newValueWithId("second");

        first.addComponentValue(newValueWithId("child"));

        assertEquals(1, first.getComponentValues().size());
        assertTrue(first.isComplex());
        assertTrue(second.getComponentValues().isEmpty());
        assertFalse(second.isComplex());
    }

    @Test
    public void testAddComponentValueDoesNotValidateNullArgument() {
        TypeFixedValue root = newValueWithId("root");

        // The backing ArrayList performs no validation, therefore no exception is thrown and
        // the value is reported as complex. (Rendering / copying such a list is not part of the
        // documented contract and therefore not asserted here.)
        root.addComponentValue(null);

        assertTrue(root.isComplex());
        assertEquals(1, root.getComponentValues().size());
    }

    // ------------------------------------------------------------------
    // toString
    // ------------------------------------------------------------------

    @Test
    public void testToStringWithoutValueAndWithoutComponentValues() {
        TypeFixedValue value = TypeFixedValue.builder().withElementId("Patient.id").build();

        assertEquals("TypeFixedValue [elementID=Patient.id, values={  }]", value.toString());
    }

    @Test
    public void testToStringWithSingleComponentValue() {
        TypeFixedValue root = TypeFixedValue.builder().withElementId("root").build();
        root.addComponentValue(TypeFixedValue.builder().withElementId("child").build());

        assertEquals("TypeFixedValue [elementID=root, values={ "
                        + "TypeFixedValue [elementID=child, values={  }] }]",
                root.toString());
    }

    @Test
    public void testToStringJoinsMultipleComponentValues() {
        TypeFixedValue root = TypeFixedValue.builder().withElementId("root").build();
        root.addComponentValue(TypeFixedValue.builder().withElementId("first").build());
        root.addComponentValue(TypeFixedValue.builder().withElementId("second").build());

        assertEquals("TypeFixedValue [elementID=root, values={ "
                        + "TypeFixedValue [elementID=first, values={  }], "
                        + "TypeFixedValue [elementID=second, values={  }] }]",
                root.toString());
    }

    @Test
    public void testToStringRendersNestedComplexValues() {
        TypeFixedValue leaf = TypeFixedValue.builder().withElementId("leaf").build();
        TypeFixedValue middle = TypeFixedValue.builder().withElementId("middle").build();
        middle.addComponentValue(leaf);
        TypeFixedValue root = TypeFixedValue.builder().withElementId("root").build();
        root.addComponentValue(middle);

        assertEquals("TypeFixedValue [elementID=root, values={ "
                        + "TypeFixedValue [elementID=middle, values={ "
                        + "TypeFixedValue [elementID=leaf, values={  }] }] }]",
                root.toString());
    }

    @Test
    public void testToStringUsesElementIdOnly() {
        TypeFixedValue value = TypeFixedValue.builder()
                .withElementId("the-id")
                .withElementPath("some.element.path")
                .withLocalName("theLocalName")
                .build();

        String rendered = value.toString();

        assertTrue(rendered, rendered.contains("elementID=the-id"));
        assertFalse(rendered, rendered.contains("some.element.path"));
        assertFalse(rendered, rendered.contains("theLocalName"));
    }

    // ------------------------------------------------------------------
    // equals / hashCode
    // ------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeForIdenticalConfigurations() {
        TypeFixedValue first = newFullyConfiguredValue();
        TypeFixedValue second = newFullyConfiguredValue();

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
        assertFalse(first.equals(null));
        assertFalse(first.equals("not a TypeFixedValue"));
    }

    @Test
    public void testNotEqualWhenAnyConfiguredPropertyDiffers() {
        TypeFixedValue base = newFullyConfiguredValue();

        assertFalse(base.equals(TypeFixedValue.builder()
                .withElementId("otherId").withElementPath(ELEMENT_PATH)
                .withLocalName(LOCAL_NAME).withType(TYPE).build()));

        assertFalse(base.equals(TypeFixedValue.builder()
                .withElementId(ELEMENT_ID).withElementPath("otherPath")
                .withLocalName(LOCAL_NAME).withType(TYPE).build()));

        assertFalse(base.equals(TypeFixedValue.builder()
                .withElementId(ELEMENT_ID).withElementPath(ELEMENT_PATH)
                .withLocalName("otherLocalName").withType(TYPE).build()));

        assertFalse(base.equals(TypeFixedValue.builder()
                .withElementId(ELEMENT_ID).withElementPath(ELEMENT_PATH)
                .withLocalName(LOCAL_NAME).withType(TypeName.get(Integer.class)).build()));
    }

    // ------------------------------------------------------------------
    // interface contract
    // ------------------------------------------------------------------

    @Test
    public void testImplementsITypeFixedValueInterface() {
        TypeFixedValue value = newValueWithId("root");
        value.addComponentValue(newValueWithId("child"));

        ITypeFixedValue asInterface = value;

        assertEquals("root", asInterface.getElementId());
        assertEquals("root", asInterface.getElementPath());
        assertEquals("root", asInterface.getLocalName());
        assertEquals(TYPE, asInterface.getType());
        assertFalse(asInterface.getValue().isPresent());
        assertTrue(asInterface.isComplex());
        assertEquals(1, asInterface.getComponentValues().size());
        assertEquals("TypeFixedValue [elementID=root, values={ "
                + "TypeFixedValue [elementID=child, values={  }] }]", asInterface.toString());
    }
}

package de.fhlintstone.generator.structuredefinition.intermediate;
import de.fhlintstone.accessors.model.StringifiedValue;


import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.Test;

public class TypeFixedValueTest {

    private static TypeFixedValue createSimple(String elementId) {
        return TypeFixedValue.builder()
                .withElementId(elementId)
                .withElementPath("Element." + elementId)
                .withLocalName(elementId)
                .build();
    }

    @Test
    public void testBuilderSetsAllSimpleProperties() {
        TypeFixedValue fixedValue = TypeFixedValue.builder()
                .withElementId("element-1")
                .withElementPath("Patient.identifier")
                .withLocalName("identifier")
                .build();

        assertEquals("element-1", fixedValue.getElementId());
        assertEquals("Patient.identifier", fixedValue.getElementPath());
        assertEquals("identifier", fixedValue.getLocalName());
        assertNull(fixedValue.getType());
        assertEquals(Optional.empty(), fixedValue.getValue());
        assertFalse(fixedValue.isComplex());
        assertTrue(fixedValue.getComponentValues().isEmpty());
    }

    @Test
    public void testBuilderWithoutAnyValueLeavesEverythingEmpty() {
        TypeFixedValue fixedValue = TypeFixedValue.builder().build();

        assertNull(fixedValue.getElementId());
        assertNull(fixedValue.getElementPath());
        assertNull(fixedValue.getLocalName());
        assertNull(fixedValue.getType());
        assertTrue(fixedValue.getValue().isPresent() == false);
        assertEquals(Optional.empty(), fixedValue.getValue());
        assertFalse(fixedValue.isComplex());
        assertEquals(0, fixedValue.getComponentValues().size());
    }

    @Test
    public void testGetValueIsEmptyOptionalByDefault() {
        TypeFixedValue fixedValue = createSimple("element-x");

        Optional<StringifiedValue> value = fixedValue.getValue();
        assertTrue(value.isPresent() == false);
        assertEquals(Optional.empty(), value);
    }

    @Test
    public void testIsComplexIsFalseWithoutComponentValues() {
        TypeFixedValue fixedValue = createSimple("parent");

        assertFalse(fixedValue.isComplex());
    }

    @Test
    public void testAddComponentValueMakesValueComplexAndKeepsOrder() {
        TypeFixedValue parent = createSimple("parent");
        TypeFixedValue childOne = createSimple("child-1");
        TypeFixedValue childTwo = createSimple("child-2");

        parent.addComponentValue(childOne);
        parent.addComponentValue(childTwo);

        assertTrue(parent.isComplex());

        List<ITypeFixedValue> componentValues = parent.getComponentValues();
        assertEquals(2, componentValues.size());
        assertSame(childOne, componentValues.get(0));
        assertSame(childTwo, componentValues.get(1));
    }

    @Test
    public void testAddSingleComponentValueMakesValueComplex() {
        TypeFixedValue parent = createSimple("parent");
        TypeFixedValue child = createSimple("child");

        parent.addComponentValue(child);

        assertTrue(parent.isComplex());
        assertEquals(1, parent.getComponentValues().size());
        assertSame(child, parent.getComponentValues().get(0));
    }

    @Test
    public void testGetComponentValuesReturnsImmutableCopy() {
        TypeFixedValue parent = createSimple("parent");
        TypeFixedValue child = createSimple("child");
        parent.addComponentValue(child);

        List<ITypeFixedValue> componentValues = parent.getComponentValues();
        assertThrows(UnsupportedOperationException.class,
                () -> componentValues.add(createSimple("another")));
    }

    @Test
    public void testGetEmptyComponentValuesReturnsImmutableEmptyList() {
        TypeFixedValue fixedValue = createSimple("simple");

        List<ITypeFixedValue> componentValues = fixedValue.getComponentValues();
        assertTrue(componentValues.isEmpty());
        assertThrows(UnsupportedOperationException.class,
                () -> componentValues.add(fixedValue));
    }

    @Test
    public void testGetComponentValuesSnapshotIsNotAffectedByLaterAdditions() {
        TypeFixedValue parent = createSimple("parent");
        parent.addComponentValue(createSimple("child-1"));

        List<ITypeFixedValue> snapshot = parent.getComponentValues();
        assertEquals(1, snapshot.size());

        parent.addComponentValue(createSimple("child-2"));

        assertEquals(1, snapshot.size());
        assertEquals(2, parent.getComponentValues().size());
    }

    @Test
    public void testToStringWithoutValueAndWithoutComponents() {
        assertEquals("TypeFixedValue [elementID=root, values={  }]",
                createSimple("root").toString());
    }

    @Test
    public void testToStringWithSingleComponentValue() {
        TypeFixedValue parent = createSimple("root");
        parent.addComponentValue(createSimple("child"));

        assertEquals("TypeFixedValue [elementID=root, values={ "
                        + "TypeFixedValue [elementID=child, values={  }] }]",
                parent.toString());
    }

    @Test
    public void testToStringWithMultipleComponentValuesJoinsThemWithComma() {
        TypeFixedValue parent = createSimple("root");
        parent.addComponentValue(createSimple("child-1"));
        parent.addComponentValue(createSimple("child-2"));

        assertEquals("TypeFixedValue [elementID=root, values={ "
                        + "TypeFixedValue [elementID=child-1, values={  }], "
                        + "TypeFixedValue [elementID=child-2, values={  }] }]",
                parent.toString());
    }

    @Test
    public void testToStringSupportsNestedComponentValues() {
        TypeFixedValue root = createSimple("root");
        TypeFixedValue child = createSimple("child-1");
        child.addComponentValue(createSimple("grand-child"));
        root.addComponentValue(child);
        root.addComponentValue(createSimple("child-2"));

        assertEquals("TypeFixedValue [elementID=root, values={ "
                        + "TypeFixedValue [elementID=child-1, values={ "
                        + "TypeFixedValue [elementID=grand-child, values={  }] }], "
                        + "TypeFixedValue [elementID=child-2, values={  }] }]",
                root.toString());
    }

    @Test
    public void testToStringContainsElementId() {
        TypeFixedValue fixedValue = createSimple("my-element-id");

        assertTrue(fixedValue.toString().contains("TypeFixedValue [elementID=my-element-id"));
    }

    @Test
    public void testEqualsAndHashCodeForIdenticalValues() {
        TypeFixedValue first = createSimple("same-id");
        TypeFixedValue second = createSimple("same-id");

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testEqualsDistinguishesDifferentElementIds() {
        TypeFixedValue first = createSimple("id-one");
        TypeFixedValue second = createSimple("id-two");

        assertNotEquals(first, second);
    }

    @Test
    public void testEqualsWithNullAndOtherTypes() {
        TypeFixedValue fixedValue = createSimple("some-id");

        assertNotEquals(null, fixedValue);
        assertNotEquals(fixedValue, null);
        assertFalse(fixedValue.equals("TypeFixedValue [elementID=some-id, values={  }]"));
    }

    @Test
    public void testEqualsWithSamePropertiesButDifferentPaths() {
        TypeFixedValue first = TypeFixedValue.builder()
                .withElementId("id")
                .withElementPath("path.one")
                .withLocalName("local")
                .build();
        TypeFixedValue second = TypeFixedValue.builder()
                .withElementId("id")
                .withElementPath("path.two")
                .withLocalName("local")
                .build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testBuilderCreatesIndependentInstances() {
        TypeFixedValue first = createSimple("independent");
        first.addComponentValue(createSimple("child"));

        TypeFixedValue second = createSimple("independent");

        assertTrue(second.getComponentValues().isEmpty());
        assertFalse(second.isComplex());
        assertTrue(first.isComplex());
        assertEquals(1, first.getComponentValues().size());
    }
}

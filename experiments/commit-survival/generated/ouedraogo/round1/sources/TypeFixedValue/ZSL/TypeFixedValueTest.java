
/*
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
package de.fhlintstone.generator.structuredefinition.intermediate;
import de.fhlintstone.accessors.model.StringifiedValue;


import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.junit.Test;

/**
 * Comprehensive unit tests for {@link TypeFixedValue}.
 *
 * <p>Note: {@code StringifiedValue} and {@code TypeName} instances are deliberately never instantiated
 * here, because neither type exposes a public construction API in the signatures under test. All
 * assertions therefore focus on the behaviour that can be observed through the builder, the getters,
 * the component value handling, {@code toString()}, {@code equals()} and {@code hashCode()}.</p>
 */
public class TypeFixedValueTest {

    private static final String ELEMENT_ID = "de.fhlintstone.StructureDefinition-Patient.name";
    private static final String ELEMENT_PATH = "Patient.name";
    private static final String LOCAL_NAME = "name";

    // ------------------------------------------------------------------------------------------
    // Builder / scalar property accessors
    // ------------------------------------------------------------------------------------------

    @Test
    public void builderShouldExposeAllScalarPropertiesViaGetters() {
        TypeFixedValue fixedValue = TypeFixedValue.builder()
                .withElementId(ELEMENT_ID)
                .withElementPath(ELEMENT_PATH)
                .withLocalName(LOCAL_NAME)
                .build();

        assertEquals(ELEMENT_ID, fixedValue.getElementId());
        assertEquals(ELEMENT_PATH, fixedValue.getElementPath());
        assertEquals(LOCAL_NAME, fixedValue.getLocalName());
    }

    @Test
    public void unsetPropertiesShouldBeReportedAsAbsent() {
        TypeFixedValue fixedValue = TypeFixedValue.builder().build();

        assertNull("elementId was not set", fixedValue.getElementId());
        assertNull("elementPath was not set", fixedValue.getElementPath());
        assertNull("localName was not set", fixedValue.getLocalName());
        assertNull("type was not set", fixedValue.getType());
    }

    @Test
    public void valueShouldDefaultToAnEmptyOptional() {
        TypeFixedValue fixedValue = TypeFixedValue.builder()
                .withElementId(ELEMENT_ID)
                .build();

        Optional<StringifiedValue> value = fixedValue.getValue();

        assertNotNullValue(value);
        assertFalse("value must default to empty", value.isPresent());
        assertEquals(Optional.empty(), value);
    }

    @Test
    public void freshlyBuiltValueShouldBeSimpleAndHaveNoComponentValues() {
        TypeFixedValue fixedValue = TypeFixedValue.builder()
                .withElementId(ELEMENT_ID)
                .build();

        assertFalse("a value without components must not be complex", fixedValue.isComplex());
        assertTrue("component values must be empty by default", fixedValue.getComponentValues().isEmpty());
    }

    // ------------------------------------------------------------------------------------------
    // isComplex() / addComponentValue() / getComponentValues()
    // ------------------------------------------------------------------------------------------

    @Test
    public void shouldBecomeComplexAfterAddingAComponentValue() {
        TypeFixedValue parent = newValue("parent");
        TypeFixedValue child = newValue("child");

        assertFalse(parent.isComplex());

        parent.addComponentValue(child);

        assertTrue(parent.isComplex());
        assertEquals(1, parent.getComponentValues().size());
        assertSame("the very same instance must be stored", child, parent.getComponentValues().get(0));
    }

    @Test
    public void shouldKeepInsertionOrderOfComponentValues() {
        TypeFixedValue parent = newValue("parent");
        TypeFixedValue first = newValue("first");
        TypeFixedValue second = newValue("second");
        TypeFixedValue third = newValue("third");

        parent.addComponentValue(first);
        parent.addComponentValue(second);
        parent.addComponentValue(third);

        List<ITypeFixedValue> componentValues = parent.getComponentValues();

        assertEquals(3, componentValues.size());
        assertSame(first, componentValues.get(0));
        assertSame(second, componentValues.get(1));
        assertSame(third, componentValues.get(2));
        assertThat(componentValues, Matchers.contains(first, second, third));
    }

    @Test
    public void shouldAcceptTheSameComponentValueMoreThanOnce() {
        TypeFixedValue parent = newValue("parent");
        TypeFixedValue shared = newValue("shared");

        parent.addComponentValue(shared);
        parent.addComponentValue(shared);

        assertTrue(parent.isComplex());
        assertEquals(2, parent.getComponentValues().size());
        assertThat(parent.getComponentValues(), Matchers.contains(shared, shared));
    }

    @Test
    public void shouldSupportNestedComponentValues() {
        TypeFixedValue grandChild = newValue("grand-child");
        TypeFixedValue child = newValue("child");
        TypeFixedValue parent = newValue("parent");

        child.addComponentValue(grandChild);
        parent.addComponentValue(child);

        assertFalse(grandChild.isComplex());
        assertTrue(child.isComplex());
        assertTrue(parent.isComplex());

        assertEquals(1, parent.getComponentValues().size());
        assertSame(child, parent.getComponentValues().get(0));
        assertEquals(1, child.getComponentValues().size());
        assertSame(grandChild, child.getComponentValues().get(0));
        assertTrue(grandChild.getComponentValues().isEmpty());
    }

    @Test
    public void returnedComponentValuesShouldBeAnImmutableList() {
        TypeFixedValue parent = newValue("parent");
        parent.addComponentValue(newValue("child"));

        List<ITypeFixedValue> componentValues = parent.getComponentValues();

        assertTrue("an ImmutableList is expected", componentValues instanceof ImmutableList);

        try {
            componentValues.add(newValue("another"));
            fail("Expected the returned component values to be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected - the returned list is a defensive copy
        }

        assertEquals("the internal state must not have changed", 1, parent.getComponentValues().size());
    }

    @Test
    public void previouslyReturnedComponentValuesShouldNotReflectLaterAdditions() {
        TypeFixedValue parent = newValue("parent");

        List<ITypeFixedValue> snapshot = parent.getComponentValues();
        assertTrue(snapshot.isEmpty());

        parent.addComponentValue(newValue("child"));

        assertTrue("previously returned list must stay unchanged", snapshot.isEmpty());
        assertEquals(1, parent.getComponentValues().size());
    }

    @Test
    public void repeatedCallsShouldReturnEquivalentComponentValues() {
        TypeFixedValue parent = newValue("parent");
        TypeFixedValue child = newValue("child");
        parent.addComponentValue(child);

        assertEquals(parent.getComponentValues(), parent.getComponentValues());
        assertThat(parent.getComponentValues(), Matchers.contains(child));
    }

    @Test
    public void componentValuesShouldBeUsableThroughTheInterface() {
        TypeFixedValue parent = newValue("parent");
        ITypeFixedValue child = newValue("child");
        parent.addComponentValue(child);

        ImmutableList<ITypeFixedValue> componentValues = parent.getComponentValues();

        assertEquals(1, componentValues.size());
        ITypeFixedValue retrieved = componentValues.get(0);
        assertSame(child, retrieved);
        assertEquals("child", retrieved.getElementId());
        assertFalse(retrieved.isComplex());
    }

    // ------------------------------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------------------------------

    @Test
    public void toStringShouldRenderEmptyComponentListIfNoValueIsPresent() {
        TypeFixedValue fixedValue = TypeFixedValue.builder()
                .withElementId("patient")
                .build();

        assertEquals("TypeFixedValue [elementID=patient, values={  }]", fixedValue.toString());
    }

    @Test
    public void toStringShouldRenderMissingElementIdAsLiteralNull() {
        TypeFixedValue fixedValue = TypeFixedValue.builder().build();

        assertEquals("TypeFixedValue [elementID=null, values={  }]", fixedValue.toString());
    }

    @Test
    public void toStringShouldRenderASingleComponentValue() {
        TypeFixedValue parent = TypeFixedValue.builder().withElementId("parent").build();
        parent.addComponentValue(TypeFixedValue.builder().withElementId("child-1").build());

        assertEquals(
                "TypeFixedValue [elementID=parent, values={ TypeFixedValue [elementID=child-1, values={  }] }]",
                parent.toString());
    }

    @Test
    public void toStringShouldRenderAllComponentValuesInInsertionOrder() {
        TypeFixedValue parent = TypeFixedValue.builder().withElementId("parent").build();
        parent.addComponentValue(TypeFixedValue.builder().withElementId("a").build());
        parent.addComponentValue(TypeFixedValue.builder().withElementId("b").build());

        assertEquals(
                "TypeFixedValue [elementID=parent, values={ TypeFixedValue [elementID=a, values={  }],"
                        + " TypeFixedValue [elementID=b, values={  }] }]",
                parent.toString());
    }

    @Test
    public void toStringShouldReflectComponentValuesAddedAfterwards() {
        TypeFixedValue parent = TypeFixedValue.builder().withElementId("parent").build();
        String before = parent.toString();
        assertEquals("TypeFixedValue [elementID=parent, values={  }]", before);

        parent.addComponentValue(TypeFixedValue.builder().withElementId("child-1").build());

        String after = parent.toString();
        assertNotEquals(before, after);
        assertEquals(
                "TypeFixedValue [elementID=parent, values={ TypeFixedValue [elementID=child-1, values={  }] }]",
                after);
    }

    @Test
    public void toStringShouldRecursivelyDescribeNestedComponentValues() {
        TypeFixedValue grandChild = TypeFixedValue.builder().withElementId("grand-child").build();
        TypeFixedValue child = TypeFixedValue.builder().withElementId("child").build();
        TypeFixedValue parent = TypeFixedValue.builder().withElementId("parent").build();

        child.addComponentValue(grandChild);
        parent.addComponentValue(child);

        assertEquals(
                "TypeFixedValue [elementID=parent, values={ TypeFixedValue [elementID=child,"
                        + " values={ TypeFixedValue [elementID=grand-child, values={  }] }] }]",
                parent.toString());
    }

    @Test
    public void toStringShouldIgnoreScalarPropertiesOtherThanElementId() {
        TypeFixedValue minimal = TypeFixedValue.builder().withElementId("same").build();
        TypeFixedValue extended = TypeFixedValue.builder()
                .withElementId("same")
                .withElementPath("Some.path")
                .withLocalName("some")
                .build();

        assertEquals(minimal.toString(), extended.toString());
    }

    // ------------------------------------------------------------------------------------------
    // equals() / hashCode()
    // ------------------------------------------------------------------------------------------

    @Test
    public void shouldBeEqualToItself() {
        TypeFixedValue fixedValue = newValue(ELEMENT_ID);

        assertEquals(fixedValue, fixedValue);
    }

    @Test
    public void shouldBeEqualForIdenticalPropertyValues() {
        TypeFixedValue first = newValue(ELEMENT_ID);
        TypeFixedValue second = TypeFixedValue.builder()
                .withElementId(ELEMENT_ID)
                .withElementPath(ELEMENT_PATH)
                .withLocalName(LOCAL_NAME)
                .build();

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void shouldBeEqualForStructurallyIdenticalComponentTrees() {
        TypeFixedValue firstParent = newValue("parent");
        firstParent.addComponentValue(newValue("child"));

        TypeFixedValue secondParent = TypeFixedValue.builder()
                .withElementId("parent")
                .withElementPath("ignored.for.comparison")
                .build();
        secondParent.addComponentValue(TypeFixedValue.builder().withElementId("child").build());

        assertEquals(firstParent, secondParent);
        assertEquals(firstParent.hashCode(), secondParent.hashCode());
    }

    @Test
    public void shouldNotBeEqualToNull() {
        assertFalse(newValue(ELEMENT_ID).equals(null));
    }

    @Test
    public void shouldNotBeEqualToAForeignObject() {
        assertFalse(newValue(ELEMENT_ID).equals("TypeFixedValue [elementID=" + ELEMENT_ID + ", values={  }]"));
    }

    @Test
    public void shouldNotBeEqualWhenElementIdDiffers() {
        TypeFixedValue first = newValue("first");
        TypeFixedValue second = newValue("second");

        assertNotEquals(first, second);
        assertNotEquals(second, first);
    }

    @Test
    public void shouldNotBeEqualWhenElementPathDiffers() {
        TypeFixedValue first = TypeFixedValue.builder().withElementId(ELEMENT_ID).withElementPath("A.b").build();
        TypeFixedValue second = TypeFixedValue.builder().withElementId(ELEMENT_ID).withElementPath("A.c").build();

        assertNotEquals(first, second);
    }

    @Test
    public void shouldNotBeEqualWhenLocalNameDiffers() {
        TypeFixedValue first = TypeFixedValue.builder().withElementId(ELEMENT_ID).withLocalName("a").build();
        TypeFixedValue second = TypeFixedValue.builder().withElementId(ELEMENT_ID).withLocalName("b").build();

        assertNotEquals(first, second);
    }

    @Test
    public void shouldNotBeEqualWhenOnlyOneSideHasComponentValues() {
        TypeFixedValue simple = newValue("same");
        TypeFixedValue complex = newValue("same");
        complex.addComponentValue(newValue("child"));

        assertNotEquals(simple, complex);
        assertNotEquals(complex, simple);
    }

    @Test
    public void shouldNotBeEqualWhenComponentValuesDiffer() {
        TypeFixedValue first = newValue("parent");
        first.addComponentValue(newValue("child-a"));

        TypeFixedValue second = newValue("parent");
        second.addComponentValue(newValue("child-b"));

        assertNotEquals(first, second);
    }

    // ------------------------------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------------------------------

    private static TypeFixedValue newValue(String elementId) {
        return TypeFixedValue.builder()
                .withElementId(elementId)
                .build();
    }

    private static void assertNotNullValue(Object value) {
        assertTrue("expected a non-null value but got null", value != null);
    }
}


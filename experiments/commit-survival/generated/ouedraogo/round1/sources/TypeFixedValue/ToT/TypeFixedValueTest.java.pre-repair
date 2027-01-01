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
package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import java.util.List;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.junit.Test;

/**
 * Tests for {@link TypeFixedValue}.
 *
 * <p>Two code paths cannot be reached with the publicly available API surface and are therefore
 * deliberately not exercised here:
 * <ul>
 *   <li>the {@code value.isPresent()} branch of {@link TypeFixedValue#toString()}, because
 *       {@link StringifiedValue} exposes neither a public constructor nor a factory method;</li>
 *   <li>a non-{@code null} {@link com.palantir.javapoet.TypeName}, because no factory method of
 *       {@code TypeName} is part of the tested API surface.</li>
 * </ul>
 * All collaborators are real objects created through {@link TypeFixedValue#builder()}; nothing is
 * mocked or subclassed.
 */
public class TypeFixedValueTest {

    private static final String ELEMENT_ID = "StructureDefinition-Patient.name";
    private static final String ELEMENT_PATH = "Patient.name";
    private static final String LOCAL_NAME = "name";

    // ------------------------------------------------------------------ helpers

    /**
     * Creates a leaf fixed value carrying the shared path/name but the given element id.
     */
    private static TypeFixedValue leaf(final String elementId) {
        return TypeFixedValue.builder()
                .withElementId(elementId)
                .withElementPath(ELEMENT_PATH)
                .withLocalName(LOCAL_NAME)
                .build();
    }

    /**
     * Creates a container fixed value without any component value yet.
     */
    private static TypeFixedValue parent() {
        return TypeFixedValue.builder()
                .withElementId("root")
                .withElementPath("Compound")
                .withLocalName("compound")
                .build();
    }

    // --------------------------------------------------------- builder / getters

    @Test
    public void builderShouldExposeEveryConfiguredProperty() {
        final TypeFixedValue value = TypeFixedValue.builder()
                .withElementId(ELEMENT_ID)
                .withElementPath(ELEMENT_PATH)
                .withLocalName(LOCAL_NAME)
                .build();

        assertEquals(ELEMENT_ID, value.getElementId());
        assertEquals(ELEMENT_PATH, value.getElementPath());
        assertEquals(LOCAL_NAME, value.getLocalName());
        assertEquals(Optional.<StringifiedValue>empty(), value.getValue());
    }

    @Test
    public void newInstanceShouldHaveNoPropertiesConfigured() {
        final TypeFixedValue value = TypeFixedValue.builder().build();

        assertNull(value.getElementId());
        assertNull(value.getElementPath());
        assertNull(value.getLocalName());
        // No TypeName factory method is available in the tested API surface, so 'type' stays unset.
        assertNull(value.getType());

        assertNotNull(value.getValue());
        assertEquals(Optional.<StringifiedValue>empty(), value.getValue());
        assertFalse(value.getValue().isPresent());

        assertFalse(value.isComplex());
        assertTrue(value.getComponentValues().isEmpty());
    }

    @Test
    public void explicitlyProvidingAnEmptyValueShouldStayEmpty() {
        final TypeFixedValue value = TypeFixedValue.builder()
                .withElementId(ELEMENT_ID)
                .withValue(Optional.<StringifiedValue>empty())
                .build();

        assertFalse(value.getValue().isPresent());
        assertEquals(Optional.<StringifiedValue>empty(), value.getValue());
    }

    // -------------------------------------------------------------- isComplex()

    @Test
    public void shouldBeSimpleAsLongAsNoComponentIsAdded() {
        assertFalse(parent().isComplex());
    }

    @Test
    public void shouldBeComplexAfterTheFirstComponentWasAdded() {
        final TypeFixedValue value = parent();
        value.addComponentValue(leaf("child"));

        assertTrue(value.isComplex());
    }

    @Test
    public void complexFlagShouldSurviveAdditionalComponents() {
        final TypeFixedValue value = parent();
        value.addComponentValue(leaf("child-a"));
        value.addComponentValue(leaf("child-b"));

        assertTrue(value.isComplex());
    }

    // ------------------------------------------------------ getComponentValues()

    @Test
    public void componentValuesShouldBeExposedInInsertionOrder() {
        final TypeFixedValue first = leaf("first");
        final TypeFixedValue second = leaf("second");
        final TypeFixedValue value = parent();
        value.addComponentValue(first);
        value.addComponentValue(second);

        final List<ITypeFixedValue> componentValues = value.getComponentValues();

        assertEquals(2, componentValues.size());
        assertSame(first, componentValues.get(0));
        assertSame(second, componentValues.get(1));
    }

    @Test
    public void componentValuesShouldNotBeModifiableThroughTheReturnedList() {
        final TypeFixedValue value = parent();
        value.addComponentValue(leaf("child"));

        final List<ITypeFixedValue> componentValues = value.getComponentValues();
        try {
            componentValues.add(leaf("injected"));
            fail("Expected the returned component list to be immutable.");
        } catch (final UnsupportedOperationException expected) {
            // ImmutableList rejects structural modification - this is the intended contract.
        }

        assertEquals(1, value.getComponentValues().size());
        assertTrue(value.isComplex());
    }

    @Test
    public void previouslyReturnedComponentValuesShouldNotChangeWhenMoreArrive() {
        final TypeFixedValue value = parent();
        value.addComponentValue(leaf("child"));

        final List<ITypeFixedValue> snapshot = value.getComponentValues();
        value.addComponentValue(leaf("second-child"));

        assertEquals(1, snapshot.size());
        assertEquals(2, value.getComponentValues().size());
    }

    @Test
    public void shouldSupportDeeplyNestedComponentTrees() {
        final TypeFixedValue root = parent();
        final TypeFixedValue branch = leaf("branch");
        final TypeFixedValue deepest = leaf("leaf");
        branch.addComponentValue(deepest);
        root.addComponentValue(branch);

        assertTrue(root.isComplex());
        assertEquals(1, root.getComponentValues().size());

        final ITypeFixedValue exportedBranch = root.getComponentValues().get(0);
        assertTrue(exportedBranch.isComplex());
        assertEquals(1, exportedBranch.getComponentValues().size());
        assertSame(deepest, exportedBranch.getComponentValues().get(0));

        assertEquals(
                "TypeFixedValue [elementID=root, values={ TypeFixedValue [elementID=branch, "
                        + "values={ TypeFixedValue [elementID=leaf, values={  }] }] }]",
                root.toString());
    }

    // ------------------------------------------------------- addComponentValue()

    @Test
    public void addComponentValueShouldStoreTheVerySameInstance() {
        final TypeFixedValue child = leaf("child");
        final TypeFixedValue value = parent();

        value.addComponentValue(child);

        assertEquals(1, value.getComponentValues().size());
        assertSame(child, value.getComponentValues().get(0));
    }

    /**
     * Documents the current behaviour for an invalid input: storing a {@code null} component is
     * accepted by the underlying {@link ArrayList}, but exporting the components fails, because
     * {@code ImmutableList.copyOf(..)} rejects {@code null} elements.
     */
    @Test
    public void addingANullComponentShouldBeStoredButCannotBeExported() {
        final TypeFixedValue value = parent();
        value.addComponentValue(null);

        assertTrue(value.isComplex());
        try {
            value.getComponentValues();
            fail("Expected a NullPointerException while copying a null component value.");
        } catch (final NullPointerException expected) {
            // Expected: ImmutableList.copyOf(..) rejects null entries.
        }
    }

    // --------------------------------------------------------------- toString()

    @Test
    public void toStringShouldRenderAnEmptyValueBlockForLeafValues() {
        assertEquals("TypeFixedValue [elementID=ElementId, values={  }]", leaf("ElementId").toString());
    }

    @Test
    public void toStringShouldRenderASingleNestedComponent() {
        final TypeFixedValue value = parent();
        value.addComponentValue(leaf("child"));

        assertEquals(
                "TypeFixedValue [elementID=root, values={ TypeFixedValue [elementID=child, values={  }] }]",
                value.toString());
    }

    @Test
    public void toStringShouldJoinMultipleComponentsWithCommaAndSpace() {
        final TypeFixedValue first = leaf("first");
        final TypeFixedValue second = leaf("second");
        final TypeFixedValue value = parent();
        value.addComponentValue(first);
        value.addComponentValue(second);

        final String text = value.toString();

        assertThat(text, Matchers.startsWith("TypeFixedValue [elementID=root, values={ "));
        assertTrue(text.endsWith(" }]"));
        assertTrue(text.contains(first.toString() + ", " + second.toString()));
        assertEquals(
                "TypeFixedValue [elementID=root, values={ " + first + ", " + second + " }]",
                text);
    }

    @Test
    public void toStringShouldTolerateAMissingElementId() {
        assertEquals("TypeFixedValue [elementID=null, values={  }]",
                TypeFixedValue.builder().build().toString());
    }

    // ------------------------------------------ equals()/hashCode() (Lombok) ---

    @Test
    public void equalityShouldBeReflexiveAndStable() {
        final TypeFixedValue value = parent();

        assertEquals(value, value);
        assertEquals(value.hashCode(), value.hashCode());
    }

    @Test
    public void structurallyIdenticalValuesShouldBeEqual() {
        final TypeFixedValue left = leaf("same");
        final TypeFixedValue right = leaf("same");

        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left.hashCode(), right.hashCode());
    }

    @Test
    public void differentElementIdsShouldProduceUnequalValues() {
        final TypeFixedValue left = leaf("left");
        final TypeFixedValue right = leaf("right");

        assertFalse(left.equals(right));
        assertFalse(right.equals(left));
    }

    @Test
    public void differentPathsOrLocalNamesShouldProduceUnequalValues() {
        final TypeFixedValue base = TypeFixedValue.builder()
                .withElementId("id")
                .withElementPath("path")
                .withLocalName("local")
                .build();
        final TypeFixedValue otherPath = TypeFixedValue.builder()
                .withElementId("id")
                .withElementPath("other")
                .withLocalName("local")
                .build();
        final TypeFixedValue otherLocalName = TypeFixedValue.builder()
                .withElementId("id")
                .withElementPath("path")
                .withLocalName("other")
                .build();

        assertFalse(base.equals(otherPath));
        assertFalse(base.equals(otherLocalName));
    }

    @Test
    public void addingAComponentShouldBreakEquality() {
        final TypeFixedValue left = leaf("same");
        final TypeFixedValue right = leaf("same");

        right.addComponentValue(leaf("child"));

        assertFalse(left.equals(right));
        assertFalse(right.equals(left));
    }

    @Test
    public void componentValuesShouldParticipateInEqualityAndHashCode() {
        final TypeFixedValue left = parent();
        left.addComponentValue(leaf("child"));
        final TypeFixedValue right = parent();
        right.addComponentValue(leaf("child"));

        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left.hashCode(), right.hashCode());
    }

    @Test
    public void equalsShouldRejectNullAndForeignObjects() {
        final TypeFixedValue value = parent();

        assertFalse(value.equals(null));
        assertFalse(value.equals("TypeFixedValue [elementID=root]"));
    }

    // ------------------------------------------------- interface contract view

    @Test
    public void shouldBehaveLikeTheIntermediateInterface() {
        final ITypeFixedValue value = TypeFixedValue.builder()
                .withElementId(ELEMENT_ID)
                .withElementPath(ELEMENT_PATH)
                .withLocalName(LOCAL_NAME)
                .build();
        value.addComponentValue(leaf("child"));

        assertTrue(value.isComplex());
        assertEquals(1, value.getComponentValues().size());
        assertEquals(ELEMENT_ID, value.getElementId());
        assertEquals(ELEMENT_PATH, value.getElementPath());
        assertEquals(LOCAL_NAME, value.getLocalName());
        assertEquals(Optional.<StringifiedValue>empty(), value.getValue());
        assertThat(value.toString(), Matchers.startsWith("TypeFixedValue [elementID="));
    }
}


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

import com.google.common.collect.ImmutableList;
import java.util.Optional;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Test case for {@link TopLevelClass}.
 */
public class TopLevelClassTest {

    private static final String OUTPUT_PATH = "src/main/java/de/fhlintstone/generated/Patient.java";

    private static final String DESCRIPTION = "The patient resource.";

    /**
     * Creates a {@link TopLevelClass} using the generated super builder.
     *
     * @param outputPath the output path
     * @return the created class
     */
    private TopLevelClass createTopLevelClass(final String outputPath) {
        return TopLevelClass.builder()
                .withOutputPath(outputPath)
                .withDescription(Optional.of(DESCRIPTION))
                .build();
    }

    /**
     * Creates a simple test double for a nested class.
     *
     * @param elementId the element id of the nested class
     * @return the nested class
     */
    private INestedClass createNestedClass(final String elementId) {
        final INestedClass nestedClass = Mockito.mock(INestedClass.class);
        Mockito.when(nestedClass.getElementId()).thenReturn(elementId);
        return nestedClass;
    }

    @Test
    public void testBuilderSetsOutputPath() {
        final TopLevelClass cut = createTopLevelClass(OUTPUT_PATH);

        assertEquals(OUTPUT_PATH, cut.getOutputPath());
    }

    @Test
    public void testBuilderSetsDescription() {
        final TopLevelClass cut = createTopLevelClass(OUTPUT_PATH);

        assertEquals(Optional.of(DESCRIPTION), cut.getDescription());
        assertTrue(cut.getDescription().isPresent());
    }

    @Test
    public void testBuilderWithEmptyDescription() {
        final TopLevelClass cut = TopLevelClass.builder()
                .withOutputPath(OUTPUT_PATH)
                .withDescription(Optional.<String>empty())
                .build();

        assertEquals(Optional.empty(), cut.getDescription());
        assertFalse(cut.getDescription().isPresent());
        assertEquals(OUTPUT_PATH, cut.getOutputPath());
    }

    @Test
    public void testBuilderWithoutOutputPathYieldsNull() {
        final TopLevelClass cut = TopLevelClass.builder().build();

        assertNull(cut.getOutputPath());
    }

    @Test
    public void testImplementsExpectedTypes() {
        final TopLevelClass cut = createTopLevelClass(OUTPUT_PATH);

        assertTrue(cut instanceof TopLevelClass);
        assertTrue(cut instanceof ITopLevelClass);
        assertTrue(cut instanceof ClassData);
        assertTrue(cut instanceof IClassData);
    }

    @Test
    public void testUsableAsTopLevelClass() {
        final ITopLevelClass topLevelClass = createTopLevelClass(OUTPUT_PATH);

        assertEquals(OUTPUT_PATH, topLevelClass.getOutputPath());
        assertEquals(Optional.of(DESCRIPTION), topLevelClass.getDescription());
        assertThat(topLevelClass.getNestedClasses(), Matchers.empty());
    }

    @Test
    public void testNoNestedClassesByDefault() {
        final TopLevelClass cut = createTopLevelClass(OUTPUT_PATH);

        final ImmutableList<INestedClass> nestedClasses = cut.getNestedClasses();

        assertNotNull(nestedClasses);
        assertThat(nestedClasses, Matchers.empty());
        assertTrue(nestedClasses.isEmpty());
    }

    @Test
    public void testAddSingleNestedClass() {
        final TopLevelClass cut = createTopLevelClass(OUTPUT_PATH);
        final INestedClass nestedClass = createNestedClass("Nested");

        cut.addNestedClass(nestedClass);

        assertThat(cut.getNestedClasses(), Matchers.contains(nestedClass));
        assertEquals(1, cut.getNestedClasses().size());
        assertSame(nestedClass, cut.getNestedClasses().get(0));
        assertEquals("Nested", cut.getNestedClasses().get(0).getElementId());
    }

    @Test
    public void testAddMultipleNestedClassesKeepsInsertionOrder() {
        final TopLevelClass cut = createTopLevelClass(OUTPUT_PATH);
        final INestedClass first = createNestedClass("First");
        final INestedClass second = createNestedClass("Second");
        final INestedClass third = createNestedClass("Third");

        cut.addNestedClass(first);
        cut.addNestedClass(second);
        cut.addNestedClass(third);

        assertThat(cut.getNestedClasses(), Matchers.contains(first, second, third));
        assertEquals(3, cut.getNestedClasses().size());
    }

    @Test
    public void testAddDuplicateNestedClass() {
        final TopLevelClass cut = createTopLevelClass(OUTPUT_PATH);
        final INestedClass nestedClass = createNestedClass("Duplicated");

        cut.addNestedClass(nestedClass);
        cut.addNestedClass(nestedClass);

        assertThat(cut.getNestedClasses(), Matchers.contains(nestedClass, nestedClass));
    }

    @Test
    public void testGetNestedClassesReturnsImmutableSnapshot() {
        final TopLevelClass cut = createTopLevelClass(OUTPUT_PATH);
        final INestedClass nestedClass = createNestedClass("Nested");
        final INestedClass laterClass = createNestedClass("Later");

        cut.addNestedClass(nestedClass);
        final ImmutableList<INestedClass> snapshot = cut.getNestedClasses();

        try {
            snapshot.add(laterClass);
            fail("Expected an UnsupportedOperationException for an immutable list.");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }

        cut.addNestedClass(laterClass);

        // the previously handed out list must not change
        assertThat(snapshot, Matchers.contains(nestedClass));
        // the current state contains both classes
        assertThat(cut.getNestedClasses(), Matchers.contains(nestedClass, laterClass));
    }

    @Test
    public void testAddNullNestedClassIsRejectedOnRetrieval() {
        final TopLevelClass cut = createTopLevelClass(OUTPUT_PATH);

        cut.addNestedClass(null);

        try {
            cut.getNestedClasses();
            fail("Expected a NullPointerException because immutable copies reject null elements.");
        } catch (final NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testNoAttributesByDefault() {
        final TopLevelClass cut = createTopLevelClass(OUTPUT_PATH);

        assertThat(cut.getAttributes(), Matchers.empty());
    }

    @Test
    public void testAddAttribute() {
        final TopLevelClass cut = createTopLevelClass(OUTPUT_PATH);
        final IClassAttribute attribute = Mockito.mock(IClassAttribute.class);

        cut.addAttribute(attribute);

        assertThat(cut.getAttributes(), Matchers.contains(attribute));
        // nested classes are unaffected by class attributes
        assertThat(cut.getNestedClasses(), Matchers.empty());
    }

    @Test
    public void testNoFixedValueRulesByDefault() {
        final TopLevelClass cut = createTopLevelClass(OUTPUT_PATH);

        assertThat(cut.getFixedValueRules(), Matchers.empty());
    }

    @Test
    public void testAddFixedValueRule() {
        final TopLevelClass cut = createTopLevelClass(OUTPUT_PATH);
        final IFixedValueRule rule = Mockito.mock(IFixedValueRule.class);

        cut.addFixedValueRule(rule);

        assertThat(cut.getFixedValueRules(), Matchers.contains(rule));
        assertThat(cut.getNestedClasses(), Matchers.empty());
    }

    @Test
    public void testAddNestedClassDoesNotTouchInheritedCollections() {
        final TopLevelClass cut = createTopLevelClass(OUTPUT_PATH);
        final INestedClass nestedClass = createNestedClass("Nested");
        final IClassAttribute attribute = Mockito.mock(IClassAttribute.class);

        cut.addAttribute(attribute);
        cut.addNestedClass(nestedClass);

        assertThat(cut.getNestedClasses(), Matchers.contains(nestedClass));
        assertThat(cut.getAttributes(), Matchers.contains(attribute));
        assertThat(cut.getFixedValueRules(), Matchers.empty());
    }

    @Test
    public void testEqualsHashCode() {
        final TopLevelClass one = createTopLevelClass(OUTPUT_PATH);
        final TopLevelClass other = createTopLevelClass(OUTPUT_PATH);

        assertEquals(one, one);
        assertEquals(one, other);
        assertEquals(other, one);
        assertEquals(one.hashCode(), other.hashCode());
    }

    @Test
    public void testNotEqualToNullOtherType() {
        final TopLevelClass cut = createTopLevelClass(OUTPUT_PATH);

        assertNotEquals(cut, null);
        assertNotEquals(cut, new Object());
        assertFalse(cut.equals(OUTPUT_PATH));
    }

    @Test
    public void testNotEqualToOtherOutputPath() {
        final TopLevelClass one = createTopLevelClass("generated/Patient.java");
        final TopLevelClass other = createTopLevelClass("generated/Observation.java");

        assertNotEquals(one, other);
    }

    @Test
    public void testNotEqualToOtherDescription() {
        final TopLevelClass one = TopLevelClass.builder()
                .withOutputPath(OUTPUT_PATH)
                .withDescription(Optional.of(DESCRIPTION))
                .build();
        final TopLevelClass other = TopLevelClass.builder()
                .withOutputPath(OUTPUT_PATH)
                .withDescription(Optional.<String>empty())
                .build();

        assertNotEquals(one, other);
    }

    @Test
    public void testToStringIsAvailable() {
        final TopLevelClass cut = createTopLevelClass(OUTPUT_PATH);

        assertNotNull(cut.toString());
    }
}

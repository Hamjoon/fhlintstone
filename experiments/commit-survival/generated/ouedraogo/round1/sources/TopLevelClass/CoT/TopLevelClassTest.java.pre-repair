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
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import de.fhlintstone.generator.structuredefinition.code.IClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.IClassData;
import de.fhlintstone.generator.structuredefinition.code.INestedClass;
import de.fhlintstone.generator.structuredefinition.code.ITopLevelClass;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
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

    private static final String OUTPUT_PATH = "org/hl7/fhir/r4/structuredefinition/Patient.json";
    private static final String DESCRIPTION = "The patient class";

    // ------------------------------------------------------------------
    // helpers / fixtures
    // ------------------------------------------------------------------

    /**
     * Creates a real {@link TopLevelClass} through the generated (super) builder.
     */
    private TopLevelClass newTopLevelClass(final String outputPath, final Optional<String> description) {
        return TopLevelClass.builder()
                .withOutputPath(outputPath)
                .withDescription(description)
                .build();
    }

    /**
     * Creates a simple nested class fixture.
     */
    private INestedClass newNestedClass(final String elementId) {
        final INestedClass nestedClass = Mockito.mock(INestedClass.class);
        Mockito.when(nestedClass.getElementId()).thenReturn(elementId);
        return nestedClass;
    }

    // ------------------------------------------------------------------
    // basic functionality: getOutputPath()
    // ------------------------------------------------------------------

    @Test
    public void testGetOutputPathReturnsConfiguredValue() {
        final TopLevelClass cut = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        assertThat(cut.getOutputPath(), Matchers.equalTo(OUTPUT_PATH));
    }

    @Test
    public void testGetOutputPathReturnsValueUnchanged() {
        final String path = "  some/odd/path/with spaces/Class.json  ";
        final TopLevelClass cut = this.newTopLevelClass(path, Optional.of(DESCRIPTION));

        assertThat(cut.getOutputPath(), Matchers.equalTo(path));
        assertThat(cut.getOutputPath().length(), Matchers.equalTo(path.length()));
    }

    // ------------------------------------------------------------------
    // basic functionality: getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionReturnsConfiguredValue() {
        final TopLevelClass cut = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        assertThat(cut.getDescription(), Matchers.equalTo(Optional.of(DESCRIPTION)));
        assertTrue(cut.getDescription().isPresent());
        assertThat(cut.getDescription().get(), Matchers.equalTo(DESCRIPTION));
    }

    @Test
    public void testGetDescriptionReturnsEmptyOptional() {
        final TopLevelClass cut = this.newTopLevelClass(OUTPUT_PATH, Optional.empty());

        assertThat(cut.getDescription(), Matchers.equalTo(Optional.<String>empty()));
        assertFalse(cut.getDescription().isPresent());
    }

    @Test
    public void testGetDescriptionAcceptsEmptyString() {
        final TopLevelClass cut = this.newTopLevelClass(OUTPUT_PATH, Optional.of(""));

        assertTrue(cut.getDescription().isPresent());
        assertThat(cut.getDescription().get(), Matchers.is(Matchers.emptyString()));
    }

    // ------------------------------------------------------------------
    // basic functionality: getNestedClasses() / addNestedClass()
    // ------------------------------------------------------------------

    @Test
    public void testGetNestedClassesIsEmptyByDefault() {
        final TopLevelClass cut = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        assertThat(cut.getNestedClasses(), Matchers.notNullValue());
        assertThat(cut.getNestedClasses(), Matchers.empty());
    }

    @Test
    public void testAddNestedClassMakesNestedClassAvailable() {
        final TopLevelClass cut = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
        final INestedClass nestedClass = this.newNestedClass("Patient.id");

        cut.addNestedClass(nestedClass);

        assertThat(cut.getNestedClasses(), Matchers.hasSize(1));
        assertThat(cut.getNestedClasses().get(0), Matchers.sameInstance(nestedClass));
    }

    @Test
    public void testAddNestedClassPreservesInsertionOrder() {
        final TopLevelClass cut = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
        final INestedClass first = this.newNestedClass("Patient.id");
        final INestedClass second = this.newNestedClass("Patient.name");
        final INestedClass third = this.newNestedClass("Patient.gender");

        cut.addNestedClass(first);
        cut.addNestedClass(second);
        cut.addNestedClass(third);

        assertThat(cut.getNestedClasses(), Matchers.contains(first, second, third));
    }

    @Test
    public void testAddNestedClassAllowsDuplicates() {
        final TopLevelClass cut = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
        final INestedClass nestedClass = this.newNestedClass("Patient.id");

        cut.addNestedClass(nestedClass);
        cut.addNestedClass(nestedClass);

        assertThat(cut.getNestedClasses(), Matchers.contains(nestedClass, nestedClass));
    }

    @Test
    public void testAddNestedClassDoesNotChangeOtherProperties() {
        final TopLevelClass cut = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        cut.addNestedClass(this.newNestedClass("Patient.id"));

        assertThat(cut.getOutputPath(), Matchers.equalTo(OUTPUT_PATH));
        assertThat(cut.getDescription(), Matchers.equalTo(Optional.of(DESCRIPTION)));
    }

    // ------------------------------------------------------------------
    // edge cases / exception handling
    // ------------------------------------------------------------------

    /**
     * The returned list must not be modifiable by callers.
     */
    @Test
    public void testGetNestedClassesReturnsImmutableList() {
        final TopLevelClass cut = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
        cut.addNestedClass(this.newNestedClass("Patient.id"));

        final ImmutableList<INestedClass> nestedClasses = cut.getNestedClasses();

        try {
            nestedClasses.add(this.newNestedClass("Patient.other"));
            fail("Expected an UnsupportedOperationException for an immutable nested class list");
        } catch (final UnsupportedOperationException expected) {
            // the internal state must not have been touched
            assertThat(cut.getNestedClasses(), Matchers.hasSize(1));
        }
    }

    /**
     * Every call must deliver a fresh defensive copy, not the internal list instance.
     */
    @Test
    public void testGetNestedClassesReturnsDefensiveCopy() {
        final TopLevelClass cut = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
        cut.addNestedClass(this.newNestedClass("Patient.id"));

        final ImmutableList<INestedClass> first = cut.getNestedClasses();
        final ImmutableList<INestedClass> second = cut.getNestedClasses();

        assertNotSame(first, second);
        assertEquals(first, second);
    }

    /**
     * A previously handed out list must not change when a new nested class is added.
     */
    @Test
    public void testPreviouslyReturnedNestedClassesAreNotAffectedByLaterAdditions() {
        final TopLevelClass cut = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
        final INestedClass firstNestedClass = this.newNestedClass("Patient.id");

        cut.addNestedClass(firstNestedClass);
        final ImmutableList<INestedClass> snapshot = cut.getNestedClasses();

        cut.addNestedClass(this.newNestedClass("Patient.name"));

        assertThat(snapshot, Matchers.contains(firstNestedClass));
        assertThat(cut.getNestedClasses(), Matchers.hasSize(2));
    }

    /**
     * The nested class list of one instance must be independent from another instance.
     */
    @Test
    public void testNestedClassListsAreIndependentBetweenInstances() {
        final TopLevelClass first = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
        final TopLevelClass second = this.newTopLevelClass("other/Path.json", Optional.empty());

        first.addNestedClass(this.newNestedClass("Patient.id"));

        assertThat(first.getNestedClasses(), Matchers.hasSize(1));
        assertThat(second.getNestedClasses(), Matchers.empty());
    }

    /**
     * Adding {@code null} is accepted by the underlying {@link java.util.ArrayList} but the
     * conversion into an {@link ImmutableList} fails with a {@link NullPointerException}.
     */
    @Test
    public void testAddNullNestedClassFailsOnGetNestedClasses() {
        final TopLevelClass cut = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        cut.addNestedClass(null);

        try {
            cut.getNestedClasses();
            fail("Expected a NullPointerException for a null nested class");
        } catch (final NullPointerException expected) {
            // expected
        }
    }

    /**
     * Adding a large number of nested classes must keep all of them.
     */
    @Test
    public void testAddManyNestedClasses() {
        final TopLevelClass cut = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
        final int numberOfNestedClasses = 100;

        for (int i = 0; i < numberOfNestedClasses; i++) {
            cut.addNestedClass(this.newNestedClass("Element." + i));
        }

        assertThat(cut.getNestedClasses(), Matchers.hasSize(numberOfNestedClasses));
        for (int i = 0; i < numberOfNestedClasses; i++) {
            assertThat(cut.getNestedClasses().get(i).getElementId(),
                    Matchers.equalTo("Element." + i));
        }
    }

    // ------------------------------------------------------------------
    // type contract
    // ------------------------------------------------------------------

    @Test
    public void testTopLevelClassImplementsITopLevelClassAndClassData() {
        final TopLevelClass cut = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        assertTrue(cut instanceof TopLevelClass);
        assertTrue(cut instanceof ClassData);
        assertTrue(cut instanceof ITopLevelClass);
        assertTrue(cut instanceof IClassData);
    }

    // ------------------------------------------------------------------
    // equals / hashCode (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testEqualsWithIdenticalValues() {
        final TopLevelClass first = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
        final TopLevelClass second = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testNotEqualsWithDifferentOutputPath() {
        final TopLevelClass first = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
        final TopLevelClass second = this.newTopLevelClass("other/Path.json", Optional.of(DESCRIPTION));

        assertNotEquals(first, second);
    }

    @Test
    public void testNotEqualsWithDifferentDescription() {
        final TopLevelClass first = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
        final TopLevelClass second = this.newTopLevelClass(OUTPUT_PATH, Optional.of("another description"));

        assertNotEquals(first, second);
    }

    @Test
    public void testNotEqualsWithEmptyAndPresentDescription() {
        final TopLevelClass first = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
        final TopLevelClass second = this.newTopLevelClass(OUTPUT_PATH, Optional.empty());

        assertNotEquals(first, second);
    }

    @Test
    public void testNestedClassesDoNotAffectEquality() {
        final TopLevelClass first = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
        final TopLevelClass second = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        first.addNestedClass(this.newNestedClass("Patient.id"));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testNotEqualsWithNullAndForeignType() {
        final TopLevelClass cut = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        assertNotEquals(null, cut);
        assertNotEquals(OUTPUT_PATH, cut);
        assertFalse(cut.equals(null));
        assertFalse(cut.equals(new Object()));
    }

    @Test
    public void testToStringIsNotNull() {
        final TopLevelClass cut = this.newTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        assertNotNull(cut.toString());
    }
}

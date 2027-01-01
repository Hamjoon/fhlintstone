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
package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;

import java.util.Optional;

import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import de.fhlintstone.generator.structuredefinition.code.ITopLevelClass;
import de.fhlintstone.generator.structuredefinition.code.INestedClass;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Unit tests for {@link TopLevelClass}.
 *
 * <p>Covers the four members of the class under test:
 * {@code getOutputPath()}, {@code getDescription()}, {@code getNestedClasses()} and
 * {@code addNestedClass(INestedClass)} - including typical use cases, boundary values and
 * error scenarios.</p>
 */
public class TopLevelClassTest {

    private static final String OUTPUT_PATH = "de/fhlintstone/fhir/Patient.java";
    private static final String DESCRIPTION = "The patient administrative information.";

    // -------------------------------------------------------------------------
    // Helper / fixture methods
    // -------------------------------------------------------------------------

    /**
     * Builds a {@link TopLevelClass} through the generated super builder.
     *
     * @param outputPath  the output path to use
     * @param description the description to use
     *
     * @return the created top level class
     */
    private static TopLevelClass createTopLevelClass(final String outputPath, final Optional<String> description) {
        return TopLevelClass.builder()
                .withOutputPath(outputPath)
                .withDescription(description)
                .build();
    }

    /**
     * Creates a fully populated {@link TopLevelClass} used by most tests.
     *
     * @return the created top level class
     */
    private static TopLevelClass createTopLevelClass() {
        return createTopLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
    }

    /**
     * Creates an opaque reference to a nested class.
     *
     * <p>{@code INestedClass} has no publicly instantiable implementation within the tested
     * API surface, therefore a bare mock is used as stand-in object. None of the behaviour of
     * the mocked interface is verified here - only the interaction with
     * {@link TopLevelClass#addNestedClass(INestedClass)} is checked.</p>
     *
     * @param elementId the element id the stand-in should report
     *
     * @return the nested class stand-in
     */
    private static INestedClass createNestedClass(final String elementId) {
        final INestedClass nestedClass = Mockito.mock(INestedClass.class);
        Mockito.when(nestedClass.getElementId()).thenReturn(elementId);

        return nestedClass;
    }

    // -------------------------------------------------------------------------
    // String getOutputPath()
    // -------------------------------------------------------------------------

    /**
     * Verifies: the output path provided while building is returned by {@code getOutputPath()}.
     */
    @Test
    public void testGetOutputPathReturnsPathProvidedWhileBuilding() {
        // arrange
        final TopLevelClass underTest = createTopLevelClass();

        // act + assert
        assertEquals(OUTPUT_PATH, underTest.getOutputPath());
    }

    /**
     * Verifies: an empty output path is returned unchanged (boundary value).
     */
    @Test
    public void testGetOutputPathReturnsEmptyStringIfAnEmptyStringWasProvided() {
        // arrange
        final TopLevelClass underTest = createTopLevelClass("", Optional.of(DESCRIPTION));

        // act
        final String outputPath = underTest.getOutputPath();

        // assert
        assertNotNull(outputPath);
        assertEquals("", outputPath);
    }

    /**
     * Verifies: the output path is returned verbatim, even for unusual characters.
     */
    @Test
    public void testGetOutputPathReturnsPathContainingSpecialCharacters() {
        // arrange
        final String outputPath = "/generated/patient~1 (final) ✔.java";
        final TopLevelClass underTest = createTopLevelClass(outputPath, Optional.of(DESCRIPTION));

        // act + assert
        assertEquals(outputPath, underTest.getOutputPath());
    }

    // -------------------------------------------------------------------------
    // Optional<String> getDescription()
    // -------------------------------------------------------------------------

    /**
     * Verifies: the description provided while building is wrapped in an {@code Optional}
     * and returned by {@code getDescription()}.
     */
    @Test
    public void testGetDescriptionReturnsDescriptionProvidedWhileBuilding() {
        // arrange
        final TopLevelClass underTest = createTopLevelClass();

        // act
        final Optional<String> description = underTest.getDescription();

        // assert
        assertNotNull(description);
        assertTrue(description.isPresent());
        assertEquals(Optional.of(DESCRIPTION), description);
        assertEquals(DESCRIPTION, description.get());
    }

    /**
     * Verifies: an explicitly empty optional description stays empty (no description scenario).
     */
    @Test
    public void testGetDescriptionReturnsEmptyOptionalIfAnEmptyOptionalWasProvided() {
        // arrange
        final TopLevelClass underTest = createTopLevelClass(OUTPUT_PATH, Optional.empty());

        // act
        final Optional<String> description = underTest.getDescription();

        // assert
        assertNotNull(description);
        assertFalse(description.isPresent());
        assertEquals(Optional.empty(), description);
    }

    /**
     * Verifies: a description containing only whitespaces is preserved (boundary value).
     */
    @Test
    public void testGetDescriptionReturnsWhitespaceOnlyDescriptionUnchanged() {
        // arrange
        final TopLevelClass underTest = createTopLevelClass(OUTPUT_PATH, Optional.of("   "));

        // act + assert
        assertEquals(Optional.of("   "), underTest.getDescription());
    }

    /**
     * Verifies: a description with unicode / special characters is preserved.
     */
    @Test
    public void testGetDescriptionReturnsDescriptionContainingUnicodeCharacters() {
        // arrange
        final String description = "Beschreibung: Größe ≤ 200cm – „Zeh“ ✔";
        final TopLevelClass underTest = createTopLevelClass(OUTPUT_PATH, Optional.of(description));

        // act + assert
        assertEquals(Optional.of(description), underTest.getDescription());
    }

    // -------------------------------------------------------------------------
    // ImmutableList<INestedClass> getNestedClasses() / void addNestedClass(INestedClass)
    // -------------------------------------------------------------------------

    /**
     * Verifies: a freshly created top level class reports an empty - but never {@code null} -
     * list of nested classes.
     */
    @Test
    public void testGetNestedClassesIsEmptyIfNoNestedClassHasBeenAdded() {
        // arrange
        final TopLevelClass underTest = createTopLevelClass();

        // act
        final ImmutableList<INestedClass> nestedClasses = underTest.getNestedClasses();

        // assert
        assertNotNull(nestedClasses);
        assertTrue(nestedClasses.isEmpty());
        assertEquals(0, nestedClasses.size());
        assertThat(nestedClasses, Matchers.<INestedClass>empty());
    }

    /**
     * Verifies: an added nested class is reported by {@code getNestedClasses()}.
     */
    @Test
    public void testGetNestedClassesReturnsTheAddedNestedClass() {
        // arrange
        final TopLevelClass underTest = createTopLevelClass();
        final INestedClass nestedClass = createNestedClass("Patient.name");

        // act
        underTest.addNestedClass(nestedClass);
        final ImmutableList<INestedClass> nestedClasses = underTest.getNestedClasses();

        // assert
        assertEquals(1, nestedClasses.size());
        assertSame(nestedClass, nestedClasses.get(0));
    }

    /**
     * Verifies: several nested classes are returned in the order they have been added.
     */
    @Test
    public void testGetNestedClassesReturnsAllNestedClassesInInsertionOrder() {
        // arrange
        final TopLevelClass underTest = createTopLevelClass();
        final INestedClass name = createNestedClass("Patient.name");
        final INestedClass gender = createNestedClass("Patient.gender");
        final INestedClass birthDate = createNestedClass("Patient.birthDate");

        // act
        underTest.addNestedClass(name);
        underTest.addNestedClass(gender);
        underTest.addNestedClass(birthDate);

        // assert
        assertThat(underTest.getNestedClasses(), Matchers.contains(name, gender, birthDate));
        assertEquals(3, underTest.getNestedClasses().size());
    }

    /**
     * Verifies: the nested class container behaves like a list - the very same nested class may
     * be added more than once.
     */
    @Test
    public void testAddNestedClassAllowsAddingTheSameNestedClassTwice() {
        // arrange
        final TopLevelClass underTest = createTopLevelClass();
        final INestedClass nestedClass = createNestedClass("Patient.name");

        // act
        underTest.addNestedClass(nestedClass);
        underTest.addNestedClass(nestedClass);

        // assert
        final ImmutableList<INestedClass> nestedClasses = underTest.getNestedClasses();
        assertEquals(2, nestedClasses.size());
        assertSame(nestedClass, nestedClasses.get(0));
        assertSame(nestedClass, nestedClasses.get(1));
    }

    /**
     * Verifies: the returned list of nested classes is immutable - attempting to modify it
     * fails and leaves the internal state untouched.
     */
    @Test
    public void testGetNestedClassesReturnsAnImmutableList() {
        // arrange
        final TopLevelClass underTest = createTopLevelClass();
        underTest.addNestedClass(createNestedClass("Patient.name"));
        final ImmutableList<INestedClass> nestedClasses = underTest.getNestedClasses();

        // act
        try {
            nestedClasses.add(createNestedClass("Patient.gender"));
            fail("Adding an element to the returned list of nested classes must be rejected.");
        } catch (final UnsupportedOperationException e) {
            // expected outcome
        }

        // assert
        assertEquals(1, underTest.getNestedClasses().size());
    }

    /**
     * Verifies: {@code getNestedClasses()} hands out a defensive copy - later additions do not
     * alter an already returned list and every call returns a new list instance.
     */
    @Test
    public void testGetNestedClassesReturnsADefensiveCopy() {
        // arrange
        final TopLevelClass underTest = createTopLevelClass();
        final INestedClass name = createNestedClass("Patient.name");
        underTest.addNestedClass(name);

        // act
        final ImmutableList<INestedClass> firstCall = underTest.getNestedClasses();
        underTest.addNestedClass(createNestedClass("Patient.gender"));
        final ImmutableList<INestedClass> secondCall = underTest.getNestedClasses();

        // assert
        assertEquals(1, firstCall.size());
        assertSame(name, firstCall.get(0));
        assertEquals(2, secondCall.size());
        assertNotSame(firstCall, secondCall);
    }

    /**
     * Verifies: the state of nested classes is kept per instance and is not shared between two
     * different {@link TopLevelClass} objects.
     */
    @Test
    public void testNestedClassesAreNotSharedBetweenDifferentInstances() {
        // arrange
        final TopLevelClass firstUnderTest = createTopLevelClass();
        final TopLevelClass secondUnderTest = createTopLevelClass();

        // act
        firstUnderTest.addNestedClass(createNestedClass("Patient.name"));

        // assert
        assertEquals(1, firstUnderTest.getNestedClasses().size());
        assertEquals(0, secondUnderTest.getNestedClasses().size());
    }

    /**
     * Verifies: the object fulfils the {@link ITopLevelClass} contract when it is used through
     * its interface.
     */
    @Test
    public void testTopLevelClassProvidesTheITopLevelClassContract() {
        // arrange
        final ITopLevelClass underTest = createTopLevelClass();

        // act + assert
        assertEquals(OUTPUT_PATH, underTest.getOutputPath());
        assertEquals(Optional.of(DESCRIPTION), underTest.getDescription());
        assertTrue(underTest.getNestedClasses().isEmpty());
    }
}

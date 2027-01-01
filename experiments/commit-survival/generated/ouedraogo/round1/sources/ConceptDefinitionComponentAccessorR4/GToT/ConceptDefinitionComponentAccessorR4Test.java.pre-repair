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
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Tests for {@link ConceptDefinitionComponentAccessorR4}.
 *
 * <p>All model objects ({@link ConceptDefinitionComponent}) and the class under test are built
 * with their real constructors/setters. The only test double is the collaborator
 * {@link IAccessorCache}, for which neither a public implementation nor a factory method is
 * available in the API under test; where the mapping behaviour matters, the double hands out
 * <em>real</em> {@link ConceptDefinitionComponentAccessorR4} instances instead of stubs.</p>
 */
public class ConceptDefinitionComponentAccessorR4Test {

    /* ----------------------------------------------------------------- helpers */

    /** Cache that never maps anything - only used where the cache is not touched. */
    private static IAccessorCache plainCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    /**
     * Cache that resolves concept components into real accessors, so that the mapping done by
     * {@code getChildConcept()} can be verified with genuine objects.
     */
    private static IAccessorCache wrappingCache() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class)))
                .thenAnswer(invocation -> new ConceptDefinitionComponentAccessorR4(cache,
                        (ConceptDefinitionComponent) invocation.getArguments()[0]));
        return cache;
    }

    private static ConceptDefinitionComponentAccessorR4 accessorOf(ConceptDefinitionComponent concept) {
        return new ConceptDefinitionComponentAccessorR4(plainCache(), concept);
    }

    /* ------------------------------------------------------------ constructor */

    @Test
    public void constructorShouldWrapGivenConceptAndImplementTheR4Interfaces() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent()
                .setCode("urn:example:codesystem#abc")
                .setDisplay("ABC");

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(plainCache(), concept);

        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(IConceptDefinitionComponentAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IBackboneElementAccessor.class));
        assertThat(accessor, Matchers.instanceOf(BackboneElementAccessorR4.class));

        assertEquals(Optional.of("urn:example:codesystem#abc"), accessor.getCode());
        assertEquals(Optional.of("ABC"), accessor.getDisplay());
    }

    @Test
    public void constructorShouldWorkWithACompletelyEmptyConcept() {
        ConceptDefinitionComponentAccessorR4 accessor = accessorOf(new ConceptDefinitionComponent());

        assertEquals(Optional.empty(), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getDisplay());
        assertNotNull(accessor.getProperty());
        assertTrue(accessor.getProperty().isEmpty());
        assertNotNull(accessor.getChildConcept());
        assertTrue(accessor.getChildConcept().isEmpty());
    }

    /* ---------------------------------------------------------- getDisplay() */

    @Test
    public void getDisplayShouldReturnPresentOptionalWhenDisplayIsSet() {
        ConceptDefinitionComponentAccessorR4 accessor =
                accessorOf(new ConceptDefinitionComponent().setDisplay("Myocardial infarction"));

        Optional<String> display = accessor.getDisplay();

        assertTrue(display.isPresent());
        assertEquals("Myocardial infarction", display.get());
        assertEquals(Optional.of("Myocardial infarction"), display);
    }

    @Test
    public void getDisplayShouldReturnEmptyOptionalWhenDisplayIsNotSet() {
        ConceptDefinitionComponentAccessorR4 accessor =
                accessorOf(new ConceptDefinitionComponent().setCode("abc"));

        assertFalse(accessor.getDisplay().isPresent());
        assertEquals(Optional.empty(), accessor.getDisplay());
    }

    @Test
    public void getDisplayShouldTreatAnEmptyDisplayAsAbsent() {
        ConceptDefinitionComponentAccessorR4 accessor =
                accessorOf(new ConceptDefinitionComponent().setDisplay(""));

        assertFalse(accessor.getDisplay().isPresent());
        assertEquals(Optional.empty(), accessor.getDisplay());
    }

    @Test
    public void getDisplayShouldReflectChangesMadeToTheWrappedConceptAfterWrapping() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        ConceptDefinitionComponentAccessorR4 accessor = accessorOf(concept);

        assertEquals(Optional.empty(), accessor.getDisplay());

        concept.setDisplay("added later");
        assertEquals(Optional.of("added later"), accessor.getDisplay());
    }

    @Test
    public void getDisplayShouldBeIdempotentAndMustNotModifyTheWrappedConcept() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent().setDisplay("stable");
        ConceptDefinitionComponentAccessorR4 accessor = accessorOf(concept);

        assertEquals(Optional.of("stable"), accessor.getDisplay());
        assertEquals(Optional.of("stable"), accessor.getDisplay());
        assertEquals("stable", concept.getDisplay());
    }

    /* ------------------------------------------------------------- getCode() */

    @Test
    public void getCodeShouldReturnPresentOptionalWhenCodeIsSet() {
        ConceptDefinitionComponentAccessorR4 accessor =
                accessorOf(new ConceptDefinitionComponent().setCode("loinc#8867-4"));

        Optional<String> code = accessor.getCode();

        assertTrue(code.isPresent());
        assertEquals("loinc#8867-4", code.get());
        assertEquals(Optional.of("loinc#8867-4"), code);
    }

    @Test
    public void getCodeShouldReturnEmptyOptionalWhenCodeIsNotSet() {
        ConceptDefinitionComponentAccessorR4 accessor =
                accessorOf(new ConceptDefinitionComponent().setDisplay("Only a display"));

        assertFalse(accessor.getCode().isPresent());
        assertEquals(Optional.empty(), accessor.getCode());
    }

    @Test
    public void getCodeShouldTreatAnEmptyCodeAsAbsent() {
        ConceptDefinitionComponentAccessorR4 accessor =
                accessorOf(new ConceptDefinitionComponent().setCode(""));

        assertFalse(accessor.getCode().isPresent());
        assertEquals(Optional.empty(), accessor.getCode());
    }

    @Test
    public void getCodeAndDisplayShouldBeIndependentOfEachOther() {
        ConceptDefinitionComponentAccessorR4 withBoth =
                accessorOf(new ConceptDefinitionComponent().setCode("c").setDisplay("d"));
        ConceptDefinitionComponentAccessorR4 onlyDisplay =
                accessorOf(new ConceptDefinitionComponent().setDisplay("d"));
        ConceptDefinitionComponentAccessorR4 onlyCode =
                accessorOf(new ConceptDefinitionComponent().setCode("c"));

        assertEquals(Optional.of("c"), withBoth.getCode());
        assertEquals(Optional.of("d"), withBoth.getDisplay());

        assertEquals(Optional.empty(), onlyDisplay.getCode());
        assertEquals(Optional.of("d"), onlyDisplay.getDisplay());

        assertEquals(Optional.of("c"), onlyCode.getCode());
        assertEquals(Optional.empty(), onlyCode.getDisplay());
    }

    /* --------------------------------------------------------- getProperty() */

    @Test
    public void getPropertyShouldReturnAnEmptyImmutableListWhenNoPropertyIsDefined() {
        ConceptDefinitionComponentAccessorR4 accessor =
                accessorOf(new ConceptDefinitionComponent().setCode("abc").setDisplay("ABC"));

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        assertNotNull(properties);
        assertTrue(properties.isEmpty());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void getPropertyShouldReturnAnImmutableList() {
        accessorOf(new ConceptDefinitionComponent()).getProperty().add(null);
    }

    @Test
    public void getPropertyShouldReturnAStructurallyEqualListOnEveryInvocation() {
        ConceptDefinitionComponentAccessorR4 accessor = accessorOf(new ConceptDefinitionComponent());

        ImmutableList<IConceptPropertyComponentAccessor> first = accessor.getProperty();
        ImmutableList<IConceptPropertyComponentAccessor> second = accessor.getProperty();

        assertNotNull(first);
        assertEquals(first, second);
        assertTrue(second.isEmpty());
    }

    /* ------------------------------------------------------ getChildConcept() */

    @Test
    public void getChildConceptShouldReturnAnEmptyImmutableListWhenNoChildConceptIsDefined() {
        ConceptDefinitionComponentAccessorR4 accessor =
                accessorOf(new ConceptDefinitionComponent().setCode("parent"));

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertNotNull(children);
        assertTrue(children.isEmpty());
    }

    @Test
    public void getChildConceptShouldWrapEveryChildConceptInDeclarationOrder() {
        ConceptDefinitionComponent root = new ConceptDefinitionComponent().setCode("root");
        root.addConcept(new ConceptDefinitionComponent().setCode("child-1").setDisplay("First"));
        root.addConcept(new ConceptDefinitionComponent().setCode("child-2"));

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(wrappingCache(), root);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertEquals(2, children.size());
        assertThat(children.get(0), Matchers.instanceOf(ConceptDefinitionComponentAccessorR4.class));

        assertEquals(Optional.of("child-1"), children.get(0).getCode());
        assertEquals(Optional.of("First"), children.get(0).getDisplay());

        assertEquals(Optional.of("child-2"), children.get(1).getCode());
        assertEquals(Optional.empty(), children.get(1).getDisplay());
    }

    @Test
    public void getChildConceptShouldAskTheCacheExactlyOncePerChildConcept() {
        ConceptDefinitionComponent root = new ConceptDefinitionComponent().setCode("root");
        root.addConcept(new ConceptDefinitionComponent().setCode("child-1"));
        root.addConcept(new ConceptDefinitionComponent().setCode("child-2"));

        IAccessorCache cache = wrappingCache();
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, root);

        assertEquals(2, accessor.getChildConcept().size());

        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void getChildConceptShouldReflectChildConceptsAddedAfterWrapping() {
        ConceptDefinitionComponent root = new ConceptDefinitionComponent().setCode("root");
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(wrappingCache(), root);

        assertEquals(0, accessor.getChildConcept().size());

        root.addConcept(new ConceptDefinitionComponent().setCode("late-child"));

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        assertEquals(1, children.size());
        assertEquals(Optional.of("late-child"), children.get(0).getCode());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void getChildConceptShouldReturnAnImmutableList() {
        accessorOf(new ConceptDefinitionComponent()).getChildConcept().add(null);
    }

    /* ------------------------------------- value-object basics of the wrapper */

    @Test
    public void equalsHashCodeAndToStringShouldHonourTheirBasicContract() {
        ConceptDefinitionComponentAccessorR4 accessor =
                accessorOf(new ConceptDefinitionComponent().setCode("abc").setDisplay("ABC"));

        assertEquals(accessor, accessor);
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new ConceptDefinitionComponent());
        assertEquals(accessor.hashCode(), accessor.hashCode());

        assertNotNull(accessor.toString());
    }
}

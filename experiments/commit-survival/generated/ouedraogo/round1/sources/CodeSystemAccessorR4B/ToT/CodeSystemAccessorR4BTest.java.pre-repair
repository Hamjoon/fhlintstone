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
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive JUnit 4 test suite for {@link CodeSystemAccessorR4B}.
 *
 * <p>The wrapper under test is always a real object built around a real
 * {@link CodeSystem}; only the collaborator that is not reachable through any
 * public constructor of this library ({@link IAccessorCache}) and the accessors
 * it hands back are replaced by the smallest possible test doubles.</p>
 */
public class CodeSystemAccessorR4BTest {

    private static final String NAME = "LOINC Code System";
    private static final String URL = "http://loinc.org";
    private static final String DESCRIPTION = "Codes for observations, laboratory tests and other measurements";

    private IAccessorCache cache;
    private CodeSystem codeSystem;
    private CodeSystemAccessorR4B accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.codeSystem = new CodeSystem();
        this.accessor = new CodeSystemAccessorR4B(this.cache, this.codeSystem);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static CodeSystem.ConceptDefinitionComponent newConcept(String code, String display) {
        CodeSystem.ConceptDefinitionComponent component = new CodeSystem.ConceptDefinitionComponent();
        component.setCode(code);
        component.setDisplay(display);
        return component;
    }

    /**
     * Registers the given concept component with the cache stub and returns the
     * accessor stub that the cache will hand back for it.
     */
    private IConceptDefinitionComponentAccessor stubAccessorFor(CodeSystem.ConceptDefinitionComponent component) {
        IConceptDefinitionComponentAccessor stub = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.same(component),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(stub);
        return stub;
    }

    // ------------------------------------------------------------------
    // type / wiring contract
    // ------------------------------------------------------------------

    @Test
    public void accessorIsACodeSystemAccessorWrappingACanonicalResource() {
        assertThat(this.accessor, is(notNullValue()));
        assertTrue(this.accessor instanceof ICodeSystemAccessor);
        assertTrue(this.accessor instanceof CanonicalResourceAccessorR4B);
        assertTrue(this.accessor instanceof CodeSystemAccessorR4B);
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void getNameReturnsWrappedNameWhenPresent() {
        this.codeSystem.setName(NAME);

        Optional<String> name = this.accessor.getName();

        assertTrue(name.isPresent());
        assertEquals(NAME, name.get());
        assertThat(name, is(Optional.of(NAME)));
    }

    @Test
    public void getNameReturnsEmptyOptionalWhenNameIsMissing() {
        assertFalse("precondition: the model reports no name", this.codeSystem.hasName());

        Optional<String> name = this.accessor.getName();

        assertThat(name, is(Optional.empty()));
        assertFalse(name.isPresent());
    }

    @Test
    public void getNameReportsEmptyStringAsPresent() {
        // HAPI's hasName() is a plain null check, therefore "" is a real value.
        this.codeSystem.setName("");

        assertThat(this.accessor.getName(), is(Optional.of("")));
    }

    @Test
    public void getNamePassesUnicodeWhitespaceAndQuotesThroughUnchanged() {
        String tricky = "  R\u00e4uber \u00d7 Stolz \n\t\"quoted\" \\ backslash  ";
        this.codeSystem.setName(tricky);

        assertThat(this.accessor.getName(), is(Optional.of(tricky)));
    }

    @Test
    public void getNameTracksLaterChangesOfTheWrappedCodeSystem() {
        CodeSystem fresh = new CodeSystem();
        CodeSystemAccessorR4B local = new CodeSystemAccessorR4B(this.cache, fresh);

        assertThat(local.getName(), is(Optional.empty()));

        fresh.setName(NAME);

        assertThat(local.getName(), is(Optional.of(NAME)));
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void getUrlReturnsWrappedUrlWhenPresent() {
        this.codeSystem.setUrl(URL);

        Optional<String> url = this.accessor.getUrl();

        assertTrue(url.isPresent());
        assertEquals(URL, url.get());
        assertThat(url, is(Optional.of(URL)));
    }

    @Test
    public void getUrlReturnsEmptyOptionalWhenUrlIsMissing() {
        assertFalse("precondition: the model reports no url", this.codeSystem.hasUrl());

        assertThat(this.accessor.getUrl(), is(Optional.empty()));
    }

    @Test
    public void getUrlReportsEmptyStringAsPresent() {
        this.codeSystem.setUrl("");

        assertThat(this.accessor.getUrl(), is(Optional.of("")));
    }

    @Test
    public void getUrlIsIndependentFromNameAndDescription() {
        this.codeSystem.setName(NAME);
        this.codeSystem.setDescription(DESCRIPTION);
        // url deliberately left unset

        assertThat(this.accessor.getUrl(), is(Optional.empty()));
        assertThat(this.accessor.getName(), is(Optional.of(NAME)));
        assertThat(this.accessor.getDescription(), is(Optional.of(DESCRIPTION)));
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void getDescriptionReturnsWrappedDescriptionWhenPresent() {
        this.codeSystem.setDescription(DESCRIPTION);

        Optional<String> description = this.accessor.getDescription();

        assertTrue(description.isPresent());
        assertEquals(DESCRIPTION, description.get());
        assertThat(description, is(Optional.of(DESCRIPTION)));
    }

    @Test
    public void getDescriptionReturnsEmptyOptionalWhenDescriptionIsMissing() {
        assertFalse("precondition: the model reports no description", this.codeSystem.hasDescription());

        assertThat(this.accessor.getDescription(), is(Optional.empty()));
    }

    @Test
    public void getDescriptionReportsWhitespaceOnlyAsPresent() {
        this.codeSystem.setDescription("   ");

        assertThat(this.accessor.getDescription(), is(Optional.of("   ")));
    }

    @Test
    public void allMetadataGettersAreRepeatableAndConsistent() {
        this.codeSystem.setName(NAME);
        this.codeSystem.setUrl(URL);
        this.codeSystem.setDescription(DESCRIPTION);

        assertThat(this.accessor.getName(), is(this.accessor.getName()));
        assertThat(this.accessor.getUrl(), is(this.accessor.getUrl()));
        assertThat(this.accessor.getDescription(), is(this.accessor.getDescription()));
    }

    // ------------------------------------------------------------------
    // getConcept()
    // ------------------------------------------------------------------

    @Test
    public void getConceptReturnsEmptyListWhenCodeSystemHasNoConcepts() {
        this.codeSystem.setConcept(new ArrayList<CodeSystem.ConceptDefinitionComponent>());

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = this.accessor.getConcept();

        assertNotNull(concepts);
        assertTrue(concepts.isEmpty());
        assertEquals(0, concepts.size());

        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void getConceptMapsEveryComponentThroughTheCacheInOriginalOrder() {
        CodeSystem.ConceptDefinitionComponent first = newConcept("2000-0", "Age in Years");
        CodeSystem.ConceptDefinitionComponent second = newConcept("2000-1", "Age in Months");
        CodeSystem.ConceptDefinitionComponent third = newConcept("8867-4", "Heart rate");
        this.codeSystem.setConcept(new ArrayList<>(Arrays.asList(first, second, third)));

        IConceptDefinitionComponentAccessor firstAccessor = stubAccessorFor(first);
        IConceptDefinitionComponentAccessor secondAccessor = stubAccessorFor(second);
        IConceptDefinitionComponentAccessor thirdAccessor = stubAccessorFor(third);

        ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();

        assertEquals(3, result.size());
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));
        assertSame(thirdAccessor, result.get(2));

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(this.cache, Mockito.times(3))
                .getAccessor(captor.capture(), Mockito.eq(IConceptDefinitionComponentAccessor.class));
        List<Object> requested = captor.getAllValues();
        assertEquals(3, requested.size());
        assertSame("first component must be looked up first", first, requested.get(0));
        assertSame(second, requested.get(1));
        assertSame(third, requested.get(2));
    }

    @Test
    public void getConceptKeepsDuplicateComponents() {
        CodeSystem.ConceptDefinitionComponent shared = newConcept("A", "Alpha");
        CodeSystem.ConceptDefinitionComponent other = newConcept("B", "Beta");
        this.codeSystem.setConcept(new ArrayList<>(Arrays.asList(shared, other, shared)));

        IConceptDefinitionComponentAccessor sharedAccessor = stubAccessorFor(shared);
        stubAccessorFor(other);

        ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();

        assertEquals(3, result.size());
        assertSame(sharedAccessor, result.get(0));
        assertSame(sharedAccessor, result.get(2));
    }

    @Test
    public void getConceptMapsComponentsWithoutCodeOrDisplay() {
        CodeSystem.ConceptDefinitionComponent bare = new CodeSystem.ConceptDefinitionComponent();
        this.codeSystem.setConcept(new ArrayList<>(Collections.singletonList(bare)));

        IConceptDefinitionComponentAccessor stub = stubAccessorFor(bare);

        ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();

        assertEquals(1, result.size());
        assertSame(stub, result.get(0));
    }

    @Test
    public void getConceptHandlesALargeNumberOfConcepts() {
        int count = 100;
        List<CodeSystem.ConceptDefinitionComponent> components = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            components.add(newConcept("code-" + i, "display-" + i));
        }
        this.codeSystem.setConcept(components);

        List<IConceptDefinitionComponentAccessor> expected = new ArrayList<>(count);
        for (CodeSystem.ConceptDefinitionComponent component : components) {
            expected.add(stubAccessorFor(component));
        }

        ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();

        assertEquals(count, result.size());
        for (int i = 0; i < count; i++) {
            assertNotNull("mapped accessor #" + i + " must not be null", result.get(i));
            assertSame(expected.get(i), result.get(i));
        }

        Mockito.verify(this.cache, Mockito.times(count))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void getConceptDoesNotModifyTheWrappedCodeSystem() {
        CodeSystem.ConceptDefinitionComponent first = newConcept("A", "Alpha");
        CodeSystem.ConceptDefinitionComponent second = newConcept("B", "Beta");
        List<CodeSystem.ConceptDefinitionComponent> original =
                new ArrayList<>(Arrays.asList(first, second));
        this.codeSystem.setConcept(original);
        stubAccessorFor(first);
        stubAccessorFor(second);

        this.accessor.getConcept();

        assertEquals(2, this.codeSystem.getConcept().size());
        assertSame(first, this.codeSystem.getConcept().get(0));
        assertSame(second, this.codeSystem.getConcept().get(1));
        assertTrue(this.codeSystem.hasConcept());
    }

    @Test
    public void getConceptBuildsANewListOnEveryInvocation() {
        CodeSystem.ConceptDefinitionComponent first = newConcept("A", "Alpha");
        CodeSystem.ConceptDefinitionComponent second = newConcept("B", "Beta");
        this.codeSystem.setConcept(new ArrayList<>(Arrays.asList(first, second)));
        stubAccessorFor(first);
        stubAccessorFor(second);

        ImmutableList<IConceptDefinitionComponentAccessor> firstCall = this.accessor.getConcept();
        ImmutableList<IConceptDefinitionComponentAccessor> secondCall = this.accessor.getConcept();

        assertEquals(firstCall, secondCall);
        assertNotSame("each call must produce its own immutable list", firstCall, secondCall);

        Mockito.verify(this.cache, Mockito.times(4))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void getConceptReturnsAnImmutableList() {
        CodeSystem.ConceptDefinitionComponent only = newConcept("A", "Alpha");
        this.codeSystem.setConcept(new ArrayList<>(Collections.singletonList(only)));
        stubAccessorFor(only);

        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();

        try {
            result.add(null);
            fail("expected the returned list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // documented Guava ImmutableList behaviour
        }
        try {
            result.set(0, null);
            fail("expected the returned list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // documented Guava ImmutableList behaviour
        }

        assertEquals(1, result.size());
    }

    @Test(expected = NullPointerException.class)
    public void getConceptPropagatesFailureWhenTheCacheCannotSupplyAnAccessor() {
        CodeSystem.ConceptDefinitionComponent only = newConcept("A", "Alpha");
        this.codeSystem.setConcept(new ArrayList<>(Collections.singletonList(only)));
        // the cache stub is intentionally not programmed: it answers null, and
        // Guava's ImmutableList collector rejects null elements.
        this.accessor.getConcept();
    }
}

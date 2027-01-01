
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
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CanonicalResourceAccessorR4B;
import de.fhlintstone.accessors.model.DomainResourceAccessorR4B;
import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IMetadataResourceAccessor;
import de.fhlintstone.accessors.model.ICanonicalResourceAccessor;
import de.fhlintstone.accessors.model.IDomainResourceAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Tests for {@link CodeSystemAccessorR4B}.
 */
public class CodeSystemAccessorR4BTest {

    // ----------------------------------------------------------------------
    // helpers
    // ----------------------------------------------------------------------

    /**
     * Creates a fresh (mocked) accessor cache. The cache is a collaborator of the
     * class under test, the accessor itself is always a real instance.
     */
    private static IAccessorCache mockCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    /**
     * Creates a real accessor around the given model instance.
     */
    private static CodeSystemAccessorR4B accessorFor(CodeSystem codeSystem) {
        return new CodeSystemAccessorR4B(mockCache(), codeSystem);
    }

    /**
     * Creates a real concept definition component.
     */
    private static CodeSystem.ConceptDefinitionComponent concept(String code, String display) {
        CodeSystem.ConceptDefinitionComponent component = new CodeSystem.ConceptDefinitionComponent();
        if (code != null) {
            component.setCode(code);
        }
        if (display != null) {
            component.setDisplay(display);
        }
        return component;
    }

    private static CodeSystem fullyPopulatedCodeSystem() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("test-code-system");
        codeSystem.setName("Test Code System");
        codeSystem.setUrl("http://example.com/CodeSystem/test");
        codeSystem.setDescription("A code system used for unit testing.");
        codeSystem.addConcept(concept("code-a", "Concept A"));
        codeSystem.addConcept(concept("code-b", "Concept B"));
        return codeSystem;
    }

    // ----------------------------------------------------------------------
    // construction / type hierarchy
    // ----------------------------------------------------------------------

    @Test
    public void testConstructorCreatesRealAccessorImplementingAllInterfaces() {
        CodeSystem codeSystem = new CodeSystem();
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(mockCache(), codeSystem);

        assertNotNull(accessor);
        assertTrue(accessor instanceof ICodeSystemAccessor);
        assertTrue(accessor instanceof IMetadataResourceAccessor);
        assertTrue(accessor instanceof ICanonicalResourceAccessor);
        assertTrue(accessor instanceof IDomainResourceAccessor);
        assertTrue(accessor instanceof IResourceAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof Accessor);
        assertTrue(accessor instanceof BaseAccessorR4B);
        assertTrue(accessor instanceof ResourceAccessorR4B);
        assertTrue(accessor instanceof DomainResourceAccessorR4B);
        assertTrue(accessor instanceof CanonicalResourceAccessorR4B);
    }

    @Test
    public void testConstructorWrapsTheGivenModelInstance() {
        CodeSystem codeSystem = fullyPopulatedCodeSystem();
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(mockCache(), codeSystem);

        // the accessor delegates to the very instance that was handed in
        Optional<String> name = accessor.getName();
        assertTrue(name.isPresent());
        assertEquals(codeSystem.getName(), name.get());
        assertEquals("http://example.com/CodeSystem/test", accessor.getUrl().orElse(null));
        assertEquals("A code system used for unit testing.", accessor.getDescription().orElse(null));
        assertEquals(2, accessor.getConcept().size());
    }

    @Test
    public void testTwoAccessorsAroundDifferentModelsAreIndependent() {
        CodeSystem first = new CodeSystem();
        first.setName("first");
        CodeSystem second = new CodeSystem();
        second.setName("second");

        CodeSystemAccessorR4B firstAccessor = new CodeSystemAccessorR4B(mockCache(), first);
        CodeSystemAccessorR4B secondAccessor = new CodeSystemAccessorR4B(mockCache(), second);

        assertEquals("first", firstAccessor.getName().orElse(null));
        assertEquals("second", secondAccessor.getName().orElse(null));
    }

    // ----------------------------------------------------------------------
    // getName()
    // ----------------------------------------------------------------------

    @Test
    public void testGetNameReturnsValueIfNameIsSet() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("LOINC Codes");

        CodeSystemAccessorR4B accessor = accessorFor(codeSystem);

        Optional<String> name = accessor.getName();
        assertThat(name, Matchers.notNullValue());
        assertTrue(name.isPresent());
        assertEquals("LOINC Codes", name.get());
    }

    @Test
    public void testGetNameReturnsEmptyOptionalIfNameIsMissing() {
        CodeSystemAccessorR4B accessor = accessorFor(new CodeSystem());

        Optional<String> name = accessor.getName();
        assertThat(name, Matchers.notNullValue());
        assertFalse(name.isPresent());
        assertEquals(Optional.empty(), name);
    }

    @Test
    public void testGetNameReturnsEmptyStringIfNameIsEmptyString() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("");

        CodeSystemAccessorR4B accessor = accessorFor(codeSystem);

        Optional<String> name = accessor.getName();
        assertTrue(name.isPresent());
        assertEquals("", name.get());
    }

    @Test
    public void testGetNameHandlesUnicodeAndLongValues() {
        String longName = "CodeSystem mit Umlauten, Grüßen und 🌍 - "
                + "0123456789012345678901234567890123456789";
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName(longName);

        CodeSystemAccessorR4B accessor = accessorFor(codeSystem);

        assertTrue(accessor.getName().isPresent());
        assertEquals(longName, accessor.getName().get());
    }

    @Test
    public void testGetNameReflectsLaterChangesOfWrappedModel() {
        CodeSystem codeSystem = new CodeSystem();
        CodeSystemAccessorR4B accessor = accessorFor(codeSystem);

        assertFalse(accessor.getName().isPresent());

        codeSystem.setName("added later");
        assertTrue(accessor.getName().isPresent());
        assertEquals("added later", accessor.getName().get());
    }

    // ----------------------------------------------------------------------
    // getUrl()
    // ----------------------------------------------------------------------

    @Test
    public void testGetUrlReturnsValueIfUrlIsSet() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://hl7.org/fhir/code-systems/test");

        CodeSystemAccessorR4B accessor = accessorFor(codeSystem);

        Optional<String> url = accessor.getUrl();
        assertThat(url, Matchers.notNullValue());
        assertTrue(url.isPresent());
        assertEquals("http://hl7.org/fhir/code-systems/test", url.get());
    }

    @Test
    public void testGetUrlReturnsEmptyOptionalIfUrlIsMissing() {
        CodeSystemAccessorR4B accessor = accessorFor(new CodeSystem());

        Optional<String> url = accessor.getUrl();
        assertFalse(url.isPresent());
        assertEquals(Optional.empty(), url);
    }

    @Test
    public void testGetUrlReturnsEmptyStringIfUrlIsEmptyString() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("");

        CodeSystemAccessorR4B accessor = accessorFor(codeSystem);

        assertTrue(accessor.getUrl().isPresent());
        assertEquals("", accessor.getUrl().get());
    }

    @Test
    public void testGetUrlIsIndependentFromNameAndDescription() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("only a name");
        codeSystem.setDescription("only a description");

        CodeSystemAccessorR4B accessor = accessorFor(codeSystem);

        assertTrue(accessor.getName().isPresent());
        assertFalse(accessor.getUrl().isPresent());
        assertTrue(accessor.getDescription().isPresent());
    }

    // ----------------------------------------------------------------------
    // getDescription()
    // ----------------------------------------------------------------------

    @Test
    public void testGetDescriptionReturnsValueIfDescriptionIsSet() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription("Codes for everything that matters.");

        CodeSystemAccessorR4B accessor = accessorFor(codeSystem);

        Optional<String> description = accessor.getDescription();
        assertThat(description, Matchers.notNullValue());
        assertTrue(description.isPresent());
        assertEquals("Codes for everything that matters.", description.get());
    }

    @Test
    public void testGetDescriptionReturnsEmptyOptionalIfDescriptionIsMissing() {
        CodeSystemAccessorR4B accessor = accessorFor(new CodeSystem());

        Optional<String> description = accessor.getDescription();
        assertFalse(description.isPresent());
        assertEquals(Optional.empty(), description);
    }

    @Test
    public void testGetDescriptionReturnsEmptyStringIfDescriptionIsEmptyString() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription("");

        CodeSystemAccessorR4B accessor = accessorFor(codeSystem);

        assertTrue(accessor.getDescription().isPresent());
        assertEquals("", accessor.getDescription().get());
    }

    @Test
    public void testGetDescriptionHandlesMultiLineText() {
        String description = "line 1\nline 2\twith tab\r\nline 3";
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription(description);

        CodeSystemAccessorR4B accessor = accessorFor(codeSystem);

        assertTrue(accessor.getDescription().isPresent());
        assertEquals(description, accessor.getDescription().get());
    }

    // ----------------------------------------------------------------------
    // getConcept()
    // ----------------------------------------------------------------------

    @Test
    public void testGetConceptReturnsEmptyListIfNoConceptsExist() {
        IAccessorCache cache = mockCache();
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, new CodeSystem());

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, Matchers.notNullValue());
        assertThat(concepts, Matchers.empty());
        assertEquals(0, concepts.size());
        Mockito.verifyNoInteractions(cache);
    }

    @Test
    public void testGetConceptMapsSingleComponentThroughCache() {
        IAccessorCache cache = mockCache();
        CodeSystem codeSystem = new CodeSystem();
        CodeSystem.ConceptDefinitionComponent component = concept("single", "Single Concept");
        codeSystem.addConcept(component);

        IConceptDefinitionComponentAccessor componentAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same((Object) component),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(componentAccessor);

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertThat(concepts, Matchers.hasSize(1));
        assertSame(componentAccessor, concepts.get(0));
    }

    @Test
    public void testGetConceptPreservesOrderOfAllComponents() {
        IAccessorCache cache = mockCache();
        CodeSystem codeSystem = new CodeSystem();
        CodeSystem.ConceptDefinitionComponent first = concept("first", "First");
        CodeSystem.ConceptDefinitionComponent second = concept("second", "Second");
        CodeSystem.ConceptDefinitionComponent third = concept("third", "Third");
        codeSystem.addConcept(first);
        codeSystem.addConcept(second);
        codeSystem.addConcept(third);

        IConceptDefinitionComponentAccessor firstAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor thirdAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        Mockito.when(cache.getAccessor(Mockito.same((Object) first),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same((Object) second),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(secondAccessor);
        Mockito.when(cache.getAccessor(Mockito.same((Object) third),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(thirdAccessor);

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertThat(concepts, Matchers.contains(firstAccessor, secondAccessor, thirdAccessor));
        assertThat(concepts, Matchers.hasSize(3));
    }

    @Test
    public void testGetConceptRequestsOnlyTopLevelComponentsFromCache() {
        IAccessorCache cache = mockCache();
        CodeSystem codeSystem = new CodeSystem();
        CodeSystem.ConceptDefinitionComponent parent = concept("parent", "Parent");
        CodeSystem.ConceptDefinitionComponent child = concept("child", "Child");
        parent.addConcept(child);
        codeSystem.addConcept(parent);

        IConceptDefinitionComponentAccessor parentAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same((Object) parent),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(parentAccessor);

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertThat(concepts, Matchers.contains(parentAccessor));

        // exactly one lookup happened: the nested child was not looked up directly
        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class));
        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(Mockito.same((Object) parent),
                        Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void testGetConceptReturnsImmutableList() {
        IAccessorCache cache = mockCache();
        CodeSystem codeSystem = new CodeSystem();
        CodeSystem.ConceptDefinitionComponent component = concept("immutable", "Immutable");
        codeSystem.addConcept(component);

        IConceptDefinitionComponentAccessor componentAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same((Object) component),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(componentAccessor);

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        assertThat(concepts, Matchers.hasSize(1));
        try {
            concepts.add(componentAccessor);
            fail("expected the returned concept list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected for an ImmutableList
        }
        assertEquals(1, concepts.size());
    }

    @Test
    public void testGetConceptReflectsLaterChangesOfWrappedModel() {
        IAccessorCache cache = mockCache();
        CodeSystem codeSystem = new CodeSystem();
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        assertEquals(0, accessor.getConcept().size());

        CodeSystem.ConceptDefinitionComponent added = concept("added", "Added Later");
        codeSystem.addConcept(added);

        IConceptDefinitionComponentAccessor addedAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same((Object) added),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(addedAccessor);

        assertThat(accessor.getConcept(), Matchers.contains(addedAccessor));
    }

    @Test
    public void testGetConceptOnFullyPopulatedCodeSystem() {
        IAccessorCache cache = mockCache();
        CodeSystem codeSystem = fullyPopulatedCodeSystem();

        CodeSystem.ConceptDefinitionComponent first = codeSystem.getConcept().get(0);
        CodeSystem.ConceptDefinitionComponent second = codeSystem.getConcept().get(1);

        IConceptDefinitionComponentAccessor firstAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same((Object) first),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same((Object) second),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(secondAccessor);

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        assertEquals("Test Code System", accessor.getName().orElse(null));
        assertEquals("http://example.com/CodeSystem/test", accessor.getUrl().orElse(null));
        assertEquals("A code system used for unit testing.", accessor.getDescription().orElse(null));
        assertThat(accessor.getConcept(), Matchers.contains(firstAccessor, secondAccessor));
    }

    // ----------------------------------------------------------------------
    // inherited behaviour smoke tests
    // ----------------------------------------------------------------------

    @Test
    public void testGetIdIsInheritedFromResourceAccessor() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("test-code-system");

        CodeSystemAccessorR4B accessor = accessorFor(codeSystem);

        Optional<String> id = accessor.getId();
        assertThat(id, Matchers.notNullValue());
        assertTrue(id.isPresent());
        assertEquals("test-code-system", id.get());
    }

    @Test
    public void testChildrenIsAvailableForWrappedCodeSystem() {
        CodeSystemAccessorR4B accessor = accessorFor(fullyPopulatedCodeSystem());

        assertThat(accessor.children(), Matchers.notNullValue());
        assertThat(accessor.getChildByName("unknown-element"), Matchers.notNullValue());
        assertFalse(accessor.getChildByName("unknown-element").isPresent());
    }

    // ----------------------------------------------------------------------
    // equals / hashCode contract
    // ----------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeContract() {
        CodeSystemAccessorR4B accessor = accessorFor(fullyPopulatedCodeSystem());

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
    }
}

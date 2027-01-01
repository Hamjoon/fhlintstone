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
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import de.fhlintstone.accessors.model.DomainResourceAccessorR4;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IDomainResourceAccessor;
import de.fhlintstone.accessors.model.IMetadataResourceAccessor;
import de.fhlintstone.accessors.model.MetadataResourceAccessorR4;
import de.fhlintstone.accessors.model.ResourceAccessorR4;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link CodeSystemAccessorR4}.
 */
public class CodeSystemAccessorR4Test {

    /**
     * A hand written (non mocking) implementation of {@link IAccessorCache} that records every
     * requested model object and hands out stable, memoised accessors. The actual accessor
     * instances handed out for nested model objects are created with Mockito since the concrete
     * implementations of the nested accessors are not part of the tested API surface.
     */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private final Map<Object, IAccessor> accessors = new IdentityHashMap<>();
        private final List<Object> requested = new ArrayList<>();

        @Override
        public IAccessor getAccessor(final Object modelObject) {
            this.requested.add(modelObject);
            return this.accessors.computeIfAbsent(modelObject, key -> Mockito.mock(IAccessor.class));
        }

        @Override
        public <T extends IAccessor> T getAccessor(final Object modelObject, final Class<T> accessorType) {
            this.requested.add(modelObject);
            final IAccessor accessor = this.accessors.computeIfAbsent(modelObject,
                    key -> Mockito.mock(accessorType));
            return accessorType.cast(accessor);
        }

        List<Object> getRequested() {
            return this.requested;
        }
    }

    private static CodeSystemAccessorR4 newAccessor(final IAccessorCache cache, final CodeSystem codeSystem) {
        return new CodeSystemAccessorR4(cache, codeSystem);
    }

    private static CodeSystem basicCodeSystem() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("test-codesystem");
        codeSystem.setName("TestCodeSystemName");
        codeSystem.setUrl("http://example.com/CodeSystem/test-codesystem");
        codeSystem.setDescription("A test code system");
        return codeSystem;
    }

    private static CodeSystem.ConceptDefinitionComponent concept(final String code, final String display) {
        final CodeSystem.ConceptDefinitionComponent component = new CodeSystem.ConceptDefinitionComponent();
        component.setCode(code);
        component.setDisplay(display);
        return component;
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesWrapperOfGivenCodeSystem() {
        final RecordingAccessorCache cache = new RecordingAccessorCache();
        final CodeSystem codeSystem = basicCodeSystem();

        final CodeSystemAccessorR4 accessor = newAccessor(cache, codeSystem);

        assertNotNull(accessor);
        assertTrue(accessor instanceof CodeSystemAccessorR4);
        assertTrue(accessor instanceof ICodeSystemAccessor);
        assertTrue(accessor instanceof IMetadataResourceAccessor);
        assertTrue(accessor instanceof ICanonicalResourceAccessorCheck);
        assertTrue(accessor instanceof IDomainResourceAccessor);
        assertTrue(accessor instanceof MetadataResourceAccessorR4);
        assertTrue(accessor instanceof DomainResourceAccessorR4);
        assertTrue(accessor instanceof ResourceAccessorR4);
    }

    @Test
    public void testFinalClass() {
        assertTrue(java.lang.reflect.Modifier.isFinal(CodeSystemAccessorR4.class.getModifiers()));
    }

    @Test
    public void testInheritedIdIsTakenFromWrappedResource() {
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), basicCodeSystem());

        final Optional<String> id = accessor.getId();

        assertNotNull(id);
        assertTrue(id.isPresent());
        assertThat(id.get(), is("test-codesystem"));
    }

    @Test
    public void testInheritedIdIsEmptyWithoutId() {
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), new CodeSystem());

        assertThat(accessor.getId(), is(Optional.empty()));
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameReturnsNameIfPresent() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("LOINC");
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), codeSystem);

        assertThat(accessor.getName(), is(Optional.of("LOINC")));
    }

    @Test
    public void testGetNameReturnsEmptyIfNameNotSet() {
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), new CodeSystem());

        assertThat(accessor.getName(), is(Optional.empty()));
        assertFalse(accessor.getName().isPresent());
    }

    @Test
    public void testGetNameIsLiveViewOnWrappedCodeSystem() {
        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), codeSystem);

        assertThat(accessor.getName(), is(Optional.empty()));

        codeSystem.setName("SNOMED CT");

        assertThat(accessor.getName(), is(Optional.of("SNOMED CT")));

        codeSystem.setName(null);

        assertThat(accessor.getName(), is(Optional.empty()));
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlReturnsUrlIfPresent() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://hl7.org/fhir/code-system/localization");
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), codeSystem);

        assertThat(accessor.getUrl(), is(Optional.of("http://hl7.org/fhir/code-system/localization")));
    }

    @Test
    public void testGetUrlReturnsEmptyIfUrlNotSet() {
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), new CodeSystem());

        assertThat(accessor.getUrl(), is(Optional.empty()));
        assertFalse(accessor.getUrl().isPresent());
    }

    @Test
    public void testGetUrlIsLiveViewOnWrappedCodeSystem() {
        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), codeSystem);

        assertThat(accessor.getUrl(), is(Optional.empty()));

        codeSystem.setUrl("http://example.com/cs");

        assertThat(accessor.getUrl(), is(Optional.of("http://example.com/cs")));
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionReturnsDescriptionIfPresent() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription("Some descriptive text");
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), codeSystem);

        assertThat(accessor.getDescription(), is(Optional.of("Some descriptive text")));
    }

    @Test
    public void testGetDescriptionReturnsEmptyIfDescriptionNotSet() {
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), new CodeSystem());

        assertThat(accessor.getDescription(), is(Optional.empty()));
        assertFalse(accessor.getDescription().isPresent());
    }

    @Test
    public void testGetDescriptionIsLiveViewOnWrappedCodeSystem() {
        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), codeSystem);

        assertThat(accessor.getDescription(), is(Optional.empty()));

        codeSystem.setDescription("changed");

        assertThat(accessor.getDescription(), is(Optional.of("changed")));
    }

    // ------------------------------------------------------------------
    // getConcept()
    // ------------------------------------------------------------------

    @Test
    public void testGetConceptReturnsEmptyListWithoutConcepts() {
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), new CodeSystem());

        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertNotNull(concepts);
        assertThat(concepts, empty());
    }

    @Test
    public void testGetConceptMapsEveryComponentThroughTheCache() {
        final RecordingAccessorCache cache = new RecordingAccessorCache();
        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystem.ConceptDefinitionComponent first = concept("active", "Active");
        final CodeSystem.ConceptDefinitionComponent second = concept("inactive", "Inactive");
        final CodeSystem.ConceptDefinitionComponent third = concept("deleted", "Deleted");
        codeSystem.addConcept(first);
        codeSystem.addConcept(second);
        codeSystem.addConcept(third);

        final CodeSystemAccessorR4 accessor = newAccessor(cache, codeSystem);
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, hasSize(3));
        assertThat(concepts, not(empty()));
        for (final IConceptDefinitionComponentAccessor conceptAccessor : concepts) {
            assertNotNull(conceptAccessor);
            assertThat(conceptAccessor, instanceOf(IConceptDefinitionComponentAccessor.class));
        }
        // the very same component instances must have been requested from the cache
        assertThat(cache.getRequested(), hasItem(sameInstance(first)));
        assertThat(cache.getRequested(), hasItem(sameInstance(second)));
        assertThat(cache.getRequested(), hasItem(sameInstance(third)));
    }

    @Test
    public void testGetConceptPreservesOrderOfComponents() {
        final RecordingAccessorCache cache = new RecordingAccessorCache();
        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystem.ConceptDefinitionComponent first = concept("a", "A");
        final CodeSystem.ConceptDefinitionComponent second = concept("b", "B");
        codeSystem.addConcept(first);
        codeSystem.addConcept(second);

        final CodeSystemAccessorR4 accessor = newAccessor(cache, codeSystem);

        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, hasSize(2));
        // identical component instances resolve to identical accessors (memoising cache)
        assertThat(concepts.get(0), is(sameInstance(cache.getAccessor(first, IConceptDefinitionComponentAccessor.class))));
        assertThat(concepts.get(1), is(sameInstance(cache.getAccessor(second, IConceptDefinitionComponentAccessor.class))));
        assertThat(concepts.get(0), not(sameInstance(concepts.get(1))));
    }

    @Test
    public void testGetConceptIsStableAcrossInvocations() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(concept("one", "One"));
        codeSystem.addConcept(concept("two", "Two"));
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), codeSystem);

        final ImmutableList<IConceptDefinitionComponentAccessor> firstCall = accessor.getConcept();
        final ImmutableList<IConceptDefinitionComponentAccessor> secondCall = accessor.getConcept();

        assertThat(secondCall, is(firstCall));
    }

    @Test
    public void testGetConceptReturnsImmutableList() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(concept("one", "One"));
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), codeSystem);

        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        try {
            concepts.add(Mockito.mock(IConceptDefinitionComponentAccessor.class));
            throw new AssertionError("expected the returned concept list to be unmodifiable");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetConceptReflectsLaterChangesOfWrappedCodeSystem() {
        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), codeSystem);

        assertThat(accessor.getConcept(), empty());

        codeSystem.addConcept(concept("added", "Added"));

        assertThat(accessor.getConcept(), hasSize(1));
    }

    // ------------------------------------------------------------------
    // combined state
    // ------------------------------------------------------------------

    @Test
    public void testAllAccessorsOnFullyPopulatedCodeSystem() {
        final CodeSystem codeSystem = basicCodeSystem();
        codeSystem.addConcept(concept("x", "X"));
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), codeSystem);

        assertThat(accessor.getName(), is(Optional.of("TestCodeSystemName")));
        assertThat(accessor.getUrl(), is(Optional.of("http://example.com/CodeSystem/test-codesystem")));
        assertThat(accessor.getDescription(), is(Optional.of("A test code system")));
        assertThat(accessor.getConcept(), hasSize(1));
    }

    @Test
    public void testToStringIsAvailable() {
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), basicCodeSystem());

        assertNotNull(accessor.toString());
    }

    // ------------------------------------------------------------------
    // equals / hashCode (generated with callSuper = true)
    // ------------------------------------------------------------------

    @Test
    public void testEqualForSameCacheAndSameCodeSystem() {
        final RecordingAccessorCache cache = new RecordingAccessorCache();
        final CodeSystem codeSystem = basicCodeSystem();

        final CodeSystemAccessorR4 first = newAccessor(cache, codeSystem);
        final CodeSystemAccessorR4 second = newAccessor(cache, codeSystem);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertThat(first, is(second));
    }

    @Test
    public void testNotEqualForDifferentCodeSystems() {
        final RecordingAccessorCache cache = new RecordingAccessorCache();

        final CodeSystem firstCodeSystem = basicCodeSystem();
        final CodeSystem secondCodeSystem = new CodeSystem();
        secondCodeSystem.setId("other-codesystem");
        secondCodeSystem.setName("OtherName");
        secondCodeSystem.setUrl("http://example.com/CodeSystem/other");
        secondCodeSystem.setDescription("other description");

        final CodeSystemAccessorR4 first = newAccessor(cache, firstCodeSystem);
        final CodeSystemAccessorR4 second = newAccessor(cache, secondCodeSystem);

        assertNotEquals(first, second);
        assertThat(first, not(is(second)));
    }

    @Test
    public void testNotEqualToNullOrOtherTypes() {
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), basicCodeSystem());

        assertNotEquals(null, accessor);
        assertFalse(accessor.equals(new Object()));
        assertNotEquals(accessor, "not an accessor");
    }

    @Test
    public void testHashCodeIsConsistent() {
        final CodeSystemAccessorR4 accessor = newAccessor(new RecordingAccessorCache(), basicCodeSystem());

        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    /**
     * Helper marker used to prove the full interface chain of the accessor.
     */
    private interface ICanonicalResourceAccessorCheck extends ICanonicalResourceAccessor {
    }
}

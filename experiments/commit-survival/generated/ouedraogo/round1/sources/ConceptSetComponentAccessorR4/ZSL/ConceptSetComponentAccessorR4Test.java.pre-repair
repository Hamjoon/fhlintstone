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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4;
import de.fhlintstone.accessors.model.ElementAccessorR4;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptSetComponentAccessorR4}.
 */
public class ConceptSetComponentAccessorR4Test {

    private static final String SYSTEM_URI = "http://terminology.hl7.org/CodeSystem/test-system";
    private static final String CANONICAL_ONE = "http://example.com/fhir/ValueSet/one";
    private static final String CANONICAL_TWO = "http://example.com/fhir/ValueSet/two";

    private IAccessorCache cache;
    private ValueSet.ConceptSetComponent component;
    private ConceptSetComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.component = new ValueSet.ConceptSetComponent();
        this.accessor = new ConceptSetComponentAccessorR4(this.cache, this.component);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ValueSet.ConceptReferenceComponent newConcept(String code, String display) {
        ValueSet.ConceptReferenceComponent concept = new ValueSet.ConceptReferenceComponent();
        concept.setCode(code);
        concept.setDisplay(display);
        return concept;
    }

    private static ValueSet.ConceptSetFilterComponent newFilter(String property, String value) {
        ValueSet.ConceptSetFilterComponent filter = new ValueSet.ConceptSetFilterComponent();
        filter.setProperty(property);
        filter.setValue(value);
        return filter;
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void constructorCreatesWrapperAroundGivenComponent() {
        assertNotNull(this.accessor);
        assertTrue(this.accessor instanceof IConceptSetComponentAccessor);
        assertTrue(this.accessor instanceof IBackboneElementAccessor);
        assertTrue(this.accessor instanceof IElementAccessor);
        assertTrue(this.accessor instanceof IBaseAccessor);
        assertTrue(this.accessor instanceof IAccessor);
        assertTrue(this.accessor instanceof ConceptSetComponentAccessorR4);
        assertTrue(this.accessor instanceof BackboneElementAccessorR4);
        assertTrue(this.accessor instanceof ElementAccessorR4);
        assertTrue(this.accessor instanceof BaseAccessorR4);
        assertTrue(this.accessor instanceof Accessor);
    }

    @Test
    public void constructorAcceptsFreshlyCreatedComponents() {
        ValueSet.ConceptSetComponent other = new ValueSet.ConceptSetComponent();
        other.setSystem(SYSTEM_URI);
        ConceptSetComponentAccessorR4 otherAccessor = new ConceptSetComponentAccessorR4(this.cache, other);

        assertNotNull(otherAccessor);
        assertNotSame(this.accessor, otherAccessor);
        assertEquals(Optional.of(SYSTEM_URI), otherAccessor.getSystem());
        assertTrue(this.accessor.getSystem().isPresent() == false);
    }

    // ------------------------------------------------------------------
    // getSystem()
    // ------------------------------------------------------------------

    @Test
    public void getSystemReturnsEmptyOptionalIfSystemIsNotSet() {
        Optional<String> system = this.accessor.getSystem();

        assertNotNull(system);
        assertFalse(system.isPresent());
        assertEquals(Optional.empty(), system);
        assertEquals(Optional.empty(), this.accessor.getSystem());
    }

    @Test
    public void getSystemReturnsOptionalOfSystemIfSystemIsSet() {
        this.component.setSystem(SYSTEM_URI);

        Optional<String> system = this.accessor.getSystem();

        assertTrue(system.isPresent());
        assertEquals(SYSTEM_URI, system.get());
        assertEquals(Optional.of(SYSTEM_URI), system);
    }

    @Test
    public void getSystemReflectsChangesOfWrappedComponent() {
        assertNull(this.accessor.getSystem().orElse(null));

        this.component.setSystem(CANONICAL_ONE);
        assertEquals(Optional.of(CANONICAL_ONE), this.accessor.getSystem());

        this.component.setSystem(CANONICAL_TWO);
        assertEquals(Optional.of(CANONICAL_TWO), this.accessor.getSystem());
    }

    @Test
    public void getSystemDoesNotInteractWithTheCache() {
        this.component.setSystem(SYSTEM_URI);

        assertEquals(Optional.of(SYSTEM_URI), this.accessor.getSystem());

        Mockito.verifyNoMoreInteractions(this.cache);
        Mockito.verifyZeroInteractions(this.cache);
    }

    // ------------------------------------------------------------------
    // getConcept()
    // ------------------------------------------------------------------

    @Test
    public void getConceptReturnsEmptyListIfNoConceptIsSet() {
        ImmutableList<IConceptReferenceComponentAccessor> concepts = this.accessor.getConcept();

        assertNotNull(concepts);
        assertTrue(concepts.isEmpty());
        assertEquals(0, concepts.size());
        assertThat(concepts, Matchers.<IConceptReferenceComponentAccessor>empty());
    }

    @Test
    public void getConceptMapsEveryConceptThroughTheCache() {
        ValueSet.ConceptReferenceComponent first = newConcept("code-1", "First concept");
        ValueSet.ConceptReferenceComponent second = newConcept("code-2", "Second concept");
        this.component.getConcept().add(first);
        this.component.getConcept().add(second);

        IConceptReferenceComponentAccessor firstAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor secondAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(first, IConceptReferenceComponentAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(this.cache.getAccessor(second, IConceptReferenceComponentAccessor.class)).thenReturn(secondAccessor);

        ImmutableList<IConceptReferenceComponentAccessor> result = this.accessor.getConcept();

        assertEquals(2, result.size());
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(this.cache).getAccessor(first, IConceptReferenceComponentAccessor.class);
        Mockito.verify(this.cache).getAccessor(second, IConceptReferenceComponentAccessor.class);
    }

    @Test
    public void getConceptPreservesOrderOfUnderlyingConcepts() {
        ValueSet.ConceptReferenceComponent a = newConcept("a", "A");
        ValueSet.ConceptReferenceComponent b = newConcept("b", "B");
        ValueSet.ConceptReferenceComponent c = newConcept("c", "C");
        this.component.getConcept().add(a);
        this.component.getConcept().add(b);
        this.component.getConcept().add(c);

        IConceptReferenceComponentAccessor aAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor bAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor cAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(a, IConceptReferenceComponentAccessor.class)).thenReturn(aAccessor);
        Mockito.when(this.cache.getAccessor(b, IConceptReferenceComponentAccessor.class)).thenReturn(bAccessor);
        Mockito.when(this.cache.getAccessor(c, IConceptReferenceComponentAccessor.class)).thenReturn(cAccessor);

        ImmutableList<IConceptReferenceComponentAccessor> result = this.accessor.getConcept();

        assertEquals(3, result.size());
        assertEquals(Arrays.asList(aAccessor, bAccessor, cAccessor), result);
    }

    @Test
    public void getConceptReflectsChangesOfWrappedComponent() {
        assertTrue(this.accessor.getConcept().isEmpty());

        ValueSet.ConceptReferenceComponent concept = newConcept("code-x", "X");
        this.component.getConcept().add(concept);

        IConceptReferenceComponentAccessor conceptAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(concept, IConceptReferenceComponentAccessor.class)).thenReturn(conceptAccessor);

        ImmutableList<IConceptReferenceComponentAccessor> result = this.accessor.getConcept();
        assertEquals(1, result.size());
        assertSame(conceptAccessor, result.get(0));
    }

    @Test
    public void getConceptReturnsImmutableList() {
        ValueSet.ConceptReferenceComponent concept = newConcept("code-y", "Y");
        this.component.getConcept().add(concept);
        IConceptReferenceComponentAccessor conceptAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(concept, IConceptReferenceComponentAccessor.class)).thenReturn(conceptAccessor);

        ImmutableList<IConceptReferenceComponentAccessor> result = this.accessor.getConcept();

        try {
            result.add(conceptAccessor);
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        assertEquals(1, result.size());
    }

    // ------------------------------------------------------------------
    // getFilter()
    // ------------------------------------------------------------------

    @Test
    public void getFilterReturnsEmptyListIfNoFilterIsSet() {
        ImmutableList<IConceptSetFilterComponentAccessor> filters = this.accessor.getFilter();

        assertNotNull(filters);
        assertTrue(filters.isEmpty());
        assertEquals(0, filters.size());
        assertThat(filters, Matchers.<IConceptSetFilterComponentAccessor>empty());
    }

    @Test
    public void getFilterMapsEveryFilterThroughTheCache() {
        ValueSet.ConceptSetFilterComponent first = newFilter("concept", "1234");
        ValueSet.ConceptSetFilterComponent second = newFilter("parent", "5678");
        this.component.getFilter().add(first);
        this.component.getFilter().add(second);

        IConceptSetFilterComponentAccessor firstAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor secondAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(first, IConceptSetFilterComponentAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(this.cache.getAccessor(second, IConceptSetFilterComponentAccessor.class)).thenReturn(secondAccessor);

        ImmutableList<IConceptSetFilterComponentAccessor> result = this.accessor.getFilter();

        assertEquals(2, result.size());
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(this.cache).getAccessor(first, IConceptSetFilterComponentAccessor.class);
        Mockito.verify(this.cache).getAccessor(second, IConceptSetFilterComponentAccessor.class);
    }

    @Test
    public void getFilterReturnsImmutableList() {
        ValueSet.ConceptSetFilterComponent filter = newFilter("concept", "abc");
        this.component.getFilter().add(filter);
        IConceptSetFilterComponentAccessor filterAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(filter, IConceptSetFilterComponentAccessor.class)).thenReturn(filterAccessor);

        ImmutableList<IConceptSetFilterComponentAccessor> result = this.accessor.getFilter();
        assertEquals(1, result.size());

        try {
            result.set(0, filterAccessor);
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        assertEquals(1, result.size());
    }

    // ------------------------------------------------------------------
    // getValueSet()
    // ------------------------------------------------------------------

    @Test
    public void getValueSetReturnsEmptyListIfNoValueSetIsSet() {
        ImmutableList<ICanonicalTypeAccessor> valueSets = this.accessor.getValueSet();

        assertNotNull(valueSets);
        assertTrue(valueSets.isEmpty());
        assertEquals(0, valueSets.size());
        assertThat(valueSets, Matchers.<ICanonicalTypeAccessor>empty());
    }

    @Test
    public void getValueSetMapsEveryCanonicalThroughTheCache() {
        this.component.getValueSet().add(CANONICAL_ONE);
        this.component.getValueSet().add(CANONICAL_TWO);

        ICanonicalTypeAccessor firstAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor secondAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(this.cache.getAccessor(CANONICAL_ONE, ICanonicalTypeAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(this.cache.getAccessor(CANONICAL_TWO, ICanonicalTypeAccessor.class)).thenReturn(secondAccessor);

        ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getValueSet();

        assertEquals(2, result.size());
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(this.cache).getAccessor(CANONICAL_ONE, ICanonicalTypeAccessor.class);
        Mockito.verify(this.cache).getAccessor(CANONICAL_TWO, ICanonicalTypeAccessor.class);
    }

    @Test
    public void getValueSetReturnsImmutableList() {
        this.component.getValueSet().add(CANONICAL_ONE);
        ICanonicalTypeAccessor canonicalAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(this.cache.getAccessor(CANONICAL_ONE, ICanonicalTypeAccessor.class)).thenReturn(canonicalAccessor);

        ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getValueSet();
        assertEquals(1, result.size());

        try {
            result.remove(CANONICAL_ONE);
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        assertEquals(1, result.size());
    }

    // ------------------------------------------------------------------
    // combined behaviour
    // ------------------------------------------------------------------

    @Test
    public void allAccessorsCanBeRetrievedFromAFullyPopulatedComponent() {
        this.component.setSystem(SYSTEM_URI);

        ValueSet.ConceptReferenceComponent concept = newConcept("code-1", "Display 1");
        this.component.getConcept().add(concept);
        ValueSet.ConceptSetFilterComponent filter = newFilter("concept", "code-1");
        this.component.getFilter().add(filter);
        this.component.getValueSet().add(CANONICAL_ONE);

        IConceptReferenceComponentAccessor conceptAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptSetFilterComponentAccessor filterAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        ICanonicalTypeAccessor canonicalAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(this.cache.getAccessor(concept, IConceptReferenceComponentAccessor.class)).thenReturn(conceptAccessor);
        Mockito.when(this.cache.getAccessor(filter, IConceptSetFilterComponentAccessor.class)).thenReturn(filterAccessor);
        Mockito.when(this.cache.getAccessor(CANONICAL_ONE, ICanonicalTypeAccessor.class)).thenReturn(canonicalAccessor);

        IConceptSetComponentAccessor componentAccessor = new ConceptSetComponentAccessorR4(this.cache, this.component);

        assertEquals(Optional.of(SYSTEM_URI), componentAccessor.getSystem());
        assertEquals(ImmutableList.of(conceptAccessor), componentAccessor.getConcept());
        assertEquals(ImmutableList.of(filterAccessor), componentAccessor.getFilter());
        assertEquals(ImmutableList.of(canonicalAccessor), componentAccessor.getValueSet());
    }

    @Test
    public void repeatedCallsReturnEquivalentListsUsingCachedAccessors() {
        this.component.getValueSet().add(CANONICAL_ONE);
        ICanonicalTypeAccessor canonicalAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(this.cache.getAccessor(CANONICAL_ONE, ICanonicalTypeAccessor.class)).thenReturn(canonicalAccessor);

        ImmutableList<ICanonicalTypeAccessor> first = this.accessor.getValueSet();
        ImmutableList<ICanonicalTypeAccessor> second = this.accessor.getValueSet();

        assertEquals(first, second);
        assertSame(canonicalAccessor, first.get(0));
        assertSame(canonicalAccessor, second.get(0));

        Mockito.verify(this.cache, Mockito.times(2)).getAccessor(CANONICAL_ONE, ICanonicalTypeAccessor.class);
    }

    @Test
    public void twoAccessorsWrappingTheSameComponentReadTheSameData() {
        this.component.setSystem(SYSTEM_URI);
        ValueSet.ConceptReferenceComponent concept = newConcept("shared", "Shared concept");
        this.component.getConcept().add(concept);
        IConceptReferenceComponentAccessor conceptAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(concept, IConceptReferenceComponentAccessor.class)).thenReturn(conceptAccessor);

        ConceptSetComponentAccessorR4 other = new ConceptSetComponentAccessorR4(this.cache, this.component);

        assertEquals(this.accessor.getSystem(), other.getSystem());
        assertEquals(this.accessor.getConcept(), other.getConcept());
        assertEquals(this.accessor.getFilter(), other.getFilter());
        assertEquals(this.accessor.getValueSet(), other.getValueSet());
    }
}

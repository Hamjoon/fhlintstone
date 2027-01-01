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
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Before;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptSetComponentAccessorR4B}.
 */
public class ConceptSetComponentAccessorR4BTest {

    private static final String SYSTEM = "http://terminology.hl7.org/CodeSystem/v3-ActCode";
    private static final String OTHER_SYSTEM = "http://example.org/CodeSystem/other";
    private static final String VALUE_SET_ONE = "http://example.org/ValueSet/one";
    private static final String VALUE_SET_TWO = "http://example.org/ValueSet/two";
    private static final String CONCEPT_CODE_ONE = "inpatient";
    private static final String CONCEPT_CODE_TWO = "ambulatory";
    private static final String FILTER_PROPERTY = "concept";
    private static final String FILTER_VALUE = "some-code";

    private IAccessorCache cache;
    private ConceptSetComponent component;
    private ConceptSetComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.component = new ConceptSetComponent();
        this.accessor = new ConceptSetComponentAccessorR4B(this.cache, this.component);
    }

    // ------------------------------------------------------------------
    // construction / typing
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAnInstanceOfTheInterfaceHierarchy() {
        assertNotNull(this.accessor);
        assertTrue(this.accessor instanceof ConceptSetComponentAccessorR4B);
        assertTrue(this.accessor instanceof IConceptSetComponentAccessor);
        assertTrue(this.accessor instanceof IBackboneElementAccessor);
        assertTrue(this.accessor instanceof IElementAccessor);
        assertTrue(this.accessor instanceof IBaseAccessor);
        assertTrue(this.accessor instanceof IAccessor);
    }

    @Test
    public void testConstructorWorksWithAFreshComponent() {
        ConceptSetComponent empty = new ConceptSetComponent();
        ConceptSetComponentAccessorR4B fresh = new ConceptSetComponentAccessorR4B(this.cache, empty);
        assertNotNull(fresh);
        assertEquals(empty, fresh.getComponentUnderTestForTest());
    }

    // ------------------------------------------------------------------
    // getConcept()
    // ------------------------------------------------------------------

    @Test
    public void testGetConceptWithoutConceptsReturnsEmptyList() {
        ImmutableList<IConceptReferenceComponentAccessor> result = this.accessor.getConcept();
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertThat(result, Matchers.empty());
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetConceptMapsEveryConceptThroughTheCache() {
        ConceptReferenceComponent first = new ConceptReferenceComponent();
        first.setCode(CONCEPT_CODE_ONE);
        ConceptReferenceComponent second = new ConceptReferenceComponent();
        second.setCode(CONCEPT_CODE_TWO);
        this.component.addConcept(first);
        this.component.addConcept(second);

        IConceptReferenceComponentAccessor firstAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor secondAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.doReturn(firstAccessor).when(this.cache).getAccessor(first, IConceptReferenceComponentAccessor.class);
        Mockito.doReturn(secondAccessor).when(this.cache).getAccessor(second, IConceptReferenceComponentAccessor.class);

        ImmutableList<IConceptReferenceComponentAccessor> result = this.accessor.getConcept();

        assertNotNull(result);
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));
        assertEquals(2, result.size());
        Mockito.verify(this.cache, Mockito.times(1))
                .getAccessor(first, IConceptReferenceComponentAccessor.class);
        Mockito.verify(this.cache, Mockito.times(1))
                .getAccessor(second, IConceptReferenceComponentAccessor.class);
    }

    @Test
    public void testGetConceptPreservesOrderAndReturnsImmutableList() {
        ConceptReferenceComponent first = new ConceptReferenceComponent();
        first.setCode(CONCEPT_CODE_ONE);
        ConceptReferenceComponent second = new ConceptReferenceComponent();
        second.setCode(CONCEPT_CODE_TWO);
        this.component.addConcept(first);
        this.component.addConcept(second);

        IConceptReferenceComponentAccessor firstAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor secondAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.doReturn(firstAccessor).when(this.cache).getAccessor(first, IConceptReferenceComponentAccessor.class);
        Mockito.doReturn(secondAccessor).when(this.cache).getAccessor(second, IConceptReferenceComponentAccessor.class);

        ImmutableList<IConceptReferenceComponentAccessor> result = this.accessor.getConcept();
        assertEquals(firstAccessor, result.get(0));
        assertEquals(secondAccessor, result.get(1));

        try {
            result.add(firstAccessor);
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetConceptPicksUpConceptsAddedAfterConstruction() {
        ImmutableList<IConceptReferenceComponentAccessor> before = this.accessor.getConcept();
        assertTrue(before.isEmpty());

        ConceptReferenceComponent added = new ConceptReferenceComponent();
        added.setCode(CONCEPT_CODE_ONE);
        this.component.addConcept(added);

        IConceptReferenceComponentAccessor addedAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.doReturn(addedAccessor).when(this.cache).getAccessor(added, IConceptReferenceComponentAccessor.class);

        ImmutableList<IConceptReferenceComponentAccessor> after = this.accessor.getConcept();
        assertThat(after, Matchers.contains(addedAccessor));
    }

    // ------------------------------------------------------------------
    // getFilter()
    // ------------------------------------------------------------------

    @Test
    public void testGetFilterWithoutFiltersReturnsEmptyList() {
        ImmutableList<IConceptSetFilterComponentAccessor> result = this.accessor.getFilter();
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertThat(result, Matchers.empty());
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetFilterMapsEveryFilterThroughTheCache() {
        ConceptSetFilterComponent first = new ConceptSetFilterComponent();
        first.setProperty(FILTER_PROPERTY);
        first.setValue(FILTER_VALUE);
        ConceptSetFilterComponent second = new ConceptSetFilterComponent();
        second.setProperty("abstract");
        this.component.addFilter(first);
        this.component.addFilter(second);

        IConceptSetFilterComponentAccessor firstAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor secondAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.doReturn(firstAccessor).when(this.cache).getAccessor(first, IConceptSetFilterComponentAccessor.class);
        Mockito.doReturn(secondAccessor).when(this.cache).getAccessor(second, IConceptSetFilterComponentAccessor.class);

        ImmutableList<IConceptSetFilterComponentAccessor> result = this.accessor.getFilter();

        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));
        assertEquals(2, result.size());
        Mockito.verify(this.cache, Mockito.times(1))
                .getAccessor(first, IConceptSetFilterComponentAccessor.class);
        Mockito.verify(this.cache, Mockito.times(1))
                .getAccessor(second, IConceptSetFilterComponentAccessor.class);
    }

    @Test
    public void testGetFilterResultIsImmutable() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty(FILTER_PROPERTY);
        this.component.addFilter(filter);

        IConceptSetFilterComponentAccessor filterAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.doReturn(filterAccessor).when(this.cache).getAccessor(filter, IConceptSetFilterComponentAccessor.class);

        ImmutableList<IConceptSetFilterComponentAccessor> result = this.accessor.getFilter();
        try {
            result.set(0, filterAccessor);
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // getValueSet()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueSetWithoutValueSetsReturnsEmptyList() {
        ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getValueSet();
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertThat(result, Matchers.empty());
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetValueSetMapsEveryCanonicalThroughTheCache() {
        this.component.addValueSet(VALUE_SET_ONE);
        this.component.addValueSet(VALUE_SET_TWO);

        ICanonicalTypeAccessor firstAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor secondAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.doReturn(firstAccessor).when(this.cache).getAccessor(VALUE_SET_ONE, ICanonicalTypeAccessor.class);
        Mockito.doReturn(secondAccessor).when(this.cache).getAccessor(VALUE_SET_TWO, ICanonicalTypeAccessor.class);

        ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getValueSet();

        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));
        assertEquals(2, result.size());
        Mockito.verify(this.cache, Mockito.times(1))
                .getAccessor(VALUE_SET_ONE, ICanonicalTypeAccessor.class);
        Mockito.verify(this.cache, Mockito.times(1))
                .getAccessor(VALUE_SET_TWO, ICanonicalTypeAccessor.class);
    }

    @Test
    public void testGetValueSetHandlesSingleValueSet() {
        this.component.addValueSet(VALUE_SET_ONE);

        ICanonicalTypeAccessor singleAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.doReturn(singleAccessor).when(this.cache).getAccessor(VALUE_SET_ONE, ICanonicalTypeAccessor.class);

        ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getValueSet();

        assertEquals(1, result.size());
        assertEquals(singleAccessor, result.get(0));
        assertThat(result, Matchers.contains(singleAccessor));
    }

    // ------------------------------------------------------------------
    // getSystem()
    // ------------------------------------------------------------------

    @Test
    public void testGetSystemIsEmptyIfNoSystemIsSet() {
        assertFalse(this.component.hasSystem());
        Optional<String> result = this.accessor.getSystem();
        assertNotNull(result);
        assertThat(result, Matchers.empty());
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetSystemReturnsWrappedValue() {
        this.component.setSystem(SYSTEM);
        Optional<String> result = this.accessor.getSystem();
        assertTrue(result.isPresent());
        assertEquals(SYSTEM, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(SYSTEM)));
    }

    @Test
    public void testGetSystemReflectsChangesOfTheWrappedComponent() {
        this.component.setSystem(SYSTEM);
        assertEquals(Optional.of(SYSTEM), this.accessor.getSystem());

        this.component.setSystem(OTHER_SYSTEM);
        assertEquals(Optional.of(OTHER_SYSTEM), this.accessor.getSystem());

        this.component.setSystem(null);
        assertThat(this.accessor.getSystem(), Matchers.<String>empty());
    }

    // ------------------------------------------------------------------
    // repeated access / consistency
    // ------------------------------------------------------------------

    @Test
    public void testRepeatedAccessorsReturnConsistentResults() {
        this.component.setSystem(SYSTEM);
        ConceptReferenceComponent concept = new ConceptReferenceComponent();
        concept.setCode(CONCEPT_CODE_ONE);
        this.component.addConcept(concept);
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty(FILTER_PROPERTY);
        this.component.addFilter(filter);
        this.component.addValueSet(VALUE_SET_ONE);

        IConceptReferenceComponentAccessor conceptAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptSetFilterComponentAccessor filterAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        ICanonicalTypeAccessor canonicalAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.doReturn(conceptAccessor).when(this.cache).getAccessor(concept, IConceptReferenceComponentAccessor.class);
        Mockito.doReturn(filterAccessor).when(this.cache).getAccessor(filter, IConceptSetFilterComponentAccessor.class);
        Mockito.doReturn(canonicalAccessor).when(this.cache).getAccessor(VALUE_SET_ONE, ICanonicalTypeAccessor.class);

        ImmutableList<IConceptReferenceComponentAccessor> conceptsFirst = this.accessor.getConcept();
        ImmutableList<IConceptSetFilterComponentAccessor> filtersFirst = this.accessor.getFilter();
        ImmutableList<ICanonicalTypeAccessor> valueSetsFirst = this.accessor.getValueSet();
        Optional<String> systemFirst = this.accessor.getSystem();

        ImmutableList<IConceptReferenceComponentAccessor> conceptsSecond = this.accessor.getConcept();
        ImmutableList<IConceptSetFilterComponentAccessor> filtersSecond = this.accessor.getFilter();
        ImmutableList<ICanonicalTypeAccessor> valueSetsSecond = this.accessor.getValueSet();
        Optional<String> systemSecond = this.accessor.getSystem();

        assertEquals(conceptsFirst, conceptsSecond);
        assertEquals(filtersFirst, filtersSecond);
        assertEquals(valueSetsFirst, valueSetsSecond);
        assertEquals(systemFirst, systemSecond);
        assertThat(conceptsSecond, Matchers.contains(conceptAccessor));
        assertThat(filtersSecond, Matchers.contains(filterAccessor));
        assertThat(valueSetsSecond, Matchers.contains(canonicalAccessor));
    }

    // ------------------------------------------------------------------
    // equals() / hashCode()
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        assertEquals(this.accessor, this.accessor);
        assertThat(this.accessor, Matchers.equalTo(this.accessor));
        assertThat(this.accessor, Matchers.sameInstance(this.accessor));
    }

    @Test
    public void testEqualsRejectsNullAndForeignObjects() {
        assertNotEquals(null, this.accessor);
        assertFalse(this.accessor.equals(null));
        assertFalse(this.accessor.equals("not an accessor"));
        assertFalse(this.accessor.equals(new ConceptSetComponent()));
    }

    @Test
    public void testHashCodeIsStable() {
        int first = this.accessor.hashCode();
        int second = this.accessor.hashCode();
        assertEquals(first, second);
    }

    /**
     * Helper that exposes the wrapped model object so that the wiring of the constructor can be verified.
     *
     * @return the wrapped {@link ConceptSetComponent}
     */
    ConceptSetComponent getComponentUnderTestForTest() {
        return this.component;
    }
}

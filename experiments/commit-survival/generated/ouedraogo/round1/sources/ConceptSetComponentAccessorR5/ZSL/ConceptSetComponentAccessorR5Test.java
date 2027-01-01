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
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.lang.reflect.Modifier;
import java.util.Optional;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive tests for {@link ConceptSetComponentAccessorR5}.
 */
public class ConceptSetComponentAccessorR5Test {

    private IAccessorCache cache;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private ValueSet.ConceptReferenceComponent newConcept(String code, String display) {
        ValueSet.ConceptReferenceComponent concept = new ValueSet.ConceptReferenceComponent();
        concept.setCode(code);
        concept.setDisplay(display);
        return concept;
    }

    private ValueSet.ConceptSetFilterComponent newFilter(String property, String value) {
        ValueSet.ConceptSetFilterComponent filter = new ValueSet.ConceptSetFilterComponent();
        filter.setProperty(property);
        filter.setValue(value);
        return filter;
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testClassIsFinal() {
        assertTrue("ConceptSetComponentAccessorR5 must be final",
                Modifier.isFinal(ConceptSetComponentAccessorR5.class.getModifiers()));
    }

    @Test
    public void testConstructorCreatesInstanceOfAllExpectedTypes() {
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, new ValueSet.ConceptSetComponent());

        assertThat(accessor, is(notNullValue()));
        assertThat(accessor, is(instanceOf(IConceptSetComponentAccessor.class)));
        assertThat(accessor, is(instanceOf(IBackboneElementAccessor.class)));
        assertThat(accessor, is(instanceOf(IElementAccessor.class)));
        assertThat(accessor, is(instanceOf(IBaseAccessor.class)));
        assertThat(accessor, is(instanceOf(IAccessor.class)));
        assertThat(accessor, is(instanceOf(BackboneElementAccessorR5.class)));
        assertThat(accessor, is(instanceOf(ElementAccessorR5.class)));
        assertThat(accessor, is(instanceOf(BaseAccessorR5.class)));
        assertThat(accessor, is(instanceOf(Accessor.class)));
    }

    @Test
    public void testConstructorWorksWithCompletelyEmptyComponent() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        assertThat(accessor.getConcept(), is(empty()));
        assertThat(accessor.getFilter(), is(empty()));
        assertThat(accessor.getValueSet(), is(empty()));
        assertFalse(accessor.getSystem().isPresent());
    }

    // ------------------------------------------------------------------
    // getSystem()
    // ------------------------------------------------------------------

    @Test
    public void testGetSystemReturnsEmptyOptionalWhenSystemIsNotSet() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        Optional<String> system = accessor.getSystem();

        assertThat(system, is(notNullValue()));
        assertThat(system.isPresent(), is(false));
        assertThat(system, is(Optional.empty()));
    }

    @Test
    public void testGetSystemReturnsValueWhenSystemIsSet() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        component.setSystem("http://snomed.info/sct");
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        Optional<String> system = accessor.getSystem();

        assertThat(system.isPresent(), is(true));
        assertThat(system.get(), is(equalTo("http://snomed.info/sct")));
    }

    @Test
    public void testGetSystemReflectsChangedSystemOfWrappedComponent() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        assertFalse(accessor.getSystem().isPresent());

        component.setSystem("http://www.who.int/surgery/icd/9-cm-3");

        assertThat(accessor.getSystem(), is(Optional.of("http://www.who.int/surgery/icd/9-cm-3")));
    }

    @Test
    public void testGetSystemDoesNotInteractWithCache() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        component.setSystem("http://loinc.org");
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        assertThat(accessor.getSystem(), is(Optional.of("http://loinc.org")));

        Mockito.verifyNoMoreInteractions(this.cache);
    }

    // ------------------------------------------------------------------
    // getConcept()
    // ------------------------------------------------------------------

    @Test
    public void testGetConceptReturnsEmptyListWhenNoConceptsExist() {
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, new ValueSet.ConceptSetComponent());

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, is(notNullValue()));
        assertThat(concepts, is(empty()));
        assertThat(concepts, hasSize(0));
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetConceptWrapsEveryConceptWithItsOwnAccessor() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        ValueSet.ConceptReferenceComponent first = newConcept("1234", "First");
        ValueSet.ConceptReferenceComponent second = newConcept("5678", "Second");
        component.addConcept(first);
        component.addConcept(second);

        IConceptReferenceComponentAccessor firstAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor secondAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(first),
                Mockito.eq(IConceptReferenceComponentAccessor.class))).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(second),
                Mockito.eq(IConceptReferenceComponentAccessor.class))).thenReturn(secondAccessor);

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, hasSize(2));
        assertThat(concepts, contains(firstAccessor, secondAccessor));
        assertThat(concepts.get(0), is(sameInstance(firstAccessor)));
        assertThat(concepts.get(1), is(sameInstance(secondAccessor)));

        Mockito.verify(cache).getAccessor(Mockito.same(first),
                Mockito.eq(IConceptReferenceComponentAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(second),
                Mockito.eq(IConceptReferenceComponentAccessor.class));
    }

    @Test
    public void testGetConceptHandlesSingleConcept() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        ValueSet.ConceptReferenceComponent only = newConcept("A", "Only");
        component.addConcept(only);

        IConceptReferenceComponentAccessor onlyAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(only),
                Mockito.eq(IConceptReferenceComponentAccessor.class))).thenReturn(onlyAccessor);

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        assertThat(accessor.getConcept(), contains(onlyAccessor));
    }

    @Test
    public void testGetConceptReflectsConceptsAddedAfterConstruction() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        assertThat(accessor.getConcept(), is(empty()));

        IConceptReferenceComponentAccessor conceptAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(ValueSet.ConceptReferenceComponent.class),
                Mockito.eq(IConceptReferenceComponentAccessor.class))).thenReturn(conceptAccessor);

        component.addConcept(newConcept("42", "Late"));

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        assertThat(concepts, hasSize(1));
        assertThat(concepts, contains(conceptAccessor));
    }

    @Test
    public void testGetConceptReturnsImmutableList() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        component.addConcept(newConcept("1", "X"));

        IConceptReferenceComponentAccessor conceptAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(ValueSet.ConceptReferenceComponent.class),
                Mockito.eq(IConceptReferenceComponentAccessor.class))).thenReturn(conceptAccessor);

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        try {
            concepts.add(Mockito.mock(IConceptReferenceComponentAccessor.class));
            fail("Expected the returned concept list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetConceptReturnsFreshListOnEachInvocation() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        ImmutableList<IConceptReferenceComponentAccessor> firstCall = accessor.getConcept();
        ImmutableList<IConceptReferenceComponentAccessor> secondCall = accessor.getConcept();

        assertThat(firstCall, is(not(sameInstance(secondCall))));
        assertThat(secondCall, is(empty()));
    }

    // ------------------------------------------------------------------
    // getFilter()
    // ------------------------------------------------------------------

    @Test
    public void testGetFilterReturnsEmptyListWhenNoFiltersExist() {
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, new ValueSet.ConceptSetComponent());

        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

        assertThat(filters, is(notNullValue()));
        assertThat(filters, is(empty()));
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetFilterWrapsEveryFilterWithItsOwnAccessor() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        ValueSet.ConceptSetFilterComponent first = newFilter("concept", "abc");
        ValueSet.ConceptSetFilterComponent second = newFilter("value", "xyz");
        component.addFilter(first);
        component.addFilter(second);

        IConceptSetFilterComponentAccessor firstAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor secondAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(first),
                Mockito.eq(IConceptSetFilterComponentAccessor.class))).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(second),
                Mockito.eq(IConceptSetFilterComponentAccessor.class))).thenReturn(secondAccessor);

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

        assertThat(filters, hasSize(2));
        assertThat(filters, contains(firstAccessor, secondAccessor));
        assertThat(filters.get(0), is(sameInstance(firstAccessor)));
        assertThat(filters.get(1), is(sameInstance(secondAccessor)));

        Mockito.verify(cache).getAccessor(Mockito.same(first),
                Mockito.eq(IConceptSetFilterComponentAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(second),
                Mockito.eq(IConceptSetFilterComponentAccessor.class));
    }

    @Test
    public void testGetFilterReflectsFiltersAddedAfterConstruction() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        assertThat(accessor.getFilter(), is(empty()));

        IConceptSetFilterComponentAccessor filterAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(ValueSet.ConceptSetFilterComponent.class),
                Mockito.eq(IConceptSetFilterComponentAccessor.class))).thenReturn(filterAccessor);

        component.addFilter(newFilter("date", "2020-01-01"));

        assertThat(accessor.getFilter(), hasSize(1));
        assertThat(accessor.getFilter(), contains(filterAccessor));
    }

    @Test
    public void testGetFilterReturnsImmutableList() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        component.addFilter(newFilter("concept", "abc"));

        IConceptSetFilterComponentAccessor filterAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(ValueSet.ConceptSetFilterComponent.class),
                Mockito.eq(IConceptSetFilterComponentAccessor.class))).thenReturn(filterAccessor);

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();
        try {
            filters.add(Mockito.mock(IConceptSetFilterComponentAccessor.class));
            fail("Expected the returned filter list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // getValueSet()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueSetReturnsEmptyListWhenNoValueSetsExist() {
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, new ValueSet.ConceptSetComponent());

        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertThat(valueSets, is(notNullValue()));
        assertThat(valueSets, is(empty()));
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetValueSetWrapsEveryCanonicalWithItsOwnAccessor() {
        ValueSet.ConceptSetComponent component = Mockito.mock(ValueSet.ConceptSetComponent.class);
        CanonicalType first = new CanonicalType("http://example.org/ValueSet/first");
        CanonicalType second = new CanonicalType("http://example.org/ValueSet/second");
        Mockito.when(component.getValueSet()).thenReturn(ImmutableList.of(first, second));

        ICanonicalTypeAccessor firstAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor secondAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(first),
                Mockito.eq(ICanonicalTypeAccessor.class))).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(second),
                Mockito.eq(ICanonicalTypeAccessor.class))).thenReturn(secondAccessor);

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertThat(valueSets, hasSize(2));
        assertThat(valueSets, contains(firstAccessor, secondAccessor));
        assertThat(valueSets.get(0), is(sameInstance(firstAccessor)));
        assertThat(valueSets.get(1), is(sameInstance(secondAccessor)));

        Mockito.verify(component).getValueSet();
        Mockito.verify(cache).getAccessor(Mockito.same(first),
                Mockito.eq(ICanonicalTypeAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(second),
                Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    public void testGetValueSetHandlesSingleCanonical() {
        ValueSet.ConceptSetComponent component = Mockito.mock(ValueSet.ConceptSetComponent.class);
        CanonicalType canonical = new CanonicalType("http://example.org/ValueSet/single");
        Mockito.when(component.getValueSet()).thenReturn(ImmutableList.of(canonical));

        ICanonicalTypeAccessor canonicalAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(canonical),
                Mockito.eq(ICanonicalTypeAccessor.class))).thenReturn(canonicalAccessor);

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertThat(valueSets, hasSize(1));
        assertThat(valueSets, contains(canonicalAccessor));
    }

    @Test
    public void testGetValueSetReturnsImmutableList() {
        ValueSet.ConceptSetComponent component = Mockito.mock(ValueSet.ConceptSetComponent.class);
        CanonicalType canonical = new CanonicalType("http://example.org/ValueSet/immutable");
        Mockito.when(component.getValueSet()).thenReturn(ImmutableList.of(canonical));

        ICanonicalTypeAccessor canonicalAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(canonical),
                Mockito.eq(ICanonicalTypeAccessor.class))).thenReturn(canonicalAccessor);

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();
        try {
            valueSets.add(Mockito.mock(ICanonicalTypeAccessor.class));
            fail("Expected the returned value set list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetValueSetReturnsFreshListOnEachInvocation() {
        ValueSet.ConceptSetComponent component = Mockito.mock(ValueSet.ConceptSetComponent.class);
        Mockito.when(component.getValueSet()).thenReturn(ImmutableList.<CanonicalType>of());
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        ImmutableList<ICanonicalTypeAccessor> firstCall = accessor.getValueSet();
        ImmutableList<ICanonicalTypeAccessor> secondCall = accessor.getValueSet();

        assertThat(firstCall, is(not(sameInstance(secondCall))));
        assertThat(firstCall, is(empty()));
    }

    // ------------------------------------------------------------------
    // combined behaviour
    // ------------------------------------------------------------------

    @Test
    public void testAllAccessorsOnFullyPopulatedComponent() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        component.setSystem("http://hl7.org/fhir/concept-properties");
        component.addConcept(newConcept("code", "Displayed code"));
        component.addFilter(newFilter("status", "active"));

        IConceptReferenceComponentAccessor conceptAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptSetFilterComponentAccessor filterAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(ValueSet.ConceptReferenceComponent.class),
                Mockito.eq(IConceptReferenceComponentAccessor.class))).thenReturn(conceptAccessor);
        Mockito.when(cache.getAccessor(Mockito.any(ValueSet.ConceptSetFilterComponent.class),
                Mockito.eq(IConceptSetFilterComponentAccessor.class))).thenReturn(filterAccessor);

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        assertThat(accessor.getSystem(), is(Optional.of("http://hl7.org/fhir/concept-properties")));
        assertThat(accessor.getConcept(), contains(conceptAccessor));
        assertThat(accessor.getFilter(), contains(filterAccessor));
        assertThat(accessor.getValueSet(), is(empty()));
    }

    @Test
    public void testTwoAccessorsWrappingTheSameComponentAreDistinctObjects() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        ConceptSetComponentAccessorR5 first =
                new ConceptSetComponentAccessorR5(cache, component);
        ConceptSetComponentAccessorR5 second =
                new ConceptSetComponentAccessorR5(cache, component);

        assertNotSame(first, second);
        assertEquals(first, first);
        assertEquals(first.hashCode(), first.hashCode());
        assertNotEquals(first, null);
        assertNotEquals(first, new Object());
    }

    @Test
    public void testAccessorToStringIsAvailable() {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cache, component);

        assertNotNull(accessor.toString());
    }
}

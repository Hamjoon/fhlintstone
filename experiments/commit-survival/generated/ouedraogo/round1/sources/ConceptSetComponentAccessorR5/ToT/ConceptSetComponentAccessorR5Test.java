/*
 * Tests for ConceptSetComponentAccessorR5.
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit tests for {@link ConceptSetComponentAccessorR5}.
 *
 * <p>All wrapped FHIR model objects are real instances; only the
 * {@link IAccessorCache} seam (for which no implementation is part of the tested API)
 * and the accessor interfaces handed back by that cache are test doubles.</p>
 */
public class ConceptSetComponentAccessorR5Test {

    private static final String SYSTEM = "http://terminology.hl7.org/CodeSystem/v3-ActCode";

    private IAccessorCache cache;

    private ConceptSetComponent component;

    private ConceptSetComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.component = new ConceptSetComponent();
        this.accessor = new ConceptSetComponentAccessorR5(this.cache, this.component);
    }

    // ------------------------------------------------------------------
    // contract / wiring
    // ------------------------------------------------------------------

    @Test
    public void accessorImplementsTheConceptSetComponentContract() {
        assertTrue(this.accessor instanceof IConceptSetComponentAccessor);
        assertTrue(this.accessor instanceof IBackboneElementAccessor);
        assertTrue(this.accessor instanceof ConceptSetComponentAccessorR5);
        assertNotNull(this.accessor);
    }

    @Test
    public void accessorsWrappingTheSameComponentAndTheSameCacheAreEqual() {
        ConceptSetComponentAccessorR5 twin = new ConceptSetComponentAccessorR5(this.cache, this.component);

        assertEquals(this.accessor, twin);
        assertEquals(this.accessor, this.accessor);
        assertEquals(this.accessor.hashCode(), twin.hashCode());
    }

    @Test
    public void accessorsWrappingADifferentComponentAreNotEqual() {
        ConceptSetComponent other = new ConceptSetComponent();
        other.setSystem("http://example.org/CodeSystem/other");
        ConceptSetComponentAccessorR5 otherAccessor =
                new ConceptSetComponentAccessorR5(Mockito.mock(IAccessorCache.class), other);

        assertNotEquals(this.accessor, otherAccessor);
    }

    // ------------------------------------------------------------------
    // getConcept()
    // ------------------------------------------------------------------

    @Test
    public void getConceptIsEmptyWhenTheComponentHasNoConcepts() {
        assertThat(this.accessor.getConcept(), is(empty()));
        assertTrue(this.accessor.getConcept().isEmpty());
    }

    @Test
    public void getConceptWrapsEveryConceptInItsOwnAccessorInDocumentOrder() {
        this.component.addConcept();
        this.component.addConcept();
        IConceptReferenceComponentAccessor first = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor second = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(first, second);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = this.accessor.getConcept();

        assertThat(concepts, hasSize(2));
        assertSame(first, concepts.get(0));
        assertSame(second, concepts.get(1));
        assertTrue(concepts instanceof ImmutableList);
    }

    @Test
    public void getConceptResolvesTheAccessorForTheWrappedConceptModelObjects() {
        this.component.addConcept();
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(Mockito.mock(IConceptReferenceComponentAccessor.class));
        ArgumentCaptor<Object> modelObjects = ArgumentCaptor.forClass(Object.class);

        this.accessor.getConcept();

        Mockito.verify(this.cache).getAccessor(modelObjects.capture(),
                Mockito.eq(IConceptReferenceComponentAccessor.class));
        assertEquals(1, modelObjects.getAllValues().size());
        assertSame(this.component.getConcept().get(0), modelObjects.getAllValues().get(0));
    }

    @Test
    public void getConceptResolvesAccessorsAgainOnEveryInvocation() {
        this.component.addConcept();
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(Mockito.mock(IConceptReferenceComponentAccessor.class));

        ImmutableList<IConceptReferenceComponentAccessor> firstCall = this.accessor.getConcept();
        ImmutableList<IConceptReferenceComponentAccessor> secondCall = this.accessor.getConcept();

        assertEquals(firstCall, secondCall);
        Mockito.verify(this.cache, Mockito.times(2)).getAccessor(Mockito.any(),
                Mockito.eq(IConceptReferenceComponentAccessor.class));
    }

    @Test
    public void getConceptReturnsAnImmutableList() {
        this.component.addConcept();
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(Mockito.mock(IConceptReferenceComponentAccessor.class));

        try {
            this.accessor.getConcept().add(Mockito.mock(IConceptReferenceComponentAccessor.class));
            fail("The returned list must be immutable");
        } catch (UnsupportedOperationException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void getConceptFailsWhenTheCacheCannotProvideAnAccessor() {
        this.component.addConcept();
        // the cache is not stubbed, therefore it returns null for the concept

        try {
            this.accessor.getConcept();
            fail("Collecting null accessors into an ImmutableList must fail");
        } catch (NullPointerException expected) {
            // Guava's ImmutableList.toImmutableList() rejects null elements
            assertNotNull(expected);
        }
    }

    @Test
    public void getConceptPropagatesCacheFailures() {
        this.component.addConcept();
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenThrow(new IllegalStateException("cache exploded"));

        try {
            this.accessor.getConcept();
            fail("The cache failure must be propagated to the caller");
        } catch (IllegalStateException expected) {
            assertEquals("cache exploded", expected.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // getFilter()
    // ------------------------------------------------------------------

    @Test
    public void getFilterIsEmptyWhenTheComponentHasNoFilters() {
        assertThat(this.accessor.getFilter(), is(empty()));
        assertTrue(this.accessor.getFilter().isEmpty());
    }

    @Test
    public void getFilterWrapsEveryFilterInItsOwnAccessorInDocumentOrder() {
        this.component.addFilter();
        this.component.addFilter();
        IConceptSetFilterComponentAccessor first = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor second = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetFilterComponentAccessor.class)))
                .thenReturn(first, second);

        ImmutableList<IConceptSetFilterComponentAccessor> filters = this.accessor.getFilter();

        assertThat(filters, hasSize(2));
        assertSame(first, filters.get(0));
        assertSame(second, filters.get(1));
    }

    @Test
    public void getFilterIgnoresAllUnrelatedChildElements() {
        this.component.addConcept();
        this.component.addFilter();
        this.component.addValueSet();
        IConceptSetFilterComponentAccessor filterAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetFilterComponentAccessor.class)))
                .thenReturn(filterAccessor);
        ArgumentCaptor<Object> modelObjects = ArgumentCaptor.forClass(Object.class);

        ImmutableList<IConceptSetFilterComponentAccessor> filters = this.accessor.getFilter();

        assertThat(filters, hasSize(1));
        Mockito.verify(this.cache).getAccessor(modelObjects.capture(),
                Mockito.eq(IConceptSetFilterComponentAccessor.class));
        assertSame(this.component.getFilter().get(0), modelObjects.getAllValues().get(0));
    }

    @Test
    public void getFilterReturnsAnImmutableList() {
        this.component.addFilter();
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetFilterComponentAccessor.class)))
                .thenReturn(Mockito.mock(IConceptSetFilterComponentAccessor.class));

        try {
            this.accessor.getFilter().add(Mockito.mock(IConceptSetFilterComponentAccessor.class));
            fail("The returned list must be immutable");
        } catch (UnsupportedOperationException expected) {
            assertNotNull(expected);
        }
    }

    // ------------------------------------------------------------------
    // getValueSet()
    // ------------------------------------------------------------------

    @Test
    public void getValueSetIsEmptyWhenTheComponentHasNoValueSets() {
        assertThat(this.accessor.getValueSet(), is(empty()));
        assertTrue(this.accessor.getValueSet().isEmpty());
    }

    @Test
    public void getValueSetWrapsEveryCanonicalInItsOwnAccessorInDocumentOrder() {
        this.component.addValueSet();
        this.component.addValueSet();
        ICanonicalTypeAccessor first = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor second = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(first, second);

        ImmutableList<ICanonicalTypeAccessor> valueSets = this.accessor.getValueSet();

        assertThat(valueSets, hasSize(2));
        assertSame(first, valueSets.get(0));
        assertSame(second, valueSets.get(1));
    }

    @Test
    public void getValueSetResolvesTheAccessorForTheWrappedCanonicalModelObjects() {
        this.component.addConcept();
        this.component.addValueSet();
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(Mockito.mock(ICanonicalTypeAccessor.class));
        ArgumentCaptor<Object> modelObjects = ArgumentCaptor.forClass(Object.class);

        ImmutableList<ICanonicalTypeAccessor> valueSets = this.accessor.getValueSet();

        assertThat(valueSets, hasSize(1));
        Mockito.verify(this.cache).getAccessor(modelObjects.capture(),
                Mockito.eq(ICanonicalTypeAccessor.class));
        assertSame(this.component.getValueSet().get(0), modelObjects.getAllValues().get(0));
    }

    @Test
    public void getValueSetFailsWhenTheCacheCannotProvideAnAccessor() {
        this.component.addValueSet();

        try {
            this.accessor.getValueSet();
            fail("Collecting null accessors into an ImmutableList must fail");
        } catch (NullPointerException expected) {
            assertNotNull(expected);
        }
    }

    // ------------------------------------------------------------------
    // getSystem()
    // ------------------------------------------------------------------

    @Test
    public void getSystemIsEmptyOptionalWhenNoSystemIsDefined() {
        Optional<String> system = this.accessor.getSystem();

        assertNotNull("getSystem() must never return null", system);
        assertFalse(system.isPresent());
        assertEquals(Optional.empty(), system);
    }

    @Test
    public void getSystemReturnsTheWrappedSystem() {
        this.component.setSystem(SYSTEM);

        Optional<String> system = this.accessor.getSystem();

        assertTrue(system.isPresent());
        assertEquals(SYSTEM, system.get());
        assertThat(system, is(Optional.of(SYSTEM)));
    }

    @Test
    public void getSystemFollowsLaterChangesOfTheWrappedComponent() {
        this.component.setSystem(SYSTEM);
        assertThat(this.accessor.getSystem(), is(Optional.of(SYSTEM)));

        this.component.setSystem(null);

        assertFalse(this.accessor.getSystem().isPresent());
        assertEquals(Optional.empty(), this.accessor.getSystem());
    }

    @Test
    public void getSystemIsStableAcrossRepeatedCalls() {
        this.component.setSystem(SYSTEM);

        assertEquals(Optional.of(SYSTEM), this.accessor.getSystem());
        assertEquals(Optional.of(SYSTEM), this.accessor.getSystem());
        assertEquals(this.accessor.getSystem(), this.accessor.getSystem());
    }
}

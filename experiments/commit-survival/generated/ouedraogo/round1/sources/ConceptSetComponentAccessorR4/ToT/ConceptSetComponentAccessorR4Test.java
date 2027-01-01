/*
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ConceptSetComponentAccessorR4}.
 * <p>
 * The wrapped FHIR model ({@link ValueSet.ConceptSetComponent} and its children) is always
 * built as a real object, so the HAPI semantics used by the accessor
 * ({@code hasSystem()}, lazily initialised element lists, ...) are really exercised.
 * Only the collaborator {@link IAccessorCache} - for which no implementation is available in
 * the public API - is replaced by a stand-in, and the accessors it hands out are stand-ins as
 * well, because the concrete accessor implementations are not part of the API under test.
 */
public class ConceptSetComponentAccessorR4Test {

  private static final String SYSTEM = "http://terminology.hl7.org/CodeSystem/v3-ActCode";

  private IAccessorCache cache;
  private ValueSet.ConceptSetComponent component;
  private ConceptSetComponentAccessorR4 accessor;

  @Before
  public void setUp() {
    this.cache = Mockito.mock(IAccessorCache.class);
    this.component = new ValueSet.ConceptSetComponent();
    this.accessor = new ConceptSetComponentAccessorR4(this.cache, this.component);
  }

  // ------------------------------------------------------------------ constructor

  @Test
  public void testConstructorWrapsComponentAndFillsTheAccessorContract() {
    IAccessorCache localCache = Mockito.mock(IAccessorCache.class);
    ValueSet.ConceptSetComponent localComponent = new ValueSet.ConceptSetComponent();

    ConceptSetComponentAccessorR4 localAccessor =
            new ConceptSetComponentAccessorR4(localCache, localComponent);

    assertNotNull(localAccessor);
    assertTrue(localAccessor instanceof IConceptSetComponentAccessor);
    assertTrue(localAccessor instanceof IBackboneElementAccessor);
    assertTrue(localAccessor instanceof IElementAccessor);
  }

  // ------------------------------------------------------------------ getSystem

  @Test
  public void testGetSystemReturnsOptionalOfSystemWhenPresent() {
    this.component.setSystem(SYSTEM);

    assertTrue(this.component.hasSystem());
    assertEquals(Optional.of(SYSTEM), this.accessor.getSystem());
  }

  @Test
  public void testGetSystemReturnsEmptyOptionalWhenSystemIsAbsent() {
    assertFalse(this.component.hasSystem());

    assertEquals(Optional.empty(), this.accessor.getSystem());
  }

  /** Edge case: HAPI treats a blank primitive as "not present". */
  @Test
  public void testGetSystemReturnsEmptyOptionalWhenSystemIsBlank() {
    this.component.setSystem("");

    assertFalse(this.component.hasSystem());
    assertEquals(Optional.empty(), this.accessor.getSystem());
  }

  /** The accessor is a view on the wrapped element, not a snapshot. */
  @Test
  public void testGetSystemIsALiveViewOnTheWrappedComponent() {
    assertEquals(Optional.empty(), this.accessor.getSystem());

    this.component.setSystem(SYSTEM);
    assertEquals(Optional.of(SYSTEM), this.accessor.getSystem());

    this.component.setSystem(null);
    assertFalse(this.component.hasSystem());
    assertEquals(Optional.empty(), this.accessor.getSystem());
  }

  // ------------------------------------------------------------------ getConcept

  @Test
  public void testGetConceptReturnsEmptyListWhenNoConceptsArePresent() {
    List<IConceptReferenceComponentAccessor> concepts = this.accessor.getConcept();

    assertThat(concepts, Matchers.empty());
    Mockito.verify(this.cache, Mockito.never())
            .getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class));
  }

  @Test
  public void testGetConceptWrapsEveryConceptInDocumentOrder() {
    CodeableConcept.Concept male = this.component.addConcept();
    male.setSystem(SYSTEM);
    male.setCode("male");
    male.setDisplay("Male");
    CodeableConcept.Concept female = this.component.addConcept();
    female.setSystem(SYSTEM);
    female.setCode("female");
    female.setDisplay("Female");

    IConceptReferenceComponentAccessor maleAccessor =
            Mockito.mock(IConceptReferenceComponentAccessor.class);
    IConceptReferenceComponentAccessor femaleAccessor =
            Mockito.mock(IConceptReferenceComponentAccessor.class);
    Mockito.when(this.cache.getAccessor(male, IConceptReferenceComponentAccessor.class))
            .thenReturn(maleAccessor);
    Mockito.when(this.cache.getAccessor(female, IConceptReferenceComponentAccessor.class))
            .thenReturn(femaleAccessor);

    List<IConceptReferenceComponentAccessor> concepts = this.accessor.getConcept();

    assertThat(concepts, Matchers.contains(maleAccessor, femaleAccessor));
    assertThat(concepts, Matchers.hasSize(2));
    Mockito.verify(this.cache).getAccessor(male, IConceptReferenceComponentAccessor.class);
    Mockito.verify(this.cache).getAccessor(female, IConceptReferenceComponentAccessor.class);
  }

  @Test
  public void testGetConceptReturnsAnImmutableList() {
    this.component.addConcept();
    Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class)))
            .thenReturn(Mockito.mock(IConceptReferenceComponentAccessor.class));

    List<IConceptReferenceComponentAccessor> concepts = this.accessor.getConcept();

    try {
      concepts.add(Mockito.mock(IConceptReferenceComponentAccessor.class));
      fail("Expected the returned list to be immutable");
    } catch (UnsupportedOperationException expected) {
      // the list is an ImmutableList
    }
  }

  /** Error scenario: a cache that cannot resolve an element must not silently drop it. */
  @Test
  public void testGetConceptFailsWhenTheCacheReturnsNoAccessor() {
    this.component.addConcept();
    Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class)))
            .thenReturn(null);

    try {
      this.accessor.getConcept();
      fail("Expected a NullPointerException because the cache returned no accessor");
    } catch (NullPointerException expected) {
      // ImmutableList.toImmutableList() rejects null elements
    }
  }

  @Test
  public void testGetConceptPropagatesFailuresOfTheCache() {
    this.component.addConcept();
    Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class)))
            .thenThrow(new IllegalStateException("no accessor for concept"));

    try {
      this.accessor.getConcept();
      fail("Expected the failure of the cache to be propagated");
    } catch (IllegalStateException expected) {
      assertThat(expected.getMessage(), Matchers.is("no accessor for concept"));
    }
  }

  /** The accessor delegates on every call, it does not cache results itself. */
  @Test
  public void testGetConceptIsNotMemoized() {
    this.component.addConcept();
    IConceptReferenceComponentAccessor conceptAccessor =
            Mockito.mock(IConceptReferenceComponentAccessor.class);
    Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class)))
            .thenReturn(conceptAccessor);

    assertThat(this.accessor.getConcept(), Matchers.contains(conceptAccessor));
    assertThat(this.accessor.getConcept(), Matchers.contains(conceptAccessor));

    Mockito.verify(this.cache, Mockito.times(2))
            .getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class));
  }

  // ------------------------------------------------------------------ getFilter

  @Test
  public void testGetFilterReturnsEmptyListWhenNoFiltersArePresent() {
    List<IConceptSetFilterComponentAccessor> filters = this.accessor.getFilter();

    assertThat(filters, Matchers.empty());
    Mockito.verify(this.cache, Mockito.never())
            .getAccessor(Mockito.any(), Mockito.eq(IConceptSetFilterComponentAccessor.class));
  }

  @Test
  public void testGetFilterWrapsEveryFilterInDocumentOrder() {
    ValueSet.ConceptSetComponent.FilterComponent first = this.component.addFilter();
    first.setValue("male");
    ValueSet.ConceptSetComponent.FilterComponent second = this.component.addFilter();
    second.setValue("female");

    IConceptSetFilterComponentAccessor firstAccessor =
            Mockito.mock(IConceptSetFilterComponentAccessor.class);
    IConceptSetFilterComponentAccessor secondAccessor =
            Mockito.mock(IConceptSetFilterComponentAccessor.class);
    Mockito.when(this.cache.getAccessor(first, IConceptSetFilterComponentAccessor.class))
            .thenReturn(firstAccessor);
    Mockito.when(this.cache.getAccessor(second, IConceptSetFilterComponentAccessor.class))
            .thenReturn(secondAccessor);

    List<IConceptSetFilterComponentAccessor> filters = this.accessor.getFilter();

    assertThat(filters, Matchers.contains(firstAccessor, secondAccessor));
    Mockito.verify(this.cache).getAccessor(first, IConceptSetFilterComponentAccessor.class);
    Mockito.verify(this.cache).getAccessor(second, IConceptSetFilterComponentAccessor.class);
  }

  @Test
  public void testGetFilterReturnsAnImmutableList() {
    this.component.addFilter();
    Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetFilterComponentAccessor.class)))
            .thenReturn(Mockito.mock(IConceptSetFilterComponentAccessor.class));

    List<IConceptSetFilterComponentAccessor> filters = this.accessor.getFilter();

    try {
      filters.add(Mockito.mock(IConceptSetFilterComponentAccessor.class));
      fail("Expected the returned list to be immutable");
    } catch (UnsupportedOperationException expected) {
      // the list is an ImmutableList
    }
  }

  @Test
  public void testGetFilterFailsWhenTheCacheReturnsNoAccessor() {
    this.component.addFilter();
    Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetFilterComponentAccessor.class)))
            .thenReturn(null);

    try {
      this.accessor.getFilter();
      fail("Expected a NullPointerException because the cache returned no accessor");
    } catch (NullPointerException expected) {
      // ImmutableList.toImmutableList() rejects null elements
    }
  }

  // ------------------------------------------------------------------ getValueSet

  @Test
  public void testGetValueSetReturnsEmptyListWhenNoValueSetsArePresent() {
    List<ICanonicalTypeAccessor> valueSets = this.accessor.getValueSet();

    assertThat(valueSets, Matchers.empty());
    Mockito.verify(this.cache, Mockito.never())
            .getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
  }

  @Test
  public void testGetValueSetWrapsEveryCanonicalInDocumentOrder() {
    CanonicalType first = this.component.addValueSet("http://example.org/ValueSet/first");
    CanonicalType second = this.component.addValueSet("http://example.org/ValueSet/second");

    ICanonicalTypeAccessor firstAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
    ICanonicalTypeAccessor secondAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
    Mockito.when(this.cache.getAccessor(first, ICanonicalTypeAccessor.class)).thenReturn(firstAccessor);
    Mockito.when(this.cache.getAccessor(second, ICanonicalTypeAccessor.class)).thenReturn(secondAccessor);

    List<ICanonicalTypeAccessor> valueSets = this.accessor.getValueSet();

    assertThat(valueSets, Matchers.contains(firstAccessor, secondAccessor));
    Mockito.verify(this.cache).getAccessor(first, ICanonicalTypeAccessor.class);
    Mockito.verify(this.cache).getAccessor(second, ICanonicalTypeAccessor.class);
  }

  /** Edge case: an empty <valueSet/> element is still an element and must be wrapped. */
  @Test
  public void testGetValueSetWrapsEvenEmptyCanonicalElements() {
    this.component.addValueSet();

    ICanonicalTypeAccessor valueSetAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
    Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
            .thenReturn(valueSetAccessor);

    assertThat(this.accessor.getValueSet(), Matchers.contains(valueSetAccessor));
  }

  @Test
  public void testGetValueSetReturnsAnImmutableList() {
    this.component.addValueSet("http://example.org/ValueSet/first");
    Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
            .thenReturn(Mockito.mock(ICanonicalTypeAccessor.class));

    List<ICanonicalTypeAccessor> valueSets = this.accessor.getValueSet();

    try {
      valueSets.add(Mockito.mock(ICanonicalTypeAccessor.class));
      fail("Expected the returned list to be immutable");
    } catch (UnsupportedOperationException expected) {
      // the list is an ImmutableList
    }
  }

  // ------------------------------------------------------------------ integration

  @Test
  public void testAllAccessorsCooperateOnAFullyPopulatedComponent() {
    this.component.setSystem(SYSTEM);

    CodeableConcept.Concept concept = this.component.addConcept();
    concept.setSystem(SYSTEM);
    concept.setCode("male");
    concept.setDisplay("Male");

    ValueSet.ConceptSetComponent.FilterComponent filter = this.component.addFilter();
    filter.setValue("male");

    CanonicalType canonical = this.component.addValueSet("http://example.org/ValueSet/gender");

    IConceptReferenceComponentAccessor conceptAccessor =
            Mockito.mock(IConceptReferenceComponentAccessor.class);
    IConceptSetFilterComponentAccessor filterAccessor =
            Mockito.mock(IConceptSetFilterComponentAccessor.class);
    ICanonicalTypeAccessor valueSetAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
    Mockito.when(this.cache.getAccessor(concept, IConceptReferenceComponentAccessor.class))
            .thenReturn(conceptAccessor);
    Mockito.when(this.cache.getAccessor(filter, IConceptSetFilterComponentAccessor.class))
            .thenReturn(filterAccessor);
    Mockito.when(this.cache.getAccessor(canonical, ICanonicalTypeAccessor.class))
            .thenReturn(valueSetAccessor);

    assertEquals(Optional.of(SYSTEM), this.accessor.getSystem());
    assertThat(this.accessor.getConcept(), Matchers.contains(conceptAccessor));
    assertThat(this.accessor.getFilter(), Matchers.contains(filterAccessor));
    assertThat(this.accessor.getValueSet(), Matchers.contains(valueSetAccessor));
  }

  @Test
  public void testAccessorsReflectLaterChangesOfTheWrappedComponent() {
    assertThat(this.accessor.getConcept(), Matchers.empty());
    assertThat(this.accessor.getFilter(), Matchers.empty());
    assertThat(this.accessor.getValueSet(), Matchers.empty());

    this.component.addConcept();
    this.component.addFilter();
    this.component.addValueSet("http://example.org/ValueSet/gender");

    IConceptReferenceComponentAccessor conceptAccessor =
            Mockito.mock(IConceptReferenceComponentAccessor.class);
    IConceptSetFilterComponentAccessor filterAccessor =
            Mockito.mock(IConceptSetFilterComponentAccessor.class);
    ICanonicalTypeAccessor valueSetAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
    Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class)))
            .thenReturn(conceptAccessor);
    Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetFilterComponentAccessor.class)))
            .thenReturn(filterAccessor);
    Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
            .thenReturn(valueSetAccessor);

    assertThat(this.accessor.getConcept(), Matchers.contains(conceptAccessor));
    assertThat(this.accessor.getFilter(), Matchers.contains(filterAccessor));
    assertThat(this.accessor.getValueSet(), Matchers.contains(valueSetAccessor));
  }
}

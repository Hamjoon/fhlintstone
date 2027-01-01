package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.ConceptSetComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ConceptSetComponentAccessorR4B}.
 *
 * <p>The only collaborator is {@link IAccessorCache}. The library exposes no concrete
 * implementation of it, therefore a Mockito stand-in is used for the cache alone - the class
 * under test is always the real {@code ConceptSetComponentAccessorR4B} wrapping a real
 * {@link ConceptSetComponent}.
 */
public class ConceptSetComponentAccessorR4BTest {

  private static final String SYSTEM = "http://terminology.hl7.org/CodeSystem/v3-ActCode";

  private IAccessorCache cache;
  private ConceptSetComponent component;
  private ConceptSetComponentAccessorR4B accessor;

  @Before
  public void setUp() {
    cache = Mockito.mock(IAccessorCache.class);
    component = new ConceptSetComponent();
    accessor = new ConceptSetComponentAccessorR4B(cache, component);
  }

  // ------------------------------------------------------------------ helpers

  /**
   * Makes the cache answer every accessor request with a fresh stand-in of the requested
   * accessor type, so that the mapping logic of the wrapper can be observed.
   */
  private void cacheReturnsFreshMocks() {
    Mockito.when(cache.getAccessor(Mockito.any(), Mockito.any()))
        .thenAnswer(
            invocation -> {
              Class<? extends IAccessor> requestedType = invocation.getArgument(1);
              return Mockito.mock(requestedType);
            });
  }

  private ConceptSetComponent.ConceptReferenceComponent addConcept() {
    ConceptSetComponent.ConceptReferenceComponent concept =
        new ConceptSetComponent.ConceptReferenceComponent();
    component.getConcept().add(concept);
    return concept;
  }

  private ConceptSetComponent.FilterComponent addFilter() {
    ConceptSetComponent.FilterComponent filter = new ConceptSetComponent.FilterComponent();
    component.getFilter().add(filter);
    return filter;
  }

  private CanonicalType addValueSet() {
    CanonicalType canonical = new CanonicalType();
    component.getValueSet().add(canonical);
    return canonical;
  }

  // ------------------------------------------------------------- construction

  @Test
  public void constructorWrapsTheGivenComponent() {
    ConceptSetComponentAccessorR4B target = new ConceptSetComponentAccessorR4B(cache, component);

    assertTrue(target instanceof ConceptSetComponentAccessorR4B);
    assertTrue(target instanceof BackboneElementAccessorR4B);
    assertTrue(target instanceof IConceptSetComponentAccessor);
    assertTrue(target instanceof IElementAccessor);
  }

  @Test
  public void toStringIsInheritedFromTheBaseAccessorAndIsStable() {
    String first = accessor.toString();

    assertThat(first, Matchers.notNullValue());
    assertThat(accessor.toString(), Matchers.is(first));
  }

  // -------------------------------------------------------------- getConcept()

  @Test
  public void getConceptIsEmptyWhenTheComponentHasNoConcepts() {
    ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

    assertThat(concepts, Matchers.empty());
    Mockito.verifyNoMoreInteractions(cache);
  }

  @Test
  public void getConceptMapsEveryConceptToAnAccessorInOriginalOrder() {
    cacheReturnsFreshMocks();
    ConceptSetComponent.ConceptReferenceComponent first = addConcept();
    ConceptSetComponent.ConceptReferenceComponent second = addConcept();

    ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

    assertThat(concepts, Matchers.hasSize(2));
    assertThat(concepts.get(0), Matchers.notNullValue());
    assertThat(concepts.get(1), Matchers.notNullValue());
    assertNotSame(concepts.get(0), concepts.get(1));
    Mockito.verify(cache).getAccessor(first, IConceptReferenceComponentAccessor.class);
    Mockito.verify(cache).getAccessor(second, IConceptReferenceComponentAccessor.class);
  }

  @Test
  public void getConceptIsRecomputedOnEveryCall() {
    cacheReturnsFreshMocks();
    addConcept();

    ImmutableList<IConceptReferenceComponentAccessor> firstCall = accessor.getConcept();
    ImmutableList<IConceptReferenceComponentAccessor> secondCall = accessor.getConcept();

    assertThat(firstCall, Matchers.hasSize(1));
    assertThat(secondCall, Matchers.hasSize(1));
    Mockito.verify(cache, Mockito.times(2))
        .getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class));
  }

  @Test(expected = UnsupportedOperationException.class)
  public void getConceptReturnsAnImmutableList() {
    cacheReturnsFreshMocks();
    addConcept();

    ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
    concepts.add(null);
  }

  @Test(expected = NullPointerException.class)
  public void getConceptFailsWhenTheCacheCannotProvideAnAccessor() {
    IAccessorCache brokenCache = Mockito.mock(IAccessorCache.class);
    Mockito.when(brokenCache.getAccessor(Mockito.any(), Mockito.any())).thenReturn(null);
    ConceptSetComponent brokenComponent = new ConceptSetComponent();
    brokenComponent.getConcept().add(new ConceptSetComponent.ConceptReferenceComponent());

    new ConceptSetComponentAccessorR4B(brokenCache, brokenComponent).getConcept();
  }

  // --------------------------------------------------------------- getFilter()

  @Test
  public void getFilterIsEmptyWhenTheComponentHasNoFilters() {
    ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

    assertThat(filters, Matchers.empty());
    Mockito.verifyNoMoreInteractions(cache);
  }

  @Test
  public void getFilterMapsEveryFilterToAnAccessorInOriginalOrder() {
    cacheReturnsFreshMocks();
    ConceptSetComponent.FilterComponent first = addFilter();
    ConceptSetComponent.FilterComponent second = addFilter();

    ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

    assertThat(filters, Matchers.hasSize(2));
    assertThat(filters.get(0), Matchers.notNullValue());
    assertNotSame(filters.get(0), filters.get(1));
    Mockito.verify(cache).getAccessor(first, IConceptSetFilterComponentAccessor.class);
    Mockito.verify(cache).getAccessor(second, IConceptSetFilterComponentAccessor.class);
  }

  @Test(expected = UnsupportedOperationException.class)
  public void getFilterReturnsAnImmutableList() {
    cacheReturnsFreshMocks();
    addFilter();

    ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();
    filters.add(null);
  }

  @Test(expected = NullPointerException.class)
  public void getFilterFailsWhenTheCacheCannotProvideAnAccessor() {
    IAccessorCache brokenCache = Mockito.mock(IAccessorCache.class);
    Mockito.when(brokenCache.getAccessor(Mockito.any(), Mockito.any())).thenReturn(null);
    ConceptSetComponent brokenComponent = new ConceptSetComponent();
    brokenComponent.getFilter().add(new ConceptSetComponent.FilterComponent());

    new ConceptSetComponentAccessorR4B(brokenCache, brokenComponent).getFilter();
  }

  // -------------------------------------------------------------- getValueSet()

  @Test
  public void getValueSetIsEmptyWhenTheComponentHasNoCanonicals() {
    ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

    assertThat(valueSets, Matchers.empty());
    Mockito.verifyNoMoreInteractions(cache);
  }

  @Test
  public void getValueSetMapsEveryCanonicalToAnAccessorInOriginalOrder() {
    cacheReturnsFreshMocks();
    CanonicalType first = addValueSet();
    CanonicalType second = addValueSet();

    ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

    assertThat(valueSets, Matchers.hasSize(2));
    assertThat(valueSets.get(0), Matchers.notNullValue());
    assertNotSame(valueSets.get(0), valueSets.get(1));
    Mockito.verify(cache).getAccessor(first, ICanonicalTypeAccessor.class);
    Mockito.verify(cache).getAccessor(second, ICanonicalTypeAccessor.class);
  }

  @Test(expected = UnsupportedOperationException.class)
  public void getValueSetReturnsAnImmutableList() {
    cacheReturnsFreshMocks();
    addValueSet();

    ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();
    valueSets.add(null);
  }

  @Test(expected = NullPointerException.class)
  public void getValueSetFailsWhenTheCacheCannotProvideAnAccessor() {
    IAccessorCache brokenCache = Mockito.mock(IAccessorCache.class);
    Mockito.when(brokenCache.getAccessor(Mockito.any(), Mockito.any())).thenReturn(null);
    ConceptSetComponent brokenComponent = new ConceptSetComponent();
    brokenComponent.getValueSet().add(new CanonicalType());

    new ConceptSetComponentAccessorR4B(brokenCache, brokenComponent).getValueSet();
  }

  // --------------------------------------------------------------- getSystem()

  @Test
  public void getSystemIsEmptyWhenNoSystemIsDefined() {
    assertEquals(Optional.empty(), accessor.getSystem());
    Mockito.verifyNoMoreInteractions(cache);
  }

  @Test
  public void getSystemReturnsTheDefinedSystem() {
    component.setSystem(SYSTEM);

    assertEquals(Optional.of(SYSTEM), accessor.getSystem());
  }

  @Test
  public void getSystemIsEmptyAfterTheSystemWasRemovedAgain() {
    component.setSystem(SYSTEM);
    component.setSystem(null);

    assertEquals(Optional.empty(), accessor.getSystem());
  }

  @Test
  public void getSystemReturnsAnEmptyStringIfTheSystemIsEmpty() {
    component.setSystem("");

    assertEquals(Optional.of(""), accessor.getSystem());
  }

  // ------------------------------------------------------------- integration

  @Test
  public void allAccessorsWorkTogetherOnAFullyPopulatedComponent() {
    cacheReturnsFreshMocks();
    component.setSystem(SYSTEM);
    addConcept();
    addFilter();
    addValueSet();

    assertEquals(Optional.of(SYSTEM), accessor.getSystem());
    assertThat(accessor.getConcept(), Matchers.hasSize(1));
    assertThat(accessor.getFilter(), Matchers.hasSize(1));
    assertThat(accessor.getValueSet(), Matchers.hasSize(1));
  }
}

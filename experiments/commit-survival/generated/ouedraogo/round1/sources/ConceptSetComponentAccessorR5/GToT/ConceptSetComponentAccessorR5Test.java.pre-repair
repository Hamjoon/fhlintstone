/*
 * Unit tests for de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5
 *
 * Strategy agreed by the review panel:
 *  - the class under test is always a REAL object, created via its public constructor;
 *  - all HAPI R5 model objects are REAL objects (no-arg constructors + real setters/adders);
 *  - only the collaborator IAccessorCache is a Mockito mock, because the supplied API
 *    provides no implementation of that interface and implementing/subclassing library
 *    interfaces is not permitted.
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Covers the constructor, {@code getConcept()}, {@code getFilter()}, {@code getValueSet()}
 * and {@code getSystem()} of {@link ConceptSetComponentAccessorR5}, including typical use,
 * edge cases and error scenarios.
 */
public class ConceptSetComponentAccessorR5Test {

    private static final String SYSTEM_URI = "http://terminology.hl7.org/CodeSystem/v3-ActCode";
    private static final String FRAGMENTED_SYSTEM_URI =
            "http://example.org/fhir/CodeSystem/local?profile=full#fragment";
    private static final String VALUE_SET_ALPHA = "http://example.org/fhir/ValueSet/alpha";
    private static final String VALUE_SET_BETA = "http://example.org/fhir/ValueSet/beta";

    private IAccessorCache cache;
    private ConceptSetComponent component;
    private ConceptSetComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        component = new ConceptSetComponent();
        accessor = new ConceptSetComponentAccessorR5(cache, component);
    }

    /* ------------------------------------------------------------------ */
    /* helpers                                                            */
    /* ------------------------------------------------------------------ */

    private static ConceptSetComponent.ConceptReferenceComponent concept(String code) {
        ConceptSetComponent.ConceptReferenceComponent created =
                new ConceptSetComponent.ConceptReferenceComponent();
        created.setCode(code);
        return created;
    }

    private static ConceptSetComponent.ConceptSetFilterComponent filter(String property, String value) {
        ConceptSetComponent.ConceptSetFilterComponent created =
                new ConceptSetComponent.ConceptSetFilterComponent();
        created.setProperty(property);
        created.setValue(value);
        return created;
    }

    private static <T extends IAccessor> T stubbed(Class<T> accessorType) {
        return Mockito.mock(accessorType);
    }

    /** Lets the cache hand out a fresh mock of {@code accessorType} for every model object. */
    private <T extends IAccessor> void cacheHandsOutFreshMocksFor(Class<T> accessorType) {
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(accessorType)))
                .thenAnswer(invocation -> stubbed(accessorType));
    }

    /* ------------------------------------------------------------------ */
    /* constructor / type wiring                                          */
    /* ------------------------------------------------------------------ */

    @Test
    public void constructorWrapsComponentAndImplementsDeclaredContracts() {
        assertNotNull(accessor);
        assertTrue(accessor instanceof IConceptSetComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR5);
    }

    @Test
    public void toStringIsAvailableWithoutThrowing() {
        assertNotNull(accessor.toString());
    }

    /* ------------------------------------------------------------------ */
    /* empty component (baseline for all four getters)                    */
    /* ------------------------------------------------------------------ */

    @Test
    public void emptyComponentYieldsEmptyResultsAndNoCacheLookups() {
        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();
        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertNotNull(concepts);
        assertNotNull(filters);
        assertNotNull(valueSets);
        assertTrue(concepts.isEmpty());
        assertTrue(filters.isEmpty());
        assertTrue(valueSets.isEmpty());
        assertEquals(Optional.empty(), accessor.getSystem());

        Mockito.verify(cache, Mockito.never()).getAccessor(
                Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class));
        Mockito.verify(cache, Mockito.never()).getAccessor(
                Mockito.any(), Mockito.eq(IConceptSetFilterComponentAccessor.class));
        Mockito.verify(cache, Mockito.never()).getAccessor(
                Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    /* ------------------------------------------------------------------ */
    /* getConcept()                                                       */
    /* ------------------------------------------------------------------ */

    @Test
    public void getConceptWrapsEveryConceptInInsertionOrder() {
        ConceptSetComponent.ConceptReferenceComponent first = concept("code-1");
        ConceptSetComponent.ConceptReferenceComponent second = concept("code-2");
        component.addConcept(first);
        component.addConcept(second);

        IConceptReferenceComponentAccessor firstAccessor = stubbed(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor secondAccessor = stubbed(IConceptReferenceComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(first), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(second), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(secondAccessor);

        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        assertEquals(2, result.size());
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));
        Mockito.verify(cache).getAccessor(Mockito.same(first), Mockito.eq(IConceptReferenceComponentAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(second), Mockito.eq(IConceptReferenceComponentAccessor.class));
    }

    @Test
    public void getConceptKeepsDuplicateEntriesAsSeparateAccessors() {
        component.addConcept(concept("duplicate"));
        component.addConcept(concept("duplicate"));
        cacheHandsOutFreshMocksFor(IConceptReferenceComponentAccessor.class);

        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        assertEquals(2, result.size());
        assertThat(result, Matchers.everyItem(Matchers.notNullValue()));
        assertNotSame(result.get(0), result.get(1));
        Mockito.verify(cache, Mockito.times(2)).getAccessor(
                Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class));
    }

    @Test
    public void getConceptOnlyRequestsConceptReferenceAccessors() {
        component.addConcept(concept("code-1"));
        cacheHandsOutFreshMocksFor(IConceptReferenceComponentAccessor.class);

        assertEquals(1, accessor.getConcept().size());

        Mockito.verify(cache, Mockito.never()).getAccessor(
                Mockito.any(), Mockito.eq(IConceptSetFilterComponentAccessor.class));
        Mockito.verify(cache, Mockito.never()).getAccessor(
                Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void getConceptReturnsImmutableList() {
        component.addConcept(concept("code-1"));
        cacheHandsOutFreshMocksFor(IConceptReferenceComponentAccessor.class);

        accessor.getConcept().add(stubbed(IConceptReferenceComponentAccessor.class));
    }

    @Test(expected = NullPointerException.class)
    public void getConceptPropagatesMissingCacheEntryAsNullPointerException() {
        component.addConcept(concept("code-1"));
        // the bare mock returns null for getAccessor(..) -> ImmutableList rejects null elements
        accessor.getConcept();
    }

    /* ------------------------------------------------------------------ */
    /* getFilter()                                                        */
    /* ------------------------------------------------------------------ */

    @Test
    public void getFilterWrapsEveryFilterInInsertionOrder() {
        ConceptSetComponent.ConceptSetFilterComponent first = filter("value", "0.5");
        ConceptSetComponent.ConceptSetFilterComponent second = filter("concept", "abc");
        component.addFilter(first);
        component.addFilter(second);

        IConceptSetFilterComponentAccessor firstAccessor = stubbed(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor secondAccessor = stubbed(IConceptSetFilterComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(first), Mockito.eq(IConceptSetFilterComponentAccessor.class)))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(second), Mockito.eq(IConceptSetFilterComponentAccessor.class)))
                .thenReturn(secondAccessor);

        ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        assertEquals(2, result.size());
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));
        Mockito.verify(cache).getAccessor(Mockito.same(first), Mockito.eq(IConceptSetFilterComponentAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(second), Mockito.eq(IConceptSetFilterComponentAccessor.class));
    }

    @Test
    public void getFilterOnlyRequestsFilterAccessors() {
        component.addConcept(concept("code-1"));
        component.addFilter(filter("value", "0.5"));
        cacheHandsOutFreshMocksFor(IConceptSetFilterComponentAccessor.class);

        assertEquals(1, accessor.getFilter().size());

        Mockito.verify(cache, Mockito.never()).getAccessor(
                Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class));
        Mockito.verify(cache, Mockito.never()).getAccessor(
                Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void getFilterReturnsImmutableList() {
        component.addFilter(filter("value", "0.5"));
        cacheHandsOutFreshMocksFor(IConceptSetFilterComponentAccessor.class);

        accessor.getFilter().add(stubbed(IConceptSetFilterComponentAccessor.class));
    }

    /* ------------------------------------------------------------------ */
    /* getValueSet()                                                      */
    /* ------------------------------------------------------------------ */

    @Test
    public void getValueSetWrapsEveryCanonicalUrlInInsertionOrder() {
        component.addValueSet(VALUE_SET_ALPHA);
        component.addValueSet(VALUE_SET_BETA);

        ICanonicalTypeAccessor alphaAccessor = stubbed(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor betaAccessor = stubbed(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.eq(VALUE_SET_ALPHA), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(alphaAccessor);
        Mockito.when(cache.getAccessor(Mockito.eq(VALUE_SET_BETA), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(betaAccessor);

        ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();

        assertEquals(2, result.size());
        assertSame(alphaAccessor, result.get(0));
        assertSame(betaAccessor, result.get(1));
    }

    @Test
    public void getValueSetHandlesManyCanonicalUrls() {
        for (int i = 0; i < 25; i++) {
            component.addValueSet("http://example.org/fhir/ValueSet/vs-" + i);
        }
        cacheHandsOutFreshMocksFor(ICanonicalTypeAccessor.class);

        ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();

        assertEquals(25, result.size());
        assertThat(result, Matchers.everyItem(Matchers.notNullValue()));
        Mockito.verify(cache, Mockito.times(25)).getAccessor(
                Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void getValueSetReturnsImmutableList() {
        component.addValueSet(VALUE_SET_ALPHA);
        cacheHandsOutFreshMocksFor(ICanonicalTypeAccessor.class);

        accessor.getValueSet().add(stubbed(ICanonicalTypeAccessor.class));
    }

    @Test(expected = NullPointerException.class)
    public void getValueSetPropagatesMissingCacheEntryAsNullPointerException() {
        component.addValueSet(VALUE_SET_ALPHA);
        // unstubbed cache -> null accessor -> ImmutableList refuses null elements
        accessor.getValueSet();
    }

    /* ------------------------------------------------------------------ */
    /* getSystem()                                                        */
    /* ------------------------------------------------------------------ */

    @Test
    public void getSystemReturnsPresentOptionalWhenSystemIsDefined() {
        component.setSystem(SYSTEM_URI);

        Optional<String> system = accessor.getSystem();

        assertTrue(system.isPresent());
        assertEquals(SYSTEM_URI, system.get());
        assertEquals(Optional.of(SYSTEM_URI), system);
    }

    @Test
    public void getSystemReturnsEmptyOptionalWhenSystemIsUndefined() {
        Optional<String> system = accessor.getSystem();

        assertFalse(system.isPresent());
        assertEquals(Optional.empty(), system);
    }

    @Test
    public void getSystemPreservesTheExactUri() {
        component.setSystem(FRAGMENTED_SYSTEM_URI);

        assertEquals(Optional.of(FRAGMENTED_SYSTEM_URI), accessor.getSystem());
    }

    @Test
    public void getSystemIsNotCachedAndTracksTheWrappedComponent() {
        assertEquals(Optional.empty(), accessor.getSystem());

        component.setSystem(SYSTEM_URI);
        assertEquals(Optional.of(SYSTEM_URI), accessor.getSystem());

        // repeated calls are stable
        assertEquals(Optional.of(SYSTEM_URI), accessor.getSystem());
    }

    /* ------------------------------------------------------------------ */
    /* cross-cutting behaviour                                            */
    /* ------------------------------------------------------------------ */

    @Test
    public void repeatedInvocationsDoNotChangeTheResult() {
        component.addConcept(concept("code-1"));
        component.addFilter(filter("value", "0.5"));
        component.addValueSet(VALUE_SET_ALPHA);
        cacheHandsOutFreshMocksFor(IConceptReferenceComponentAccessor.class);
        cacheHandsOutFreshMocksFor(IConceptSetFilterComponentAccessor.class);
        cacheHandsOutFreshMocksFor(ICanonicalTypeAccessor.class);

        assertEquals(1, accessor.getConcept().size());
        assertEquals(1, accessor.getFilter().size());
        assertEquals(1, accessor.getValueSet().size());
        assertEquals(Optional.empty(), accessor.getSystem());

        assertEquals(1, accessor.getConcept().size());
        assertEquals(1, accessor.getFilter().size());
        assertEquals(1, accessor.getValueSet().size());
        assertEquals(Optional.empty(), accessor.getSystem());

        // the model itself must not have been touched
        assertEquals(1, component.getConcept().size());
        assertEquals(1, component.getFilter().size());
        assertEquals(1, component.getValueSet().size());
    }

    @Test
    public void allGettersWorkTogetherOnAFullyPopulatedComponent() {
        component.setSystem(SYSTEM_URI);
        component.addConcept(concept("subthreshold"));
        component.addConcept(concept("threshold"));
        component.addFilter(filter("value", "0.5"));
        component.addFilter(filter("concept", "abc"));
        component.addValueSet(VALUE_SET_ALPHA);
        component.addValueSet(VALUE_SET_BETA);

        cacheHandsOutFreshMocksFor(IConceptReferenceComponentAccessor.class);
        cacheHandsOutFreshMocksFor(IConceptSetFilterComponentAccessor.class);
        cacheHandsOutFreshMocksFor(ICanonicalTypeAccessor.class);

        assertEquals(Optional.of(SYSTEM_URI), accessor.getSystem());

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();
        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertEquals(2, concepts.size());
        assertEquals(2, filters.size());
        assertEquals(2, valueSets.size());
        assertThat(concepts, Matchers.everyItem(Matchers.notNullValue()));
        assertThat(filters, Matchers.everyItem(Matchers.notNullValue()));
        assertThat(valueSets, Matchers.everyItem(Matchers.notNullValue()));
    }

    @Test
    public void equalsIsReflexiveAndRejectsForeignArguments() {
        ConceptSetComponentAccessorR5 sameInstance = accessor;

        assertEquals(sameInstance, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals(SYSTEM_URI));
    }
}

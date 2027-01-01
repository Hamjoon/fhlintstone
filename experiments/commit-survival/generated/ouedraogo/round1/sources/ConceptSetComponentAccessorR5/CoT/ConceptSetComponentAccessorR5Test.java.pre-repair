/*
 * JUnit 4 tests for de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5
 *
 * The wrapped FHIR object (ValueSet.ConceptSetComponent) is always a real HAPI R5
 * instance created through HAPI factories. Only the library's service interface
 * IAccessorCache (which has no published concrete implementation) is replaced by a
 * Mockito test double so that the mapping performed by the accessor can be observed.
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class ConceptSetComponentAccessorR5Test {

    private static final String SYSTEM_SCT = "http://snomed.info/sct";
    private static final String VALUE_SET_ONE = "http://example.com/fhir/ValueSet/one";
    private static final String VALUE_SET_TWO = "http://example.com/fhir/ValueSet/two";

    private IAccessorCache cache;
    private ConceptSetComponent component;
    private ConceptSetComponentAccessorR5 accessor;

    private IConceptReferenceComponentAccessor conceptAccessor;
    private IConceptSetFilterComponentAccessor filterAccessor;
    private ICanonicalTypeAccessor canonicalAccessor;

    /** model objects handed to the cache by getConcept() */
    private final List<Object> conceptRequests = new ArrayList<>();
    /** model objects handed to the cache by getFilter() */
    private final List<Object> filterRequests = new ArrayList<>();
    /** model objects handed to the cache by getValueSet() */
    private final List<Object> valueSetRequests = new ArrayList<>();

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        conceptAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        filterAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        canonicalAccessor = Mockito.mock(ICanonicalTypeAccessor.class);

        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenAnswer(invocation -> {
                    conceptRequests.add(invocation.getArguments()[0]);
                    return conceptAccessor;
                });
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetFilterComponentAccessor.class)))
                .thenAnswer(invocation -> {
                    filterRequests.add(invocation.getArguments()[0]);
                    return filterAccessor;
                });
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenAnswer(invocation -> {
                    valueSetRequests.add(invocation.getArguments()[0]);
                    return canonicalAccessor;
                });

        component = new ConceptSetComponent();
        accessor = new ConceptSetComponentAccessorR5(cache, component);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private ConceptReferenceComponent addConcept(String display) {
        ConceptReferenceComponent concept = component.addConcept();
        concept.setDisplay(display);
        return concept;
    }

    private ConceptSetFilterComponent addFilter(String property, String value) {
        ConceptSetFilterComponent filter = component.addFilter();
        filter.setProperty(property);
        filter.setValue(value);
        return filter;
    }

    private ConceptSetComponent addValueSet(String canonical) {
        component.addValueSet(canonical);
        return component;
    }

    // ==================================================================
    // constructor
    // ==================================================================

    @Test
    public void testConstructorWrapsGivenComponent() {
        assertNotNull(accessor);
        assertTrue("must implement IConceptSetComponentAccessor",
                accessor instanceof IConceptSetComponentAccessor);
        assertTrue("must be a backbone element accessor",
                accessor instanceof IBackboneElementAccessor);
        assertTrue("must be an element accessor", accessor instanceof IElementAccessor);
        assertTrue("must be a base accessor", accessor instanceof IBaseAccessor);
    }

    @Test
    public void testTwoAccessorsOnSameComponentSeeSameState() {
        ConceptSetComponentAccessorR5 second = new ConceptSetComponentAccessorR5(cache, component);

        addConcept("shared concept");
        component.setSystem(SYSTEM_SCT);

        assertEquals(1, accessor.getConcept().size());
        assertEquals(1, second.getConcept().size());
        assertEquals(accessor.getSystem(), second.getSystem());
    }

    // ==================================================================
    // getConcept()
    // ==================================================================

    @Test
    public void testGetConceptReturnsEmptyListForComponentWithoutConcepts() {
        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertNotNull(concepts);
        assertTrue("expected an empty list", concepts.isEmpty());
        assertEquals(0, concepts.size());
        assertTrue("cache must not be queried for concepts", conceptRequests.isEmpty());
    }

    @Test
    public void testGetConceptMapsEveryConceptToAnAccessor() {
        addConcept("first");
        addConcept("second");
        addConcept("third");

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertNotNull(concepts);
        assertThat(concepts, hasSize(3));
        for (IConceptReferenceComponentAccessor concept : concepts) {
            assertNotNull(concept);
        }
        assertEquals(3, conceptRequests.size());
    }

    @Test
    public void testGetConceptPreservesOrderOfWrappedConcepts() {
        ConceptReferenceComponent first = addConcept("first");
        ConceptReferenceComponent second = addConcept("second");

        IConceptReferenceComponentAccessor firstAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor secondAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(cache.getAccessor(first, IConceptReferenceComponentAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(second, IConceptReferenceComponentAccessor.class))
                .thenReturn(secondAccessor);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, hasSize(2));
        assertSame(firstAccessor, concepts.get(0));
        assertSame(secondAccessor, concepts.get(1));
    }

    @Test
    public void testGetConceptPassesWrappedConceptsToCache() {
        ConceptReferenceComponent first = addConcept("first");
        ConceptReferenceComponent second = addConcept("second");

        accessor.getConcept();

        assertThat(conceptRequests, hasSize(2));
        assertTrue(conceptRequests.contains(first));
        assertTrue(conceptRequests.contains(second));
    }

    @Test
    public void testGetConceptOnlyRequestsConceptAccessors() {
        addConcept("only concept");

        accessor.getConcept();

        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class));
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetFilterComponentAccessor.class));
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    public void testGetConceptReflectsConceptsAddedAfterConstruction() {
        assertTrue(accessor.getConcept().isEmpty());

        addConcept("added later");

        assertEquals(1, accessor.getConcept().size());
        assertEquals(1, component.getConcept().size());
    }

    @Test
    public void testGetConceptHandlesDuplicateConcepts() {
        addConcept("duplicate");
        addConcept("duplicate");

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, hasSize(2));
        assertEquals(2, conceptRequests.size());
    }

    @Test
    public void testGetConceptHandlesManyConcepts() {
        for (int i = 0; i < 50; i++) {
            addConcept("concept-" + i);
        }

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, hasSize(50));
        assertEquals(50, conceptRequests.size());
    }

    @Test
    public void testGetConceptReturnsUnmodifiableList() {
        addConcept("immutability check");

        final ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        try {
            concepts.add(conceptAccessor);
            fail("expected UnsupportedOperationException when mutating the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        assertThat(concepts, hasSize(1));
    }

    @Test
    public void testGetConceptDoesNotModifyWrappedComponent() {
        addConcept("a");
        addConcept("b");
        int sizeBefore = component.getConcept().size();

        accessor.getConcept();

        assertEquals(sizeBefore, component.getConcept().size());
        assertEquals(2, component.getConcept().size());
    }

    @Test
    public void testGetConceptIsRepeatable() {
        addConcept("repeatable");

        ImmutableList<IConceptReferenceComponentAccessor> firstCall = accessor.getConcept();
        ImmutableList<IConceptReferenceComponentAccessor> secondCall = accessor.getConcept();

        assertEquals(firstCall, secondCall);
        assertEquals(1, firstCall.size());
        assertEquals("cache must be queried on every call", 2, conceptRequests.size());
    }

    // ==================================================================
    // getFilter()
    // ==================================================================

    @Test
    public void testGetFilterReturnsEmptyListForComponentWithoutFilters() {
        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

        assertNotNull(filters);
        assertTrue("expected an empty list", filters.isEmpty());
        assertTrue("cache must not be queried for filters", filterRequests.isEmpty());
    }

    @Test
    public void testGetFilterMapsEveryFilterToAnAccessor() {
        addFilter("concept", "code");
        addFilter("value", "abc");

        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

        assertThat(filters, hasSize(2));
        for (IConceptSetFilterComponentAccessor filter : filters) {
            assertNotNull(filter);
        }
        assertEquals(2, filterRequests.size());
    }

    @Test
    public void testGetFilterPreservesOrderOfWrappedFilters() {
        ConceptSetFilterComponent first = addFilter("concept", "first");
        ConceptSetFilterComponent second = addFilter("concept", "second");

        IConceptSetFilterComponentAccessor firstAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor secondAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(cache.getAccessor(first, IConceptSetFilterComponentAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(second, IConceptSetFilterComponentAccessor.class))
                .thenReturn(secondAccessor);

        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

        assertThat(filters, hasSize(2));
        assertSame(firstAccessor, filters.get(0));
        assertSame(secondAccessor, filters.get(1));
    }

    @Test
    public void testGetFilterPassesWrappedFiltersToCache() {
        ConceptSetFilterComponent first = addFilter("concept", "first");
        ConceptSetFilterComponent second = addFilter("concept", "second");

        accessor.getFilter();

        assertThat(filterRequests, hasSize(2));
        assertTrue(filterRequests.contains(first));
        assertTrue(filterRequests.contains(second));
    }

    @Test
    public void testGetFilterOnlyRequestsFilterAccessors() {
        addFilter("concept", "code");

        accessor.getFilter();

        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetFilterComponentAccessor.class));
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class));
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    public void testGetFilterReflectsFiltersRemovedFromWrappedComponent() {
        addFilter("concept", "code");
        addFilter("value", "abc");
        assertEquals(2, accessor.getFilter().size());

        component.getFilter().clear();

        assertTrue(accessor.getFilter().isEmpty());
    }

    @Test
    public void testGetFilterReturnsUnmodifiableList() {
        addFilter("concept", "code");

        final ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();
        try {
            filters.add(filterAccessor);
            fail("expected UnsupportedOperationException when mutating the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        assertThat(filters, hasSize(1));
    }

    @Test
    public void testGetFilterDoesNotModifyWrappedComponent() {
        addFilter("concept", "code");

        accessor.getFilter();

        assertEquals(1, component.getFilter().size());
    }

    // ==================================================================
    // getValueSet()
    // ==================================================================

    @Test
    public void testGetValueSetReturnsEmptyListForComponentWithoutValueSets() {
        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertNotNull(valueSets);
        assertTrue("expected an empty list", valueSets.isEmpty());
        assertTrue("cache must not be queried for value sets", valueSetRequests.isEmpty());
    }

    @Test
    public void testGetValueSetMapsEveryValueSetToAnAccessor() {
        addValueSet(VALUE_SET_ONE);
        addValueSet(VALUE_SET_TWO);

        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertThat(valueSets, hasSize(2));
        for (ICanonicalTypeAccessor valueSet : valueSets) {
            assertNotNull(valueSet);
        }
        assertThat(valueSetRequests, hasSize(2));
    }

    @Test
    public void testGetValueSetPassesEveryEntryToCache() {
        addValueSet(VALUE_SET_ONE);
        addValueSet(VALUE_SET_TWO);

        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertThat(valueSets, hasSize(2));
        assertThat(valueSetRequests, hasSize(2));
        for (Object requested : valueSetRequests) {
            assertNotNull(requested);
        }
    }

    @Test
    public void testGetValueSetOnlyRequestsCanonicalAccessors() {
        addValueSet(VALUE_SET_ONE);

        accessor.getValueSet();

        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class));
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetFilterComponentAccessor.class));
    }

    @Test
    public void testGetValueSetReflectsValueSetsAddedAfterConstruction() {
        assertTrue(accessor.getValueSet().isEmpty());

        addValueSet(VALUE_SET_ONE);

        assertEquals(1, accessor.getValueSet().size());
    }

    @Test
    public void testGetValueSetHandlesDuplicateValueSets() {
        addValueSet(VALUE_SET_ONE);
        addValueSet(VALUE_SET_ONE);

        assertThat(accessor.getValueSet(), hasSize(2));
        assertEquals(2, valueSetRequests.size());
    }

    @Test
    public void testGetValueSetReturnsUnmodifiableList() {
        addValueSet(VALUE_SET_ONE);

        final ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();
        try {
            valueSets.add(canonicalAccessor);
            fail("expected UnsupportedOperationException when mutating the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        assertThat(valueSets, hasSize(1));
    }

    @Test
    public void testGetValueSetDoesNotModifyWrappedComponent() {
        addValueSet(VALUE_SET_ONE);

        accessor.getValueSet();

        assertEquals(1, component.getValueSet().size());
    }

    // ==================================================================
    // getSystem()
    // ==================================================================

    @Test
    public void testGetSystemReturnsWrappedSystemWhenPresent() {
        component.setSystem(SYSTEM_SCT);

        Optional<String> system = accessor.getSystem();

        assertNotNull(system);
        assertTrue(system.isPresent());
        assertEquals(SYSTEM_SCT, system.get());
        assertThat(system, is(Optional.of(SYSTEM_SCT)));
    }

    @Test
    public void testGetSystemReturnsEmptyOptionalWhenSystemIsNotSet() {
        Optional<String> system = accessor.getSystem();

        assertNotNull(system);
        assertFalse(system.isPresent());
        assertThat(system, is(Optional.empty()));
    }

    @Test
    public void testGetSystemReturnsEmptyOptionalWhenSystemIsEmptyString() {
        component.setSystem("");

        Optional<String> system = accessor.getSystem();

        assertFalse("an empty string must be treated as 'not present'", system.isPresent());
        assertThat(system, is(Optional.empty()));
    }

    @Test
    public void testGetSystemReturnsEmptyOptionalAfterSystemWasCleared() {
        component.setSystem(SYSTEM_SCT);
        assertTrue(accessor.getSystem().isPresent());

        component.setSystem(null);

        assertFalse(accessor.getSystem().isPresent());
    }

    @Test
    public void testGetSystemFollowsChangesOfWrappedComponent() {
        assertFalse(accessor.getSystem().isPresent());

        component.setSystem(SYSTEM_SCT);
        assertEquals(Optional.of(SYSTEM_SCT), accessor.getSystem());

        component.setSystem("http://www.loinc.org");
        assertEquals(Optional.of("http://www.loinc.org"), accessor.getSystem());
    }

    @Test
    public void testGetSystemKeepsSpecialCharacters() {
        String system = "http://example.com/fhir/ValueSet?a=1&b=2#fragment";
        component.setSystem(system);

        assertEquals(Optional.of(system), accessor.getSystem());
    }

    @Test
    public void testGetSystemIsRepeatableAndDoesNotRequestSubAccessors() {
        component.setSystem(SYSTEM_SCT);

        assertEquals(Optional.of(SYSTEM_SCT), accessor.getSystem());
        assertEquals(Optional.of(SYSTEM_SCT), accessor.getSystem());

        assertTrue(conceptRequests.isEmpty());
        assertTrue(filterRequests.isEmpty());
        assertTrue(valueSetRequests.isEmpty());
    }

    // ==================================================================
    // combination / identity
    // ==================================================================

    @Test
    public void testAllGettersWorkTogetherOnPopulatedComponent() {
        addConcept("concept A");
        addConcept("concept B");
        addFilter("concept", "code");
        addValueSet(VALUE_SET_ONE);
        component.setSystem(SYSTEM_SCT);

        assertThat(accessor.getConcept(), hasSize(2));
        assertThat(accessor.getFilter(), hasSize(1));
        assertThat(accessor.getValueSet(), hasSize(1));
        assertEquals(Optional.of(SYSTEM_SCT), accessor.getSystem());

        assertEquals(2, conceptRequests.size());
        assertEquals(1, filterRequests.size());
        assertEquals(1, valueSetRequests.size());
    }

    @Test
    public void testAccessorEqualityIsReflexiveAndHashCodeIsStable() {
        ConceptSetComponentAccessorR5 sameInstance = accessor;

        assertEquals(accessor, sameInstance);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertTrue(accessor.equals(accessor));
    }

    @Test
    public void testEqualitySurvivesChangesOfWrappedComponent() {
        ConceptSetComponentAccessorR5 sameInstance = accessor;
        addConcept("something");
        component.setSystem(SYSTEM_SCT);

        assertEquals(sameInstance, accessor);
    }
}

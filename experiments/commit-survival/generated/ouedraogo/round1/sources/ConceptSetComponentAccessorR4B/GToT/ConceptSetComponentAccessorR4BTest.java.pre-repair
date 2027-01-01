
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.ConceptReference;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ConceptSetComponentAccessorR4B}.
 *
 * <p>Real {@link ConceptSetComponent} objects from the HAPI FHIR R4B model are used; only the
 * collaborator {@link IAccessorCache} (and the accessors it hands out) is replaced by a mock,
 * because no production cache implementation is part of the class under test.</p>
 */
public class ConceptSetComponentAccessorR4BTest {

    private static final String SYSTEM = "http://terminology.hl7.org/CodeSystem/v3-ObservationValue";
    private static final String OTHER_SYSTEM = "http://example.com/CodeSystem/other";
    private static final String VALUE_SET_URL = "http://example.com/fhir/ValueSet/example";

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
    // test data helpers
    // ------------------------------------------------------------------

    private static ConceptReference newConcept(String code, String display) {
        ConceptReference reference = new ConceptReference();
        reference.setCode(code);
        reference.setDisplay(display);
        return reference;
    }

    private static ConceptSetComponent.FilterComponent newFilter(String property, String value) {
        ConceptSetComponent.FilterComponent filter = new ConceptSetComponent.FilterComponent();
        filter.setProperty(property);
        filter.setValue(value);
        return filter;
    }

    private static CanonicalType newCanonical(String value) {
        CanonicalType canonical = new CanonicalType();
        canonical.setValue(value);
        return canonical;
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorWrapsTheGivenComponent() {
        assertNotNull(accessor);
        assertTrue(accessor instanceof ConceptSetComponentAccessorR4B);
        assertTrue(accessor instanceof IConceptSetComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
    }

    // ------------------------------------------------------------------
    // getSystem()
    // ------------------------------------------------------------------

    @Test
    public void getSystemReturnsEmptyOptionalWhenNoSystemIsSet() {
        Optional<String> system = accessor.getSystem();

        assertThat(system, is(Optional.empty()));
        assertThat(system.isPresent(), is(false));
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void getSystemReturnsPresentOptionalWhenSystemIsSet() {
        component.setSystem(SYSTEM);

        Optional<String> system = accessor.getSystem();

        assertThat(system, is(Optional.of(SYSTEM)));
        assertThat(system.get(), is(SYSTEM));
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void getSystemDoesNotUseTheCache() {
        component.setSystem(SYSTEM);

        accessor.getSystem();
        accessor.getSystem();

        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void getSystemReflectsChangesAppliedAfterConstruction() {
        assertThat(accessor.getSystem(), is(Optional.empty()));

        component.setSystem(SYSTEM);
        assertThat(accessor.getSystem(), is(Optional.of(SYSTEM)));

        component.setSystem(OTHER_SYSTEM);
        assertThat(accessor.getSystem(), is(Optional.of(OTHER_SYSTEM)));
    }

    // ------------------------------------------------------------------
    // getConcept()
    // ------------------------------------------------------------------

    @Test
    public void getConceptReturnsEmptyListWhenNoConceptIsPresent() {
        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertNotNull(concepts);
        assertThat(concepts, hasSize(0));
        assertTrue(concepts instanceof ImmutableList);
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void getConceptWrapsEveryConceptInOriginalOrder() {
        ConceptReference first = newConcept("code-a", "Display A");
        ConceptReference second = newConcept("code-b", "Display B");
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

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, hasSize(2));
        assertThat(concepts.get(0), sameInstance(firstAccessor));
        assertThat(concepts.get(1), sameInstance(secondAccessor));
        Mockito.verify(cache).getAccessor(Mockito.same(first),
                Mockito.eq(IConceptReferenceComponentAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(second),
                Mockito.eq(IConceptReferenceComponentAccessor.class));
    }

    @Test
    public void getConceptReflectsConceptsAddedAfterConstruction() {
        IConceptReferenceComponentAccessor conceptAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(Object.class),
                Mockito.eq(IConceptReferenceComponentAccessor.class))).thenReturn(conceptAccessor);

        assertThat(accessor.getConcept(), hasSize(0));

        component.addConcept(newConcept("code-a", "Display A"));
        ImmutableList<IConceptReferenceComponentAccessor> one = accessor.getConcept();
        assertThat(one, hasSize(1));
        assertThat(one.get(0), sameInstance(conceptAccessor));

        component.addConcept(newConcept("code-b", "Display B"));
        assertThat(accessor.getConcept(), hasSize(2));
    }

    // ------------------------------------------------------------------
    // getFilter()
    // ------------------------------------------------------------------

    @Test
    public void getFilterReturnsEmptyListWhenNoFilterIsPresent() {
        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

        assertNotNull(filters);
        assertThat(filters, hasSize(0));
        assertTrue(filters instanceof ImmutableList);
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void getFilterWrapsEveryFilterInOriginalOrder() {
        ConceptSetComponent.FilterComponent first = newFilter("code", "value-a");
        ConceptSetComponent.FilterComponent second = newFilter("concept", "value-b");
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

        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

        assertThat(filters, hasSize(2));
        assertThat(filters.get(0), sameInstance(firstAccessor));
        assertThat(filters.get(1), sameInstance(secondAccessor));
    }

    @Test
    public void getFilterReflectsFiltersAddedAfterConstruction() {
        IConceptSetFilterComponentAccessor filterAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(Object.class),
                Mockito.eq(IConceptSetFilterComponentAccessor.class))).thenReturn(filterAccessor);

        assertThat(accessor.getFilter(), hasSize(0));

        component.addFilter(newFilter("code", "value-a"));
        assertThat(accessor.getFilter(), hasSize(1));

        component.addFilter(newFilter("concept", "value-b"));
        assertThat(accessor.getFilter(), hasSize(2));
    }

    // ------------------------------------------------------------------
    // getValueSet()
    // ------------------------------------------------------------------

    @Test
    public void getValueSetReturnsEmptyListWhenNoValueSetIsPresent() {
        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertNotNull(valueSets);
        assertThat(valueSets, hasSize(0));
        assertTrue(valueSets instanceof ImmutableList);
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void getValueSetWrapsEveryCanonicalInOriginalOrder() {
        CanonicalType first = newCanonical("http://example.com/fhir/ValueSet/a");
        CanonicalType second = newCanonical("http://example.com/fhir/ValueSet/b");
        component.addValueSet(first);
        component.addValueSet(second);

        ICanonicalTypeAccessor firstAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor secondAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(first),
                Mockito.eq(ICanonicalTypeAccessor.class))).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(second),
                Mockito.eq(ICanonicalTypeAccessor.class))).thenReturn(secondAccessor);

        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertThat(valueSets, hasSize(2));
        assertThat(valueSets.get(0), sameInstance(firstAccessor));
        assertThat(valueSets.get(1), sameInstance(secondAccessor));
    }

    @Test
    public void getValueSetReflectsValueSetsAddedAfterConstruction() {
        ICanonicalTypeAccessor canonicalAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(Object.class),
                Mockito.eq(ICanonicalTypeAccessor.class))).thenReturn(canonicalAccessor);

        assertThat(accessor.getValueSet(), hasSize(0));

        component.addValueSet(newCanonical(VALUE_SET_URL));
        ImmutableList<ICanonicalTypeAccessor> one = accessor.getValueSet();
        assertThat(one, hasSize(1));
        assertThat(one.get(0), sameInstance(canonicalAccessor));

        component.addValueSet(newCanonical("http://example.com/fhir/ValueSet/other"));
        assertThat(accessor.getValueSet(), hasSize(2));
    }

    // ------------------------------------------------------------------
    // combined / integration style
    // ------------------------------------------------------------------

    @Test
    public void allReadersSeeTheSameWrappedComponent() {
        component.setSystem(SYSTEM);
        component.addConcept(newConcept("code-a", "Display A"));
        component.addFilter(newFilter("code", "value-a"));
        component.addValueSet(newCanonical(VALUE_SET_URL));

        IConceptReferenceComponentAccessor conceptAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptSetFilterComponentAccessor filterAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        ICanonicalTypeAccessor canonicalAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(Object.class),
                Mockito.eq(IConceptReferenceComponentAccessor.class))).thenReturn(conceptAccessor);
        Mockito.when(cache.getAccessor(Mockito.any(Object.class),
                Mockito.eq(IConceptSetFilterComponentAccessor.class))).thenReturn(filterAccessor);
        Mockito.when(cache.getAccessor(Mockito.any(Object.class),
                Mockito.eq(ICanonicalTypeAccessor.class))).thenReturn(canonicalAccessor);

        assertThat(accessor.getSystem(), is(Optional.of(SYSTEM)));

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        assertThat(concepts, hasSize(1));
        assertThat(concepts.get(0), sameInstance(conceptAccessor));

        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();
        assertThat(filters, hasSize(1));
        assertThat(filters.get(0), sameInstance(filterAccessor));

        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();
        assertThat(valueSets, hasSize(1));
        assertThat(valueSets.get(0), sameInstance(canonicalAccessor));
    }

    // ------------------------------------------------------------------
    // edge cases: immutability of the returned collections
    // ------------------------------------------------------------------

    @Test
    public void returnedListsCannotBeModified() {
        component.addConcept(newConcept("code-a", "Display A"));
        component.addFilter(newFilter("code", "value-a"));
        component.addValueSet(newCanonical(VALUE_SET_URL));

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();
        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        try {
            concepts.add(null);
            fail("Expected an UnsupportedOperationException for the concept list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        try {
            filters.add(null);
            fail("Expected an UnsupportedOperationException for the filter list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        try {
            valueSets.add(null);
            fail("Expected an UnsupportedOperationException for the valueSet list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void emptyReturnedListsCannotBeModifiedEither() {
        try {
            accessor.getConcept().add(null);
            fail("Expected an UnsupportedOperationException for an empty concept list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // error scenarios
    // ------------------------------------------------------------------

    @Test
    public void getConceptPropagatesFailuresOfTheCache() {
        component.addConcept(newConcept("code-a", "Display A"));
        Mockito.when(cache.getAccessor(Mockito.any(Object.class),
                Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenThrow(new IllegalStateException("cache is broken"));

        try {
            accessor.getConcept();
            fail("Expected an IllegalStateException to be thrown");
        } catch (IllegalStateException expected) {
            assertThat(expected.getMessage(), is("cache is broken"));
        }
    }

    @Test
    public void getFilterPropagatesFailuresOfTheCache() {
        component.addFilter(newFilter("code", "value-a"));
        Mockito.when(cache.getAccessor(Mockito.any(Object.class),
                Mockito.eq(IConceptSetFilterComponentAccessor.class)))
                .thenThrow(new IllegalArgumentException("unknown child"));

        try {
            accessor.getFilter();
            fail("Expected an IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException expected) {
            assertThat(expected.getMessage(), is("unknown child"));
        }
    }

    @Test
    public void getValueSetPropagatesFailuresOfTheCache() {
        component.addValueSet(newCanonical(VALUE_SET_URL));
        Mockito.when(cache.getAccessor(Mockito.any(Object.class),
                Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenThrow(new IllegalStateException("cache is broken"));

        try {
            accessor.getValueSet();
            fail("Expected an IllegalStateException to be thrown");
        } catch (IllegalStateException expected) {
            assertThat(expected.getMessage(), is("cache is broken"));
        }
    }

    @Test
    public void nullComponentIsNotSupported() {
        try {
            ConceptSetComponentAccessorR4B brokenAccessor =
                    new ConceptSetComponentAccessorR4B(cache, null);
            brokenAccessor.getSystem();
            fail("Expected a NullPointerException to be thrown");
        } catch (NullPointerException expected) {
            // expected: either the constructor or the first read rejects the null component
        }
    }

    @Test
    public void nullCacheIsNotSupportedWhenReadingConcepts() {
        try {
            ConceptSetComponentAccessorR4B brokenAccessor =
                    new ConceptSetComponentAccessorR4B(null, component);
            brokenAccessor.getConcept();
            fail("Expected a NullPointerException to be thrown");
        } catch (NullPointerException expected) {
            // expected: the cache is resolved lazily, i.e. on the first cache backed read
        }
    }

    // ------------------------------------------------------------------
    // Lombok generated equals()/hashCode()
    // ------------------------------------------------------------------

    @Test
    public void equalsAndHashCodeFollowTheObjectContract() {
        assertEquals(accessor, accessor);
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "not an accessor");
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }
}


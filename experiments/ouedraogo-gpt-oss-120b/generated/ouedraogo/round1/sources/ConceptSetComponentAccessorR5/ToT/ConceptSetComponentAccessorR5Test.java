package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.*;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ConceptSetComponentAccessorR5Test {

    /**
     * Helper to create a mock {@link IAccessorCache} that returns the supplied accessor
     * for a specific model object / accessor type pair.
     */
    private static IAccessorCache mockCache(Object modelObject,
                                            Class<?> accessorType,
                                            Object accessorInstance) {
        @SuppressWarnings("unchecked")
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        // generic method
        Mockito.when(cache.getAccessor(Mockito.eq(modelObject), Mockito.eq(accessorType)))
                .thenReturn((IAccessor) accessorInstance);
        // non‑generic method (not used in this class but required by the interface)
        Mockito.when(cache.getAccessor(Mockito.eq(modelObject))).thenReturn((IAccessor) accessorInstance);
        return cache;
    }

    @Test
    public void getConcept_returnsWrappedConcepts() {
        // arrange: a component with a single ConceptReferenceComponent
        ConceptSetComponent component = new ConceptSetComponent();
        ConceptReferenceComponent fhirConcept = new ConceptReferenceComponent()
                .setCode("test-code")
                .setDisplay("Test Display");
        component.addConcept(fhirConcept);

        // mock accessor for the concept
        IConceptReferenceComponentAccessor conceptAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IAccessorCache cache = mockCache(fhirConcept, IConceptReferenceComponentAccessor.class, conceptAccessor);

        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(cache, component);

        // act
        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        // assert
        assertThat(result, is(notNullValue()));
        assertThat(result, hasSize(1));
        assertThat(result.get(0), sameInstance(conceptAccessor));
    }

    @Test
    public void getConcept_returnsEmptyListWhenNoConcepts() {
        ConceptSetComponent component = new ConceptSetComponent(); // no concepts added
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(cache, component);

        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        assertThat(result, is(notNullValue()));
        assertThat(result, is(empty()));
    }

    @Test
    public void getFilter_returnsWrappedFilters() {
        // arrange: a component with a single ConceptSetFilterComponent
        ConceptSetComponent component = new ConceptSetComponent();
        ConceptSetFilterComponent fhirFilter = new ConceptSetFilterComponent()
                .setProperty("status")
                .setOp(ConceptSetFilterComponent.FilterOperator.EQUAL);
        component.addFilter(fhirFilter);

        IConceptSetFilterComponentAccessor filterAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IAccessorCache cache = mockCache(fhirFilter, IConceptSetFilterComponentAccessor.class, filterAccessor);

        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(cache, component);

        // act
        ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        // assert
        assertThat(result, hasSize(1));
        assertThat(result.get(0), sameInstance(filterAccessor));
    }

    @Test
    public void getFilter_returnsEmptyWhenNoFilters() {
        ConceptSetComponent component = new ConceptSetComponent(); // no filters
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(cache, component);

        ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        assertThat(result, is(empty()));
    }

    @Test
    public void getValueSet_returnsWrappedCanonicalTypes() {
        // arrange: a component with a single UriType as valueSet
        ConceptSetComponent component = new ConceptSetComponent();
        UriType uri = new UriType("http://example.org/valueset");
        component.addValueSet(uri);

        ICanonicalTypeAccessor canonicalAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        IAccessorCache cache = mockCache(uri, ICanonicalTypeAccessor.class, canonicalAccessor);

        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(cache, component);

        // act
        ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();

        // assert
        assertThat(result, hasSize(1));
        assertThat(result.get(0), sameInstance(canonicalAccessor));
    }

    @Test
    public void getValueSet_returnsEmptyWhenNoValueSets() {
        ConceptSetComponent component = new ConceptSetComponent(); // no valueSet entries
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(cache, component);

        ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();

        assertThat(result, is(empty()));
    }

    @Test
    public void getSystem_returnsSystemWhenPresent() {
        ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem("http://example.org/system");

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(cache, component);

        Optional<String> system = accessor.getSystem();

        assertTrue(system.isPresent());
        assertEquals("http://example.org/system", system.get());
    }

    @Test
    public void getSystem_returnsEmptyWhenAbsent() {
        ConceptSetComponent component = new ConceptSetComponent(); // system not set

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(cache, component);

        Optional<String> system = accessor.getSystem();

        assertFalse(system.isPresent());
    }
}

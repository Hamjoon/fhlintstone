package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.UriType;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConceptSetComponentAccessorR4BTest {

    /** Helper to create a mock cache that returns the supplied accessor for the given model object. */
    private <T extends IAccessor> IAccessorCache mockCache(Object modelObject, Class<T> accessorType, T accessor) {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.eq(modelObject), Mockito.eq(accessorType)))
               .thenReturn(accessor);
        // also stub the generic getAccessor(Object) method – it is not used by the class under test,
        // but some implementations of the cache may call it internally.
        Mockito.when(cache.getAccessor(Mockito.eq(modelObject))).thenReturn(accessor);
        return cache;
    }

    @Test
    public void testGetSystem_presentAndAbsent() {
        // ----- scenario 1: system is present -----
        ValueSet.ConceptSetComponent componentWithSystem = new ValueSet.ConceptSetComponent();
        componentWithSystem.setSystem("http://example.org/system");

        IAccessorCache dummyCache = Mockito.mock(IAccessorCache.class);
        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(dummyCache, componentWithSystem);

        Optional<String> systemOpt = accessor.getSystem();
        assertTrue("system should be present", systemOpt.isPresent());
        assertEquals("http://example.org/system", systemOpt.get());

        // ----- scenario 2: system is absent -----
        ValueSet.ConceptSetComponent componentWithoutSystem = new ValueSet.ConceptSetComponent();
        // do NOT call setSystem -> hasSystem() will be false
        ConceptSetComponentAccessorR4B accessorNoSystem = new ConceptSetComponentAccessorR4B(dummyCache, componentWithoutSystem);

        Optional<String> emptyOpt = accessorNoSystem.getSystem();
        assertFalse("system should be empty", emptyOpt.isPresent());
    }

    @Test
    public void testGetConcept_returnsWrappedAccessorsInOrder() {
        // Build model component with two ConceptReferenceComponent entries
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        ValueSet.ConceptReferenceComponent concept1 = component.addConcept().setCode("code1").setDisplay("display1");
        ValueSet.ConceptReferenceComponent concept2 = component.addConcept().setCode("code2").setDisplay("display2");

        // Create mock accessors that will be returned by the cache
        IConceptReferenceComponentAccessor mockAcc1 = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor mockAcc2 = Mockito.mock(IConceptReferenceComponentAccessor.class);

        // Build a cache that knows how to map each model object to its mock accessor
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.eq(concept1), Mockito.eq(IConceptReferenceComponentAccessor.class)))
               .thenReturn(mockAcc1);
        Mockito.when(cache.getAccessor(Mockito.eq(concept2), Mockito.eq(IConceptReferenceComponentAccessor.class)))
               .thenReturn(mockAcc2);

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, component);
        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        // Verify size and ordering
        assertThat(result, hasSize(2));
        assertSame("first element should be mockAcc1", mockAcc1, result.get(0));
        assertSame("second element should be mockAcc2", mockAcc2, result.get(1));

        // Verify immutability of the returned list
        try {
            result.add(Mockito.mock(IConceptReferenceComponentAccessor.class));
            fail("ImmutableList should throw UnsupportedOperationException on add()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetFilter_returnsWrappedAccessorsAndHandlesEmpty() {
        // Component with a single filter
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        ValueSet.ConceptSetFilterComponent filter = component.addFilter()
                .setProperty("status")
                .setOp(org.hl7.fhir.r4b.model.ValueSet.FilterOperator.EQUAL)
                .setValue("active");

        IConceptSetFilterComponentAccessor mockFilterAcc = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.eq(filter), Mockito.eq(IConceptSetFilterComponentAccessor.class)))
               .thenReturn(mockFilterAcc);

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, component);
        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

        assertThat(filters, hasSize(1));
        assertSame(mockFilterAcc, filters.get(0));

        // Empty‑filter scenario
        ValueSet.ConceptSetComponent emptyComponent = new ValueSet.ConceptSetComponent();
        ConceptSetComponentAccessorR4B emptyAccessor = new ConceptSetComponentAccessorR4B(cache, emptyComponent);
        assertTrue("filter list should be empty when component has none",
                emptyAccessor.getFilter().isEmpty());
    }

    @Test
    public void testGetValueSet_returnsWrappedCanonicalAccessors() {
        // Component with two valueSet URIs
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        component.addValueSet("http://example.org/vs1");
        component.addValueSet("http://example.org/vs2");

        // The model objects stored inside the component are CanonicalType instances
        CanonicalType vs1 = component.getValueSet().get(0);
        CanonicalType vs2 = component.getValueSet().get(1);

        ICanonicalTypeAccessor mockVsAcc1 = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor mockVsAcc2 = Mockito.mock(ICanonicalTypeAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.eq(vs1), Mockito.eq(ICanonicalTypeAccessor.class)))
               .thenReturn(mockVsAcc1);
        Mockito.when(cache.getAccessor(Mockito.eq(vs2), Mockito.eq(ICanonicalTypeAccessor.class)))
               .thenReturn(mockVsAcc2);

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, component);
        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertThat(valueSets, contains(mockVsAcc1, mockVsAcc2));
    }

    @Test
    public void testAllListsAreImmutableAndNeverNull() {
        // Component with no children
        ValueSet.ConceptSetComponent emptyComponent = new ValueSet.ConceptSetComponent();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, emptyComponent);

        // All getters must return non‑null ImmutableList instances (empty when no data)
        assertNotNull(accessor.getConcept());
        assertNotNull(accessor.getFilter());
        assertNotNull(accessor.getValueSet());

        assertTrue(accessor.getConcept().isEmpty());
        assertTrue(accessor.getFilter().isEmpty());
        assertTrue(accessor.getValueSet().isEmpty());

        // Verify immutability
        try {
            accessor.getConcept().add(Mockito.mock(IConceptReferenceComponentAccessor.class));
            fail("ImmutableList should not allow modification");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        try {
            accessor.getFilter().add(Mockito.mock(IConceptSetFilterComponentAccessor.class));
            fail("ImmutableList should not allow modification");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        try {
            accessor.getValueSet().add(Mockito.mock(ICanonicalTypeAccessor.class));
            fail("ImmutableList should not allow modification");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}

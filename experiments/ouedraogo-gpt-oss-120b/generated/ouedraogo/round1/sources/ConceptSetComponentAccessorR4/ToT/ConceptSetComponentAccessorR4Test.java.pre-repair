package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConceptSetComponentAccessorR4Test {

    private IAccessorCache cacheMock;

    @Before
    public void setUp() {
        // a fresh mock for every test
        cacheMock = mock(IAccessorCache.class);
    }

    /*** getSystem() ***/

    @Test
    public void getSystem_returnsPresentOptional_whenComponentHasSystem() {
        // arrange
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        component.setSystem("http://loinc.org");

        ConceptSetComponentAccessorR4 accessor =
                new ConceptSetComponentAccessorR4(cacheMock, component);

        // act
        Optional<String> result = accessor.getSystem();

        // assert
        assertTrue("system should be present", result.isPresent());
        assertEquals("http://loinc.org", result.get());
    }

    @Test
    public void getSystem_returnsEmptyOptional_whenComponentHasNoSystem() {
        // arrange
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        // leave system unset

        ConceptSetComponentAccessorR4 accessor =
                new ConceptSetComponentAccessorR4(cacheMock, component);

        // act
        Optional<String> result = accessor.getSystem();

        // assert
        assertFalse("system should be absent", result.isPresent());
    }

    /*** getConcept() ***/

    @Test
    public void getConcept_returnsMappedAccessors_forAllConcepts() {
        // arrange – create a component with two ConceptReferenceComponent objects
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();

        ValueSet.ConceptReferenceComponent c1 = component.addConcept()
                .setCode("1234")
                .setDisplay("First");
        ValueSet.ConceptReferenceComponent c2 = component.addConcept()
                .setCode("5678")
                .setDisplay("Second");

        // create dummy accessor objects that the cache will return
        IConceptReferenceComponentAccessor accessor1 = mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor accessor2 = mock(IConceptReferenceComponentAccessor.class);

        // stub the cache – note the generic method call with the accessor type
        when(cacheMock.getAccessor(eq(c1), eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(accessor1);
        when(cacheMock.getAccessor(eq(c2), eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(accessor2);

        ConceptSetComponentAccessorR4 wrapper =
                new ConceptSetComponentAccessorR4(cacheMock, component);

        // act
        ImmutableList<IConceptReferenceComponentAccessor> result = wrapper.getConcept();

        // assert – size and exact instances
        assertThat(result, contains(accessor1, accessor2));

        // verify that cache was called with the correct arguments
        verify(cacheMock).getAccessor(c1, IConceptReferenceComponentAccessor.class);
        verify(cacheMock).getAccessor(c2, IConceptReferenceComponentAccessor.class);
        verifyNoMoreInteractions(cacheMock);
    }

    @Test
    public void getConcept_returnsEmptyList_whenNoConceptsPresent() {
        // arrange – component without concepts
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();

        ConceptSetComponentAccessorR4 wrapper =
                new ConceptSetComponentAccessorR4(cacheMock, component);

        // act
        ImmutableList<IConceptReferenceComponentAccessor> result = wrapper.getConcept();

        // assert
        assertTrue("result should be empty", result.isEmpty());
        // cache must never be consulted
        verifyZeroInteractions(cacheMock);
    }

    /*** getFilter() ***/

    @Test
    public void getFilter_returnsMappedAccessors_forAllFilters() {
        // arrange – component with two filters
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();

        ValueSet.ConceptSetFilterComponent f1 = component.addFilter()
                .setProperty("status")
                .setOp(ValueSet.FilterOperator.EQUAL)
                .setValue("active");
        ValueSet.ConceptSetFilterComponent f2 = component.addFilter()
                .setProperty("category")
                .setOp(ValueSet.FilterOperator.IN)
                .setValue("lab");

        IConceptSetFilterComponentAccessor acc1 = mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor acc2 = mock(IConceptSetFilterComponentAccessor.class);

        when(cacheMock.getAccessor(eq(f1), eq(IConceptSetFilterComponentAccessor.class)))
                .thenReturn(acc1);
        when(cacheMock.getAccessor(eq(f2), eq(IConceptSetFilterComponentAccessor.class)))
                .thenReturn(acc2);

        ConceptSetComponentAccessorR4 wrapper =
                new ConceptSetComponentAccessorR4(cacheMock, component);

        // act
        ImmutableList<IConceptSetFilterComponentAccessor> result = wrapper.getFilter();

        // assert
        assertThat(result, contains(acc1, acc2));
        verify(cacheMock).getAccessor(f1, IConceptSetFilterComponentAccessor.class);
        verify(cacheMock).getAccessor(f2, IConceptSetFilterComponentAccessor.class);
        verifyNoMoreInteractions(cacheMock);
    }

    @Test
    public void getFilter_returnsEmptyList_whenNoFiltersPresent() {
        // arrange – component without filters
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();

        ConceptSetComponentAccessorR4 wrapper =
                new ConceptSetComponentAccessorR4(cacheMock, component);

        // act
        ImmutableList<IConceptSetFilterComponentAccessor> result = wrapper.getFilter();

        // assert
        assertTrue(result.isEmpty());
        verifyZeroInteractions(cacheMock);
    }

    /*** getValueSet() ***/

    @Test
    public void getValueSet_returnsMappedAccessors_forAllValueSetUris() {
        // arrange – component with two CanonicalType entries
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();

        CanonicalType v1 = new CanonicalType("http://example.org/valueset/1");
        CanonicalType v2 = new CanonicalType("http://example.org/valueset/2");
        component.addValueSet(v1);
        component.addValueSet(v2);

        ICanonicalTypeAccessor acc1 = mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor acc2 = mock(ICanonicalTypeAccessor.class);

        when(cacheMock.getAccessor(eq(v1), eq(ICanonicalTypeAccessor.class)))
                .thenReturn(acc1);
        when(cacheMock.getAccessor(eq(v2), eq(ICanonicalTypeAccessor.class)))
                .thenReturn(acc2);

        ConceptSetComponentAccessorR4 wrapper =
                new ConceptSetComponentAccessorR4(cacheMock, component);

        // act
        ImmutableList<ICanonicalTypeAccessor> result = wrapper.getValueSet();

        // assert
        assertThat(result, contains(acc1, acc2));
        verify(cacheMock).getAccessor(v1, ICanonicalTypeAccessor.class);
        verify(cacheMock).getAccessor(v2, ICanonicalTypeAccessor.class);
        verifyNoMoreInteractions(cacheMock);
    }

    @Test
    public void getValueSet_returnsEmptyList_whenNoValueSetUrisPresent() {
        // arrange – component without any valueSet entries
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();

        ConceptSetComponentAccessorR4 wrapper =
                new ConceptSetComponentAccessorR4(cacheMock, component);

        // act
        ImmutableList<ICanonicalTypeAccessor> result = wrapper.getValueSet();

        // assert
        assertTrue(result.isEmpty());
        verifyZeroInteractions(cacheMock);
    }

    /*** Additional sanity checks ***/

    @Test
    public void constructor_storesComponentAndCacheCorrectly() {
        // arrange
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        component.setSystem("http://snomed.info/sct");

        // act
        ConceptSetComponentAccessorR4 accessor =
                new ConceptSetComponentAccessorR4(cacheMock, component);

        // assert – indirect check via getSystem()
        assertThat(accessor.getSystem(), is(Optional.of("http://snomed.info/sct")));
    }

    @Test
    public void getConcept_usesImmutableListImplementation() {
        // arrange – single concept
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        ValueSet.ConceptReferenceComponent concept = component.addConcept()
                .setCode("001")
                .setDisplay("Test");

        IConceptReferenceComponentAccessor dummy = mock(IConceptReferenceComponentAccessor.class);
        when(cacheMock.getAccessor(concept, IConceptReferenceComponentAccessor.class))
                .thenReturn(dummy);

        ConceptSetComponentAccessorR4 wrapper =
                new ConceptSetComponentAccessorR4(cacheMock, component);

        // act
        ImmutableList<IConceptReferenceComponentAccessor> result = wrapper.getConcept();

        // assert – the returned list must be an ImmutableList (cannot be modified)
        assertThat(result, instanceOf(ImmutableList.class));
        try {
            result.add(dummy);
            fail("ImmutableList should not allow add()");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}

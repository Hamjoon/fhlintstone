package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.junit.Before;
import org.junit.Test;
import java.util.Optional;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

public class ConceptSetComponentAccessorR4BTest {

    private IAccessorCache cache;
    private ConceptSetComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        // a fresh mock cache for each test
        cache = mock(IAccessorCache.class);
    }

    @Test
    public void testGetSystem_whenSystemIsSet_returnsOptionalWithValue() {
        // arrange
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        component.setSystem("http://loinc.org");
        accessor = new ConceptSetComponentAccessorR4B(cache, component);

        // act
        Optional<String> result = accessor.getSystem();

        // assert
        assertTrue("System should be present", result.isPresent());
        assertEquals("http://loinc.org", result.get());
    }

    @Test
    public void testGetSystem_whenSystemIsNotSet_returnsEmptyOptional() {
        // arrange
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        // do NOT set system
        accessor = new ConceptSetComponentAccessorR4B(cache, component);

        // act
        Optional<String> result = accessor.getSystem();

        // assert
        assertFalse("System should be absent", result.isPresent());
    }

    @Test
    public void testGetConcept_mapsEachConceptThroughCache() {
        // arrange
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();

        // two concept references
        ValueSet.ConceptReferenceComponent concept1 = new ValueSet.ConceptReferenceComponent();
        concept1.setCode("1234");
        ValueSet.ConceptReferenceComponent concept2 = new ValueSet.ConceptReferenceComponent();
        concept2.setCode("5678");

        component.addConcept(concept1);
        component.addConcept(concept2);

        // mock accessors returned by cache
        IConceptReferenceComponentAccessor acc1 = mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor acc2 = mock(IConceptReferenceComponentAccessor.class);

        when(cache.getAccessor(eq(concept1), eq(IConceptReferenceComponentAccessor.class))).thenReturn(acc1);
        when(cache.getAccessor(eq(concept2), eq(IConceptReferenceComponentAccessor.class))).thenReturn(acc2);

        accessor = new ConceptSetComponentAccessorR4B(cache, component);

        // act
        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        // assert
        assertThat(result, contains(acc1, acc2));
        // verify cache interaction
        verify(cache).getAccessor(eq(concept1), eq(IConceptReferenceComponentAccessor.class));
        verify(cache).getAccessor(eq(concept2), eq(IConceptReferenceComponentAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetFilter_mapsEachFilterThroughCache() {
        // arrange
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();

        // two filter components
        ValueSet.ConceptSetFilterComponent filter1 = new ValueSet.ConceptSetFilterComponent();
        filter1.setProperty("status");
        filter1.setOp(org.hl7.fhir.r4b.model.ValueSet.FilterOperator.EQUAL);
        filter1.setValue("active");

        ValueSet.ConceptSetFilterComponent filter2 = new ValueSet.ConceptSetFilterComponent();
        filter2.setProperty("category");
        filter2.setOp(org.hl7.fhir.r4b.model.ValueSet.FilterOperator.ISA);
        filter2.setValue("clinical");

        component.addFilter(filter1);
        component.addFilter(filter2);

        IConceptSetFilterComponentAccessor acc1 = mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor acc2 = mock(IConceptSetFilterComponentAccessor.class);

        when(cache.getAccessor(eq(filter1), eq(IConceptSetFilterComponentAccessor.class))).thenReturn(acc1);
        when(cache.getAccessor(eq(filter2), eq(IConceptSetFilterComponentAccessor.class))).thenReturn(acc2);

        accessor = new ConceptSetComponentAccessorR4B(cache, component);

        // act
        ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        // assert
        assertThat(result, contains(acc1, acc2));
        verify(cache).getAccessor(eq(filter1), eq(IConceptSetFilterComponentAccessor.class));
        verify(cache).getAccessor(eq(filter2), eq(IConceptSetFilterComponentAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetValueSet_mapsEachCanonicalThroughCache() {
        // arrange
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();

        // two canonical values
        CanonicalType vs1 = new CanonicalType("http://example.org/ValueSet/1");
        CanonicalType vs2 = new CanonicalType("http://example.org/ValueSet/2");

        component.addValueSet(vs1);
        component.addValueSet(vs2);

        ICanonicalTypeAccessor acc1 = mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor acc2 = mock(ICanonicalTypeAccessor.class);

        when(cache.getAccessor(eq(vs1), eq(ICanonicalTypeAccessor.class))).thenReturn(acc1);
        when(cache.getAccessor(eq(vs2), eq(ICanonicalTypeAccessor.class))).thenReturn(acc2);

        accessor = new ConceptSetComponentAccessorR4B(cache, component);

        // act
        ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();

        // assert
        assertThat(result, contains(acc1, acc2));
        verify(cache).getAccessor(eq(vs1), eq(ICanonicalTypeAccessor.class));
        verify(cache).getAccessor(eq(vs2), eq(ICanonicalTypeAccessor.class));
        verifyNoMoreInteractions(cache);
    }
}

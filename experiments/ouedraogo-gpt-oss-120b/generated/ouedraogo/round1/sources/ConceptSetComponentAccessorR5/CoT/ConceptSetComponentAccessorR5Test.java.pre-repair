package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ValueSet;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r5.model.Enumerations.FilterOperator;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

/**
 * Test suite for {@link ConceptSetComponentAccessorR5}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods and their basic expected behaviour.</li>
 *   <li>Edge cases such as empty collections and missing {@code system} value.</li>
 *   <li>Correct interaction with {@link IAccessorCache} to wrap model objects.</li>
 * </ul>
 */
public class ConceptSetComponentAccessorR5Test {

    private IAccessorCache cacheMock;

    @Before
    public void setUp() {
        // Mockito mock for the cache – used in every test.
        cacheMock = Mockito.mock(IAccessorCache.class);
    }

    /**
     * -----------------------------------------------------------------
     * Public methods of ConceptSetComponentAccessorR5 (extracted)
     * -----------------------------------------------------------------
     * ImmutableList<IConceptReferenceComponentAccessor> getConcept()
     * ImmutableList<IConceptSetFilterComponentAccessor> getFilter()
     * ImmutableList<ICanonicalTypeAccessor> getValueSet()
     * Optional<String> getSystem()
     */

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testGetConcept_ReturnsWrappedAccessors() {
        // arrange – create a component with a single concept reference
        ConceptSetComponent component = new ConceptSetComponent();
        ConceptReferenceComponent concept = component.addConcept();
        concept.setCode("code123");
        concept.setDisplay("display123");

        // mock accessor that the cache should return for the concept
        IConceptReferenceComponentAccessor conceptAccessorMock =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(cacheMock.getAccessor(concept, IConceptReferenceComponentAccessor.class))
                .thenReturn(conceptAccessorMock);

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cacheMock, component);

        // act
        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        // assert
        assertThat(result, is(notNullValue()));
        assertThat(result, hasSize(1));
        assertThat(result.get(0), is(sameInstance(conceptAccessorMock)));
    }

    @Test
    public void testGetConcept_EmptyList() {
        ConceptSetComponent component = new ConceptSetComponent(); // no concepts added
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cacheMock, component);

        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        assertThat(result, is(notNullValue()));
        assertThat(result, is(empty()));
    }

    @Test
    public void testGetFilter_ReturnsWrappedAccessors() {
        // arrange – component with a single filter
        ConceptSetComponent component = new ConceptSetComponent();
        ConceptSetFilterComponent filter = component.addFilter();
        filter.setProperty("status");
        filter.setOp(FilterOperator.EQUAL);
        filter.setValue("active");

        IConceptSetFilterComponentAccessor filterAccessorMock =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(cacheMock.getAccessor(filter, IConceptSetFilterComponentAccessor.class))
                .thenReturn(filterAccessorMock);

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cacheMock, component);

        // act
        ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        // assert
        assertThat(result, hasSize(1));
        assertThat(result.get(0), is(sameInstance(filterAccessorMock)));
    }

    @Test
    public void testGetFilter_EmptyList() {
        ConceptSetComponent component = new ConceptSetComponent(); // no filters
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cacheMock, component);

        ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        assertThat(result, is(empty()));
    }

    @Test
    public void testGetValueSet_ReturnsWrappedAccessors() {
        // arrange – component with a single valueSet URI
        ConceptSetComponent component = new ConceptSetComponent();
        component.addValueSet("http://example.org/valueset");

        // The underlying model object for a valueSet entry is a String (the URI)
        // In the real implementation the cache would wrap that String into an
        // ICanonicalTypeAccessor. We mimic that behaviour with a mock.
        ICanonicalTypeAccessor canonicalAccessorMock =
                Mockito.mock(ICanonicalTypeAccessor.class);
        // The cache receives the String URI as the modelObject.
        Mockito.when(cacheMock.getAccessor("http://example.org/valueset",
                ICanonicalTypeAccessor.class))
                .thenReturn(canonicalAccessorMock);

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cacheMock, component);

        // act
        ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();

        // assert
        assertThat(result, hasSize(1));
        assertThat(result.get(0), is(sameInstance(canonicalAccessorMock)));
    }

    @Test
    public void testGetValueSet_EmptyList() {
        ConceptSetComponent component = new ConceptSetComponent(); // no valueSet entries
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cacheMock, component);

        ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();

        assertThat(result, is(empty()));
    }

    @Test
    public void testGetSystem_Present() {
        ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem("http://example.org/system");

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cacheMock, component);

        Optional<String> system = accessor.getSystem();

        assertTrue(system.isPresent());
        assertEquals("http://example.org/system", system.get());
    }

    @Test
    public void testGetSystem_Absent() {
        ConceptSetComponent component = new ConceptSetComponent(); // system not set
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cacheMock, component);

        Optional<String> system = accessor.getSystem();

        assertFalse(system.isPresent());
    }

    // -----------------------------------------------------------------
    // Edge‑case / robustness tests
    // -----------------------------------------------------------------

    @Test
    public void testGetConcept_MultipleEntries_OrderPreserved() {
        ConceptSetComponent component = new ConceptSetComponent();
        ConceptReferenceComponent c1 = component.addConcept().setCode("c1");
        ConceptReferenceComponent c2 = component.addConcept().setCode("c2");
        ConceptReferenceComponent c3 = component.addConcept().setCode("c3");

        IConceptReferenceComponentAccessor a1 = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor a2 = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor a3 = Mockito.mock(IConceptReferenceComponentAccessor.class);

        Mockito.when(cacheMock.getAccessor(c1, IConceptReferenceComponentAccessor.class)).thenReturn(a1);
        Mockito.when(cacheMock.getAccessor(c2, IConceptReferenceComponentAccessor.class)).thenReturn(a2);
        Mockito.when(cacheMock.getAccessor(c3, IConceptReferenceComponentAccessor.class)).thenReturn(a3);

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cacheMock, component);

        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        assertThat(result, contains(a1, a2, a3));
    }

    @Test
    public void testGetFilter_MultipleEntries_OrderPreserved() {
        ConceptSetComponent component = new ConceptSetComponent();
        ConceptSetFilterComponent f1 = component.addFilter().setProperty("p1");
        ConceptSetFilterComponent f2 = component.addFilter().setProperty("p2");

        IConceptSetFilterComponentAccessor a1 = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor a2 = Mockito.mock(IConceptSetFilterComponentAccessor.class);

        Mockito.when(cacheMock.getAccessor(f1, IConceptSetFilterComponentAccessor.class)).thenReturn(a1);
        Mockito.when(cacheMock.getAccessor(f2, IConceptSetFilterComponentAccessor.class)).thenReturn(a2);

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cacheMock, component);

        ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        assertThat(result, contains(a1, a2));
    }

    @Test
    public void testGetValueSet_MultipleEntries_OrderPreserved() {
        ConceptSetComponent component = new ConceptSetComponent();
        component.addValueSet("urn:vs1");
        component.addValueSet("urn:vs2");

        ICanonicalTypeAccessor a1 = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor a2 = Mockito.mock(ICanonicalTypeAccessor.class);

        Mockito.when(cacheMock.getAccessor("urn:vs1", ICanonicalTypeAccessor.class)).thenReturn(a1);
        Mockito.when(cacheMock.getAccessor("urn:vs2", ICanonicalTypeAccessor.class)).thenReturn(a2);

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cacheMock, component);

        ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();

        assertThat(result, contains(a1, a2));
    }

    @Test
    public void testGetSystem_EmptyStringTreatedAsPresent() {
        // According to the FHIR model, an empty string still counts as a set value.
        ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem("");

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(cacheMock, component);

        Optional<String> system = accessor.getSystem();

        // The accessor mirrors the underlying model: it will return Optional.of("")
        assertTrue(system.isPresent());
        assertEquals("", system.get());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullCache_ThrowsNPE() {
        // The super‑class does not guard against a null cache, so we expect NPE
        new ConceptSetComponentAccessorR5(null, new ConceptSetComponent());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullComponent_ThrowsNPE() {
        new ConceptSetComponentAccessorR5(cacheMock, null);
    }
}

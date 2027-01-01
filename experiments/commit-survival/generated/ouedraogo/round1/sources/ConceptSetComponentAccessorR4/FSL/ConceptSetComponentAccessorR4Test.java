package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;

public class ConceptSetComponentAccessorR4Test {

    private static final String SYSTEM = "http://example.com/fhir/ValueSet/system";

    private IAccessorCache cache;
    private ConceptSetComponent component;
    private ConceptSetComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        component = new ConceptSetComponent();
        accessor = new ConceptSetComponentAccessorR4(cache, component);
    }

    private static ConceptSetComponent.ConceptComponent newConcept(String text) {
        ConceptSetComponent.ConceptComponent concept = new ConceptSetComponent.ConceptComponent();
        CodeableConcept code = new CodeableConcept();
        code.setText(text);
        concept.setCode(code);
        return concept;
    }

    private static ConceptSetComponent.FilterComponent newFilter(String property, String value) {
        ConceptSetComponent.FilterComponent filter = new ConceptSetComponent.FilterComponent();
        filter.setProperty(property);
        filter.setValue(value);
        return filter;
    }

    private static CanonicalType newCanonical(String value) {
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(value);
        return canonicalType;
    }

    @Test
    public void testIsConceptSetComponentAccessor() {
        assertTrue(accessor instanceof IConceptSetComponentAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
    }

    @Test
    public void testGetSystemWithoutSystem() {
        assertFalse(component.hasSystem());

        Optional<String> system = accessor.getSystem();

        assertNotNull(system);
        assertFalse(system.isPresent());
        assertEquals(Optional.empty(), accessor.getSystem());
    }

    @Test
    public void testGetSystemWithSystem() {
        component.setSystem(SYSTEM);
        assertTrue(component.hasSystem());

        Optional<String> system = accessor.getSystem();

        assertNotNull(system);
        assertTrue(system.isPresent());
        assertEquals(SYSTEM, system.get());
        assertEquals(Optional.of(SYSTEM), accessor.getSystem());
    }

    @Test
    public void testGetConceptWithoutConcepts() {
        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertNotNull(concepts);
        assertTrue(concepts.isEmpty());
        assertThat(concepts, Matchers.empty());
    }

    @Test
    public void testGetConcept() {
        ConceptSetComponent.ConceptComponent concept1 = newConcept("code-1");
        ConceptSetComponent.ConceptComponent concept2 = newConcept("code-2");
        component.getConcept().add(concept1);
        component.getConcept().add(concept2);

        IConceptReferenceComponentAccessor conceptAccessor1 =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor conceptAccessor2 =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class))
                .thenReturn(conceptAccessor1);
        Mockito.when(cache.getAccessor(concept2, IConceptReferenceComponentAccessor.class))
                .thenReturn(conceptAccessor2);

        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertThat(result, Matchers.contains(conceptAccessor1, conceptAccessor2));
        assertEquals(conceptAccessor1, result.get(0));
        assertEquals(conceptAccessor2, result.get(1));

        Mockito.verify(cache).getAccessor(concept1, IConceptReferenceComponentAccessor.class);
        Mockito.verify(cache).getAccessor(concept2, IConceptReferenceComponentAccessor.class);
    }

    @Test
    public void testGetConceptWithSingleConcept() {
        ConceptSetComponent.ConceptComponent concept = newConcept("only");
        component.getConcept().add(concept);

        IConceptReferenceComponentAccessor conceptAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(cache.getAccessor(concept, IConceptReferenceComponentAccessor.class))
                .thenReturn(conceptAccessor);

        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        assertEquals(1, result.size());
        assertEquals(conceptAccessor, result.get(0));
    }

    @Test
    public void testGetFilterWithoutFilters() {
        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

        assertNotNull(filters);
        assertTrue(filters.isEmpty());
        assertThat(filters, Matchers.empty());
    }

    @Test
    public void testGetFilter() {
        ConceptSetComponent.FilterComponent filter1 = newFilter("concept.code", "code-1");
        ConceptSetComponent.FilterComponent filter2 = newFilter("concept.display", "display-2");
        component.getFilter().add(filter1);
        component.getFilter().add(filter2);

        IConceptSetFilterComponentAccessor filterAccessor1 =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor filterAccessor2 =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(cache.getAccessor(filter1, IConceptSetFilterComponentAccessor.class))
                .thenReturn(filterAccessor1);
        Mockito.when(cache.getAccessor(filter2, IConceptSetFilterComponentAccessor.class))
                .thenReturn(filterAccessor2);

        ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertThat(result, Matchers.contains(filterAccessor1, filterAccessor2));

        Mockito.verify(cache).getAccessor(filter1, IConceptSetFilterComponentAccessor.class);
        Mockito.verify(cache).getAccessor(filter2, IConceptSetFilterComponentAccessor.class);
    }

    @Test
    public void testGetValueSetWithoutValueSets() {
        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertNotNull(valueSets);
        assertTrue(valueSets.isEmpty());
        assertThat(valueSets, Matchers.empty());
    }

    @Test
    public void testGetValueSet() {
        CanonicalType valueSet1 = newCanonical("ValueSet/example-1");
        CanonicalType valueSet2 = newCanonical("ValueSet/example-2");
        component.getValueSet().add(valueSet1);
        component.getValueSet().add(valueSet2);

        ICanonicalTypeAccessor valueSetAccessor1 = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor valueSetAccessor2 = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(valueSet1, ICanonicalTypeAccessor.class))
                .thenReturn(valueSetAccessor1);
        Mockito.when(cache.getAccessor(valueSet2, ICanonicalTypeAccessor.class))
                .thenReturn(valueSetAccessor2);

        ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertThat(result, Matchers.contains(valueSetAccessor1, valueSetAccessor2));

        Mockito.verify(cache).getAccessor(valueSet1, ICanonicalTypeAccessor.class);
        Mockito.verify(cache).getAccessor(valueSet2, ICanonicalTypeAccessor.class);
    }

    @Test
    public void testGetAllFromPopulatedComponent() {
        component.setSystem(SYSTEM);
        ConceptSetComponent.ConceptComponent concept = newConcept("code");
        ConceptSetComponent.FilterComponent filter = newFilter("concept.code", "code");
        CanonicalType valueSet = newCanonical("ValueSet/example");
        component.getConcept().add(concept);
        component.getFilter().add(filter);
        component.getValueSet().add(valueSet);

        IConceptReferenceComponentAccessor conceptAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptSetFilterComponentAccessor filterAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        ICanonicalTypeAccessor valueSetAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(concept, IConceptReferenceComponentAccessor.class))
                .thenReturn(conceptAccessor);
        Mockito.when(cache.getAccessor(filter, IConceptSetFilterComponentAccessor.class))
                .thenReturn(filterAccessor);
        Mockito.when(cache.getAccessor(valueSet, ICanonicalTypeAccessor.class))
                .thenReturn(valueSetAccessor);

        assertEquals(Optional.of(SYSTEM), accessor.getSystem());
        assertThat(accessor.getConcept(), Matchers.contains(conceptAccessor));
        assertThat(accessor.getFilter(), Matchers.contains(filterAccessor));
        assertThat(accessor.getValueSet(), Matchers.contains(valueSetAccessor));
    }

    @Test
    public void testEqualsAndHashCode() {
        ConceptSetComponent otherComponent = new ConceptSetComponent();
        otherComponent.setSystem(SYSTEM);
        ConceptSetComponentAccessorR4 otherAccessor =
                new ConceptSetComponentAccessorR4(cache, otherComponent);

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "not an accessor");
        assertNotEquals(accessor, otherAccessor);
    }
}

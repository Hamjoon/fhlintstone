package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Optional;

import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;

/**
 * Tests for {@link ConceptSetComponentAccessorR5}.
 */
public class ConceptSetComponentAccessorR5Test {

    private static final String SYSTEM = "http://www.example.org/ValueSet/example";

    /**
     * Creates an accessor for the given component using a (mock) accessor cache.
     *
     * @param component the component to wrap
     * @return a new accessor
     */
    private static ConceptSetComponentAccessorR5 accessorOf(final ConceptSetComponent component) {
        return new ConceptSetComponentAccessorR5(Mockito.mock(IAccessorCache.class), component);
    }

    @Test
    public void testIsAConceptSetComponentAccessor() {
        final ConceptSetComponent component = new ConceptSetComponent();
        final ConceptSetComponentAccessorR5 accessor = accessorOf(component);

        assertTrue(accessor instanceof IConceptSetComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof ConceptSetComponentAccessorR5);
    }

    @Test
    public void testGetSystemWithoutSystemReturnsEmptyOptional() {
        final ConceptSetComponent component = new ConceptSetComponent();
        assertFalse(component.hasSystem());

        final ConceptSetComponentAccessorR5 accessor = accessorOf(component);

        final Optional<String> system = accessor.getSystem();
        assertFalse(system.isPresent());
        assertEquals(Optional.<String>empty(), system);
    }

    @Test
    public void testGetSystemWithSystemReturnsOptionalOfSystem() {
        final ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem(SYSTEM);
        assertTrue(component.hasSystem());

        final ConceptSetComponentAccessorR5 accessor = accessorOf(component);

        final Optional<String> system = accessor.getSystem();
        assertTrue(system.isPresent());
        assertEquals(SYSTEM, system.get());
        assertEquals(Optional.of(SYSTEM), system);
    }

    @Test
    public void testGetSystemReflectsChangesOfWrappedComponent() {
        final ConceptSetComponent component = new ConceptSetComponent();
        final ConceptSetComponentAccessorR5 accessor = accessorOf(component);

        assertEquals(Optional.<String>empty(), accessor.getSystem());

        component.setSystem(SYSTEM);
        assertEquals(Optional.of(SYSTEM), accessor.getSystem());

        component.setSystem(null);
        assertEquals(Optional.<String>empty(), accessor.getSystem());
    }

    @Test
    public void testGetConceptWithoutConceptsReturnsEmptyList() {
        final ConceptSetComponent component = new ConceptSetComponent();
        final ConceptSetComponentAccessorR5 accessor = accessorOf(component);

        final ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertTrue(concepts.isEmpty());
        assertEquals(0, concepts.size());
        assertEquals(ImmutableList.of(), concepts);
        // repeated calls are stable
        assertEquals(concepts, accessor.getConcept());
    }

    @Test
    public void testGetFilterWithoutFiltersReturnsEmptyList() {
        final ConceptSetComponent component = new ConceptSetComponent();
        final ConceptSetComponentAccessorR5 accessor = accessorOf(component);

        final ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

        assertTrue(filters.isEmpty());
        assertEquals(0, filters.size());
        assertEquals(ImmutableList.of(), filters);
        assertEquals(filters, accessor.getFilter());
    }

    @Test
    public void testGetValueSetWithoutValueSetsReturnsEmptyList() {
        final ConceptSetComponent component = new ConceptSetComponent();
        final ConceptSetComponentAccessorR5 accessor = accessorOf(component);

        final ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertTrue(valueSets.isEmpty());
        assertEquals(0, valueSets.size());
        assertEquals(ImmutableList.of(), valueSets);
        assertEquals(valueSets, accessor.getValueSet());
    }

    @Test
    public void testEmptyComponentsStillReturnEmptyListsWhenSystemIsSet() {
        final ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem(SYSTEM);

        final ConceptSetComponentAccessorR5 accessor = accessorOf(component);

        assertEquals(Optional.of(SYSTEM), accessor.getSystem());
        assertTrue(accessor.getConcept().isEmpty());
        assertTrue(accessor.getFilter().isEmpty());
        assertTrue(accessor.getValueSet().isEmpty());
    }

    @Test
    public void testReturnedListsAreImmutable() {
        final ConceptSetComponentAccessorR5 accessor = accessorOf(new ConceptSetComponent());

        try {
            accessor.getConcept().add(null);
            fail("Expected an UnsupportedOperationException when modifying the concept list.");
        } catch (final UnsupportedOperationException e) {
            // expected
        }

        try {
            accessor.getFilter().add(null);
            fail("Expected an UnsupportedOperationException when modifying the filter list.");
        } catch (final UnsupportedOperationException e) {
            // expected
        }

        try {
            accessor.getValueSet().add(null);
            fail("Expected an UnsupportedOperationException when modifying the valueSet list.");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
    }
}

package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.model.FilterOperator;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent.FilterOperator;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;
import java.util.EnumMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConceptSetFilterComponentAccessorR4Test {

    /** A very small stub of {@link IAccessorCache} that satisfies the constructor requirements.
     *  All methods simply return {@code null} because the accessor under test does not use the
     *  cache for the behaviour we are verifying. */
    private static class DummyAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = new DummyAccessorCache();
    }

    /** Helper that creates a fresh accessor wrapping the supplied filter component. */
    private ConceptSetFilterComponentAccessorR4 accessorFor(ConceptSetFilterComponent filter) {
        return new ConceptSetFilterComponentAccessorR4(cache, filter);
    }

    @Test
    public void testGetOpWhenNotSetReturnsEmpty() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        // ensure the op is not set
        filter.setOp(null); // explicitly clear any default
        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("Expected empty Optional when op is not set", result.isPresent());
    }

    @Test
    public void testGetOpWhenSetToNullEnumReturnsEmpty() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        // The FHIR enum defines a special constant NULL – we set it explicitly.
        filter.setOp(FilterOperator.NULL);
        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("Expected empty Optional when op is the enum constant NULL", result.isPresent());
    }

    @Test
    public void testGetOpMapsAllSupportedOperators() {
        // Mapping from the FHIR enum to the accessor's FilterOperator enum
        Map<FilterOperator, FilterOperator> mapping = new EnumMap<>(FilterOperator.class);
        mapping.put(FilterOperator.EQUAL, FilterOperator.EQUAL);
        mapping.put(FilterOperator.ISA, FilterOperator.ISA);
        mapping.put(FilterOperator.DESCENDENTOF, FilterOperator.DESCENDENTOF);
        mapping.put(FilterOperator.ISNOTA, FilterOperator.ISNOTA);
        mapping.put(FilterOperator.REGEX, FilterOperator.REGEX);
        mapping.put(FilterOperator.IN, FilterOperator.IN);
        mapping.put(FilterOperator.NOTIN, FilterOperator.NOTIN);
        mapping.put(FilterOperator.GENERALIZES, FilterOperator.GENERALIZES);
        mapping.put(FilterOperator.EXISTS, FilterOperator.EXISTS);
        // Note: CHILDOF, DESCENDENTLEAF are not part of the switch in the source code,
        // they will fall through to the default (compile‑time error) – they are therefore
        // not included in this test.

        for (Map.Entry<FilterOperator, FilterOperator> entry : mapping.entrySet()) {
            ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
            filter.setOp(entry.getKey());
            ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

            Optional<FilterOperator> op = accessor.getOp();
            assertTrue("Expected op to be present for enum " + entry.getKey(), op.isPresent());
            assertEquals("Mapping mismatch for enum " + entry.getKey(),
                    entry.getValue(), op.get());
        }
    }

    @Test
    public void testGetPropertyWhenSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        String property = "system";
        filter.setProperty(property);
        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        Optional<String> result = accessor.getProperty();
        assertTrue(result.isPresent());
        assertEquals(property, result.get());
    }

    @Test
    public void testGetPropertyWhenNotSetReturnsEmpty() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        // Ensure property is cleared
        filter.setProperty(null);
        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        Optional<String> result = accessor.getProperty();
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetValueWhenSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        String value = "http://loinc.org";
        filter.setValue(value);
        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        Optional<String> result = accessor.getValue();
        assertTrue(result.isPresent());
        assertEquals(value, result.get());
    }

    @Test
    public void testGetValueWhenNotSetReturnsEmpty() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        // Ensure value is cleared
        filter.setValue(null);
        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        Optional<String> result = accessor.getValue();
        assertFalse(result.isPresent());
    }

    @Test
    public void testCombinedScenario() {
        // Build a filter with all fields set to verify that the accessor returns each correctly.
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(FilterOperator.IN);
        filter.setProperty("code");
        filter.setValue("12345-6");

        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.IN)));
        assertThat(accessor.getProperty(), is(Optional.of("code")));
        assertThat(accessor.getValue(), is(Optional.of("12345-6")));
    }
}

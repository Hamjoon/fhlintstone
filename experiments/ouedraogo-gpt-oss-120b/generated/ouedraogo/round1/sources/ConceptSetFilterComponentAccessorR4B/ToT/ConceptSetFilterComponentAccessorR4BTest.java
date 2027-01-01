package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent.FilterOperator as FhirFilterOperator;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptSetFilterComponentAccessorR4BTest {

    /** Simple stub implementation of {@link IAccessorCache} – the accessor under test never uses the cache,
     *  therefore a no‑op implementation is sufficient. */
    private static class DummyCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache cache = new DummyCache();

    /** Helper that creates a fresh {@link ConceptSetFilterComponent} wrapped by the accessor under test. */
    private ConceptSetFilterComponentAccessorR4B wrap(ConceptSetFilterComponent filter) {
        return new ConceptSetFilterComponentAccessorR4B(cache, filter);
    }

    /* -------------------------------------------------
     *  Tests for getOp()
     * ------------------------------------------------- */

    @Test
    public void getOp_returnsEmpty_whenFilterHasNoOp() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // no op set
        ConceptSetFilterComponentAccessorR4B accessor = wrap(filter);

        Optional<FilterOperator> result = accessor.getOp();

        assertFalse("Expected empty Optional when filter has no operator", result.isPresent());
    }

    @Test
    public void getOp_returnsEmpty_whenFilterOpIsNULL() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(FhirFilterOperator.NULL); // explicit NULL value
        ConceptSetFilterComponentAccessorR4B accessor = wrap(filter);

        Optional<FilterOperator> result = accessor.getOp();

        assertFalse("Expected empty Optional when filter operator is NULL", result.isPresent());
    }

    @Test
    public void getOp_mapsAllSupportedOperators_correctly() {
        // Mapping table – key: FHIR enum, value: our enum
        java.util.Map<FhirFilterOperator, FilterOperator> mapping = java.util.Map.of(
                FhirFilterOperator.EQUAL, FilterOperator.EQUAL,
                FhirFilterOperator.ISA, FilterOperator.ISA,
                FhirFilterOperator.DESCENDENTOF, FilterOperator.DESCENDENTOF,
                FhirFilterOperator.ISNOTA, FilterOperator.ISNOTA,
                FhirFilterOperator.REGEX, FilterOperator.REGEX,
                FhirFilterOperator.IN, FilterOperator.IN,
                FhirFilterOperator.NOTIN, FilterOperator.NOTIN,
                FhirFilterOperator.GENERALIZES, FilterOperator.GENERALIZES,
                FhirFilterOperator.EXISTS, FilterOperator.EXISTS
        );

        for (var entry : mapping.entrySet()) {
            ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
            filter.setOp(entry.getKey()); // set the FHIR operator
            ConceptSetFilterComponentAccessorR4B accessor = wrap(filter);

            Optional<FilterOperator> result = accessor.getOp();

            assertTrue("Optional should be present for operator " + entry.getKey(), result.isPresent());
            assertEquals("Mapped operator mismatch for " + entry.getKey(),
                    entry.getValue(), result.get());
        }
    }

    /* -------------------------------------------------
     *  Tests for getProperty()
     * ------------------------------------------------- */

    @Test
    public void getProperty_returnsEmpty_whenNoPropertySet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // property not set
        ConceptSetFilterComponentAccessorR4B accessor = wrap(filter);

        Optional<String> result = accessor.getProperty();

        assertFalse("Expected empty Optional when property is not set", result.isPresent());
    }

    @Test
    public void getProperty_returnsValue_whenPropertyIsSet() {
        final String expected = "system";
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty(expected);
        ConceptSetFilterComponentAccessorR4B accessor = wrap(filter);

        Optional<String> result = accessor.getProperty();

        assertTrue("Expected property to be present", result.isPresent());
        assertEquals("Property value mismatch", expected, result.get());
    }

    /* -------------------------------------------------
     *  Tests for getValue()
     * ------------------------------------------------- */

    @Test
    public void getValue_returnsEmpty_whenNoValueSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // value not set
        ConceptSetFilterComponentAccessorR4B accessor = wrap(filter);

        Optional<String> result = accessor.getValue();

        assertFalse("Expected empty Optional when value is not set", result.isPresent());
    }

    @Test
    public void getValue_returnsValue_whenValueIsSet() {
        final String expected = "12345";
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue(expected);
        ConceptSetFilterComponentAccessorR4B accessor = wrap(filter);

        Optional<String> result = accessor.getValue();

        assertTrue("Expected value to be present", result.isPresent());
        assertEquals("Value mismatch", expected, result.get());
    }

    /* -------------------------------------------------
     *  Combined scenario – ensure the accessor does not
     *  interfere between the three getters.
     * ------------------------------------------------- */

    @Test
    public void accessor_handlesAllFieldsTogether() {
        final String property = "code";
        final String value = "ABC";
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(FhirFilterOperator.EQUAL);
        filter.setProperty(property);
        filter.setValue(value);
        ConceptSetFilterComponentAccessorR4B accessor = wrap(filter);

        // op
        Optional<FilterOperator> opOpt = accessor.getOp();
        assertTrue(opOpt.isPresent());
        assertEquals(FilterOperator.EQUAL, opOpt.get());

        // property
        Optional<String> propOpt = accessor.getProperty();
        assertTrue(propOpt.isPresent());
        assertEquals(property, propOpt.get());

        // value
        Optional<String> valueOpt = accessor.getValue();
        assertTrue(valueOpt.isPresent());
        assertEquals(value, valueOpt.get());
    }
}

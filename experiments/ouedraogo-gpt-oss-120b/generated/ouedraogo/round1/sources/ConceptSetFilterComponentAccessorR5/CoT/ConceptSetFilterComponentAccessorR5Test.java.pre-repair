package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r5.model.ValueSet.FilterOperator as FhirFilterOperator;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptSetFilterComponentAccessorR5Test {

    /* ----------------------------------------------------------------------
     * Helper – creates an accessor with the supplied values.
     * ---------------------------------------------------------------------- */
    private ConceptSetFilterComponentAccessorR5 buildAccessor(
            FhirFilterOperator op, String property, String value) {

        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();

        if (op != null) {
            filter.setOp(op);
        }
        if (property != null) {
            filter.setProperty(property);
        }
        if (value != null) {
            filter.setValue(value);
        }

        IAccessorCache mockCache = Mockito.mock(IAccessorCache.class);
        return new ConceptSetFilterComponentAccessorR5(mockCache, filter);
    }

    /* ----------------------------------------------------------------------
     * Public methods of ConceptSetFilterComponentAccessorR5
     *
     * 1) public ConceptSetFilterComponentAccessorR5(IAccessorCache cache,
     *                                              ConceptSetFilterComponent filter)
     * 2) public Optional<FilterOperator> getOp()
     * 3) public Optional<String> getProperty()
     * 4) public Optional<String> getValue()
     * ---------------------------------------------------------------------- */

    /* -------------------  getOp() basic functionality ------------------- */

    @Test
    public void testGetOp_whenOpIsNotSet_returnsEmpty() {
        ConceptSetFilterComponentAccessorR5 accessor = buildAccessor(null, null, null);
        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("Expected empty Optional when op is not set", result.isPresent());
    }

    @Test
    public void testGetOp_whenOpIsNullEnum_returnsEmpty() {
        ConceptSetFilterComponentAccessorR5 accessor = buildAccessor(FhirFilterOperator.NULL, null, null);
        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("Expected empty Optional when op is NULL enum", result.isPresent());
    }

    @Test
    public void testGetOp_mapsAllFhirOperatorsToAccessorEnum() {
        for (FhirFilterOperator fhirOp : FhirFilterOperator.values()) {
            if (fhirOp == FhirFilterOperator.NULL) {
                // NULL is handled separately – we test it in its own test.
                continue;
            }
            ConceptSetFilterComponentAccessorR5 accessor = buildAccessor(fhirOp, null, null);
            Optional<FilterOperator> opt = accessor.getOp();
            assertTrue("Expected op to be present for FHIR operator " + fhirOp, opt.isPresent());

            // The accessor enum has the same name as the FHIR enum.
            FilterOperator expected = FilterOperator.valueOf(fhirOp.name());
            assertEquals("Mapping mismatch for operator " + fhirOp, expected, opt.get());
        }
    }

    /* -------------------  getProperty() basic functionality ------------------- */

    @Test
    public void testGetProperty_whenPropertyIsSet_returnsValue() {
        String prop = "system";
        ConceptSetFilterComponentAccessorR5 accessor = buildAccessor(null, prop, null);
        Optional<String> result = accessor.getProperty();
        assertTrue(result.isPresent());
        assertEquals(prop, result.get());
    }

    @Test
    public void testGetProperty_whenNotSet_returnsEmpty() {
        ConceptSetFilterComponentAccessorR5 accessor = buildAccessor(null, null, null);
        Optional<String> result = accessor.getProperty();
        assertFalse(result.isPresent());
    }

    /* -------------------  getValue() basic functionality ------------------- */

    @Test
    public void testGetValue_whenValueIsSet_returnsValue() {
        String val = "12345";
        ConceptSetFilterComponentAccessorR5 accessor = buildAccessor(null, null, val);
        Optional<String> result = accessor.getValue();
        assertTrue(result.isPresent());
        assertEquals(val, result.get());
    }

    @Test
    public void testGetValue_whenNotSet_returnsEmpty() {
        ConceptSetFilterComponentAccessorR5 accessor = buildAccessor(null, null, null);
        Optional<String> result = accessor.getValue();
        assertFalse(result.isPresent());
    }

    /* -------------------  Edge cases & combined scenarios ------------------- */

    @Test
    public void testCombinedFields_allPresent() {
        String prop = "code";
        String val = "A01";
        FhirFilterOperator fhirOp = FhirFilterOperator.EQUAL;

        ConceptSetFilterComponentAccessorR5 accessor = buildAccessor(fhirOp, prop, val);

        // op
        Optional<FilterOperator> opOpt = accessor.getOp();
        assertTrue(opOpt.isPresent());
        assertEquals(FilterOperator.EQUAL, opOpt.get());

        // property
        Optional<String> propOpt = accessor.getProperty();
        assertTrue(propOpt.isPresent());
        assertEquals(prop, propOpt.get());

        // value
        Optional<String> valOpt = accessor.getValue();
        assertTrue(valOpt.isPresent());
        assertEquals(val, valOpt.get());
    }

    @Test
    public void testConstructor_acceptsNullCache_withoutThrowing() {
        // The accessor does not use the cache in the methods we test,
        // so passing null should not cause NPE in our scope.
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(FhirFilterOperator.ISA);
        ConceptSetFilterComponentAccessorR5 accessor = new ConceptSetFilterComponentAccessorR5(null, filter);
        Optional<FilterOperator> result = accessor.getOp();
        assertTrue(result.isPresent());
        assertEquals(FilterOperator.ISA, result.get());
    }
}

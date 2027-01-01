package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptSetFilterComponentAccessorR4Test {

    /** a dummy cache – the accessor hierarchy does not use it for the methods we test */
    private final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

    /* ----------------------------------------------------------------------
     * Helper to create the accessor under test
     * ---------------------------------------------------------------------- */
    private ConceptSetFilterComponentAccessorR4 newAccessor(ConceptSetFilterComponent filter) {
        return new ConceptSetFilterComponentAccessorR4(cache, filter);
    }

    /* ----------------------------------------------------------------------
     * Tests for getOp()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetOpWhenOpIsPresent() {
        // test a representative subset of the enum values
        for (ValueSet.FilterOperator fhirOp : new ValueSet.FilterOperator[]{
                ValueSet.FilterOperator.EQUAL,
                ValueSet.FilterOperator.ISA,
                ValueSet.FilterOperator.DESCENDENTOF,
                ValueSet.FilterOperator.EXISTS}) {

            ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
            filter.setOp(fhirOp);          // sets the underlying FHIR enum
            ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

            Optional<FilterOperator> result = accessor.getOp();
            assertTrue("Expected op to be present for " + fhirOp, result.isPresent());

            // map the FHIR enum to the accessor‑layer enum – the mapping is 1‑to‑1
            FilterOperator expected = FilterOperator.valueOf(fhirOp.name());
            assertEquals(expected, result.get());
        }
    }

    @Test
    public void testGetOpWhenOpIsAbsent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // no op set
        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("Expected empty Optional when op is not set", result.isPresent());
    }

    @Test
    public void testGetOpWhenOpIsNullEnum() {
        // The FHIR enum defines a special NULL value; the accessor should return empty.
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ValueSet.FilterOperator.NULL);
        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("Expected empty Optional when op is NULL enum value", result.isPresent());
    }

    /* ----------------------------------------------------------------------
     * Tests for getProperty()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetPropertyWhenPresent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("system");
        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        Optional<String> result = accessor.getProperty();
        assertTrue(result.isPresent());
        assertEquals("system", result.get());
    }

    @Test
    public void testGetPropertyWhenAbsent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // no property
        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        Optional<String> result = accessor.getProperty();
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetPropertyWhenEmptyString() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("");                 // explicitly set to empty string
        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        Optional<String> result = accessor.getProperty();
        assertTrue("Empty string is still a present value", result.isPresent());
        assertEquals("", result.get());
    }

    /* ----------------------------------------------------------------------
     * Tests for getValue()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetValueWhenPresent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("12345");
        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        Optional<String> result = accessor.getValue();
        assertTrue(result.isPresent());
        assertEquals("12345", result.get());
    }

    @Test
    public void testGetValueWhenAbsent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // no value
        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        Optional<String> result = accessor.getValue();
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetValueWhenEmptyString() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("");                    // explicitly set to empty string
        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        Optional<String> result = accessor.getValue();
        assertTrue("Empty string should be returned as present", result.isPresent());
        assertEquals("", result.get());
    }
}

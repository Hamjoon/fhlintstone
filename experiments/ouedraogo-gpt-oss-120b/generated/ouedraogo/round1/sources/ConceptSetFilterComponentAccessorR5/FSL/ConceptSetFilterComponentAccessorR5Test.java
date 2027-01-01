package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.model.FilterOperator;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ValueSet;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptSetFilterComponentAccessorR5Test {

    // Helper to create the accessor under test
    private ConceptSetFilterComponentAccessorR5 createAccessor(ConceptSetFilterComponent filter) {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        return new ConceptSetFilterComponentAccessorR5(cache, filter);
    }

    @Test
    public void testGetOp_MappedValues() {
        // iterate over all enum values except NULL – they have a direct mapping
        for (ValueSet.FilterOperator fhirOp : ValueSet.FilterOperator.values()) {
            ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
            filter.setOp(fhirOp);
            ConceptSetFilterComponentAccessorR5 accessor = createAccessor(filter);

            Optional<FilterOperator> result = accessor.getOp();

            if (fhirOp == ValueSet.FilterOperator.NULL) {
                // NULL maps to empty Optional
                assertFalse("NULL should map to empty Optional", result.isPresent());
            } else {
                assertTrue("Expected a present Optional for FHIR op " + fhirOp, result.isPresent());

                // The accessor's FilterOperator enum has the same constant names
                FilterOperator expected = FilterOperator.valueOf(fhirOp.name());
                assertEquals("Mapping mismatch for FHIR op " + fhirOp, expected, result.get());
            }
        }
    }

    @Test
    public void testGetOp_NoOpSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        // Do NOT call setOp – hasOp() will be false
        ConceptSetFilterComponentAccessorR5 accessor = createAccessor(filter);

        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("When hasOp() is false, getOp() must return empty Optional", result.isPresent());
    }

    @Test
    public void testGetProperty_Present() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("myProperty");
        ConceptSetFilterComponentAccessorR5 accessor = createAccessor(filter);

        Optional<String> prop = accessor.getProperty();
        assertTrue("Property should be present", prop.isPresent());
        assertEquals("myProperty", prop.get());
    }

    @Test
    public void testGetProperty_Absent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        // No property set
        ConceptSetFilterComponentAccessorR5 accessor = createAccessor(filter);

        Optional<String> prop = accessor.getProperty();
        assertFalse("When property is not set, getProperty() must return empty Optional", prop.isPresent());
    }

    @Test
    public void testGetValue_Present() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("someValue");
        ConceptSetFilterComponentAccessorR5 accessor = createAccessor(filter);

        Optional<String> val = accessor.getValue();
        assertTrue("Value should be present", val.isPresent());
        assertEquals("someValue", val.get());
    }

    @Test
    public void testGetValue_Absent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        // No value set
        ConceptSetFilterComponentAccessorR5 accessor = createAccessor(filter);

        Optional<String> val = accessor.getValue();
        assertFalse("When value is not set, getValue() must return empty Optional", val.isPresent());
    }

    @Test
    public void testCombinedFields_AllSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ValueSet.FilterOperator.EQUAL);
        filter.setProperty("code");
        filter.setValue("12345");

        ConceptSetFilterComponentAccessorR5 accessor = createAccessor(filter);

        // Op
        Optional<FilterOperator> op = accessor.getOp();
        assertTrue(op.isPresent());
        assertEquals(FilterOperator.EQUAL, op.get());

        // Property
        Optional<String> prop = accessor.getProperty();
        assertTrue(prop.isPresent());
        assertEquals("code", prop.get());

        // Value
        Optional<String> val = accessor.getValue();
        assertTrue(val.isPresent());
        assertEquals("12345", val.get());
    }

    @Test
    public void testCombinedFields_NoneSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        // No fields are set

        ConceptSetFilterComponentAccessorR5 accessor = createAccessor(filter);

        assertFalse("Op should be empty", accessor.getOp().isPresent());
        assertFalse("Property should be empty", accessor.getProperty().isPresent());
        assertFalse("Value should be empty", accessor.getValue().isPresent());
    }
}

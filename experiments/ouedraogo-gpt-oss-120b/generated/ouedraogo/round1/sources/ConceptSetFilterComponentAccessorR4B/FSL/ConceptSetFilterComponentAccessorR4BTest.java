package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.model.FilterOperator;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent.FilterOperator;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptSetFilterComponentAccessorR4BTest {

    /** Simple stub cache – the accessor hierarchy does not use the cache for the behaviours we test. */
    private static IAccessorCache dummyCache() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        // The cache is not consulted by the methods we are testing, but we provide a safe default.
        Mockito.when(cache.getAccessor(Mockito.any())).thenReturn(null);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.any())).thenReturn(null);
        return cache;
    }

    @Test
    public void testGetOpWhenNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // no op set
        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(dummyCache(), filter);

        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("Optional should be empty when op is not set", result.isPresent());
    }

    @Test
    public void testGetOpWhenOpIsNullEnum() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        // Explicitly set the FHIR enum to its NULL value
        filter.setOp(ConceptSetFilterComponent.FilterOperator.NULL);
        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(dummyCache(), filter);

        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("Optional should be empty when op is NULL enum", result.isPresent());
    }

    @Test
    public void testGetOpMappingAllSupportedValues() {
        // Mapping from the FHIR enum to the accessor enum
        ConceptSetFilterComponent.FilterOperator[] fhirOps = {
                ConceptSetFilterComponent.FilterOperator.EQUAL,
                ConceptSetFilterComponent.FilterOperator.ISA,
                ConceptSetFilterComponent.FilterOperator.DESCENDENTOF,
                ConceptSetFilterComponent.FilterOperator.ISNOTA,
                ConceptSetFilterComponent.FilterOperator.REGEX,
                ConceptSetFilterComponent.FilterOperator.IN,
                ConceptSetFilterComponent.FilterOperator.NOTIN,
                ConceptSetFilterComponent.FilterOperator.GENERALIZES,
                ConceptSetFilterComponent.FilterOperator.EXISTS
        };

        for (ConceptSetFilterComponent.FilterOperator fhirOp : fhirOps) {
            ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
            filter.setOp(fhirOp);
            ConceptSetFilterComponentAccessorR4B accessor =
                    new ConceptSetFilterComponentAccessorR4B(dummyCache(), filter);

            Optional<FilterOperator> opt = accessor.getOp();
            assertTrue("Optional should be present for op " + fhirOp, opt.isPresent());

            // The accessor enum names are identical to the FHIR enum names
            FilterOperator expected = FilterOperator.valueOf(fhirOp.name());
            assertEquals("Mapped operator mismatch for " + fhirOp, expected, opt.get());
        }
    }

    @Test
    public void testGetPropertyWhenSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("system");
        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(dummyCache(), filter);

        Optional<String> result = accessor.getProperty();
        assertTrue("Property should be present", result.isPresent());
        assertEquals("system", result.get());
    }

    @Test
    public void testGetPropertyWhenNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // no property
        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(dummyCache(), filter);

        Optional<String> result = accessor.getProperty();
        assertFalse("Property Optional should be empty", result.isPresent());
    }

    @Test
    public void testGetValueWhenSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("http://loinc.org|1234-5");
        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(dummyCache(), filter);

        Optional<String> result = accessor.getValue();
        assertTrue("Value should be present", result.isPresent());
        assertEquals("http://loinc.org|1234-5", result.get());
    }

    @Test
    public void testGetValueWhenNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // no value
        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(dummyCache(), filter);

        Optional<String> result = accessor.getValue();
        assertFalse("Value Optional should be empty", result.isPresent());
    }
}

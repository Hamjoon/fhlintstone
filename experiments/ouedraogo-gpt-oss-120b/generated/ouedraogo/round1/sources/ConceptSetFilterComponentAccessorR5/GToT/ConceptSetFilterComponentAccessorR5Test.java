package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.model.FilterOperator;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ValueSet;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r5.model.ValueSet.FilterOperator;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptSetFilterComponentAccessorR5Test {

    /** Simple stub for IAccessorCache – the accessor under test does not use the cache
     * for the methods we are exercising, so a no‑op implementation is sufficient. */
    private static final IAccessorCache DUMMY_CACHE = new IAccessorCache() {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    };

    // ------------------------------------------------------------------------
    //  Constructor & basic sanity
    // ------------------------------------------------------------------------
    @Test
    public void constructorCreatesNonNullInstance() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(DUMMY_CACHE, filter);
        assertNotNull("Accessor instance should not be null", accessor);
    }

    // ------------------------------------------------------------------------
    //  getOp() – normal mappings
    // ------------------------------------------------------------------------
    @Test
    public void getOpReturnsCorrectEnumWhenPresent() {
        // map each FHIR enum value to the expected accessor FilterOperator
        FilterOperator[] fhirOps = {
                FilterOperator.EQUAL,
                FilterOperator.ISA,
                FilterOperator.DESCENDENTOF,
                FilterOperator.ISNOTA,
                FilterOperator.REGEX,
                FilterOperator.IN,
                FilterOperator.NOTIN,
                FilterOperator.GENERALIZES,
                FilterOperator.EXISTS,
                FilterOperator.CHILDOF,
                FilterOperator.DESCENDENTLEAF,
                FilterOperator.NULL // special case that should map to Optional.empty()
        };

        FilterOperator[] accessorOps = {
                FilterOperator.EQUAL,
                FilterOperator.ISA,
                FilterOperator.DESCENDENTOF,
                FilterOperator.ISNOTA,
                FilterOperator.REGEX,
                FilterOperator.IN,
                FilterOperator.NOTIN,
                FilterOperator.GENERALIZES,
                FilterOperator.EXISTS,
                FilterOperator.CHILDOF,
                FilterOperator.DESCENDENTLEAF,
                null // NULL maps to empty
        };

        for (int i = 0; i < fhirOps.length; i++) {
            ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
            filter.setOp(fhirOps[i]);

            ConceptSetFilterComponentAccessorR5 accessor =
                    new ConceptSetFilterComponentAccessorR5(DUMMY_CACHE, filter);

            Optional<FilterOperator> result = accessor.getOp();

            if (accessorOps[i] == null) {
                assertFalse("Operator NULL should result in empty Optional", result.isPresent());
            } else {
                assertTrue("Operator should be present for " + fhirOps[i], result.isPresent());
                assertEquals("Mapped operator mismatch for " + fhirOps[i],
                        accessorOps[i], result.get());
            }
        }
    }

    // ------------------------------------------------------------------------
    //  getOp() – absent operator
    // ------------------------------------------------------------------------
    @Test
    public void getOpReturnsEmptyWhenNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        // do NOT call setOp – the component has no operator
        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(DUMMY_CACHE, filter);

        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("Optional should be empty when operator is not set", result.isPresent());
    }

    // ------------------------------------------------------------------------
    //  getProperty() – present and absent
    // ------------------------------------------------------------------------
    @Test
    public void getPropertyReturnsValueWhenPresent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("system");
        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(DUMMY_CACHE, filter);

        Optional<String> prop = accessor.getProperty();
        assertTrue("Property should be present", prop.isPresent());
        assertEquals("system", prop.get());
    }

    @Test
    public void getPropertyReturnsEmptyWhenNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        // no property set
        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(DUMMY_CACHE, filter);

        Optional<String> prop = accessor.getProperty();
        assertFalse("Property Optional should be empty when not set", prop.isPresent());
    }

    @Test
    public void getPropertyHandlesEmptyString() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty(""); // empty string is still a value
        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(DUMMY_CACHE, filter);

        Optional<String> prop = accessor.getProperty();
        assertTrue("Empty string property should be considered present", prop.isPresent());
        assertEquals("", prop.get());
    }

    // ------------------------------------------------------------------------
    //  getValue() – present and absent
    // ------------------------------------------------------------------------
    @Test
    public void getValueReturnsValueWhenPresent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("12345");
        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(DUMMY_CACHE, filter);

        Optional<String> val = accessor.getValue();
        assertTrue("Value should be present", val.isPresent());
        assertEquals("12345", val.get());
    }

    @Test
    public void getValueReturnsEmptyWhenNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        // no value set
        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(DUMMY_CACHE, filter);

        Optional<String> val = accessor.getValue();
        assertFalse("Value Optional should be empty when not set", val.isPresent());
    }

    @Test
    public void getValueHandlesEmptyString() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue(""); // empty string is a legit value
        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(DUMMY_CACHE, filter);

        Optional<String> val = accessor.getValue();
        assertTrue("Empty string value should be considered present", val.isPresent());
        assertEquals("", val.get());
    }

    // ------------------------------------------------------------------------
    //  Defensive tests – null arguments to constructor
    // ------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void constructorThrowsNPEWhenCacheIsNull() {
        new ConceptSetFilterComponentAccessorR5(null, new ConceptSetFilterComponent());
    }

    @Test(expected = NullPointerException.class)
    public void constructorThrowsNPEWhenFilterIsNull() {
        new ConceptSetFilterComponentAccessorR5(DUMMY_CACHE, null);
    }
}

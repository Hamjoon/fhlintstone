package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.model.FilterOperator;


import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptSetFilterComponentAccessorR4BTest {

    /** A minimal no‑op implementation of {@link IAccessorCache}.  
     *  The accessor under test never queries the cache, therefore returning {@code null}
     *  for every method is sufficient. */
    private static final IAccessorCache DUMMY_CACHE = new IAccessorCache() {
        @Override public IAccessor getAccessor(Object modelObject) { return null; }
        @Override public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) { return null; }
    };

    /** Helper that creates the accessor under test for a given {@link ConceptSetFilterComponent}. */
    private ConceptSetFilterComponentAccessorR4B createAccessor(ConceptSetFilterComponent filter) {
        return new ConceptSetFilterComponentAccessorR4B(DUMMY_CACHE, filter);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getOp()
     * --------------------------------------------------------------------- */

    @Test
    public void getOp_returnsEmptyWhenNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // no op set
        ConceptSetFilterComponentAccessorR4B accessor = createAccessor(filter);

        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("Expected empty Optional when op is not set", result.isPresent());
    }

    @Test
    public void getOp_mapsAllFhirOperatorsToAccessorEnum() {
        // iterate over every FHIR operator that has a mapping in the switch statement
        for (ValueSet.FilterOperator fhirOp : ValueSet.FilterOperator.values()) {
            // Skip the special NULL value – it is handled by the 'hasOp' guard
            if (fhirOp == ValueSet.FilterOperator.NULL) {
                continue;
            }

            ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
            filter.setOp(fhirOp);
            ConceptSetFilterComponentAccessorR4B accessor = createAccessor(filter);

            Optional<FilterOperator> opt = accessor.getOp();
            assertTrue("Optional should be present for FHIR op " + fhirOp, opt.isPresent());

            // The accessor enum has the same name as the FHIR enum, so we can compare by name
            assertEquals("Mapped operator mismatch for " + fhirOp,
                    FilterOperator.valueOf(fhirOp.name()),
                    opt.get());
        }
    }

    @Test
    public void getOp_returnsEmptyWhenOpIsExplicitlyNull() {
        // Some FHIR implementations allow setting the op to null; the accessor must treat it as absent.
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(null); // explicit null
        ConceptSetFilterComponentAccessorR4B accessor = createAccessor(filter);

        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("Expected empty Optional when op is explicitly null", result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getProperty()
     * --------------------------------------------------------------------- */

    @Test
    public void getProperty_returnsEmptyWhenNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // no property
        ConceptSetFilterComponentAccessorR4B accessor = createAccessor(filter);

        Optional<String> result = accessor.getProperty();
        assertFalse("Expected empty Optional when property is not set", result.isPresent());
    }

    @Test
    public void getProperty_returnsValueWhenSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("display");
        ConceptSetFilterComponentAccessorR4B accessor = createAccessor(filter);

        Optional<String> result = accessor.getProperty();
        assertTrue("Expected property to be present", result.isPresent());
        assertEquals("display", result.get());
    }

    @Test
    public void getProperty_returnsEmptyStringWhenPropertyIsEmpty() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty(""); // empty but still set
        ConceptSetFilterComponentAccessorR4B accessor = createAccessor(filter);

        Optional<String> result = accessor.getProperty();
        assertTrue("Expected property Optional to be present even if empty string", result.isPresent());
        assertEquals("", result.get());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getValue()
     * --------------------------------------------------------------------- */

    @Test
    public void getValue_returnsEmptyWhenNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // no value
        ConceptSetFilterComponentAccessorR4B accessor = createAccessor(filter);

        Optional<String> result = accessor.getValue();
        assertFalse("Expected empty Optional when value is not set", result.isPresent());
    }

    @Test
    public void getValue_returnsValueWhenSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("12345");
        ConceptSetFilterComponentAccessorR4B accessor = createAccessor(filter);

        Optional<String> result = accessor.getValue();
        assertTrue("Expected value to be present", result.isPresent());
        assertEquals("12345", result.get());
    }

    @Test
    public void getValue_returnsEmptyStringWhenValueIsEmpty() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue(""); // empty but set
        ConceptSetFilterComponentAccessorR4B accessor = createAccessor(filter);

        Optional<String> result = accessor.getValue();
        assertTrue("Expected value Optional to be present even if empty string", result.isPresent());
        assertEquals("", result.get());
    }

    /* --------------------------------------------------------------------- *
     *  Defensive tests for constructor arguments
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructor_throwsWhenCacheIsNull() {
        // The superclass does not guard against a null cache, but passing null will lead to
        // a NullPointerException when the super constructor tries to store it.
        new ConceptSetFilterComponentAccessorR4B(null, new ConceptSetFilterComponent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsWhenFilterIsNull() {
        new ConceptSetFilterComponentAccessorR4B(DUMMY_CACHE, null);
    }
}

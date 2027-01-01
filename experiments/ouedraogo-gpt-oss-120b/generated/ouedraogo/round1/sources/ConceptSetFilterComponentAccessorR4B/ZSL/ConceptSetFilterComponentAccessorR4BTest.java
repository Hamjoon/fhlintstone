package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.model.FilterOperator;


import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptSetFilterComponentAccessorR4BTest {

    /** Simple stub that satisfies the AccessorCache contract without any real caching logic. */
    private static class DummyAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache dummyCache = new DummyAccessorCache();

    /** Helper to create an accessor around a freshly‑instantiated filter component. */
    private ConceptSetFilterComponentAccessorR4B accessorFor(ConceptSetFilterComponent filter) {
        return new ConceptSetFilterComponentAccessorR4B(dummyCache, filter);
    }

    @Test
    public void getOp_returnsEmptyWhenNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        // By default the component has no operator.
        ConceptSetFilterComponentAccessorR4B accessor = accessorFor(filter);
        Optional<FilterOperator> op = accessor.getOp();
        assertFalse("Operator should be empty when not set", op.isPresent());
    }

    @Test
    public void getOp_mapsAllFHIROperatorsToLocalEnum() {
        // Mapping table: FHIR enum -> expected FilterOperator enum
        Object[][] mapping = new Object[][]{
                {ConceptSetFilterComponent.FilterOperator.EQUAL, FilterOperator.EQUAL},
                {ConceptSetFilterComponent.FilterOperator.ISA, FilterOperator.ISA},
                {ConceptSetFilterComponent.FilterOperator.DESCENDENTOF, FilterOperator.DESCENDENTOF},
                {ConceptSetFilterComponent.FilterOperator.ISNOTA, FilterOperator.ISNOTA},
                {ConceptSetFilterComponent.FilterOperator.REGEX, FilterOperator.REGEX},
                {ConceptSetFilterComponent.FilterOperator.IN, FilterOperator.IN},
                {ConceptSetFilterComponent.FilterOperator.NOTIN, FilterOperator.NOTIN},
                {ConceptSetFilterComponent.FilterOperator.GENERALIZES, FilterOperator.GENERALIZES},
                {ConceptSetFilterComponent.FilterOperator.EXISTS, FilterOperator.EXISTS},
                {ConceptSetFilterComponent.FilterOperator.NULL, null} // special case: should yield empty
        };

        for (Object[] pair : mapping) {
            ConceptSetFilterComponent.FilterOperator fhirOp = (ConceptSetFilterComponent.FilterOperator) pair[0];
            FilterOperator expected = (FilterOperator) pair[1];

            ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
            filter.setOp(fhirOp);
            ConceptSetFilterComponentAccessorR4B accessor = accessorFor(filter);
            Optional<FilterOperator> result = accessor.getOp();

            if (expected == null) {
                assertFalse("FHIR operator NULL should map to empty Optional", result.isPresent());
            } else {
                assertTrue("Operator should be present for FHIR op " + fhirOp, result.isPresent());
                assertEquals("Mapped operator mismatch for FHIR op " + fhirOp, expected, result.get());
            }
        }
    }

    @Test
    public void getProperty_returnsEmptyWhenNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR4B accessor = accessorFor(filter);
        assertFalse("Property should be empty when not set", accessor.getProperty().isPresent());
    }

    @Test
    public void getProperty_returnsValueWhenSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("patient-gender");
        ConceptSetFilterComponentAccessorR4B accessor = accessorFor(filter);
        Optional<String> prop = accessor.getProperty();

        assertTrue("Property should be present after being set", prop.isPresent());
        assertEquals("patient-gender", prop.get());
    }

    @Test
    public void getProperty_reflectsChangesAfterConstruction() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR4B accessor = accessorFor(filter);

        // initially empty
        assertFalse(accessor.getProperty().isPresent());

        // mutate underlying filter
        filter.setProperty("age");
        Optional<String> afterSet = accessor.getProperty();
        assertTrue(afterSet.isPresent());
        assertEquals("age", afterSet.get());
    }

    @Test
    public void getValue_returnsEmptyWhenNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR4B accessor = accessorFor(filter);
        assertFalse("Value should be empty when not set", accessor.getValue().isPresent());
    }

    @Test
    public void getValue_returnsValueWhenSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("male");
        ConceptSetFilterComponentAccessorR4B accessor = accessorFor(filter);
        Optional<String> val = accessor.getValue();

        assertTrue("Value should be present after being set", val.isPresent());
        assertEquals("male", val.get());
    }

    @Test
    public void getValue_reflectsChangesAfterConstruction() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR4B accessor = accessorFor(filter);

        // initially empty
        assertFalse(accessor.getValue().isPresent());

        // mutate underlying filter
        filter.setValue("12345");
        Optional<String> afterSet = accessor.getValue();
        assertTrue(afterSet.isPresent());
        assertEquals("12345", afterSet.get());
    }

    @Test
    public void equalsAndHashCode_considerUnderlyingFilterAndCache() {
        ConceptSetFilterComponent filter1 = new ConceptSetFilterComponent();
        filter1.setProperty("code");
        filter1.setValue("ABC");
        filter1.setOp(ConceptSetFilterComponent.FilterOperator.EQUAL);

        ConceptSetFilterComponent filter2 = new ConceptSetFilterComponent();
        filter2.setProperty("code");
        filter2.setValue("ABC");
        filter2.setOp(ConceptSetFilterComponent.FilterOperator.EQUAL);

        // Both accessors wrap distinct filter instances with identical content.
        ConceptSetFilterComponentAccessorR4B accessorA = accessorFor(filter1);
        ConceptSetFilterComponentAccessorR4B accessorB = accessorFor(filter2);

        // Because the underlying filter objects are different, the generated equals (via Lombok)
        // should treat them as different (it includes the reference to the filter).
        assertNotEquals("Accessors wrapping different filter objects should not be equal", accessorA, accessorB);

        // Two accessors wrapping the *same* filter instance are equal.
        ConceptSetFilterComponentAccessorR4B accessorC = accessorFor(filter1);
        assertEquals("Accessors wrapping the same filter instance should be equal", accessorA, accessorC);
        assertEquals("Hash codes should match for equal accessors", accessorA.hashCode(), accessorC.hashCode());
    }
}

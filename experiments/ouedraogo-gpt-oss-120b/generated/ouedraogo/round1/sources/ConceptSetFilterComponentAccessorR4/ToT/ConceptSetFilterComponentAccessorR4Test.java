package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.model.FilterOperator;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptSetFilterComponentAccessorR4Test {

    /** Simple stub implementation of {@link IAccessorCache}.  
     *  The accessor cache is not used by the class under test, therefore a
     *  no‑op implementation is sufficient. */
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

    private static final IAccessorCache DUMMY_CACHE = new DummyAccessorCache();

    /**
     * Helper that creates a new {@link ConceptSetFilterComponentAccessorR4}
     * wrapping a freshly instantiated {@link ConceptSetFilterComponent}.
     */
    private static ConceptSetFilterComponentAccessorR4 wrap(ConceptSetFilterComponent comp) {
        return new ConceptSetFilterComponentAccessorR4(DUMMY_CACHE, comp);
    }

    /** --------------------------------------------------------------------
     *  Tests for {@link ConceptSetFilterComponentAccessorR4#getOp()}
     *  -------------------------------------------------------------------- */

    @Test
    public void getOp_returnsEmptyWhenNotSet() {
        ConceptSetFilterComponent comp = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR4 accessor = wrap(comp);

        Optional<FilterOperator> result = accessor.getOp();

        assertFalse("Operator should be empty when not set", result.isPresent());
    }

    @Test
    public void getOp_mapsAllConcreteOperators() {
        // Mapping table: HL7 enum value -> our library enum value
        Object[][] mapping = {
                {ConceptSetFilterComponent.FilterOperator.EQUAL, FilterOperator.EQUAL},
                {ConceptSetFilterComponent.FilterOperator.ISA, FilterOperator.ISA},
                {ConceptSetFilterComponent.FilterOperator.DESCENDENTOF, FilterOperator.DESCENDENTOF},
                {ConceptSetFilterComponent.FilterOperator.ISNOTA, FilterOperator.ISNOTA},
                {ConceptSetFilterComponent.FilterOperator.REGEX, FilterOperator.REGEX},
                {ConceptSetFilterComponent.FilterOperator.IN, FilterOperator.IN},
                {ConceptSetFilterComponent.FilterOperator.NOTIN, FilterOperator.NOTIN},
                {ConceptSetFilterComponent.FilterOperator.GENERALIZES, FilterOperator.GENERALIZES},
                {ConceptSetFilterComponent.FilterOperator.EXISTS, FilterOperator.EXISTS}
        };

        for (Object[] pair : mapping) {
            ConceptSetFilterComponent.FilterOperator hl7Op = (ConceptSetFilterComponent.FilterOperator) pair[0];
            FilterOperator ourOp = (FilterOperator) pair[1];

            ConceptSetFilterComponent comp = new ConceptSetFilterComponent();
            comp.setOp(hl7Op);
            ConceptSetFilterComponentAccessorR4 accessor = wrap(comp);

            Optional<FilterOperator> result = accessor.getOp();

            assertTrue("Operator should be present for " + hl7Op, result.isPresent());
            assertEquals("Mapping mismatch for " + hl7Op, ourOp, result.get());
        }
    }

    @Test
    public void getOp_returnsEmptyWhenHl7OpIsNULL() {
        ConceptSetFilterComponent comp = new ConceptSetFilterComponent();
        comp.setOp(ConceptSetFilterComponent.FilterOperator.NULL);
        ConceptSetFilterComponentAccessorR4 accessor = wrap(comp);

        Optional<FilterOperator> result = accessor.getOp();

        assertFalse("Operator should be empty when HL7 op is NULL", result.isPresent());
    }

    /** --------------------------------------------------------------------
     *  Tests for {@link ConceptSetFilterComponentAccessorR4#getProperty()}
     *  -------------------------------------------------------------------- */

    @Test
    public void getProperty_returnsEmptyWhenNotSet() {
        ConceptSetFilterComponent comp = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR4 accessor = wrap(comp);

        Optional<String> result = accessor.getProperty();

        assertFalse("Property should be empty when not set", result.isPresent());
    }

    @Test
    public void getProperty_returnsValueWhenSet() {
        final String expected = "system";
        ConceptSetFilterComponent comp = new ConceptSetFilterComponent();
        comp.setProperty(expected);
        ConceptSetFilterComponentAccessorR4 accessor = wrap(comp);

        Optional<String> result = accessor.getProperty();

        assertTrue("Property should be present", result.isPresent());
        assertEquals("Returned property does not match", expected, result.get());
    }

    /** --------------------------------------------------------------------
     *  Tests for {@link ConceptSetFilterComponentAccessorR4#getValue()}
     *  -------------------------------------------------------------------- */

    @Test
    public void getValue_returnsEmptyWhenNotSet() {
        ConceptSetFilterComponent comp = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR4 accessor = wrap(comp);

        Optional<String> result = accessor.getValue();

        assertFalse("Value should be empty when not set", result.isPresent());
    }

    @Test
    public void getValue_returnsValueWhenSet() {
        final String expected = "http://example.org/fhir/CodeSystem/example";
        ConceptSetFilterComponent comp = new ConceptSetFilterComponent();
        comp.setValue(expected);
        ConceptSetFilterComponentAccessorR4 accessor = wrap(comp);

        Optional<String> result = accessor.getValue();

        assertTrue("Value should be present", result.isPresent());
        assertEquals("Returned value does not match", expected, result.get());
    }

    /** --------------------------------------------------------------------
     *  Combined scenario – all fields set at once.
     *  -------------------------------------------------------------------- */

    @Test
    public void accessorHandlesFullComponentCorrectly() {
        ConceptSetFilterComponent comp = new ConceptSetFilterComponent();
        comp.setOp(ConceptSetFilterComponent.FilterOperator.REGEX);
        comp.setProperty("code");
        comp.setValue("^A[0-9]+$");

        ConceptSetFilterComponentAccessorR4 accessor = wrap(comp);

        // op
        Optional<FilterOperator> op = accessor.getOp();
        assertTrue(op.isPresent());
        assertEquals(FilterOperator.REGEX, op.get());

        // property
        Optional<String> property = accessor.getProperty();
        assertTrue(property.isPresent());
        assertEquals("code", property.get());

        // value
        Optional<String> value = accessor.getValue();
        assertTrue(value.isPresent());
        assertEquals("^A[0-9]+$", value.get());
    }
}

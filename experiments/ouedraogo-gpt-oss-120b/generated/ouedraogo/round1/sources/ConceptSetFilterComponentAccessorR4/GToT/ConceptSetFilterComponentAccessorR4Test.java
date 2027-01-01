package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4.model.ValueSet.FilterOperator as FhirFilterOperator;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConceptSetFilterComponentAccessorR4}.
 *
 * <p>This file contains:
 * <ul>
 *   <li>Verification of the public constructor.</li>
 *   <li>Tests for the three accessor methods {@code getOp()}, {@code getProperty()} and {@code getValue()}.</li>
 *   <li>Edge‑case tests covering all possible {@code FilterOperator} values, the {@code NULL} operator,
 *       missing fields, empty strings and a null {@code ConceptSetFilterComponent} argument.</li>
 * </ul>
 */
public class ConceptSetFilterComponentAccessorR4Test {

    /** Minimal stub implementation of {@link IAccessorCache}; the cache is not used by the accessor
     *  under test, therefore returning {@code null} is sufficient. */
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

    private final IAccessorCache dummyCache = new DummyCache();

    /* --------------------------------------------------------------------- *
     * Helper methods
     * --------------------------------------------------------------------- */

    /** Creates a fresh {@link ConceptSetFilterComponent} with no fields set. */
    private ConceptSetFilterComponent emptyFilter() {
        return new ConceptSetFilterComponent();
    }

    /** Creates a {@link ConceptSetFilterComponent} with the given FHIR operator. */
    private ConceptSetFilterComponent filterWithOp(FhirFilterOperator op) {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(op);
        return filter;
    }

    /** Creates a {@link ConceptSetFilterComponent} with a property value. */
    private ConceptSetFilterComponent filterWithProperty(String property) {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty(property);
        return filter;
    }

    /** Creates a {@link ConceptSetFilterComponent} with a value field. */
    private ConceptSetFilterComponent filterWithValue(String value) {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue(value);
        return filter;
    }

    /* --------------------------------------------------------------------- *
     * Constructor tests
     * --------------------------------------------------------------------- */

    @Test
    public void constructor_shouldAcceptNonNullArguments() {
        ConceptSetFilterComponent filter = emptyFilter();
        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(dummyCache, filter);
        assertNotNull(accessor);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_shouldThrowWhenFilterIsNull() {
        // The accessor stores the filter directly; calling any method later will NPE.
        // This test validates that the class does not guard against a null filter.
        new ConceptSetFilterComponentAccessorR4(dummyCache, null);
    }

    /* --------------------------------------------------------------------- *
     * getOp() tests – normal cases
     * --------------------------------------------------------------------- */

    @Test
    public void getOp_shouldReturnCorrespondingFilterOperator_whenOperatorIsSet() {
        // Iterate through all supported operators (excluding NULL which maps to empty)
        FhirFilterOperator[] fhirOps = {
                FhirFilterOperator.EQUAL,
                FhirFilterOperator.ISA,
                FhirFilterOperator.DESCENDENTOF,
                FhirFilterOperator.ISNOTA,
                FhirFilterOperator.REGEX,
                FhirFilterOperator.IN,
                FhirFilterOperator.NOTIN,
                FhirFilterOperator.GENERALIZES,
                FhirFilterOperator.EXISTS
        };
        FilterOperator[] expected = {
                FilterOperator.EQUAL,
                FilterOperator.ISA,
                FilterOperator.DESCENDENTOF,
                FilterOperator.ISNOTA,
                FilterOperator.REGEX,
                FilterOperator.IN,
                FilterOperator.NOTIN,
                FilterOperator.GENERALIZES,
                FilterOperator.EXISTS
        };

        for (int i = 0; i < fhirOps.length; i++) {
            ConceptSetFilterComponent filter = filterWithOp(fhirOps[i]);
            ConceptSetFilterComponentAccessorR4 accessor =
                    new ConceptSetFilterComponentAccessorR4(dummyCache, filter);
            Optional<FilterOperator> result = accessor.getOp();
            assertTrue("Operator " + fhirOps[i] + " should be present", result.isPresent());
            assertEquals("Mapping mismatch for " + fhirOps[i], expected[i], result.get());
        }
    }

    /* --------------------------------------------------------------------- *
     * getOp() edge‑case tests
     * --------------------------------------------------------------------- */

    @Test
    public void getOp_shouldReturnEmpty_whenOperatorIsNull() {
        ConceptSetFilterComponent filter = filterWithOp(FhirFilterOperator.NULL);
        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(dummyCache, filter);
        assertFalse("NULL operator must map to Optional.empty()", accessor.getOp().isPresent());
    }

    @Test
    public void getOp_shouldReturnEmpty_whenOperatorNotSet() {
        ConceptSetFilterComponent filter = emptyFilter(); // no op set
        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(dummyCache, filter);
        assertFalse("Missing operator must map to Optional.empty()", accessor.getOp().isPresent());
    }

    /* --------------------------------------------------------------------- *
     * getProperty() tests – normal and edge cases
     * --------------------------------------------------------------------- */

    @Test
    public void getProperty_shouldReturnValue_whenPropertyIsSet() {
        String prop = "system";
        ConceptSetFilterComponent filter = filterWithProperty(prop);
        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(dummyCache, filter);
        Optional<String> result = accessor.getProperty();
        assertTrue(result.isPresent());
        assertEquals(prop, result.get());
    }

    @Test
    public void getProperty_shouldReturnEmpty_whenPropertyNotSet() {
        ConceptSetFilterComponent filter = emptyFilter();
        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(dummyCache, filter);
        assertFalse(accessor.getProperty().isPresent());
    }

    @Test
    public void getProperty_shouldHandleEmptyString() {
        ConceptSetFilterComponent filter = filterWithProperty("");
        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(dummyCache, filter);
        Optional<String> result = accessor.getProperty();
        assertTrue("Empty string is a valid property value", result.isPresent());
        assertEquals("", result.get());
    }

    /* --------------------------------------------------------------------- *
     * getValue() tests – normal and edge cases
     * --------------------------------------------------------------------- */

    @Test
    public void getValue_shouldReturnValue_whenValueIsSet() {
        String val = "http://loinc.org";
        ConceptSetFilterComponent filter = filterWithValue(val);
        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(dummyCache, filter);
        Optional<String> result = accessor.getValue();
        assertTrue(result.isPresent());
        assertEquals(val, result.get());
    }

    @Test
    public void getValue_shouldReturnEmpty_whenValueNotSet() {
        ConceptSetFilterComponent filter = emptyFilter();
        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(dummyCache, filter);
        assertFalse(accessor.getValue().isPresent());
    }

    @Test
    public void getValue_shouldHandleEmptyString() {
        ConceptSetFilterComponent filter = filterWithValue("");
        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(dummyCache, filter);
        Optional<String> result = accessor.getValue();
        assertTrue("Empty string is a valid value", result.isPresent());
        assertEquals("", result.get());
    }

    /* --------------------------------------------------------------------- *
     * Defensive tests – calling methods after a null filter (should NPE)
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void getOp_shouldThrowWhenUnderlyingFilterIsNull() {
        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(dummyCache, null);
        accessor.getOp(); // expected NPE
    }

    @Test(expected = NullPointerException.class)
    public void getProperty_shouldThrowWhenUnderlyingFilterIsNull() {
        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(dummyCache, null);
        accessor.getProperty(); // expected NPE
    }

    @Test(expected = NullPointerException.class)
    public void getValue_shouldThrowWhenUnderlyingFilterIsNull() {
        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(dummyCache, null);
        accessor.getValue(); // expected NPE
    }
}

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

    /**
     * Minimal stub implementation of {@link IAccessorCache}. The accessor cache is not used by the
     * methods under test, therefore the stub can safely return {@code null}.
     */
    private static class StubAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache cache = new StubAccessorCache();

    /* --------------------------------------------------------------------- *
     *  Public methods of ConceptSetFilterComponentAccessorR4B
     * --------------------------------------------------------------------- *
     *
     *  public Optional<FilterOperator> getOp()
     *  public Optional<String>        getProperty()
     *  public Optional<String>        getValue()
     *
     */

    /*** -------------------------- BASIC TESTS -------------------------- ***/

    @Test
    public void testGetOp_whenOpIsSet_returnsCorrespondingFilterOperator() {
        // Test each non‑NULL operator defined in the FHIR model
        for (ValueSet.ConceptSetFilterComponent.FilterOperator fhirOp :
                new ValueSet.ConceptSetFilterComponent.FilterOperator[]{
                        ValueSet.ConceptSetFilterComponent.FilterOperator.EQUAL,
                        ValueSet.ConceptSetFilterComponent.FilterOperator.ISA,
                        ValueSet.ConceptSetFilterComponent.FilterOperator.DESCENDENTOF,
                        ValueSet.ConceptSetFilterComponent.FilterOperator.ISNOTA,
                        ValueSet.ConceptSetFilterComponent.FilterOperator.REGEX,
                        ValueSet.ConceptSetFilterComponent.FilterOperator.IN,
                        ValueSet.ConceptSetFilterComponent.FilterOperator.NOTIN,
                        ValueSet.ConceptSetFilterComponent.FilterOperator.GENERALIZES,
                        ValueSet.ConceptSetFilterComponent.FilterOperator.EXISTS
                }) {

            ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
            filter.setOp(fhirOp);

            ConceptSetFilterComponentAccessorR4B accessor =
                    new ConceptSetFilterComponentAccessorR4B(cache, filter);

            Optional<FilterOperator> result = accessor.getOp();
            assertTrue("Result should be present for FHIR op " + fhirOp, result.isPresent());

            // Map the FHIR enum to the accessor enum – the mapping is 1‑to‑1 with the same name
            FilterOperator expected = FilterOperator.valueOf(fhirOp.toCode().toUpperCase());
            assertEquals("Mapped operator mismatch for FHIR op " + fhirOp,
                    expected, result.get());
        }
    }

    @Test
    public void testGetOp_whenOpNotSet_returnsEmpty() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // no op set
        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(cache, filter);

        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("Result should be empty when op is not set", result.isPresent());
    }

    @Test
    public void testGetOp_whenOpIsNullEnum_returnsEmpty() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ValueSet.ConceptSetFilterComponent.FilterOperator.NULL); // explicit NULL

        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(cache, filter);

        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("Result should be empty when op is NULL enum", result.isPresent());
    }

    @Test
    public void testGetProperty_whenPropertyIsSet_returnsValue() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("codeSystem");

        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(cache, filter);

        Optional<String> result = accessor.getProperty();
        assertTrue("Property should be present", result.isPresent());
        assertEquals("codeSystem", result.get());
    }

    @Test
    public void testGetProperty_whenNotSet_returnsEmpty() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // no property
        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(cache, filter);

        Optional<String> result = accessor.getProperty();
        assertFalse("Property should be absent when not set", result.isPresent());
    }

    @Test
    public void testGetProperty_whenEmptyString_returnsEmptyOptionalIfHasPropertyIsFalse() {
        // Some FHIR implementations treat empty string as “not set”. We verify the accessor follows that.
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty(""); // explicitly empty

        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(cache, filter);

        Optional<String> result = accessor.getProperty();
        // The FHIR model's hasProperty() returns false for empty strings, so we expect empty.
        assertFalse("Empty string property should result in Optional.empty()", result.isPresent());
    }

    @Test
    public void testGetValue_whenValueIsSet_returnsValue() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("12345");

        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(cache, filter);

        Optional<String> result = accessor.getValue();
        assertTrue("Value should be present", result.isPresent());
        assertEquals("12345", result.get());
    }

    @Test
    public void testGetValue_whenNotSet_returnsEmpty() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // no value
        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(cache, filter);

        Optional<String> result = accessor.getValue();
        assertFalse("Value should be absent when not set", result.isPresent());
    }

    @Test
    public void testGetValue_whenEmptyString_returnsEmptyOptionalIfHasValueIsFalse() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue(""); // explicitly empty

        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(cache, filter);

        Optional<String> result = accessor.getValue();
        // According to the FHIR model, hasValue() is false for empty strings.
        assertFalse("Empty string value should result in Optional.empty()", result.isPresent());
    }

    /*** ---------------------- EDGE / EXCEPTION CASES ---------------------- ***/

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullFilter_throwsNPE() {
        // The accessor expects a non‑null filter; passing null should cause a NPE when a method accesses it.
        new ConceptSetFilterComponentAccessorR4B(cache, null);
    }

    @Test
    public void testMethodsAfterNullFilterConstruction_doNotThrow() {
        // Defensive test: even if the constructor receives null (which we guard against with NPE above),
        // the public methods must not swallow the exception. This test confirms the NPE propagates.
        try {
            ConceptSetFilterComponentAccessorR4B accessor =
                    new ConceptSetFilterComponentAccessorR4B(cache, null);
            accessor.getOp();
            fail("Expected NullPointerException when calling getOp() on accessor with null filter");
        } catch (NullPointerException ignored) {
        }

        try {
            ConceptSetFilterComponentAccessorR4B accessor =
                    new ConceptSetFilterComponentAccessorR4B(cache, null);
            accessor.getProperty();
            fail("Expected NullPointerException when calling getProperty() on accessor with null filter");
        } catch (NullPointerException ignored) {
        }

        try {
            ConceptSetFilterComponentAccessorR4B accessor =
                    new ConceptSetFilterComponentAccessorR4B(cache, null);
            accessor.getValue();
            fail("Expected NullPointerException when calling getValue() on accessor with null filter");
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    public void testConstructor_nullCache_isAllowed() {
        // The cache is only stored in the superclass and is never dereferenced in the methods under test.
        // Therefore passing null should not cause an immediate failure.
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ValueSet.ConceptSetFilterComponent.FilterOperator.EQUAL);
        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(null, filter);

        // The accessor should still return the correct op.
        Optional<FilterOperator> result = accessor.getOp();
        assertTrue(result.isPresent());
        assertEquals(FilterOperator.EQUAL, result.get());
    }
}

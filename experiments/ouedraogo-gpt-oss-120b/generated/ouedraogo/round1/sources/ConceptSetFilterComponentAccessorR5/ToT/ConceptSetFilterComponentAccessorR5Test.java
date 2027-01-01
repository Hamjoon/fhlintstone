package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.model.FilterOperator;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r5.model.ValueSet;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptSetFilterComponentAccessorR5Test {

    /**
     * Minimal stub implementation of {@link IAccessorCache}. The accessor under test does not
     * interact with the cache beyond passing it to the super‑constructor, therefore returning
     * {@code null} for all methods is sufficient.
     */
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

    private final IAccessorCache cache = new DummyCache();

    /* ---------------------------------------------------------------------- */
    /*  Tests for getOp()                                                       */
    /* ---------------------------------------------------------------------- */

    /**
     * Verify that each concrete FHIR {@code ValueSet.FilterOperator} (except {@code NULL})
     * is correctly mapped to the corresponding {@link FilterOperator} enum value.
     */
    @Test
    public void testGetOp_allConcreteOperatorsMapped() {
        for (ValueSet.FilterOperator fhirOp : ValueSet.FilterOperator.values()) {
            if (fhirOp == ValueSet.FilterOperator.NULL) {
                // NULL is handled separately – see testGetOp_nullOperator()
                continue;
            }

            ConceptSetFilterComponent fhirComponent = new ConceptSetFilterComponent();
            fhirComponent.setOp(fhirOp); // sets hasOp() to true

            ConceptSetFilterComponentAccessorR5 accessor =
                    new ConceptSetFilterComponentAccessorR5(cache, fhirComponent);

            Optional<FilterOperator> result = accessor.getOp();
            assertTrue("Operator " + fhirOp + " should be present", result.isPresent());

            // The mapping is by name – both enums share the same constant names.
            FilterOperator expected = FilterOperator.valueOf(fhirOp.name());
            assertEquals("Mapping for operator " + fhirOp + " is incorrect", expected, result.get());
        }
    }

    /**
     * When the underlying component reports {@code NULL} as its operator,
     * the accessor must return an empty {@link Optional}.
     */
    @Test
    public void testGetOp_nullOperator() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setOp(ValueSet.FilterOperator.NULL); // explicit NULL

        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(cache, component);

        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("Operator NULL should result in empty Optional", result.isPresent());
    }

    /**
     * If the component has never had an operator set (i.e. {@code hasOp()} is false),
     * the accessor must also return an empty {@link Optional}.
     */
    @Test
    public void testGetOp_notSet() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent(); // untouched

        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(cache, component);

        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("Unset operator should result in empty Optional", result.isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for getProperty()                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetProperty_present() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setProperty("codeSystem"); // triggers hasProperty()

        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(cache, component);

        Optional<String> result = accessor.getProperty();
        assertTrue("Property should be present", result.isPresent());
        assertEquals("codeSystem", result.get());
    }

    @Test
    public void testGetProperty_presentEmptyString() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setProperty(""); // empty but still considered present

        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(cache, component);

        Optional<String> result = accessor.getProperty();
        assertTrue("Empty string property should be present", result.isPresent());
        assertEquals("", result.get());
    }

    @Test
    public void testGetProperty_notSet() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent(); // never set

        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(cache, component);

        Optional<String> result = accessor.getProperty();
        assertFalse("Unset property should result in empty Optional", result.isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for getValue()                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetValue_present() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setValue("12345"); // triggers hasValue()

        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(cache, component);

        Optional<String> result = accessor.getValue();
        assertTrue("Value should be present", result.isPresent());
        assertEquals("12345", result.get());
    }

    @Test
    public void testGetValue_presentEmptyString() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setValue(""); // empty but still present

        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(cache, component);

        Optional<String> result = accessor.getValue();
        assertTrue("Empty string value should be present", result.isPresent());
        assertEquals("", result.get());
    }

    @Test
    public void testGetValue_notSet() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent(); // never set

        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(cache, component);

        Optional<String> result = accessor.getValue();
        assertFalse("Unset value should result in empty Optional", result.isPresent());
    }
}

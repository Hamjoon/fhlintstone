package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent.FilterOperator as FhirFilterOperator;
import org.junit.Test;

import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.Assert.*;

public class ConceptSetFilterComponentAccessorR4Test {

    /** Simple stub that satisfies the AccessorCache contract without any real caching logic. */
    private static class DummyCache implements IAccessorCache {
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

    private final IAccessorCache dummyCache = new DummyCache();

    /**
     * Verify that {@link ConceptSetFilterComponentAccessorR4#getOp()} returns an empty {@link Optional}
     * when the underlying {@link ConceptSetFilterComponent} has no operator set.
     */
    @Test
    public void testGetOpWhenNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // no op set
        ConceptSetFilterComponentAccessorR4 accessor = new ConceptSetFilterComponentAccessorR4(dummyCache, filter);

        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("Expected empty Optional when op not present", result.isPresent());
    }

    /**
     * Verify that each FHIR {@code FilterOperator} value (except {@code NULL}) is correctly translated
     * to the corresponding accessor {@link FilterOperator}. The {@code NULL} case must result in an empty
     * {@link Optional}.
     */
    @Test
    public void testGetOpTranslationForAllOperators() {
        // Mapping from the FHIR enum to the accessor enum; the names are identical, so we can use valueOf().
        for (FhirFilterOperator fhirOp : FhirFilterOperator.values()) {
            ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
            filter.setOp(fhirOp);

            ConceptSetFilterComponentAccessorR4 accessor = new ConceptSetFilterComponentAccessorR4(dummyCache, filter);
            Optional<FilterOperator> opt = accessor.getOp();

            if (fhirOp == FhirFilterOperator.NULL) {
                assertFalse("NULL operator should yield empty Optional", opt.isPresent());
            } else {
                assertTrue("Operator " + fhirOp + " should yield a present Optional", opt.isPresent());
                // The accessor enum constants share the same names, so we can compare by name.
                assertEquals("Mismatched operator translation for " + fhirOp,
                        FilterOperator.valueOf(fhirOp.name()), opt.get());
            }
        }
    }

    /**
     * Verify {@link ConceptSetFilterComponentAccessorR4#getProperty()} when the property is present.
     */
    @Test
    public void testGetPropertyWhenPresent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("myProperty");
        ConceptSetFilterComponentAccessorR4 accessor = new ConceptSetFilterComponentAccessorR4(dummyCache, filter);

        Optional<String> result = accessor.getProperty();
        assertTrue("Expected property Optional to be present", result.isPresent());
        assertEquals("myProperty", result.get());
    }

    /**
     * Verify {@link ConceptSetFilterComponentAccessorR4#getProperty()} when the property is not set.
     */
    @Test
    public void testGetPropertyWhenAbsent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // no property set
        ConceptSetFilterComponentAccessorR4 accessor = new ConceptSetFilterComponentAccessorR4(dummyCache, filter);

        Optional<String> result = accessor.getProperty();
        assertFalse("Expected empty Optional when property not present", result.isPresent());
    }

    /**
     * Verify that an empty string property is still considered present (FHIR's {@code hasProperty()}
     * returns {@code true} for an explicitly set empty value). The accessor should return the empty string.
     */
    @Test
    public void testGetPropertyWhenEmptyString() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty(""); // explicitly set to empty string
        ConceptSetFilterComponentAccessorR4 accessor = new ConceptSetFilterComponentAccessorR4(dummyCache, filter);

        Optional<String> result = accessor.getProperty();
        assertTrue("Empty string property should be present", result.isPresent());
        assertEquals("", result.get());
    }

    /**
     * Verify {@link ConceptSetFilterComponentAccessorR4#getValue()} when the value is present.
     */
    @Test
    public void testGetValueWhenPresent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("someValue");
        ConceptSetFilterComponentAccessorR4 accessor = new ConceptSetFilterComponentAccessorR4(dummyCache, filter);

        Optional<String> result = accessor.getValue();
        assertTrue("Expected value Optional to be present", result.isPresent());
        assertEquals("someValue", result.get());
    }

    /**
     * Verify {@link ConceptSetFilterComponentAccessorR4#getValue()} when the value is not set.
     */
    @Test
    public void testGetValueWhenAbsent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent(); // no value set
        ConceptSetFilterComponentAccessorR4 accessor = new ConceptSetFilterComponentAccessorR4(dummyCache, filter);

        Optional<String> result = accessor.getValue();
        assertFalse("Expected empty Optional when value not present", result.isPresent());
    }

    /**
     * Verify that an explicitly set empty string value is treated as present.
     */
    @Test
    public void testGetValueWhenEmptyString() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue(""); // explicitly set to empty string
        ConceptSetFilterComponentAccessorR4 accessor = new ConceptSetFilterComponentAccessorR4(dummyCache, filter);

        Optional<String> result = accessor.getValue();
        assertTrue("Empty string value should be present", result.isPresent());
        assertEquals("", result.get());
    }
}

package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r5.model.ValueSet.FilterOperator as ModelFilterOperator;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConceptSetFilterComponentAccessorR5Test {

    /** Helper to create the accessor under test with a mocked cache. */
    private ConceptSetFilterComponentAccessorR5 createAccessor(ConceptSetFilterComponent filter) {
        IAccessorCache mockCache = Mockito.mock(IAccessorCache.class);
        // The cache is not used by the methods we test, so a simple mock is sufficient.
        return new ConceptSetFilterComponentAccessorR5(mockCache, filter);
    }

    @Test
    public void testGetOpWhenOpIsSet() {
        // Test a representative subset of the enum values (including the special NULL case)
        ModelFilterOperator[] modelOps = {
                ModelFilterOperator.EQUAL,
                ModelFilterOperator.ISA,
                ModelFilterOperator.DESCENDENTOF,
                ModelFilterOperator.ISNOTA,
                ModelFilterOperator.REGEX,
                ModelFilterOperator.IN,
                ModelFilterOperator.NOTIN,
                ModelFilterOperator.GENERALIZES,
                ModelFilterOperator.EXISTS,
                ModelFilterOperator.CHILDOF,
                ModelFilterOperator.DESCENDENTLEAF,
                ModelFilterOperator.NULL // special case that should map to Optional.empty()
        };

        for (ModelFilterOperator modelOp : modelOps) {
            ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
            filter.setOp(modelOp);
            ConceptSetFilterComponentAccessorR5 accessor = createAccessor(filter);

            Optional<FilterOperator> result = accessor.getOp();

            if (modelOp == ModelFilterOperator.NULL) {
                assertFalse("NULL operator should result in empty Optional", result.isPresent());
            } else {
                assertTrue("Operator " + modelOp + " should be present", result.isPresent());
                // The accessor's enum has the same name as the model enum, so we can compare by name
                assertEquals("Mapping for operator " + modelOp,
                        FilterOperator.valueOf(modelOp.name()), result.get());
            }
        }
    }

    @Test
    public void testGetOpWhenOpNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        // Do NOT set an operator – the component reports hasOp() == false
        ConceptSetFilterComponentAccessorR5 accessor = createAccessor(filter);

        Optional<FilterOperator> result = accessor.getOp();
        assertFalse("getOp() should return empty when no operator is set", result.isPresent());
    }

    @Test
    public void testGetPropertyWhenSet() {
        String propertyValue = "someProperty";
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty(propertyValue);
        ConceptSetFilterComponentAccessorR5 accessor = createAccessor(filter);

        Optional<String> result = accessor.getProperty();
        assertTrue("Property should be present", result.isPresent());
        assertEquals(propertyValue, result.get());
    }

    @Test
    public void testGetPropertyWhenNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        // No property is set
        ConceptSetFilterComponentAccessorR5 accessor = createAccessor(filter);

        Optional<String> result = accessor.getProperty();
        assertFalse("Property should be absent when not set", result.isPresent());
    }

    @Test
    public void testGetValueWhenSet() {
        String value = "someValue";
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue(value);
        ConceptSetFilterComponentAccessorR5 accessor = createAccessor(filter);

        Optional<String> result = accessor.getValue();
        assertTrue("Value should be present", result.isPresent());
        assertEquals(value, result.get());
    }

    @Test
    public void testGetValueWhenNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        // No value is set
        ConceptSetFilterComponentAccessorR5 accessor = createAccessor(filter);

        Optional<String> result = accessor.getValue();
        assertFalse("Value should be absent when not set", result.isPresent());
    }

    @Test
    public void testCombinedFieldsPresence() {
        // Verify that the accessor works correctly when multiple fields are set simultaneously.
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ModelFilterOperator.IN);
        filter.setProperty("code");
        filter.setValue("12345");

        ConceptSetFilterComponentAccessorR5 accessor = createAccessor(filter);

        // Op
        Optional<FilterOperator> opOpt = accessor.getOp();
        assertTrue(opOpt.isPresent());
        assertEquals(FilterOperator.IN, opOpt.get());

        // Property
        Optional<String> propOpt = accessor.getProperty();
        assertTrue(propOpt.isPresent());
        assertEquals("code", propOpt.get());

        // Value
        Optional<String> valueOpt = accessor.getValue();
        assertTrue(valueOpt.isPresent());
        assertEquals("12345", valueOpt.get());
    }

    @Test
    public void testToStringDoesNotThrow() {
        // Ensure that the inherited toString() method from BaseAccessorR5 works without throwing.
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR5 accessor = createAccessor(filter);

        String description = accessor.toString();
        assertNotNull("toString() should never return null", description);
        // The exact format is not defined; we only assert that it contains the class name.
        assertThat(description, containsString(ConceptSetFilterComponentAccessorR5.class.getSimpleName()));
    }
}

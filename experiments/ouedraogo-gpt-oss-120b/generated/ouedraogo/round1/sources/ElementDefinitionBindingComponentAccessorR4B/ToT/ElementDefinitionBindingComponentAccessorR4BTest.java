package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4b.model.Enumerations;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ElementDefinitionBindingComponentAccessorR4BTest {

    /** Minimal stub for IAccessorCache – the accessor under test does not use the cache
     *  for the behaviours we validate, so returning {@code null} is sufficient. */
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

    /** Helper to create the accessor under test. */
    private ElementDefinitionBindingComponentAccessorR4B createAccessor(ElementDefinitionBindingComponent comp) {
        return new ElementDefinitionBindingComponentAccessorR4B(DUMMY_CACHE, comp);
    }

    // -------------------------------------------------------------------------
    // isRequired() tests
    // -------------------------------------------------------------------------

    @Test
    public void isRequired_ShouldReturnEmpty_WhenStrengthNotSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        // no strength set – hasStrength() is false
        ElementDefinitionBindingComponentAccessorR4B accessor = createAccessor(comp);

        Optional<Boolean> result = accessor.isRequired();

        assertFalse("Result must be empty when strength is absent", result.isPresent());
    }

    @Test
    public void isRequired_ShouldReturnTrue_WhenStrengthIsRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);
        ElementDefinitionBindingComponentAccessorR4B accessor = createAccessor(comp);

        Optional<Boolean> result = accessor.isRequired();

        assertTrue("Result must be present", result.isPresent());
        assertTrue("Required strength must yield true", result.get());
    }

    @Test
    public void isRequired_ShouldReturnFalse_WhenStrengthIsNotRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXTENSIBLE);
        ElementDefinitionBindingComponentAccessorR4B accessor = createAccessor(comp);

        Optional<Boolean> result = accessor.isRequired();

        assertTrue("Result must be present", result.isPresent());
        assertFalse("Non‑required strength must yield false", result.get());
    }

    // -------------------------------------------------------------------------
    // getStrength() tests
    // -------------------------------------------------------------------------

    @Test
    public void getStrength_ShouldReturnEmpty_WhenStrengthNotSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        ElementDefinitionBindingComponentAccessorR4B accessor = createAccessor(comp);

        Optional<BindingStrength> result = accessor.getStrength();

        assertFalse("Result must be empty when strength is absent", result.isPresent());
    }

    @Test
    public void getStrength_ShouldMapAllKnownValues() {
        // iterate over the known HL7 enum values and verify the mapping
        for (Enumerations.BindingStrength hl7Strength : new Enumerations.BindingStrength[]{
                Enumerations.BindingStrength.EXAMPLE,
                Enumerations.BindingStrength.EXTENSIBLE,
                Enumerations.BindingStrength.PREFERRED,
                Enumerations.BindingStrength.REQUIRED}) {

            ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
            comp.setStrength(hl7Strength);
            ElementDefinitionBindingComponentAccessorR4B accessor = createAccessor(comp);

            Optional<BindingStrength> result = accessor.getStrength();

            assertTrue("Result must be present for strength " + hl7Strength, result.isPresent());

            BindingStrength expected = BindingStrength.valueOf(hl7Strength.name());
            assertEquals("Mapped value must match for " + hl7Strength, expected, result.get());
        }
    }

    @Test
    public void getStrength_ShouldReturnEmpty_ForUnknownStrength() {
        // HL7 defines a NULL value that is not part of the explicit switch‑case.
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.NULL);
        ElementDefinitionBindingComponentAccessorR4B accessor = createAccessor(comp);

        Optional<BindingStrength> result = accessor.getStrength();

        assertFalse("Result must be empty for unknown/NULL strength", result.isPresent());
    }

    // -------------------------------------------------------------------------
    // getValueSet() tests
    // -------------------------------------------------------------------------

    @Test
    public void getValueSet_ShouldReturnEmpty_WhenNoValueSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        // no value set set – hasValueSet() is false
        ElementDefinitionBindingComponentAccessorR4B accessor = createAccessor(comp);

        Optional<String> result = accessor.getValueSet();

        assertFalse("Result must be empty when valueSet is absent", result.isPresent());
    }

    @Test
    public void getValueSet_ShouldReturnValue_WhenValueSetPresent() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        String uri = "http://example.org/fhir/ValueSet/test";
        comp.setValueSet(uri);
        ElementDefinitionBindingComponentAccessorR4B accessor = createAccessor(comp);

        Optional<String> result = accessor.getValueSet();

        assertTrue("Result must be present when valueSet is set", result.isPresent());
        assertEquals("Returned valueSet must match the one set on the model", uri, result.get());
    }

    // -------------------------------------------------------------------------
    // Equality & hashCode (inherited from ElementAccessorR4B / BaseAccessorR4B)
    // -------------------------------------------------------------------------

    @Test
    public void equalsAndHashCode_ShouldRespectUnderlyingComponent() {
        ElementDefinitionBindingComponent comp1 = new ElementDefinitionBindingComponent();
        comp1.setStrength(Enumerations.BindingStrength.REQUIRED);
        comp1.setValueSet("urn:vs:1");

        ElementDefinitionBindingComponent comp2 = new ElementDefinitionBindingComponent();
        comp2.setStrength(Enumerations.BindingStrength.REQUIRED);
        comp2.setValueSet("urn:vs:1");

        ElementDefinitionBindingComponentAccessorR4B acc1 = createAccessor(comp1);
        ElementDefinitionBindingComponentAccessorR4B acc2 = createAccessor(comp2);
        ElementDefinitionBindingComponentAccessorR4B acc3 = createAccessor(comp1); // same instance as acc1's model

        // Equality based on the wrapped model object (the binding component)
        assertEquals("Accessors wrapping equal components must be equal", acc1, acc3);
        assertNotEquals("Accessors wrapping different components must not be equal", acc1, acc2);
        assertEquals("Equal objects must have same hashCode", acc1.hashCode(), acc3.hashCode());
    }
}

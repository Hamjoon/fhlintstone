package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import de.fhlintstone.accessors.model.BindingStrength;
import org.hl7.fhir.r4.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4.model.Enumerations;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementDefinitionBindingComponentAccessorR4Test {

    /**
     * Very small stub implementation of {@link IAccessorCache}. The accessor under test does not
     * use the cache for the methods we verify, so a no‑op implementation is sufficient.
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

    /** Helper to build the accessor under test. */
    private ElementDefinitionBindingComponentAccessorR4 accessor(ElementDefinitionBindingComponent component) {
        return new ElementDefinitionBindingComponentAccessorR4(cache, component);
    }

    /* --------------------------------------------------------------------- *
     *                     isRequired() tests
     * --------------------------------------------------------------------- */

    @Test
    public void isRequired_returnsTrueWhenStrengthIsRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);

        Optional<Boolean> result = accessor(comp).isRequired();

        assertTrue("Expected isRequired() to be present", result.isPresent());
        assertTrue("Expected isRequired() to be true for REQUIRED strength", result.get());
    }

    @Test
    public void isRequired_returnsFalseWhenStrengthIsNotRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        Optional<Boolean> result = accessor(comp).isRequired();

        assertTrue("Expected isRequired() to be present", result.isPresent());
        assertFalse("Expected isRequired() to be false for non‑REQUIRED strength", result.get());
    }

    @Test
    public void isRequired_returnsEmptyWhenNoStrengthSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent(); // no strength

        Optional<Boolean> result = accessor(comp).isRequired();

        assertFalse("Expected isRequired() to be empty when strength is absent", result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *                     getStrength() tests
     * --------------------------------------------------------------------- */

    @Test
    public void getStrength_mapsExampleCorrectly() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXAMPLE);

        Optional<BindingStrength> result = accessor(comp).getStrength();

        assertTrue(result.isPresent());
        assertEquals(BindingStrength.EXAMPLE, result.get());
    }

    @Test
    public void getStrength_mapsExtensibleCorrectly() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        Optional<BindingStrength> result = accessor(comp).getStrength();

        assertTrue(result.isPresent());
        assertEquals(BindingStrength.EXTENSIBLE, result.get());
    }

    @Test
    public void getStrength_mapsPreferredCorrectly() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.PREFERRED);

        Optional<BindingStrength> result = accessor(comp).getStrength();

        assertTrue(result.isPresent());
        assertEquals(BindingStrength.PREFERRED, result.get());
    }

    @Test
    public void getStrength_mapsRequiredCorrectly() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);

        Optional<BindingStrength> result = accessor(comp).getStrength();

        assertTrue(result.isPresent());
        assertEquals(BindingStrength.REQUIRED, result.get());
    }

    @Test
    public void getStrength_returnsEmptyWhenNoStrengthSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent(); // no strength

        Optional<BindingStrength> result = accessor(comp).getStrength();

        assertFalse("Expected empty Optional when strength is not set", result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *                     getValueSet() tests
     * --------------------------------------------------------------------- */

    @Test
    public void getValueSet_returnsValueWhenPresent() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        String uri = "http://example.org/fhir/ValueSet/Test";
        comp.setValueSet(uri);

        Optional<String> result = accessor(comp).getValueSet();

        assertTrue(result.isPresent());
        assertEquals(uri, result.get());
    }

    @Test
    public void getValueSet_returnsEmptyWhenNotPresent() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent(); // no valueSet

        Optional<String> result = accessor(comp).getValueSet();

        assertFalse("Expected empty Optional when valueSet is not set", result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *                     Combined scenarios
     * --------------------------------------------------------------------- */

    @Test
    public void combinedScenario_allMethodsWorkTogether() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);
        comp.setValueSet("http://example.org/valueset/combined");

        ElementDefinitionBindingComponentAccessorR4 accessor = accessor(comp);

        // isRequired → true
        Optional<Boolean> required = accessor.isRequired();
        assertTrue(required.isPresent());
        assertTrue(required.get());

        // getStrength → REQUIRED
        Optional<BindingStrength> strength = accessor.getStrength();
        assertTrue(strength.isPresent());
        assertEquals(BindingStrength.REQUIRED, strength.get());

        // getValueSet → the URI we set
        Optional<String> valueSet = accessor.getValueSet();
        assertTrue(valueSet.isPresent());
        assertEquals("http://example.org/valueset/combined", valueSet.get());
    }
}

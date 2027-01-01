package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r5.model.Enumerations;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementDefinitionBindingComponentAccessorR5Test {

    /** Minimal dummy cache – the accessor does not use the cache for the behaviour under test. */
    private static final IAccessorCache DUMMY_CACHE = new IAccessorCache() {
        @Override public IAccessor getAccessor(Object modelObject) { return null; }
        @Override public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) { return null; }
    };

    /** Helper to create the accessor under test. */
    private ElementDefinitionBindingComponentAccessorR5 accessor(ElementDefinitionBindingComponent component) {
        return new ElementDefinitionBindingComponentAccessorR5(DUMMY_CACHE, component);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for isRequired()
     * --------------------------------------------------------------------- */

    @Test
    public void isRequired_returnsTrueWhenStrengthIsRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);

        Optional<Boolean> result = accessor(comp).isRequired();

        assertTrue("Expected isRequired to be present", result.isPresent());
        assertTrue("Expected isRequired to be true for REQUIRED strength", result.get());
    }

    @Test
    public void isRequired_returnsFalseWhenStrengthIsNotRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        Optional<Boolean> result = accessor(comp).isRequired();

        assertTrue("Expected isRequired to be present", result.isPresent());
        assertFalse("Expected isRequired to be false for non‑REQUIRED strength", result.get());
    }

    @Test
    public void isRequired_returnsEmptyWhenNoStrengthSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent(); // no strength

        Optional<Boolean> result = accessor(comp).isRequired();

        assertFalse("Expected isRequired to be empty when strength is absent", result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getStrength()
     * --------------------------------------------------------------------- */

    @Test
    public void getStrength_mapsExample() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXAMPLE);

        Optional<BindingStrength> result = accessor(comp).getStrength();

        assertTrue(result.isPresent());
        assertEquals(BindingStrength.EXAMPLE, result.get());
    }

    @Test
    public void getStrength_mapsExtensible() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        Optional<BindingStrength> result = accessor(comp).getStrength();

        assertTrue(result.isPresent());
        assertEquals(BindingStrength.EXTENSIBLE, result.get());
    }

    @Test
    public void getStrength_mapsPreferred() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.PREFERRED);

        Optional<BindingStrength> result = accessor(comp).getStrength();

        assertTrue(result.isPresent());
        assertEquals(BindingStrength.PREFERRED, result.get());
    }

    @Test
    public void getStrength_mapsRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);

        Optional<BindingStrength> result = accessor(comp).getStrength();

        assertTrue(result.isPresent());
        assertEquals(BindingStrength.REQUIRED, result.get());
    }

    @Test
    public void getStrength_returnsEmptyForUnknownStrength() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        // BindingStrength.NULL is the sentinel for “unknown / not set” in the FHIR model
        comp.setStrength(Enumerations.BindingStrength.NULL);

        Optional<BindingStrength> result = accessor(comp).getStrength();

        assertFalse("Expected empty Optional for unknown strength", result.isPresent());
    }

    @Test
    public void getStrength_returnsEmptyWhenNoStrength() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent(); // no strength

        Optional<BindingStrength> result = accessor(comp).getStrength();

        assertFalse("Expected empty Optional when strength is not present", result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getValueSet()
     * --------------------------------------------------------------------- */

    @Test
    public void getValueSet_returnsValueWhenPresent() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        String uri = "http://example.org/fhir/ValueSet/test";
        comp.setValueSet(uri);

        Optional<String> result = accessor(comp).getValueSet();

        assertTrue(result.isPresent());
        assertEquals(uri, result.get());
    }

    @Test
    public void getValueSet_returnsEmptyWhenAbsent() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent(); // no valueSet

        Optional<String> result = accessor(comp).getValueSet();

        assertFalse("Expected empty Optional when valueSet is not set", result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Integration sanity test – ensures the wrapper does not alter the
     *  underlying component beyond the contract.
     * --------------------------------------------------------------------- */

    @Test
    public void accessorReflectsUnderlyingComponentStateChanges() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        ElementDefinitionBindingComponentAccessorR5 acc = accessor(comp);

        // initially no strength / valueSet
        assertFalse(acc.isRequired().isPresent());
        assertFalse(acc.getStrength().isPresent());
        assertFalse(acc.getValueSet().isPresent());

        // mutate the wrapped component
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);
        comp.setValueSet("urn:example:vs");

        // accessor should now see the updated state
        assertTrue(acc.isRequired().isPresent());
        assertTrue(acc.isRequired().get()); // REQUIRED => true
        assertTrue(acc.getStrength().isPresent());
        assertEquals(BindingStrength.REQUIRED, acc.getStrength().get());
        assertTrue(acc.getValueSet().isPresent());
        assertEquals("urn:example:vs", acc.getValueSet().get());
    }
}

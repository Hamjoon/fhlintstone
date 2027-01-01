package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4b.model.Enumerations;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ElementDefinitionBindingComponentAccessorR4BTest {

    /**
     * Minimal dummy implementation of {@link IAccessorCache}. The accessor under test does not
     * interact with the cache, therefore returning {@code null} is sufficient.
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

    private static final IAccessorCache DUMMY_CACHE = new DummyCache();

    /** Helper to create the accessor under test. */
    private ElementDefinitionBindingComponentAccessorR4B accessorFor(ElementDefinitionBindingComponent comp) {
        return new ElementDefinitionBindingComponentAccessorR4B(DUMMY_CACHE, comp);
    }

    /* ----------------------------------------------------------------------
     * Tests for isRequired()
     * ---------------------------------------------------------------------- */

    @Test
    public void isRequired_ReturnsTrueWhenStrengthIsRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED); // hasStrength == true

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(comp);

        Optional<Boolean> result = accessor.isRequired();
        assertTrue("Expected a present Optional", result.isPresent());
        assertTrue("Expected isRequired() to be true for REQUIRED strength", result.get());
    }

    @Test
    public void isRequired_ReturnsFalseWhenStrengthIsNotRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXTENSIBLE); // not REQUIRED

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(comp);

        Optional<Boolean> result = accessor.isRequired();
        assertTrue("Expected a present Optional", result.isPresent());
        assertFalse("Expected isRequired() to be false for non‑REQUIRED strength", result.get());
    }

    @Test
    public void isRequired_ReturnsEmptyWhenStrengthNotSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        // No call to setStrength -> hasStrength() == false

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(comp);

        Optional<Boolean> result = accessor.isRequired();
        assertFalse("Expected Optional.empty() when strength is not set", result.isPresent());
    }

    /* ----------------------------------------------------------------------
     * Tests for getStrength()
     * ---------------------------------------------------------------------- */

    @Test
    public void getStrength_MapsExample() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXAMPLE);

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(comp);

        Optional<BindingStrength> result = accessor.getStrength();
        assertTrue(result.isPresent());
        assertEquals(BindingStrength.EXAMPLE, result.get());
    }

    @Test
    public void getStrength_MapsExtensible() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(comp);

        Optional<BindingStrength> result = accessor.getStrength();
        assertTrue(result.isPresent());
        assertEquals(BindingStrength.EXTENSIBLE, result.get());
    }

    @Test
    public void getStrength_MapsPreferred() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.PREFERRED);

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(comp);

        Optional<BindingStrength> result = accessor.getStrength();
        assertTrue(result.isPresent());
        assertEquals(BindingStrength.PREFERRED, result.get());
    }

    @Test
    public void getStrength_MapsRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(comp);

        Optional<BindingStrength> result = accessor.getStrength();
        assertTrue(result.isPresent());
        assertEquals(BindingStrength.REQUIRED, result.get());
    }

    @Test
    public void getStrength_ReturnsEmptyWhenNotSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        // strength not set

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(comp);

        Optional<BindingStrength> result = accessor.getStrength();
        assertFalse("Expected empty Optional when strength is not set", result.isPresent());
    }

    /* ----------------------------------------------------------------------
     * Tests for getValueSet()
     * ---------------------------------------------------------------------- */

    @Test
    public void getValueSet_ReturnsValueWhenSet() {
        String uri = "http://example.org/fhir/ValueSet/test";
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setValueSet(uri); // hasValueSet() == true

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(comp);

        Optional<String> result = accessor.getValueSet();
        assertTrue("Expected a present Optional", result.isPresent());
        assertEquals(uri, result.get());
    }

    @Test
    public void getValueSet_ReturnsEmptyWhenNotSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        // No value set

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(comp);

        Optional<String> result = accessor.getValueSet();
        assertFalse("Expected Optional.empty() when valueSet is not set", result.isPresent());
    }

    /* ----------------------------------------------------------------------
     * Equality / hashCode sanity check (inherited from ElementAccessorR4B)
     * ---------------------------------------------------------------------- */

    @Test
    public void equalsAndHashCode_WorkAsExpected() {
        ElementDefinitionBindingComponent comp1 = new ElementDefinitionBindingComponent();
        comp1.setStrength(Enumerations.BindingStrength.REQUIRED);
        comp1.setValueSet("urn:vs:1");

        ElementDefinitionBindingComponent comp2 = new ElementDefinitionBindingComponent();
        comp2.setStrength(Enumerations.BindingStrength.REQUIRED);
        comp2.setValueSet("urn:vs:1");

        ElementDefinitionBindingComponentAccessorR4B a1 = accessorFor(comp1);
        ElementDefinitionBindingComponentAccessorR4B a2 = accessorFor(comp2);

        // The underlying model objects are different instances, therefore the accessors
        // should NOT be equal (the generated equals uses the superclass which includes the wrapped element).
        assertNotEquals("Different wrapped components should not be equal", a1, a2);
        assertNotEquals(a1.hashCode(), a2.hashCode());

        // Equality with itself
        assertEquals(a1, a1);
        assertEquals(a1.hashCode(), a1.hashCode());
    }
}

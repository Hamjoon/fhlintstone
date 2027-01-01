package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r5.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r5.model.Enumerations;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementDefinitionBindingComponentAccessorR5Test {

    /** Simple stub implementation of IAccessorCache – the accessor under test never uses the cache. */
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

    /** Helper that creates the accessor under test for a given binding component. */
    private ElementDefinitionBindingComponentAccessorR5 createAccessor(ElementDefinitionBindingComponent comp) {
        return new ElementDefinitionBindingComponentAccessorR5(DUMMY_CACHE, comp);
    }

    /* ----------------------------------------------------------------------
     *  Tests for isRequired()
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsRequiredWhenStrengthIsRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);
        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);

        Optional<Boolean> result = accessor.isRequired();
        assertTrue("isRequired should be present", result.isPresent());
        assertTrue("isRequired should be true for REQUIRED strength", result.get());
    }

    @Test
    public void testIsRequiredWhenStrengthIsNotRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXAMPLE);
        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);

        Optional<Boolean> result = accessor.isRequired();
        assertTrue("isRequired should be present", result.isPresent());
        assertFalse("isRequired should be false for non‑REQUIRED strength", result.get());
    }

    @Test
    public void testIsRequiredWhenNoStrengthSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        // do NOT call setStrength – the component reports hasStrength() == false
        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);

        Optional<Boolean> result = accessor.isRequired();
        assertFalse("isRequired should be empty when strength is absent", result.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Tests for getStrength()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetStrengthMapsExample() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXAMPLE);
        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);

        Optional<BindingStrength> result = accessor.getStrength();
        assertTrue(result.isPresent());
        assertEquals(BindingStrength.EXAMPLE, result.get());
    }

    @Test
    public void testGetStrengthMapsExtensible() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXTENSIBLE);
        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);

        Optional<BindingStrength> result = accessor.getStrength();
        assertTrue(result.isPresent());
        assertEquals(BindingStrength.EXTENSIBLE, result.get());
    }

    @Test
    public void testGetStrengthMapsPreferred() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.PREFERRED);
        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);

        Optional<BindingStrength> result = accessor.getStrength();
        assertTrue(result.isPresent());
        assertEquals(BindingStrength.PREFERRED, result.get());
    }

    @Test
    public void testGetStrengthMapsRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);
        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);

        Optional<BindingStrength> result = accessor.getStrength();
        assertTrue(result.isPresent());
        assertEquals(BindingStrength.REQUIRED, result.get());
    }

    @Test
    public void testGetStrengthWhenNoStrengthSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        // No strength set – hasStrength() will be false
        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);

        Optional<BindingStrength> result = accessor.getStrength();
        assertFalse("getStrength should be empty when no strength is present", result.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Tests for getValueSet()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetValueSetWhenPresent() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        String uri = "http://example.org/fhir/ValueSet/test";
        comp.setValueSet(uri);
        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);

        Optional<String> result = accessor.getValueSet();
        assertTrue("valueSet should be present", result.isPresent());
        assertEquals(uri, result.get());
    }

    @Test
    public void testGetValueSetWhenAbsent() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        // No valueSet set – hasValueSet() will be false
        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);

        Optional<String> result = accessor.getValueSet();
        assertFalse("valueSet should be empty when not set", result.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / defensive tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorAcceptsNullCache() {
        // The accessor does not dereference the cache in any of its public methods.
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);
        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(null, comp);

        // Verify that methods still behave correctly.
        assertTrue(accessor.isRequired().orElse(false));
        assertEquals(BindingStrength.REQUIRED, accessor.getStrength().orElse(null));
    }
}

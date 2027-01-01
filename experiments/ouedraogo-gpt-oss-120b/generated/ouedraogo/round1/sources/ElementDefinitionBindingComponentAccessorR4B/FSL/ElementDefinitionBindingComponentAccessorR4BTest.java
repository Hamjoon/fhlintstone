package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;
import de.fhlintstone.accessors.model.BindingStrength;
import org.hl7.fhir.r4b.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4b.model.Enumerations;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementDefinitionBindingComponentAccessorR4BTest {

    /** Simple stub implementation of {@link IAccessorCache} – the accessor under test never uses it. */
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
    private static ElementDefinitionBindingComponentAccessorR4B accessorFor(
            ElementDefinitionBindingComponent component) {
        return new ElementDefinitionBindingComponentAccessorR4B(DUMMY_CACHE, component);
    }

    /* -------------------------------------------------
     *  Tests for isRequired()
     * ------------------------------------------------- */

    @Test
    public void isRequired_whenStrengthIsRequired_returnsTrue() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);
        Optional<Boolean> result = accessorFor(comp).isRequired();

        assertTrue("Expected Optional to be present", result.isPresent());
        assertTrue("Required strength should map to true", result.get());
    }

    @Test
    public void isRequired_whenStrengthIsNotRequired_returnsFalse() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXAMPLE);
        Optional<Boolean> result = accessorFor(comp).isRequired();

        assertTrue("Expected Optional to be present", result.isPresent());
        assertFalse("Non‑required strength should map to false", result.get());
    }

    @Test
    public void isRequired_whenNoStrength_isEmpty() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        // do NOT call setStrength – leave it unset
        Optional<Boolean> result = accessorFor(comp).isRequired();

        assertFalse("Expected Optional to be empty when strength is absent", result.isPresent());
    }

    /* -------------------------------------------------
     *  Tests for getStrength()
     * ------------------------------------------------- */

    @Test
    public void getStrength_whenStrengthIsExample_mapsToEnum() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXAMPLE);
        Optional<BindingStrength> result = accessorFor(comp).getStrength();

        assertEquals(Optional.of(BindingStrength.EXAMPLE), result);
    }

    @Test
    public void getStrength_whenStrengthIsExtensible_mapsToEnum() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXTENSIBLE);
        Optional<BindingStrength> result = accessorFor(comp).getStrength();

        assertEquals(Optional.of(BindingStrength.EXTENSIBLE), result);
    }

    @Test
    public void getStrength_whenStrengthIsPreferred_mapsToEnum() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.PREFERRED);
        Optional<BindingStrength> result = accessorFor(comp).getStrength();

        assertEquals(Optional.of(BindingStrength.PREFERRED), result);
    }

    @Test
    public void getStrength_whenStrengthIsRequired_mapsToEnum() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);
        Optional<BindingStrength> result = accessorFor(comp).getStrength();

        assertEquals(Optional.of(BindingStrength.REQUIRED), result);
    }

    @Test
    public void getStrength_whenNoStrength_isEmpty() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        // no strength set
        Optional<BindingStrength> result = accessorFor(comp).getStrength();

        assertFalse("Expected empty Optional when no strength is present", result.isPresent());
    }

    /* -------------------------------------------------
     *  Tests for getValueSet()
     * ------------------------------------------------- */

    @Test
    public void getValueSet_whenPresent_returnsValue() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        String uri = "http://example.org/fhir/ValueSet/test";
        comp.setValueSet(uri);
        Optional<String> result = accessorFor(comp).getValueSet();

        assertEquals(Optional.of(uri), result);
    }

    @Test
    public void getValueSet_whenAbsent_isEmpty() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        // leave valueSet unset
        Optional<String> result = accessorFor(comp).getValueSet();

        assertFalse("Expected empty Optional when valueSet is absent", result.isPresent());
    }
}

package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4.model.Enumerations;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementDefinitionBindingComponentAccessorR4Test {

    /**
     * Minimal stub of {@link IAccessorCache}. The accessor returned is never used by the
     * class under test, therefore {@code null} is acceptable.
     */
    private static final IAccessorCache DUMMY_CACHE = new IAccessorCache() {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    };

    private ElementDefinitionBindingComponentAccessorR4 createAccessor(ElementDefinitionBindingComponent component) {
        return new ElementDefinitionBindingComponentAccessorR4(DUMMY_CACHE, component);
    }

    /* --------------------------------------------------------------------- *
     *  isRequired() tests
     * --------------------------------------------------------------------- */

    @Test
    public void isRequired_whenStrengthIsRequired_returnsTrue() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);

        Optional<Boolean> result = createAccessor(comp).isRequired();

        assertTrue("Expected Optional to be present", result.isPresent());
        assertTrue("Binding with REQUIRED strength should be required", result.get());
    }

    @Test
    public void isRequired_whenStrengthIsExtensible_returnsFalse() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        Optional<Boolean> result = createAccessor(comp).isRequired();

        assertTrue("Expected Optional to be present", result.isPresent());
        assertFalse("Binding with EXTENSIBLE strength must not be required", result.get());
    }

    @Test
    public void isRequired_whenNoStrength_returnsEmpty() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent(); // no strength set

        Optional<Boolean> result = createAccessor(comp).isRequired();

        assertFalse("Expected Optional.empty() when strength is not defined", result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  getStrength() tests – mapping of FHIR enum to library enum
     * --------------------------------------------------------------------- */

    @Test
    public void getStrength_mapsExample() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXAMPLE);

        Optional<BindingStrength> result = createAccessor(comp).getStrength();

        assertTrue(result.isPresent());
        assertEquals(BindingStrength.EXAMPLE, result.get());
    }

    @Test
    public void getStrength_mapsExtensible() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        Optional<BindingStrength> result = createAccessor(comp).getStrength();

        assertTrue(result.isPresent());
        assertEquals(BindingStrength.EXTENSIBLE, result.get());
    }

    @Test
    public void getStrength_mapsPreferred() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.PREFERRED);

        Optional<BindingStrength> result = createAccessor(comp).getStrength();

        assertTrue(result.isPresent());
        assertEquals(BindingStrength.PREFERRED, result.get());
    }

    @Test
    public void getStrength_mapsRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);

        Optional<BindingStrength> result = createAccessor(comp).getStrength();

        assertTrue(result.isPresent());
        assertEquals(BindingStrength.REQUIRED, result.get());
    }

    @Test
    public void getStrength_whenNoStrength_returnsEmpty() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent(); // no strength

        Optional<BindingStrength> result = createAccessor(comp).getStrength();

        assertFalse("Expected empty Optional when no strength is defined", result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  getValueSet() tests
     * --------------------------------------------------------------------- */

    @Test
    public void getValueSet_whenSet_returnsValue() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        String uri = "http://hl7.org/fhir/ValueSet/example";
        comp.setValueSet(uri);

        Optional<String> result = createAccessor(comp).getValueSet();

        assertTrue(result.isPresent());
        assertEquals(uri, result.get());
    }

    @Test
    public void getValueSet_whenNotSet_returnsEmpty() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent(); // no valueSet

        Optional<String> result = createAccessor(comp).getValueSet();

        assertFalse("Expected empty Optional when valueSet is not defined", result.isPresent());
    }

    @Test
    public void getValueSet_whenEmptyString_setButPresent() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setValueSet(""); // HAPI treats empty string as a set value

        Optional<String> result = createAccessor(comp).getValueSet();

        assertTrue("Even an empty string counts as a present valueSet", result.isPresent());
        assertEquals("", result.get());
    }
}

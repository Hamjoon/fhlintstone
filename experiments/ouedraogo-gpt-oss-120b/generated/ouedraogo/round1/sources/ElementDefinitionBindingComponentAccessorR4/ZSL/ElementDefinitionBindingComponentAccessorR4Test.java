package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import de.fhlintstone.accessors.model.BindingStrength;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Enumerations;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElementDefinitionBindingComponentAccessorR4Test {

    /** Simple stub implementation of IAccessorCache – the accessor under test does not use the cache. */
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

    /** Helper to create a fresh accessor wrapping a newly created binding component. */
    private ElementDefinitionBindingComponentAccessorR4 createAccessor(ElementDefinition.ElementDefinitionBindingComponent comp) {
        return new ElementDefinitionBindingComponentAccessorR4(cache, comp);
    }

    @Test
    public void testIsRequiredWhenStrengthRequired() {
        ElementDefinition.ElementDefinitionBindingComponent comp = new ElementDefinition.ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR4 accessor = createAccessor(comp);
        Optional<Boolean> result = accessor.isRequired();

        assertTrue("Result should be present", result.isPresent());
        assertTrue("Required strength must map to true", result.get());
    }

    @Test
    public void testIsRequiredWhenStrengthExtensible() {
        ElementDefinition.ElementDefinitionBindingComponent comp = new ElementDefinition.ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        ElementDefinitionBindingComponentAccessorR4 accessor = createAccessor(comp);
        Optional<Boolean> result = accessor.isRequired();

        assertTrue("Result should be present", result.isPresent());
        assertFalse("Extensible strength must map to false", result.get());
    }

    @Test
    public void testIsRequiredWhenNoStrength() {
        ElementDefinition.ElementDefinitionBindingComponent comp = new ElementDefinition.ElementDefinitionBindingComponent();
        // do NOT set any strength

        ElementDefinitionBindingComponentAccessorR4 accessor = createAccessor(comp);
        Optional<Boolean> result = accessor.isRequired();

        assertFalse("Result must be empty when no strength is set", result.isPresent());
    }

    @Test
    public void testGetStrengthMappings() {
        // EXAMPLE
        ElementDefinition.ElementDefinitionBindingComponent compExample = new ElementDefinition.ElementDefinitionBindingComponent();
        compExample.setStrength(Enumerations.BindingStrength.EXAMPLE);
        assertEquals(Optional.of(BindingStrength.EXAMPLE), createAccessor(compExample).getStrength());

        // EXTENSIBLE
        ElementDefinition.ElementDefinitionBindingComponent compExtensible = new ElementDefinition.ElementDefinitionBindingComponent();
        compExtensible.setStrength(Enumerations.BindingStrength.EXTENSIBLE);
        assertEquals(Optional.of(BindingStrength.EXTENSIBLE), createAccessor(compExtensible).getStrength());

        // PREFERRED
        ElementDefinition.ElementDefinitionBindingComponent compPreferred = new ElementDefinition.ElementDefinitionBindingComponent();
        compPreferred.setStrength(Enumerations.BindingStrength.PREFERRED);
        assertEquals(Optional.of(BindingStrength.PREFERRED), createAccessor(compPreferred).getStrength());

        // REQUIRED
        ElementDefinition.ElementDefinitionBindingComponent compRequired = new ElementDefinition.ElementDefinitionBindingComponent();
        compRequired.setStrength(Enumerations.BindingStrength.REQUIRED);
        assertEquals(Optional.of(BindingStrength.REQUIRED), createAccessor(compRequired).getStrength());
    }

    @Test
    public void testGetStrengthWhenNoStrength() {
        ElementDefinition.ElementDefinitionBindingComponent comp = new ElementDefinition.ElementDefinitionBindingComponent();
        // No strength set
        Optional<BindingStrength> result = createAccessor(comp).getStrength();
        assertFalse("Result must be empty when no strength is present", result.isPresent());
    }

    @Test
    public void testGetValueSetWhenPresent() {
        String uri = "http://example.org/ValueSet/test";
        ElementDefinition.ElementDefinitionBindingComponent comp = new ElementDefinition.ElementDefinitionBindingComponent();
        comp.setValueSet(uri);

        ElementDefinitionBindingComponentAccessorR4 accessor = createAccessor(comp);
        Optional<String> result = accessor.getValueSet();

        assertTrue("ValueSet should be present", result.isPresent());
        assertEquals("Returned ValueSet URI must match the one set", uri, result.get());
    }

    @Test
    public void testGetValueSetWhenAbsent() {
        ElementDefinition.ElementDefinitionBindingComponent comp = new ElementDefinition.ElementDefinitionBindingComponent();
        // No valueSet set

        ElementDefinitionBindingComponentAccessorR4 accessor = createAccessor(comp);
        Optional<String> result = accessor.getValueSet();

        assertFalse("ValueSet result must be empty when not set", result.isPresent());
    }

    @Test
    public void testCombinedScenario() {
        // Set both strength and valueSet and verify all accessors work together
        ElementDefinition.ElementDefinitionBindingComponent comp = new ElementDefinition.ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);
        comp.setValueSet("urn:uuid:1234");

        ElementDefinitionBindingComponentAccessorR4 accessor = createAccessor(comp);

        // isRequired → true
        assertThat(accessor.isRequired(), is(Optional.of(true)));

        // getStrength → REQUIRED
        assertThat(accessor.getStrength(), is(Optional.of(BindingStrength.REQUIRED)));

        // getValueSet → the uri we set
        assertThat(accessor.getValueSet(), is(Optional.of("urn:uuid:1234")));
    }
}

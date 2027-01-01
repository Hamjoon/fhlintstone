package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.Enumerations;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementDefinitionBindingComponentAccessorR4BTest {

    /** Simple stub for IAccessorCache – the accessor under test never calls the cache,
     *  so a no‑op implementation is sufficient. */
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

    /* --------------------------------------------------------------------- *
     *  isRequired() – normal and edge cases
     * --------------------------------------------------------------------- */

    @Test
    public void testIsRequiredWhenStrengthNotSet_returnsEmpty() {
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        // no strength set
        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(cache, binding);

        Optional<Boolean> result = accessor.isRequired();
        assertFalse("Expected empty Optional when strength is not present", result.isPresent());
    }

    @Test
    public void testIsRequiredWhenStrengthIsRequired_returnsTrue() {
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(cache, binding);

        Optional<Boolean> result = accessor.isRequired();
        assertTrue("Expected Optional containing true for REQUIRED strength", result.isPresent());
        assertTrue("isRequired should be true for REQUIRED strength", result.get());
    }

    @Test
    public void testIsRequiredWhenStrengthIsNotRequired_returnsFalse() {
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(cache, binding);

        Optional<Boolean> result = accessor.isRequired();
        assertTrue("Expected Optional containing false for non‑REQUIRED strength", result.isPresent());
        assertFalse("isRequired should be false for EXTENSIBLE strength", result.get());
    }

    /* --------------------------------------------------------------------- *
     *  getStrength() – mapping to our own BindingStrength enum
     * --------------------------------------------------------------------- */

    @Test
    public void testGetStrengthWhenNotSet_returnsEmpty() {
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(cache, binding);

        Optional<BindingStrength> result = accessor.getStrength();
        assertFalse("Expected empty Optional when strength is not set", result.isPresent());
    }

    @Test
    public void testGetStrengthMapsAllValuesCorrectly() {
        // Helper array of pairs: (FHIR enum, our enum)
        Enumerations.BindingStrength[] fhirValues = {
                Enumerations.BindingStrength.EXAMPLE,
                Enumerations.BindingStrength.EXTENSIBLE,
                Enumerations.BindingStrength.PREFERRED,
                Enumerations.BindingStrength.REQUIRED
        };
        BindingStrength[] ourValues = {
                BindingStrength.EXAMPLE,
                BindingStrength.EXTENSIBLE,
                BindingStrength.PREFERRED,
                BindingStrength.REQUIRED
        };

        for (int i = 0; i < fhirValues.length; i++) {
            ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
            binding.setStrength(fhirValues[i]);

            ElementDefinitionBindingComponentAccessorR4B accessor =
                    new ElementDefinitionBindingComponentAccessorR4B(cache, binding);

            Optional<BindingStrength> result = accessor.getStrength();
            assertTrue("Expected Optional to be present for strength " + fhirValues[i], result.isPresent());
            assertEquals("Mapping mismatch for strength " + fhirValues[i],
                    ourValues[i], result.get());
        }
    }

    /* --------------------------------------------------------------------- *
     *  getValueSet() – present vs absent
     * --------------------------------------------------------------------- */

    @Test
    public void testGetValueSetWhenNotSet_returnsEmpty() {
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(cache, binding);

        Optional<String> result = accessor.getValueSet();
        assertFalse("Expected empty Optional when valueSet is not set", result.isPresent());
    }

    @Test
    public void testGetValueSetWhenSet_returnsValue() {
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        String uri = "http://example.org/fhir/ValueSet/Test";
        binding.setValueSet(uri);

        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(cache, binding);

        Optional<String> result = accessor.getValueSet();
        assertTrue("Expected Optional containing the valueSet URI", result.isPresent());
        assertEquals("Returned valueSet URI does not match", uri, result.get());
    }

    /* --------------------------------------------------------------------- *
     *  Constructor edge cases – null arguments
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullBindingComponent_throwsNPE() {
        // The class stores the bindingComponent directly; a null will cause NPE when any method is called.
        new ElementDefinitionBindingComponentAccessorR4B(cache, null);
    }

    @Test
    public void testMethodsAfterNullBindingComponent_throwNPE() {
        // Create accessor with a valid binding first, then replace internal field via reflection to simulate null.
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(cache, binding);

        // Force the private field to null (reflection) – this is purely to verify behavior; in real code the constructor protects against it.
        try {
            java.lang.reflect.Field f = ElementDefinitionBindingComponentAccessorR4B.class
                    .getDeclaredField("bindingComponent");
            f.setAccessible(true);
            f.set(accessor, null);
        } catch (Exception e) {
            fail("Reflection setup failed: " + e);
        }

        // All public methods should now throw NPE.
        try {
            accessor.isRequired();
            fail("Expected NPE from isRequired() when internal bindingComponent is null");
        } catch (NullPointerException ignored) { }

        try {
            accessor.getStrength();
            fail("Expected NPE from getStrength() when internal bindingComponent is null");
        } catch (NullPointerException ignored) { }

        try {
            accessor.getValueSet();
            fail("Expected NPE from getValueSet() when internal bindingComponent is null");
        } catch (NullPointerException ignored) { }
    }
}

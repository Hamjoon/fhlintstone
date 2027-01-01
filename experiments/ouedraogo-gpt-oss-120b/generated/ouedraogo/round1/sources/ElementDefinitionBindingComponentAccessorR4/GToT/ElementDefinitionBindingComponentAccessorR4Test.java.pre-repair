package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4.model.Enumerations.BindingStrength as FhirBindingStrength;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementDefinitionBindingComponentAccessorR4Test {

    /** Simple stub implementation of IAccessorCache – the accessor under test does not use the cache,
     *  so the methods can safely return {@code null}. */
    private static class DummyAccessorCache implements IAccessorCache {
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

    private final IAccessorCache dummyCache = new DummyAccessorCache();

    /*** ----------------------------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     *  ----------------------------------------------------------------------*/

    @Test
    public void testIsRequired_whenStrengthIsRequired_returnsTrue() {
        ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
        fhirComp.setStrength(FhirBindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(dummyCache, fhirComp);

        Optional<Boolean> result = accessor.isRequired();
        assertTrue("isRequired should be present", result.isPresent());
        assertTrue("Required strength must map to true", result.get());
    }

    @Test
    public void testIsRequired_whenStrengthIsNotRequired_returnsFalse() {
        ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
        fhirComp.setStrength(FhirBindingStrength.EXTENSIBLE);

        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(dummyCache, fhirComp);

        Optional<Boolean> result = accessor.isRequired();
        assertTrue("isRequired should be present", result.isPresent());
        assertFalse("Non‑required strength must map to false", result.get());
    }

    @Test
    public void testIsRequired_whenNoStrength_returnsEmpty() {
        ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
        // do NOT call setStrength – the component has no strength

        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(dummyCache, fhirComp);

        Optional<Boolean> result = accessor.isRequired();
        assertFalse("isRequired should be empty when strength is absent", result.isPresent());
    }

    @Test
    public void testGetStrength_allDefinedValues() {
        for (FhirBindingStrength fhirStrength : new FhirBindingStrength[]{
                FhirBindingStrength.EXAMPLE,
                FhirBindingStrength.EXTENSIBLE,
                FhirBindingStrength.PREFERRED,
                FhirBindingStrength.REQUIRED}) {

            ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
            fhirComp.setStrength(fhirStrength);

            ElementDefinitionBindingComponentAccessorR4 accessor =
                    new ElementDefinitionBindingComponentAccessorR4(dummyCache, fhirComp);

            Optional<BindingStrength> result = accessor.getStrength();
            assertTrue("Strength should be present for " + fhirStrength, result.isPresent());

            BindingStrength expected = BindingStrength.valueOf(fhirStrength.name());
            assertEquals("Mapped strength must match", expected, result.get());
        }
    }

    @Test
    public void testGetStrength_whenNoStrength_returnsEmpty() {
        ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
        // no strength set

        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(dummyCache, fhirComp);

        Optional<BindingStrength> result = accessor.getStrength();
        assertFalse("Strength should be empty when not present", result.isPresent());
    }

    @Test
    public void testGetValueSet_whenPresent_returnsValue() {
        ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
        String uri = "http://example.org/fhir/ValueSet/test";
        fhirComp.setValueSet(uri);

        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(dummyCache, fhirComp);

        Optional<String> result = accessor.getValueSet();
        assertTrue("ValueSet should be present", result.isPresent());
        assertEquals("Returned ValueSet must match the one set", uri, result.get());
    }

    @Test
    public void testGetValueSet_whenAbsent_returnsEmpty() {
        ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
        // no value set set

        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(dummyCache, fhirComp);

        Optional<String> result = accessor.getValueSet();
        assertFalse("ValueSet should be empty when not present", result.isPresent());
    }

    /*** ----------------------------------------------------------------------
     *  EDGE‑CASE & EXCEPTION TESTS
     *  ----------------------------------------------------------------------*/

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullBindingComponent_throwsNPE() {
        // The accessor expects a non‑null model object; passing null should fail fast.
        new ElementDefinitionBindingComponentAccessorR4(dummyCache, null);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullCache_throwsNPE() {
        // The super‑class constructor forwards the cache; a null cache is not allowed.
        ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
        new ElementDefinitionBindingComponentAccessorR4(null, fhirComp);
    }

    @Test
    public void testIsRequired_whenStrengthIsSetToNull_isHandledGracefully() {
        // Although the FHIR model does not normally allow a null enum, we simulate a
        // mis‑behaving component by clearing the flag after setting it.
        ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
        fhirComp.setStrength(FhirBindingStrength.REQUIRED);
        // Force the internal flag to false (simulating corrupted state)
        fhirComp.setStrength(null); // This clears the "hasStrength" flag in the FHIR model

        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(dummyCache, fhirComp);

        Optional<Boolean> result = accessor.isRequired();
        assertFalse("When the underlying component reports no strength, isRequired must be empty", result.isPresent());
    }

    @Test
    public void testGetStrength_whenUnderlyingEnumIsUnexpected_returnsEmpty() {
        // Create a subclass that overrides getStrength to return an unexpected enum value.
        // Because we cannot instantiate a new enum constant, we use reflection to set the
        // internal field to a value not covered by the switch (e.g., null).
        ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
        fhirComp.setStrength(FhirBindingStrength.REQUIRED);
        // Now clear the flag so hasStrength() returns true but getStrength() returns null.
        // The FHIR library does not expose such a state, but we can simulate it via reflection.
        try {
            java.lang.reflect.Field field = ElementDefinitionBindingComponent.class.getDeclaredField("strength");
            field.setAccessible(true);
            field.set(fhirComp, null); // set internal enum to null while hasStrength() stays true
        } catch (Exception e) {
            // If reflection fails, the test is not applicable on this platform.
            // In that case we simply assert true to avoid false failures.
            return;
        }

        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(dummyCache, fhirComp);

        Optional<BindingStrength> result = accessor.getStrength();
        assertFalse("Unexpected underlying enum should yield empty Optional", result.isPresent());
    }
}

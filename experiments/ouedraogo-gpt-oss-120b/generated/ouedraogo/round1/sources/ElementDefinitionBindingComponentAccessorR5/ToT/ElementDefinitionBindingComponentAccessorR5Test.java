package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r5.model.Enumerations;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElementDefinitionBindingComponentAccessorR5Test {

    /** Minimal stub of {@link IAccessorCache} – it is never consulted by the class under test. */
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

    /**
     * Helper that creates an accessor wrapping a freshly‑created {@link ElementDefinitionBindingComponent}.
     */
    private ElementDefinitionBindingComponentAccessorR5 createAccessor(ElementDefinitionBindingComponent component) {
        return new ElementDefinitionBindingComponentAccessorR5(DUMMY_CACHE, component);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for {@link ElementDefinitionBindingComponentAccessorR5#isRequired()}
     * --------------------------------------------------------------------- */

    @Test
    public void isRequired_returnsTrueWhenStrengthIsRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);

        Optional<Boolean> result = createAccessor(comp).isRequired();

        assertTrue("Optional should be present", result.isPresent());
        assertTrue("Required strength must map to true", result.get());
    }

    @Test
    public void isRequired_returnsFalseWhenStrengthIsNotRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXAMPLE);

        Optional<Boolean> result = createAccessor(comp).isRequired();

        assertTrue("Optional should be present", result.isPresent());
        assertFalse("Non‑required strength must map to false", result.get());
    }

    @Test
    public void isRequired_returnsEmptyWhenNoStrengthSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent(); // no strength

        Optional<Boolean> result = createAccessor(comp).isRequired();

        assertFalse("Optional must be empty when strength is absent", result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for {@link ElementDefinitionBindingComponentAccessorR5#getStrength()}
     * --------------------------------------------------------------------- */

    @Test
    public void getStrength_mapsAllKnownEnumerations() {
        for (Enumerations.BindingStrength fhirStrength : Enumerations.BindingStrength.values()) {
            // Skip the special "NULL" sentinel – it is not expected to be returned by a real model.
            if (fhirStrength == Enumerations.BindingStrength.NULL) {
                continue;
            }
            ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
            comp.setStrength(fhirStrength);

            Optional<BindingStrength> result = createAccessor(comp).getStrength();

            assertTrue("Strength should be present for " + fhirStrength, result.isPresent());

            BindingStrength expected = mapFhirToAccessorStrength(fhirStrength);
            assertEquals("Incorrect mapping for " + fhirStrength, expected, result.get());
        }
    }

    @Test
    public void getStrength_returnsEmptyWhenNoStrengthSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent(); // no strength

        Optional<BindingStrength> result = createAccessor(comp).getStrength();

        assertFalse("Optional must be empty when strength is absent", result.isPresent());
    }

    /**
     * Mirrors the mapping logic inside {@link ElementDefinitionBindingComponentAccessorR5#getStrength()}.
     */
    private static BindingStrength mapFhirToAccessorStrength(Enumerations.BindingStrength fhir) {
        switch (fhir) {
            case EXAMPLE:    return BindingStrength.EXAMPLE;
            case EXTENSIBLE: return BindingStrength.EXTENSIBLE;
            case PREFERRED:  return BindingStrength.PREFERRED;
            case REQUIRED:   return BindingStrength.REQUIRED;
            default:         return null; // unreachable for the enum values we test
        }
    }

    /* --------------------------------------------------------------------- *
     *  Tests for {@link ElementDefinitionBindingComponentAccessorR5#getValueSet()}
     * --------------------------------------------------------------------- */

    @Test
    public void getValueSet_returnsValueWhenSet() {
        String uri = "http://example.org/fhir/ValueSet/test";
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setValueSet(uri);

        Optional<String> result = createAccessor(comp).getValueSet();

        assertTrue("Optional should be present when value set is set", result.isPresent());
        assertEquals("Returned value set does not match", uri, result.get());
    }

    @Test
    public void getValueSet_returnsEmptyWhenNotSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent(); // no value set

        Optional<String> result = createAccessor(comp).getValueSet();

        assertFalse("Optional must be empty when value set is absent", result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Defensive test – ensure that the accessor does not modify the wrapped
     *  component when calling the read‑only methods.
     * --------------------------------------------------------------------- */

    @Test
    public void accessorMethods_doNotMutateUnderlyingComponent() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXTENSIBLE);
        comp.setValueSet("http://example.org/ValueSet/1");

        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);

        // invoke all read methods
        accessor.isRequired();
        accessor.getStrength();
        accessor.getValueSet();

        // after invocation the original component must still hold the same data
        assertEquals(Enumerations.BindingStrength.EXTENSIBLE, comp.getStrength());
        assertEquals("http://example.org/ValueSet/1", comp.getValueSet());
    }
}

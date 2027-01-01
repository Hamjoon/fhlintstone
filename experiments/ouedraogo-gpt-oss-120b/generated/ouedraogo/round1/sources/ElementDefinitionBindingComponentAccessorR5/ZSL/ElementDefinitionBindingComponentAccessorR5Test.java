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

    /** Simple stub implementation of {@link IAccessorCache} used in tests. */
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

    /* ---------------------------------------------------------------------- */
    /* isRequired() tests                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void isRequired_returnsTrueWhenStrengthIsRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(cache, comp);

        Optional<Boolean> result = accessor.isRequired();
        assertTrue("Expected isRequired() to be present", result.isPresent());
        assertTrue("Expected isRequired() to be true for REQUIRED strength", result.get());
    }

    @Test
    public void isRequired_returnsFalseWhenStrengthIsNotRequired() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(cache, comp);

        Optional<Boolean> result = accessor.isRequired();
        assertTrue("Expected isRequired() to be present", result.isPresent());
        assertFalse("Expected isRequired() to be false for non‑REQUIRED strength", result.get());
    }

    @Test
    public void isRequired_returnsEmptyWhenStrengthNotSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        // deliberately do NOT set strength

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(cache, comp);

        Optional<Boolean> result = accessor.isRequired();
        assertFalse("Expected isRequired() to be empty when strength is absent", result.isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /* getStrength() tests                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getStrength_mapsExampleCorrectly() {
        assertStrengthMapping(Enumerations.BindingStrength.EXAMPLE, BindingStrength.EXAMPLE);
    }

    @Test
    public void getStrength_mapsExtensibleCorrectly() {
        assertStrengthMapping(Enumerations.BindingStrength.EXTENSIBLE, BindingStrength.EXTENSIBLE);
    }

    @Test
    public void getStrength_mapsPreferredCorrectly() {
        assertStrengthMapping(Enumerations.BindingStrength.PREFERRED, BindingStrength.PREFERRED);
    }

    @Test
    public void getStrength_mapsRequiredCorrectly() {
        assertStrengthMapping(Enumerations.BindingStrength.REQUIRED, BindingStrength.REQUIRED);
    }

    @Test
    public void getStrength_returnsEmptyWhenNotSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        // no strength set

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(cache, comp);

        Optional<BindingStrength> result = accessor.getStrength();
        assertFalse("Expected getStrength() to be empty when strength is absent", result.isPresent());
    }

    private void assertStrengthMapping(Enumerations.BindingStrength fhirStrength,
                                       BindingStrength expected) {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(fhirStrength);

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(cache, comp);

        Optional<BindingStrength> result = accessor.getStrength();
        assertTrue("Expected getStrength() to be present for " + fhirStrength, result.isPresent());
        assertEquals("Mapping mismatch for " + fhirStrength, expected, result.get());
    }

    /* ---------------------------------------------------------------------- */
    /* getValueSet() tests                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getValueSet_returnsValueWhenSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setValueSet("http://example.org/ValueSet/test");

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(cache, comp);

        Optional<String> result = accessor.getValueSet();
        assertTrue("Expected getValueSet() to be present", result.isPresent());
        assertEquals("http://example.org/ValueSet/test", result.get());
    }

    @Test
    public void getValueSet_returnsEmptyWhenNotSet() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        // no value set

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(cache, comp);

        Optional<String> result = accessor.getValueSet();
        assertFalse("Expected getValueSet() to be empty when not set", result.isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /* equals / hashCode contract tests (generated by Lombok)                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void equalsAndHashCode_behaveAsExpected() {
        ElementDefinitionBindingComponent comp1 = new ElementDefinitionBindingComponent();
        comp1.setStrength(Enumerations.BindingStrength.REQUIRED);
        comp1.setValueSet("urn:vs:1");

        ElementDefinitionBindingComponent comp2 = new ElementDefinitionBindingComponent();
        comp2.setStrength(Enumerations.BindingStrength.REQUIRED);
        comp2.setValueSet("urn:vs:1");

        ElementDefinitionBindingComponentAccessorR5 accessor1 =
                new ElementDefinitionBindingComponentAccessorR5(cache, comp1);
        ElementDefinitionBindingComponentAccessorR5 accessor2 =
                new ElementDefinitionBindingComponentAccessorR5(cache, comp1); // same underlying instance
        ElementDefinitionBindingComponentAccessorR5 accessor3 =
                new ElementDefinitionBindingComponentAccessorR5(cache, comp2); // different instance but same values

        // same underlying component -> equal
        assertEquals(accessor1, accessor2);
        assertEquals(accessor1.hashCode(), accessor2.hashCode());

        // different underlying component (different object identity) -> not equal
        assertNotEquals(accessor1, accessor3);
    }

    /* ---------------------------------------------------------------------- */
    /* toString() delegation test (inherited from BaseAccessorR5)               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toString_containsUnderlyingComponentClassName() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(cache, comp);

        String str = accessor.toString();
        assertThat(str, containsString(ElementDefinitionBindingComponent.class.getSimpleName()));
    }
}

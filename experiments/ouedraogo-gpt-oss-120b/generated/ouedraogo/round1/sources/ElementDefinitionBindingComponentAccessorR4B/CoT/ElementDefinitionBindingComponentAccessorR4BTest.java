package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4b.model.Enumerations;
import org.junit.Test;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * JUnit‑4 test suite for {@link ElementDefinitionBindingComponentAccessorR4B}.
 *
 * The tests cover:
 *  • normal functionality of all public methods
 *  • edge‑cases where the wrapped {@code ElementDefinitionBindingComponent}
 *    does not have a strength or a value‑set
 *  • mapping of every FHIR {@code BindingStrength} to the library’s
 *    {@code BindingStrength} enum
 */
public class ElementDefinitionBindingComponentAccessorR4BTest {

    /** Helper to create a minimal (mocked) IAccessorCache – the accessor does not use it. */
    private static IAccessorCache dummyCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    /** --------------------------------------------------------------------- *
     *  isRequired() tests
     *  --------------------------------------------------------------------- */

    @Test
    public void testIsRequiredWhenStrengthRequired() {
        ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
        fhirComp.setStrength(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(dummyCache(), fhirComp);

        Optional<Boolean> result = accessor.isRequired();
        assertTrue("Expected present Optional", result.isPresent());
        assertTrue("REQUIRED strength should map to true", result.get());
    }

    @Test
    public void testIsRequiredWhenStrengthNotRequired() {
        ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
        fhirComp.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(dummyCache(), fhirComp);

        Optional<Boolean> result = accessor.isRequired();
        assertTrue("Expected present Optional", result.isPresent());
        assertFalse("Non‑REQUIRED strength should map to false", result.get());
    }

    @Test
    public void testIsRequiredWhenNoStrength() {
        ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
        // Do NOT set strength – hasStrength() will be false

        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(dummyCache(), fhirComp);

        Optional<Boolean> result = accessor.isRequired();
        assertFalse("Expected empty Optional when no strength is set", result.isPresent());
    }

    /** --------------------------------------------------------------------- *
     *  getStrength() tests
     *  --------------------------------------------------------------------- */

    @Test
    public void testGetStrengthMapsAllEnumValues() {
        // Prepare a mapping of FHIR enum -> expected library enum
        java.util.Map<Enumerations.BindingStrength, BindingStrength> mapping = new java.util.HashMap<>();
        mapping.put(Enumerations.BindingStrength.EXAMPLE, BindingStrength.EXAMPLE);
        mapping.put(Enumerations.BindingStrength.EXTENSIBLE, BindingStrength.EXTENSIBLE);
        mapping.put(Enumerations.BindingStrength.PREFERRED, BindingStrength.PREFERRED);
        mapping.put(Enumerations.BindingStrength.REQUIRED, BindingStrength.REQUIRED);

        for (java.util.Map.Entry<Enumerations.BindingStrength, BindingStrength> entry : mapping.entrySet()) {
            ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
            fhirComp.setStrength(entry.getKey());

            ElementDefinitionBindingComponentAccessorR4B accessor =
                    new ElementDefinitionBindingComponentAccessorR4B(dummyCache(), fhirComp);

            Optional<BindingStrength> result = accessor.getStrength();
            assertTrue("Result should be present for strength " + entry.getKey(), result.isPresent());
            assertEquals("Mapping mismatch for " + entry.getKey(),
                    entry.getValue(), result.get());
        }
    }

    @Test
    public void testGetStrengthWhenNoStrength() {
        ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
        // No strength set

        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(dummyCache(), fhirComp);

        Optional<BindingStrength> result = accessor.getStrength();
        assertFalse("Expected empty Optional when no strength is set", result.isPresent());
    }

    /** --------------------------------------------------------------------- *
     *  getValueSet() tests
     *  --------------------------------------------------------------------- */

    @Test
    public void testGetValueSetWhenPresent() {
        String uri = "http://example.org/fhir/ValueSet/test";
        ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
        fhirComp.setValueSet(uri);

        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(dummyCache(), fhirComp);

        Optional<String> result = accessor.getValueSet();
        assertTrue("Expected present Optional for a set valueSet", result.isPresent());
        assertEquals("Returned valueSet differs from the one set", uri, result.get());
    }

    @Test
    public void testGetValueSetWhenAbsent() {
        ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
        // No valueSet set

        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(dummyCache(), fhirComp);

        Optional<String> result = accessor.getValueSet();
        assertFalse("Expected empty Optional when valueSet is not set", result.isPresent());
    }

    @Test
    public void testGetValueSetWhenEmptyString() {
        String empty = "";
        ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
        fhirComp.setValueSet(empty);

        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(dummyCache(), fhirComp);

        Optional<String> result = accessor.getValueSet();
        assertTrue("Empty string is still a present valueSet", result.isPresent());
        assertEquals("Empty string should be returned unchanged", empty, result.get());
    }

    /** --------------------------------------------------------------------- *
     *  Constructor edge‑case (null cache)
     *  --------------------------------------------------------------------- */

    @Test
    public void testConstructorAcceptsNullCache() {
        ElementDefinitionBindingComponent fhirComp = new ElementDefinitionBindingComponent();
        // No strength / valueSet – we just want to ensure construction does not NPE
        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(null, fhirComp);

        // All accessor methods should behave as if the underlying component is empty
        assertFalse(accessor.isRequired().isPresent());
        assertFalse(accessor.getStrength().isPresent());
        assertFalse(accessor.getValueSet().isPresent());
    }
}

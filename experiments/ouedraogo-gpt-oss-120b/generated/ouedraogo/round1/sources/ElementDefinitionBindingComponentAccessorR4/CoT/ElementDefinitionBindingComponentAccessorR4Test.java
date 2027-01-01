package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4.model.Enumerations.BindingStrength as FhirBindingStrength;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ElementDefinitionBindingComponentAccessorR4Test {

    /** Simple stub implementation of {@link IAccessorCache} – it is not used by the class under test. */
    private static class StubAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache stubCache = new StubAccessorCache();

    /* --------------------------------------------------------------------- *
     *  Public methods of ElementDefinitionBindingComponentAccessorR4
     * --------------------------------------------------------------------- *
     *  - ElementDefinitionBindingComponentAccessorR4(IAccessorCache, ElementDefinitionBindingComponent)
     *  - Optional<Boolean> isRequired()
     *  - Optional<BindingStrength> getStrength()
     *  - Optional<String> getValueSet()
     * --------------------------------------------------------------------- */

    /* -------------------------- isRequired() --------------------------- */

    @Test
    public void isRequired_returnsEmpty_whenStrengthNotSet() {
        ElementDefinitionBindingComponent binding = new ElementDefinitionBindingComponent();
        // no strength is set → hasStrength() == false
        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(stubCache, binding);

        Optional<Boolean> result = accessor.isRequired();

        assertFalse("Expected empty Optional when strength not present", result.isPresent());
    }

    @Test
    public void isRequired_returnsTrue_whenStrengthIsRequired() {
        ElementDefinitionBindingComponent binding = new ElementDefinitionBindingComponent();
        binding.setStrength(FhirBindingStrength.REQUIRED);
        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(stubCache, binding);

        Optional<Boolean> result = accessor.isRequired();

        assertTrue("Expected Optional to be present", result.isPresent());
        assertTrue("Expected isRequired() to be true for REQUIRED strength", result.get());
    }

    @Test
    public void isRequired_returnsFalse_whenStrengthIsNotRequired() {
        ElementDefinitionBindingComponent binding = new ElementDefinitionBindingComponent();
        binding.setStrength(FhirBindingStrength.EXAMPLE);
        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(stubCache, binding);

        Optional<Boolean> result = accessor.isRequired();

        assertTrue("Expected Optional to be present", result.isPresent());
        assertFalse("Expected isRequired() to be false for non‑REQUIRED strength", result.get());
    }

    /* -------------------------- getStrength() -------------------------- */

    @Test
    public void getStrength_returnsEmpty_whenStrengthNotSet() {
        ElementDefinitionBindingComponent binding = new ElementDefinitionBindingComponent();
        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(stubCache, binding);

        Optional<BindingStrength> result = accessor.getStrength();

        assertFalse("Expected empty Optional when strength not present", result.isPresent());
    }

    @Test
    public void getStrength_mapsAllFhirStrengthsCorrectly() {
        // Mapping table: FHIR enum → our BindingStrength enum
        FhirBindingStrength[] fhirValues = {
                FhirBindingStrength.EXAMPLE,
                FhirBindingStrength.EXTENSIBLE,
                FhirBindingStrength.PREFERRED,
                FhirBindingStrength.REQUIRED
        };
        BindingStrength[] expected = {
                BindingStrength.EXAMPLE,
                BindingStrength.EXTENSIBLE,
                BindingStrength.PREFERRED,
                BindingStrength.REQUIRED
        };

        for (int i = 0; i < fhirValues.length; i++) {
            ElementDefinitionBindingComponent binding = new ElementDefinitionBindingComponent();
            binding.setStrength(fhirValues[i]);

            ElementDefinitionBindingComponentAccessorR4 accessor =
                    new ElementDefinitionBindingComponentAccessorR4(stubCache, binding);

            Optional<BindingStrength> result = accessor.getStrength();

            assertTrue("Result should be present for FHIR strength " + fhirValues[i], result.isPresent());
            assertEquals("Incorrect mapping for FHIR strength " + fhirValues[i],
                    expected[i], result.get());
        }
    }

    /* -------------------------- getValueSet() -------------------------- */

    @Test
    public void getValueSet_returnsEmpty_whenValueSetNotSet() {
        ElementDefinitionBindingComponent binding = new ElementDefinitionBindingComponent();
        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(stubCache, binding);

        Optional<String> result = accessor.getValueSet();

        assertFalse("Expected empty Optional when valueSet not present", result.isPresent());
    }

    @Test
    public void getValueSet_returnsValue_whenValueSetIsSet() {
        String uri = "http://example.org/fhir/ValueSet/test";
        ElementDefinitionBindingComponent binding = new ElementDefinitionBindingComponent();
        binding.setValueSet(uri);
        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(stubCache, binding);

        Optional<String> result = accessor.getValueSet();

        assertTrue("Expected Optional to be present", result.isPresent());
        assertEquals("Returned valueSet does not match the one set on the component", uri, result.get());
    }

    @Test(expected = NullPointerException.class)
    public void getValueSet_throwsNPE_whenValueSetIsNullButHasValueSetIsTrue() {
        // Some callers may mistakenly set a null valueSet; the accessor should propagate the NPE
        ElementDefinitionBindingComponent binding = new ElementDefinitionBindingComponent();
        // Force the internal flag to true while the actual value is null
        binding.setValueSet(null); // hasValueSet() will be true, getValueSet() returns null
        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(stubCache, binding);

        // This call is expected to throw NullPointerException because Optional.of(null) is illegal
        accessor.getValueSet();
    }

    /* -------------------------- Constructor ----------------------------- */

    @Test
    public void constructor_initialisesWrapper_withoutThrowing() {
        ElementDefinitionBindingComponent binding = new ElementDefinitionBindingComponent();
        // No exception should be thrown – this also verifies that the super‑constructor call succeeds
        new ElementDefinitionBindingComponentAccessorR4(stubCache, binding);
    }
}

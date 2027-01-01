package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * JUnit 4 test suite for {@link ElementDefinitionBindingComponentAccessorR4}.
 *
 * <p>The suite covers the constructor and all three accessor methods
 * ({@code isRequired()}, {@code getStrength()}, {@code getValueSet()}) with happy path,
 * boundary and "error scenario" cases.</p>
 *
 * <p>No library interface is mocked or implemented: the required {@link IAccessorCache}
 * collaborator is passed as {@code null}, because the accessor only stores that reference
 * and none of the methods under test interacts with the cache.</p>
 */
public class ElementDefinitionBindingComponentAccessorR4Test {

    /* ------------------------------------------------------------------ *
     * Aliases for the HAPI R4 enumerations (fully qualified to avoid any
     * clashing with de.fhlintstone.accessors.model.BindingStrength).
     * ------------------------------------------------------------------ */
    private static final org.hl7.fhir.r4.model.Enumerations.BindingStrength MODEL_NULL =
            org.hl7.fhir.r4.model.Enumerations.BindingStrength.NULL;
    private static final org.hl7.fhir.r4.model.Enumerations.BindingStrength MODEL_EXAMPLE =
            org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXAMPLE;
    private static final org.hl7.fhir.r4.model.Enumerations.BindingStrength MODEL_PREFERRED =
            org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED;
    private static final org.hl7.fhir.r4.model.Enumerations.BindingStrength MODEL_EXTENSIBLE =
            org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXTENSIBLE;
    private static final org.hl7.fhir.r4.model.Enumerations.BindingStrength MODEL_REQUIRED =
            org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED;

    private static final String VALUE_SET_URL = "http://hl7.org/fhir/ValueSet/administrative-gender";

    /** No usable cache is available - the accessors must cope with that. */
    private static final IAccessorCache NO_CACHE = null;

    /* ------------------------------------------------------------------ *
     * Helpers
     * ------------------------------------------------------------------ */

    private static ElementDefinitionBindingComponentAccessorR4 newAccessor(
            ElementDefinitionBindingComponent bindingComponent) {
        return new ElementDefinitionBindingComponentAccessorR4(NO_CACHE, bindingComponent);
    }

    private static ElementDefinitionBindingComponent component(
            org.hl7.fhir.r4.model.Enumerations.BindingStrength strength, String valueSet) {
        ElementDefinitionBindingComponent bindingComponent = new ElementDefinitionBindingComponent();
        if (strength != null) {
            bindingComponent.setStrength(strength);
        }
        if (valueSet != null) {
            bindingComponent.setValueSet(valueSet);
        }
        return bindingComponent;
    }

    /* ================================================================== *
     * Constructor
     * ================================================================== */

    @Test
    public void testConstructorWrapsGivenComponentAndExposesFullContract() {
        ElementDefinitionBindingComponent bindingComponent = component(MODEL_REQUIRED, VALUE_SET_URL);

        ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(bindingComponent);

        assertNotNull("the constructor must produce an instance", accessor);
        assertTrue(accessor instanceof IElementDefinitionBindingComponentAccessor);
        assertTrue(accessor instanceof IElementAccessor);

        assertEquals(Optional.of(Boolean.TRUE), accessor.isRequired());
        assertEquals(Optional.of(BindingStrength.REQUIRED), accessor.getStrength());
        assertEquals(Optional.of(VALUE_SET_URL), accessor.getValueSet());
    }

    @Test
    public void testWorksWithoutUsableAccessorCache() {
        // Error scenario: no cache instance at all must not break the accessors.
        ElementDefinitionBindingComponentAccessorR4 accessor =
                newAccessor(component(MODEL_EXTENSIBLE, VALUE_SET_URL));

        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
        assertEquals(Optional.of(BindingStrength.EXTENSIBLE), accessor.getStrength());
        assertEquals(Optional.of(VALUE_SET_URL), accessor.getValueSet());
    }

    /* ================================================================== *
     * isRequired()
     * ================================================================== */

    @Test
    public void testIsRequiredReturnsTrueForRequiredStrength() {
        ElementDefinitionBindingComponentAccessorR4 accessor =
                newAccessor(component(MODEL_REQUIRED, VALUE_SET_URL));

        Optional<Boolean> result = accessor.isRequired();

        assertTrue(result.isPresent());
        assertTrue(result.get().booleanValue());
        assertEquals(Optional.of(Boolean.TRUE), result);
    }

    @Test
    public void testIsRequiredIsPresentButFalseForNonRequiredStrengths() {
        org.hl7.fhir.r4.model.Enumerations.BindingStrength[] nonRequired = {
            MODEL_EXAMPLE, MODEL_PREFERRED, MODEL_EXTENSIBLE
        };

        for (org.hl7.fhir.r4.model.Enumerations.BindingStrength strength : nonRequired) {
            ElementDefinitionBindingComponentAccessorR4 accessor =
                    newAccessor(component(strength, VALUE_SET_URL));
            Optional<Boolean> result = accessor.isRequired();

            assertTrue("presence expected for " + strength, result.isPresent());
            assertFalse("value expected false for " + strength, result.get().booleanValue());
        }
    }

    @Test
    public void testIsRequiredReturnsEmptyOptionalWhenStrengthIsMissing() {
        ElementDefinitionBindingComponentAccessorR4 accessor =
                newAccessor(new ElementDefinitionBindingComponent());

        assertFalse(accessor.isRequired().isPresent());
        assertEquals(Optional.empty(), accessor.isRequired());
    }

    @Test
    public void testIsRequiredMirrorsModelPresenceForUnknownStrengthConstant() {
        ElementDefinitionBindingComponent bindingComponent = component(MODEL_NULL, null);
        boolean modelHasStrength = bindingComponent.hasStrength();

        Optional<Boolean> result = newAccessor(bindingComponent).isRequired();

        assertEquals(modelHasStrength, result.isPresent());
        if (modelHasStrength) {
            assertFalse("NULL strength is never REQUIRED", result.get().booleanValue());
        }
    }

    /* ================================================================== *
     * getStrength()
     * ================================================================== */

    @Test
    public void testGetStrengthMapsEveryKnownBindingStrength() {
        assertEquals(Optional.of(BindingStrength.EXAMPLE),
                newAccessor(component(MODEL_EXAMPLE, null)).getStrength());
        assertEquals(Optional.of(BindingStrength.PREFERRED),
                newAccessor(component(MODEL_PREFERRED, null)).getStrength());
        assertEquals(Optional.of(BindingStrength.EXTENSIBLE),
                newAccessor(component(MODEL_EXTENSIBLE, null)).getStrength());
        assertEquals(Optional.of(BindingStrength.REQUIRED),
                newAccessor(component(MODEL_REQUIRED, null)).getStrength());
    }

    @Test
    public void testGetStrengthReturnsEmptyOptionalWhenStrengthIsMissing() {
        ElementDefinitionBindingComponentAccessorR4 accessor =
                newAccessor(component(null, VALUE_SET_URL));

        assertFalse(accessor.getStrength().isPresent());
        assertEquals(Optional.empty(), accessor.getStrength());
    }

    @Test
    public void testGetStrengthIsEmptyForUnmappedStrengthConstant() {
        ElementDefinitionBindingComponent bindingComponent = component(MODEL_NULL, VALUE_SET_URL);
        boolean modelHasStrength = bindingComponent.hasStrength();

        Optional<BindingStrength> result = newAccessor(bindingComponent).getStrength();

        assertEquals(modelHasStrength, result.isPresent());
        if (result.isPresent()) {
            assertNotEquals("the NULL sentinel must never be exposed",
                    BindingStrength.NULL, result.get());
        }
    }

    @Test
    public void testGetStrengthNeverExposesTheNullSentinel() {
        org.hl7.fhir.r4.model.Enumerations.BindingStrength[] all = {
            MODEL_NULL, MODEL_EXAMPLE, MODEL_PREFERRED, MODEL_EXTENSIBLE, MODEL_REQUIRED
        };

        for (org.hl7.fhir.r4.model.Enumerations.BindingStrength strength : all) {
            Optional<BindingStrength> result = newAccessor(component(strength, VALUE_SET_URL)).getStrength();
            if (result.isPresent()) {
                assertNotNull(result.get());
                assertNotEquals(BindingStrength.NULL, result.get());
            }
        }
    }

    /* ================================================================== *
     * getValueSet()
     * ================================================================== */

    @Test
    public void testGetValueSetReturnsUrlWhenPresent() {
        ElementDefinitionBindingComponentAccessorR4 accessor =
                newAccessor(component(MODEL_PREFERRED, VALUE_SET_URL));

        assertEquals(Optional.of(VALUE_SET_URL), accessor.getValueSet());
    }

    @Test
    public void testGetValueSetReturnsEmptyOptionalWhenAbsent() {
        ElementDefinitionBindingComponentAccessorR4 accessor =
                newAccessor(component(MODEL_PREFERRED, null));

        assertFalse(accessor.getValueSet().isPresent());
        assertEquals(Optional.empty(), accessor.getValueSet());
    }

    @Test
    public void testGetValueSetMirrorsModelForBlankStrings() {
        ElementDefinitionBindingComponent bindingComponent = new ElementDefinitionBindingComponent();
        bindingComponent.setValueSet("");

        Optional<String> result = newAccessor(bindingComponent).getValueSet();
        boolean modelHasValueSet = bindingComponent.hasValueSet();

        assertEquals("the accessor must mirror whatever the model reports",
                modelHasValueSet, result.isPresent());
        if (modelHasValueSet) {
            assertEquals("", result.get());
        }
    }

    /* ================================================================== *
     * Cross cutting / edge cases
     * ================================================================== */

    @Test
    public void testOptionalPresenceAlwaysMirrorsModelPresenceFlags() {
        org.hl7.fhir.r4.model.Enumerations.BindingStrength[] strengths = {
            null, MODEL_NULL, MODEL_EXAMPLE, MODEL_PREFERRED, MODEL_EXTENSIBLE, MODEL_REQUIRED
        };
        String[] valueSets = { null, VALUE_SET_URL, "http://example.org/ValueSet/other" };

        for (org.hl7.fhir.r4.model.Enumerations.BindingStrength strength : strengths) {
            for (String valueSet : valueSets) {
                ElementDefinitionBindingComponent bindingComponent = component(strength, valueSet);
                ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(bindingComponent);

                boolean modelHasStrength = bindingComponent.hasStrength();
                boolean modelHasValueSet = bindingComponent.hasValueSet();

                assertEquals("isRequired() presence", modelHasStrength, accessor.isRequired().isPresent());
                assertEquals("getStrength() presence", modelHasStrength, accessor.getStrength().isPresent());
                assertEquals("getValueSet() presence", modelHasValueSet, accessor.getValueSet().isPresent());

                if (accessor.isRequired().isPresent()) {
                    assertEquals(accessor.isRequired().get().booleanValue(),
                            strength == MODEL_REQUIRED);
                }
                if (accessor.getValueSet().isPresent()) {
                    assertEquals(bindingComponent.getValueSet(), accessor.getValueSet().get());
                }
            }
        }
    }

    @Test
    public void testAccessorReflectsLaterChangesOfTheWrappedComponent() {
        ElementDefinitionBindingComponent bindingComponent = new ElementDefinitionBindingComponent();
        ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(bindingComponent);

        assertEquals(Optional.empty(), accessor.isRequired());
        assertEquals(Optional.empty(), accessor.getStrength());
        assertEquals(Optional.empty(), accessor.getValueSet());

        bindingComponent.setStrength(MODEL_EXTENSIBLE);
        bindingComponent.setValueSet(VALUE_SET_URL);

        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
        assertEquals(Optional.of(BindingStrength.EXTENSIBLE), accessor.getStrength());
        assertEquals(Optional.of(VALUE_SET_URL), accessor.getValueSet());
    }

    @Test
    public void testAccessorDoesNotModifyTheWrappedComponent() {
        ElementDefinitionBindingComponent bindingComponent = component(MODEL_PREFERRED, VALUE_SET_URL);
        ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(bindingComponent);

        accessor.isRequired();
        accessor.getStrength();
        accessor.getValueSet();

        assertEquals(MODEL_PREFERRED, bindingComponent.getStrength());
        assertEquals(VALUE_SET_URL, bindingComponent.getValueSet());
    }

    @Test
    public void testRepeatedInvocationsReturnStableResults() {
        ElementDefinitionBindingComponentAccessorR4 accessor =
                newAccessor(component(MODEL_REQUIRED, VALUE_SET_URL));

        for (int i = 0; i < 3; i++) {
            assertEquals(Optional.of(Boolean.TRUE), accessor.isRequired());
            assertEquals(Optional.of(BindingStrength.REQUIRED), accessor.getStrength());
            assertEquals(Optional.of(VALUE_SET_URL), accessor.getValueSet());
        }
    }

    @Test
    public void testEqualsIsReflexiveAndHashCodeIsStable() {
        ElementDefinitionBindingComponentAccessorR4 accessor =
                newAccessor(component(MODEL_EXAMPLE, VALUE_SET_URL));

        assertEquals(accessor, accessor);
        int firstHash = accessor.hashCode();
        assertEquals(firstHash, accessor.hashCode());
    }
}

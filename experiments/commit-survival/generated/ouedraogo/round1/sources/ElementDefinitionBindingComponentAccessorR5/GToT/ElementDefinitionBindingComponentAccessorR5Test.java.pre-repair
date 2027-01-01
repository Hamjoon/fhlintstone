package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hamcrest.Matchers;
import org.hl7.fhir.r5.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.accessors.IAccessorCache;

/**
 * JUnit 4 test suite for {@link ElementDefinitionBindingComponentAccessorR5}.
 *
 * <p>Covers the constructor, the three accessor methods ({@code isRequired()},
 * {@code getStrength()}, {@code getValueSet()}), typical usage, edge cases
 * (unset elements, cleared/overwritten elements, independence of the sub elements)
 * and the object contract contributed by Lombok's
 * {@code @EqualsAndHashCode(callSuper = true)}.
 *
 * <p>Note: the test class lives in {@code de.fhlintstone.accessors.model}, therefore the
 * simple name {@code BindingStrength} always refers to the accessor enum, while the HAPI
 * enum is always referenced fully qualified as
 * {@code org.hl7.fhir.r5.model.Enumerations.BindingStrength}.
 */
public class ElementDefinitionBindingComponentAccessorR5Test {

    // Fully qualified constants for the HAPI R5 enum (avoids the simple-name clash).
    private static final org.hl7.fhir.r5.model.Enumerations.BindingStrength FHIR_EXAMPLE =
            org.hl7.fhir.r5.model.Enumerations.BindingStrength.EXAMPLE;
    private static final org.hl7.fhir.r5.model.Enumerations.BindingStrength FHIR_EXTENSIBLE =
            org.hl7.fhir.r5.model.Enumerations.BindingStrength.EXTENSIBLE;
    private static final org.hl7.fhir.r5.model.Enumerations.BindingStrength FHIR_PREFERRED =
            org.hl7.fhir.r5.model.Enumerations.BindingStrength.PREFERRED;
    private static final org.hl7.fhir.r5.model.Enumerations.BindingStrength FHIR_REQUIRED =
            org.hl7.fhir.r5.model.Enumerations.BindingStrength.REQUIRED;

    private static final String VALUE_SET = "http://hl7.org/fhir/ValueSet/administrative-gender";
    private static final String OTHER_VALUE_SET = "urn:oid:1.2.276.0.76.10.6.1";

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * The accessor cache is an interface of this library without a usable implementation,
     * so a stub instance is provided; the accessor under test itself is always a real object.
     */
    private static IAccessorCache cache() {
        return Mockito.mock(IAccessorCache.class);
    }

    private static ElementDefinitionBindingComponent newComponent() {
        return new ElementDefinitionBindingComponent();
    }

    private static ElementDefinitionBindingComponentAccessorR5 newAccessor(
            ElementDefinitionBindingComponent component) {
        return new ElementDefinitionBindingComponentAccessorR5(cache(), component);
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorForAllSupertypes() {
        ElementDefinitionBindingComponent component = newComponent();
        IAccessorCache cache = cache();

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(cache, component);

        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(ElementDefinitionBindingComponentAccessorR5.class));
        assertThat(accessor,
                Matchers.instanceOf(IElementDefinitionBindingComponentAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IElementAccessor.class));
        assertThat(accessor, Matchers.instanceOf(ElementAccessorR5.class));
        assertThat(accessor, Matchers.instanceOf(BaseAccessorR5.class));
    }

    @Test
    public void testConstructorDoesNotModifyWrappedComponent() {
        ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet(VALUE_SET);
        component.setStrength(FHIR_REQUIRED);

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(cache(), component);

        // the wrapped model is untouched ...
        assertTrue(component.hasValueSet());
        assertEquals(VALUE_SET, component.getValueSet());
        assertEquals(FHIR_REQUIRED, component.getStrength());
        // ... and is readable through the accessor
        assertTrue(accessor.getValueSet().isPresent());
        assertTrue(accessor.getStrength().isPresent());
    }

    // ------------------------------------------------------------------
    // isRequired()
    // ------------------------------------------------------------------

    @Test
    public void testIsRequiredIsTrueForRequiredStrength() {
        ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(FHIR_REQUIRED);

        Optional<Boolean> result = newAccessor(component).isRequired();

        assertNotNull(result);
        assertTrue("isRequired() must be present when strength is set", result.isPresent());
        assertTrue(result.get().booleanValue());
    }

    @Test
    public void testIsRequiredIsFalseForEveryNonRequiredStrength() {
        for (org.hl7.fhir.r5.model.Enumerations.BindingStrength strength
                : org.hl7.fhir.r5.model.Enumerations.BindingStrength.values()) {
            ElementDefinitionBindingComponent component = newComponent();
            component.setStrength(strength);

            Optional<Boolean> result = newAccessor(component).isRequired();

            assertTrue("isRequired() must be present for " + strength, result.isPresent());
            if (strength == FHIR_REQUIRED) {
                assertTrue("REQUIRED must map to true", result.get().booleanValue());
            } else {
                assertFalse(strength + " must map to false", result.get().booleanValue());
            }
        }
    }

    // ------------------------------------------------------------------
    // getStrength()
    // ------------------------------------------------------------------

    @Test
    public void testGetStrengthMapsEveryFhirStrength() {
        for (org.hl7.fhir.r5.model.Enumerations.BindingStrength strength
                : org.hl7.fhir.r5.model.Enumerations.BindingStrength.values()) {
            ElementDefinitionBindingComponent component = newComponent();
            component.setStrength(strength);

            Optional<BindingStrength> result = newAccessor(component).getStrength();

            assertTrue("getStrength() must be present for " + strength, result.isPresent());
            assertEquals(BindingStrength.valueOf(strength.name()), result.get());
        }
    }

    @Test
    public void testGetStrengthForRequired() {
        ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(FHIR_REQUIRED);

        assertEquals(BindingStrength.REQUIRED, newAccessor(component).getStrength().get());
    }

    @Test
    public void testGetStrengthForExtensible() {
        ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(FHIR_EXTENSIBLE);

        assertEquals(BindingStrength.EXTENSIBLE, newAccessor(component).getStrength().get());
    }

    @Test
    public void testGetStrengthForPreferred() {
        ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(FHIR_PREFERRED);

        assertEquals(BindingStrength.PREFERRED, newAccessor(component).getStrength().get());
    }

    @Test
    public void testGetStrengthForExample() {
        ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(FHIR_EXAMPLE);

        assertEquals(BindingStrength.EXAMPLE, newAccessor(component).getStrength().get());
    }

    @Test
    public void testGetStrengthNeverYieldsNullConstant() {
        for (org.hl7.fhir.r5.model.Enumerations.BindingStrength strength
                : org.hl7.fhir.r5.model.Enumerations.BindingStrength.values()) {
            ElementDefinitionBindingComponent component = newComponent();
            component.setStrength(strength);

            Optional<BindingStrength> result = newAccessor(component).getStrength();

            assertTrue(result.isPresent());
            assertFalse("the NULL constant must never be mapped",
                    result.get() == BindingStrength.NULL);
        }
    }

    // ------------------------------------------------------------------
    // getValueSet()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueSetReturnsConfiguredValueSet() {
        ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet(VALUE_SET);

        Optional<String> result = newAccessor(component).getValueSet();

        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(VALUE_SET, result.get());
    }

    @Test
    public void testGetValueSetHandlesArbitraryStrings() {
        String[] candidates = new String[] {
                "a",
                "http://example.org/fhir/ValueSet/x",
                "http://example.org/fhir/ValueSet/x?version=1.2.3",
                "urn:oid:1.2.276.0.76.10.6.1",
                "http://example.org/fhir/ValueSet/x#abc" };

        for (String candidate : candidates) {
            ElementDefinitionBindingComponent component = newComponent();
            component.setValueSet(candidate);

            Optional<String> result = newAccessor(component).getValueSet();

            assertTrue("must be present for " + candidate, result.isPresent());
            assertEquals(candidate, result.get());
        }
    }

    // ------------------------------------------------------------------
    // edge cases: unset elements
    // ------------------------------------------------------------------

    @Test
    public void testEmptyComponentYieldsEmptyOptionals() {
        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(newComponent());

        assertFalse("isRequired() must be empty without strength",
                accessor.isRequired().isPresent());
        assertFalse("getStrength() must be empty without strength",
                accessor.getStrength().isPresent());
        assertFalse("getValueSet() must be empty without valueSet",
                accessor.getValueSet().isPresent());
    }

    @Test
    public void testValueOnlyComponentYieldsEmptyOptionals() {
        ElementDefinitionBindingComponent component = newComponent();
        component.setValue("inline");

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        assertFalse(accessor.isRequired().isPresent());
        assertFalse(accessor.getStrength().isPresent());
        assertFalse(accessor.getValueSet().isPresent());
    }

    // ------------------------------------------------------------------
    // edge cases: independence of the sub elements
    // ------------------------------------------------------------------

    @Test
    public void testStrengthOnlyDoesNotAffectValueSet() {
        ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(FHIR_PREFERRED);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        assertEquals(Optional.of(BindingStrength.PREFERRED), accessor.getStrength());
        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
        assertFalse(accessor.getValueSet().isPresent());
    }

    @Test
    public void testValueSetOnlyDoesNotAffectStrength() {
        ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet(VALUE_SET);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        assertEquals(Optional.of(VALUE_SET), accessor.getValueSet());
        assertFalse(accessor.getStrength().isPresent());
        assertFalse(accessor.isRequired().isPresent());
    }

    @Test
    public void testStrengthAndValueSetAreIndependent() {
        ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(FHIR_EXTENSIBLE);
        component.setValueSet(VALUE_SET);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        assertEquals(Optional.of(BindingStrength.EXTENSIBLE), accessor.getStrength());
        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
        assertEquals(Optional.of(VALUE_SET), accessor.getValueSet());
    }

    // ------------------------------------------------------------------
    // edge cases: live delegation / mutation of the wrapped component
    // ------------------------------------------------------------------

    @Test
    public void testClearingStrengthAfterConstructionResetsResults() {
        ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(FHIR_REQUIRED);
        component.setValueSet(VALUE_SET);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);
        assertEquals(Optional.of(Boolean.TRUE), accessor.isRequired());

        component.setStrength(null);

        assertFalse(accessor.isRequired().isPresent());
        assertFalse(accessor.getStrength().isPresent());
        assertEquals("the valueSet must stay untouched",
                Optional.of(VALUE_SET), accessor.getValueSet());
    }

    @Test
    public void testClearingValueSetAfterConstructionResetsResult() {
        ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet(VALUE_SET);
        component.setStrength(FHIR_EXAMPLE);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);
        assertEquals(Optional.of(VALUE_SET), accessor.getValueSet());

        component.setValueSet(null);

        assertFalse(accessor.getValueSet().isPresent());
        assertEquals("the strength must stay untouched",
                Optional.of(BindingStrength.EXAMPLE), accessor.getStrength());
    }

    @Test
    public void testOverwritingValueSetReturnsLatestValue() {
        ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet(VALUE_SET);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);
        assertEquals(Optional.of(VALUE_SET), accessor.getValueSet());

        component.setValueSet(OTHER_VALUE_SET);

        assertEquals(Optional.of(OTHER_VALUE_SET), accessor.getValueSet());
    }

    @Test
    public void testOverwritingStrengthUpdatesAllResults() {
        ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(FHIR_REQUIRED);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);
        assertEquals(Optional.of(Boolean.TRUE), accessor.isRequired());
        assertEquals(Optional.of(BindingStrength.REQUIRED), accessor.getStrength());

        component.setStrength(FHIR_EXAMPLE);

        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
        assertEquals(Optional.of(BindingStrength.EXAMPLE), accessor.getStrength());
    }

    // ------------------------------------------------------------------
    // stability / idempotency
    // ------------------------------------------------------------------

    @Test
    public void testRepeatedInvocationsReturnStableResults() {
        ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(FHIR_PREFERRED);
        component.setValueSet(VALUE_SET);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        for (int i = 0; i < 3; i++) {
            assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
            assertEquals(Optional.of(BindingStrength.PREFERRED), accessor.getStrength());
            assertEquals(Optional.of(VALUE_SET), accessor.getValueSet());
        }
    }

    // ------------------------------------------------------------------
    // object contract (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeFollowContract() {
        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(newComponent());

        assertEquals("equals must be reflexive", accessor, accessor);
        assertFalse("must not equal null", accessor.equals(null));
        assertFalse("must not equal a foreign object", accessor.equals(new Object()));
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    // ------------------------------------------------------------------
    // polymorphic usage through the interface
    // ------------------------------------------------------------------

    @Test
    public void testAccessorIsUsableThroughItsInterface() {
        ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(FHIR_REQUIRED);
        component.setValueSet(VALUE_SET);

        IElementDefinitionBindingComponentAccessor accessor = newAccessor(component);

        assertEquals(Optional.of(Boolean.TRUE), accessor.isRequired());
        assertEquals(Optional.of(BindingStrength.REQUIRED), accessor.getStrength());
        assertEquals(Optional.of(VALUE_SET), accessor.getValueSet());
    }
}

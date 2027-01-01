package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.junit.Test;

/**
 * Tests for {@link ElementDefinitionBindingComponentAccessorR4B}.
 */
public class ElementDefinitionBindingComponentAccessorR4BTest {

    private static ElementDefinitionBindingComponentAccessorR4B newAccessor(
            final ElementDefinitionBindingComponent component) {
        return new ElementDefinitionBindingComponentAccessorR4B(null, component);
    }

    // ------------------------------------------------------------------
    // Construction
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessor() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR4B accessor = newAccessor(component);

        assertNotNull(accessor);
        assertTrue(accessor instanceof IElementDefinitionBindingComponentAccessor);
    }

    @Test
    public void testAccessorReflectsChangesOfWrappedComponent() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR4B accessor = newAccessor(component);

        // nothing set yet
        assertFalse(accessor.isRequired().isPresent());
        assertFalse(accessor.getStrength().isPresent());
        assertFalse(accessor.getValueSet().isPresent());

        // now modify the wrapped component
        component.setStrength(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.REQUIRED);
        component.setValueSet("http://example.org/ValueSet/test");

        assertEquals(Optional.of(Boolean.TRUE), accessor.isRequired());
        assertEquals(Optional.of(BindingStrength.REQUIRED), accessor.getStrength());
        assertEquals(Optional.of("http://example.org/ValueSet/test"), accessor.getValueSet());
    }

    // ------------------------------------------------------------------
    // isRequired()
    // ------------------------------------------------------------------

    @Test
    public void testIsRequiredIsEmptyIfStrengthIsMissing() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR4B accessor = newAccessor(component);

        assertEquals(Optional.empty(), accessor.isRequired());
    }

    @Test
    public void testIsRequiredIsTrueForRequiredStrength() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.REQUIRED);
        final ElementDefinitionBindingComponentAccessorR4B accessor = newAccessor(component);

        assertEquals(Optional.of(Boolean.TRUE), accessor.isRequired());
        assertTrue(accessor.isRequired().get().booleanValue());
    }

    @Test
    public void testIsRequiredIsFalseForNonRequiredStrengths() {
        final org.hl7.fhir.r4b.model.Enumerations.BindingStrength[] strengths = {
            org.hl7.fhir.r4b.model.Enumerations.BindingStrength.EXTENSIBLE,
            org.hl7.fhir.r4b.model.Enumerations.BindingStrength.PREFERRED,
            org.hl7.fhir.r4b.model.Enumerations.BindingStrength.EXAMPLE
        };

        for (final org.hl7.fhir.r4b.model.Enumerations.BindingStrength strength : strengths) {
            final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
            component.setStrength(strength);
            final ElementDefinitionBindingComponentAccessorR4B accessor = newAccessor(component);

            assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
            assertFalse(accessor.isRequired().get().booleanValue());
        }
    }

    // ------------------------------------------------------------------
    // getStrength()
    // ------------------------------------------------------------------

    @Test
    public void testGetStrengthIsEmptyIfStrengthIsMissing() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR4B accessor = newAccessor(component);

        assertEquals(Optional.empty(), accessor.getStrength());
    }

    @Test
    public void testGetStrengthMapsAllKnownStrengths() {
        for (final org.hl7.fhir.r4b.model.Enumerations.BindingStrength strength :
                org.hl7.fhir.r4b.model.Enumerations.BindingStrength.values()) {
            final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
            component.setStrength(strength);
            final ElementDefinitionBindingComponentAccessorR4B accessor = newAccessor(component);

            final Optional<BindingStrength> result = accessor.getStrength();
            assertTrue("strength must be mapped: " + strength, result.isPresent());

            switch (strength) {
                case EXAMPLE:
                    assertEquals(BindingStrength.EXAMPLE, result.get());
                    break;
                case EXTENSIBLE:
                    assertEquals(BindingStrength.EXTENSIBLE, result.get());
                    break;
                case PREFERRED:
                    assertEquals(BindingStrength.PREFERRED, result.get());
                    break;
                case REQUIRED:
                    assertEquals(BindingStrength.REQUIRED, result.get());
                    break;
                default:
                    break;
            }
        }
    }

    @Test
    public void testGetStrengthSingleValues() {
        assertEquals(Optional.of(BindingStrength.EXAMPLE),
                strengthAccessor(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.EXAMPLE).getStrength());
        assertEquals(Optional.of(BindingStrength.EXTENSIBLE),
                strengthAccessor(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.EXTENSIBLE).getStrength());
        assertEquals(Optional.of(BindingStrength.PREFERRED),
                strengthAccessor(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.PREFERRED).getStrength());
        assertEquals(Optional.of(BindingStrength.REQUIRED),
                strengthAccessor(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.REQUIRED).getStrength());
    }

    // ------------------------------------------------------------------
    // getValueSet()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueSetIsEmptyIfValueSetIsMissing() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR4B accessor = newAccessor(component);

        assertEquals(Optional.empty(), accessor.getValueSet());
    }

    @Test
    public void testGetValueSetReturnsCanonicalUrl() {
        final String canonicalUrl = "http://hl7.org/fhir/ValueSet/administrative-gender";
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setValueSet(canonicalUrl);
        final ElementDefinitionBindingComponentAccessorR4B accessor = newAccessor(component);

        assertEquals(Optional.of(canonicalUrl), accessor.getValueSet());
        assertEquals(canonicalUrl, accessor.getValueSet().get());
    }

    @Test
    public void testGetValueSetIndependentFromStrength() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.EXTENSIBLE);
        component.setValueSet("urn:oid:1.2.3.4.5");
        final ElementDefinitionBindingComponentAccessorR4B accessor = newAccessor(component);

        assertEquals(Optional.of("urn:oid:1.2.3.4.5"), accessor.getValueSet());
        assertEquals(Optional.of(BindingStrength.EXTENSIBLE), accessor.getStrength());
        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
    }

    @Test
    public void testGetValueSetWithReferenceLikeUrl() {
        final String url = "ValueSet/foo-bar";
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setValueSet(url);
        final ElementDefinitionBindingComponentAccessorR4B accessor = newAccessor(component);

        assertTrue(accessor.getValueSet().isPresent());
        assertEquals(url, accessor.getValueSet().get());
    }

    // ------------------------------------------------------------------
    // Helper
    // ------------------------------------------------------------------

    private static ElementDefinitionBindingComponentAccessorR4B strengthAccessor(
            final org.hl7.fhir.r4b.model.Enumerations.BindingStrength strength) {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(strength);
        return newAccessor(component);
    }
}

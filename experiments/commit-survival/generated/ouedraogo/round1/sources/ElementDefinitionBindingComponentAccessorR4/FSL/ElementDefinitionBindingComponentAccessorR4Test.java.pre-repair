package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.junit.Test;

/**
 * Tests for {@link ElementDefinitionBindingComponentAccessorR4}.
 */
public class ElementDefinitionBindingComponentAccessorR4Test {

    /**
     * Creates a new accessor wrapping the given binding component. The cache is not
     * used by the accessor under test, therefore {@code null} is passed.
     */
    private static ElementDefinitionBindingComponentAccessorR4 newAccessor(
            final ElementDefinitionBindingComponent bindingComponent) {
        return new ElementDefinitionBindingComponentAccessorR4(null, bindingComponent);
    }

    private static ElementDefinitionBindingComponent newBindingComponent(
            final org.hl7.fhir.r4.model.Enumerations.BindingStrength strength,
            final String valueSet) {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        if (strength != null) {
            component.setStrength(strength);
        }
        if (valueSet != null) {
            component.setValueSet(valueSet);
        }
        return component;
    }

    @Test
    public void testConstructor() {
        final ElementDefinitionBindingComponent component = newBindingComponent(
                org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED,
                "http://example.org/ValueSet/test");
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);
        assertNotNull(accessor);
        assertTrue(accessor instanceof IElementDefinitionBindingComponentAccessor);
        assertTrue(accessor instanceof IElementAccessor);
    }

    @Test
    public void testIsRequiredReturnsTrueForRequiredStrength() {
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(newBindingComponent(
                org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED, null));
        final Optional<Boolean> result = accessor.isRequired();
        assertTrue(result.isPresent());
        assertTrue(result.get().booleanValue());
        assertEquals(Optional.of(Boolean.TRUE), result);
    }

    @Test
    public void testIsRequiredReturnsFalseForExtensibleStrength() {
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(newBindingComponent(
                org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXTENSIBLE, null));
        final Optional<Boolean> result = accessor.isRequired();
        assertTrue(result.isPresent());
        assertFalse(result.get().booleanValue());
        assertEquals(Optional.of(Boolean.FALSE), result);
    }

    @Test
    public void testIsRequiredReturnsFalseForPreferredStrength() {
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(newBindingComponent(
                org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED, null));
        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
    }

    @Test
    public void testIsRequiredReturnsFalseForExampleStrength() {
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(newBindingComponent(
                org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXAMPLE, null));
        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
    }

    @Test
    public void testIsRequiredIsEmptyIfStrengthIsNotSet() {
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(newBindingComponent(null, null));
        assertEquals(Optional.empty(), accessor.isRequired());
    }

    @Test
    public void testGetStrengthRequired() {
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(newBindingComponent(
                org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED, null));
        assertEquals(Optional.of(BindingStrength.REQUIRED), accessor.getStrength());
    }

    @Test
    public void testGetStrengthExtensible() {
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(newBindingComponent(
                org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXTENSIBLE, null));
        assertEquals(Optional.of(BindingStrength.EXTENSIBLE), accessor.getStrength());
    }

    @Test
    public void testGetStrengthPreferred() {
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(newBindingComponent(
                org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED, null));
        assertEquals(Optional.of(BindingStrength.PREFERRED), accessor.getStrength());
    }

    @Test
    public void testGetStrengthExample() {
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(newBindingComponent(
                org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXAMPLE, null));
        assertEquals(Optional.of(BindingStrength.EXAMPLE), accessor.getStrength());
    }

    @Test
    public void testGetStrengthIsEmptyIfStrengthIsNotSet() {
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(newBindingComponent(null, "abc"));
        assertEquals(Optional.empty(), accessor.getStrength());
    }

    @Test
    public void testGetValueSet() {
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(newBindingComponent(
                org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED,
                "http://www.hl7.org/fhir/ValueSet/administrative-gender"));
        final Optional<String> result = accessor.getValueSet();
        assertTrue(result.isPresent());
        assertEquals("http://www.hl7.org/fhir/ValueSet/administrative-gender", result.get());
        assertEquals(Optional.of("http://www.hl7.org/fhir/ValueSet/administrative-gender"), result);
    }

    @Test
    public void testGetValueSetIsEmptyIfNotSet() {
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(newBindingComponent(
                org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXAMPLE, null));
        assertEquals(Optional.empty(), accessor.getValueSet());
    }

    @Test
    public void testAllAccessorsOnSameComponentAreConsistent() {
        final ElementDefinitionBindingComponent component = newBindingComponent(
                org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED,
                "http://example.org/ValueSet/x");
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        assertEquals(Optional.of(BindingStrength.PREFERRED), accessor.getStrength());
        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
        assertEquals(Optional.of("http://example.org/ValueSet/x"), accessor.getValueSet());

        // A second accessor wrapping the very same model object must deliver the same results.
        final ElementDefinitionBindingComponentAccessorR4 other = newAccessor(component);
        assertEquals(accessor.getStrength(), other.getStrength());
        assertEquals(accessor.isRequired(), other.isRequired());
        assertEquals(accessor.getValueSet(), other.getValueSet());
    }
}

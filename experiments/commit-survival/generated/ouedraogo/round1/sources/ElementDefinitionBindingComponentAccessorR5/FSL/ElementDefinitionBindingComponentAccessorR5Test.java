
package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessorCache;


import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.junit.Test;

/**
 * Tests for {@link ElementDefinitionBindingComponentAccessorR5}.
 */
public class ElementDefinitionBindingComponentAccessorR5Test {

    /**
     * Creates an accessor around the given model component using a stub cache.
     */
    private static ElementDefinitionBindingComponentAccessorR5 newAccessor(
            final ElementDefinitionBindingComponent component) {
        final IAccessorCache cache = mock(IAccessorCache.class);
        return new ElementDefinitionBindingComponentAccessorR5(cache, component);
    }

    @Test
    public void testImplementsInterface() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        assertTrue(accessor instanceof IElementDefinitionBindingComponentAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof ElementAccessorR5);
    }

    // ------------------------------------------------------------------
    // isRequired()
    // ------------------------------------------------------------------

    @Test
    public void testIsRequiredReturnsTrueForRequiredStrength() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(org.hl7.fhir.r5.model.Enumerations.BindingStrength.REQUIRED);

        final ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        final Optional<Boolean> result = accessor.isRequired();
        assertTrue(result.isPresent());
        assertTrue(result.get().booleanValue());
        assertEquals(Optional.of(Boolean.TRUE), result);
    }

    @Test
    public void testIsRequiredReturnsFalseForExtensibleStrength() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(org.hl7.fhir.r5.model.Enumerations.BindingStrength.EXTENSIBLE);

        final Optional<Boolean> result = newAccessor(component).isRequired();
        assertTrue(result.isPresent());
        assertFalse(result.get().booleanValue());
        assertEquals(Optional.of(Boolean.FALSE), result);
    }

    @Test
    public void testIsRequiredReturnsFalseForPreferredStrength() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(org.hl7.fhir.r5.model.Enumerations.BindingStrength.PREFERRED);

        final Optional<Boolean> result = newAccessor(component).isRequired();
        assertTrue(result.isPresent());
        assertFalse(result.get().booleanValue());
    }

    @Test
    public void testIsRequiredReturnsFalseForExampleStrength() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(org.hl7.fhir.r5.model.Enumerations.BindingStrength.EXAMPLE);

        final Optional<Boolean> result = newAccessor(component).isRequired();
        assertTrue(result.isPresent());
        assertFalse(result.get().booleanValue());
    }

    @Test
    public void testIsRequiredIsEmptyIfStrengthNotSet() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        assertFalse(component.hasStrength());

        final Optional<Boolean> result = newAccessor(component).isRequired();
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testIsRequiredIsEmptyForNullStrength() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(org.hl7.fhir.r5.model.Enumerations.BindingStrength.NULL);

        final Optional<Boolean> result = newAccessor(component).isRequired();
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    // ------------------------------------------------------------------
    // getStrength()
    // ------------------------------------------------------------------

    @Test
    public void testGetStrengthRequired() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(org.hl7.fhir.r5.model.Enumerations.BindingStrength.REQUIRED);

        final Optional<BindingStrength> result = newAccessor(component).getStrength();
        assertTrue(result.isPresent());
        assertSame(BindingStrength.REQUIRED, result.get());
        assertEquals(Optional.of(BindingStrength.REQUIRED), result);
    }

    @Test
    public void testGetStrengthExtensible() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(org.hl7.fhir.r5.model.Enumerations.BindingStrength.EXTENSIBLE);

        final Optional<BindingStrength> result = newAccessor(component).getStrength();
        assertTrue(result.isPresent());
        assertSame(BindingStrength.EXTENSIBLE, result.get());
    }

    @Test
    public void testGetStrengthPreferred() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(org.hl7.fhir.r5.model.Enumerations.BindingStrength.PREFERRED);

        final Optional<BindingStrength> result = newAccessor(component).getStrength();
        assertTrue(result.isPresent());
        assertSame(BindingStrength.PREFERRED, result.get());
    }

    @Test
    public void testGetStrengthExample() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(org.hl7.fhir.r5.model.Enumerations.BindingStrength.EXAMPLE);

        final Optional<BindingStrength> result = newAccessor(component).getStrength();
        assertTrue(result.isPresent());
        assertSame(BindingStrength.EXAMPLE, result.get());
    }

    @Test
    public void testGetStrengthIsEmptyIfStrengthNotSet() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();

        final Optional<BindingStrength> result = newAccessor(component).getStrength();
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testGetStrengthIsEmptyForNullStrength() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(org.hl7.fhir.r5.model.Enumerations.BindingStrength.NULL);

        final Optional<BindingStrength> result = newAccessor(component).getStrength();
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    // ------------------------------------------------------------------
    // getValueSet()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueSet() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setValueSet("http://www.hl7.org/fhir/ValueSet/administrative-gender");

        final Optional<String> result = newAccessor(component).getValueSet();
        assertTrue(result.isPresent());
        assertEquals("http://www.hl7.org/fhir/ValueSet/administrative-gender", result.get());
        assertEquals(Optional.of("http://www.hl7.org/fhir/ValueSet/administrative-gender"), result);
    }

    @Test
    public void testGetValueSetIsEmptyIfNotSet() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        assertFalse(component.hasValueSet());

        final Optional<String> result = newAccessor(component).getValueSet();
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testGetValueSetReturnsEmptyString() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setValueSet("");

        final Optional<String> result = newAccessor(component).getValueSet();
        assertTrue(result.isPresent());
        assertEquals("", result.get());
    }

    @Test
    public void testAllAccessorsOnFullyPopulatedComponent() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(org.hl7.fhir.r5.model.Enumerations.BindingStrength.PREFERRED);
        component.setValueSet("http://example.org/ValueSet/test");

        final ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        assertEquals(Optional.of(BindingStrength.PREFERRED), accessor.getStrength());
        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
        assertEquals(Optional.of("http://example.org/ValueSet/test"), accessor.getValueSet());
    }

    @Test
    public void testAccessorsOnEmptyComponent() {
        final ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(
                new ElementDefinitionBindingComponent());

        assertEquals(Optional.empty(), accessor.getStrength());
        assertEquals(Optional.empty(), accessor.isRequired());
        assertEquals(Optional.empty(), accessor.getValueSet());
    }

    // ------------------------------------------------------------------
    // object contract
    // ------------------------------------------------------------------

    @Test
    public void testEqualityContract() {
        final ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(
                new ElementDefinitionBindingComponent());

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "some other object");
    }

    @Test
    public void testToStringDoesNotThrow() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setValueSet("http://example.org/ValueSet/test");
        final ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        assertNotNull(accessor.toString());
        assertNull(null);
    }
}


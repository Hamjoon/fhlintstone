// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Enumerations;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ElementDefinitionBindingComponentAccessorR4_getStrength_2_SBTest {

    @Test
    public void testGetStrength() {
        // The binding component is obtained from a freshly created ElementDefinition,
        // so its type never has to be named explicitly.
        ElementDefinition elementDefinition = new ElementDefinition();

        // 1) The binding component carries no strength at all -> Optional.empty()
        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(elementDefinition.getBinding());
        assertFalse(accessor.getStrength().isPresent());
        assertEquals(Optional.empty(), accessor.getStrength());

        // 2) FHIR strength "example" is mapped to the matching accessor value
        elementDefinition.getBinding().setStrength(Enumerations.FHIRBindingStrength.EXAMPLE);
        accessor = new ElementDefinitionBindingComponentAccessorR4(elementDefinition.getBinding());
        assertTrue(accessor.getStrength().isPresent());
        assertEquals(BindingStrength.EXAMPLE, accessor.getStrength().get());

        // 3) FHIR strength "extensible" is mapped to the matching accessor value
        elementDefinition.getBinding().setStrength(Enumerations.FHIRBindingStrength.EXTENSIBLE);
        accessor = new ElementDefinitionBindingComponentAccessorR4(elementDefinition.getBinding());
        assertTrue(accessor.getStrength().isPresent());
        assertEquals(BindingStrength.EXTENSIBLE, accessor.getStrength().get());

        // 4) FHIR strength "preferred" is mapped to the matching accessor value
        elementDefinition.getBinding().setStrength(Enumerations.FHIRBindingStrength.PREFERRED);
        accessor = new ElementDefinitionBindingComponentAccessorR4(elementDefinition.getBinding());
        assertTrue(accessor.getStrength().isPresent());
        assertEquals(BindingStrength.PREFERRED, accessor.getStrength().get());

        // 5) FHIR strength "required" is mapped to the matching accessor value
        elementDefinition.getBinding().setStrength(Enumerations.FHIRBindingStrength.REQUIRED);
        accessor = new ElementDefinitionBindingComponentAccessorR4(elementDefinition.getBinding());
        assertTrue(accessor.getStrength().isPresent());
        assertEquals(BindingStrength.REQUIRED, accessor.getStrength().get());
    }
}

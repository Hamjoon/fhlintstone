// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ElementDefinitionBindingComponentAccessorR4_getStrength_2_SBTest {

    @Test
    public void testGetStrength() {
        ElementDefinition.BindingComponent bindingComponent = new ElementDefinition.BindingComponent();

        // 1) The binding component carries no strength at all -> Optional.empty()
        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(bindingComponent);
        assertFalse(accessor.getStrength().isPresent());
        assertEquals(Optional.empty(), accessor.getStrength());

        // 2) FHIR strength "example" is mapped to the matching accessor value
        bindingComponent.setStrength(ElementDefinition.BindingStrength.EXAMPLE);
        accessor = new ElementDefinitionBindingComponentAccessorR4(bindingComponent);
        assertTrue(accessor.getStrength().isPresent());
        assertEquals(BindingStrength.EXAMPLE, accessor.getStrength().get());

        // 3) FHIR strength "extensible" is mapped to the matching accessor value
        bindingComponent.setStrength(ElementDefinition.BindingStrength.EXTENSIBLE);
        accessor = new ElementDefinitionBindingComponentAccessorR4(bindingComponent);
        assertTrue(accessor.getStrength().isPresent());
        assertEquals(BindingStrength.EXTENSIBLE, accessor.getStrength().get());

        // 4) FHIR strength "preferred" is mapped to the matching accessor value
        bindingComponent.setStrength(ElementDefinition.BindingStrength.PREFERRED);
        accessor = new ElementDefinitionBindingComponentAccessorR4(bindingComponent);
        assertTrue(accessor.getStrength().isPresent());
        assertEquals(BindingStrength.PREFERRED, accessor.getStrength().get());

        // 5) FHIR strength "required" is mapped to the matching accessor value
        bindingComponent.setStrength(ElementDefinition.BindingStrength.REQUIRED);
        accessor = new ElementDefinitionBindingComponentAccessorR4(bindingComponent);
        assertTrue(accessor.getStrength().isPresent());
        assertEquals(BindingStrength.REQUIRED, accessor.getStrength().get());
    }
}

package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import org.mockito.Mockito;
import org.hl7.fhir.r5.model.ElementDefinitionBindingComponent;
import org.hl7.fhir.r5.model.ElementDefinitionBindingStrength;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ElementDefinitionBindingComponentAccessorR5_getStrength_2_SBTest {

    @Test
    public void testGetStrength() {
        ElementDefinitionBindingComponent bindingComponent =
                Mockito.mock(ElementDefinitionBindingComponent.class);
        Mockito.when(bindingComponent.hasStrength()).thenReturn(true);
        Mockito.when(bindingComponent.getStrength())
                .thenReturn(ElementDefinitionBindingStrength.REQUIRED);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(bindingComponent, cache);

        Optional<ElementDefinitionBindingStrength> strength = accessor.getStrength();

        assertTrue(strength.isPresent());
        assertEquals(ElementDefinitionBindingStrength.REQUIRED, strength.get());
    }
}

package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.hl7.fhir.r5.model.ElementDefinition;

import java.util.Optional;

public class ElementDefinitionBindingComponentAccessorR5_getStrength_2_SBTest {

    @Test
    public void testGetStrength() {
        ElementDefinition.BindingComponent bindingComponent =
                Mockito.mock(ElementDefinition.BindingComponent.class);
        Mockito.when(bindingComponent.hasStrength()).thenReturn(true);
        Mockito.when(bindingComponent.getStrength())
                .thenReturn(ElementDefinition.BindingStrength.REQUIRED);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(bindingComponent, cache);

        Optional<ElementDefinition.BindingStrength> strength = accessor.getStrength();

        assertTrue(strength.isPresent());
        assertEquals(ElementDefinition.BindingStrength.REQUIRED, strength.get());
    }
}

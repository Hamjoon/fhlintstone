// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementDefinitionBindingComponentAccessorR5_getStrength_2_SBTest {

    @Test
    public void testGetStrength() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: a strength is present on the binding component ---
        ElementDefinition elementDefinition = new ElementDefinition();
        ElementDefinition.BindingComponent bindingComponent = elementDefinition.getBinding();
        bindingComponent.setStrength(ElementDefinition.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(bindingComponent, cache);

        Optional<ElementDefinition.BindingStrength> strength = accessor.getStrength();

        assertThat(strength, Matchers.notNullValue());
        assertTrue("strength should be present", strength.isPresent());
        assertEquals(ElementDefinition.BindingStrength.REQUIRED, strength.get());

        // --- case 2: no strength set -> Optional.empty() ---
        ElementDefinition otherElementDefinition = new ElementDefinition();
        ElementDefinition.BindingComponent otherBindingComponent = otherElementDefinition.getBinding();
        assertFalse(otherBindingComponent.hasStrength());

        ElementDefinitionBindingComponentAccessorR5 emptyAccessor =
                new ElementDefinitionBindingComponentAccessorR5(otherBindingComponent, cache);

        Optional<ElementDefinition.BindingStrength> emptyStrength = emptyAccessor.getStrength();

        assertThat(emptyStrength, Matchers.notNullValue());
        assertFalse("strength should be empty", emptyStrength.isPresent());
    }
}

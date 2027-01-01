// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.r5.model.Element;
import org.hl7.fhir.r5.model.ElementDefinition;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5
// public Optional<BindingStrength> getStrength()
public class ElementDefinitionBindingComponentAccessorR5_getStrength_2_STest {

    @Test
    public void testGetStrength() {
        // given a binding component that carries a binding strength
        // the binding component is declared by Element, not by ElementDefinition
        Element.BindingComponent bindingComponent = new Element.BindingComponent();
        bindingComponent.setStrength("required");

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(bindingComponent, accessorCache);

        // when the strength is read through the accessor
        Optional<BindingStrength> strength = accessor.getStrength();

        // then the strength is exposed as a typed, present value
        assertNotNull("getStrength() must never return null", strength);
        assertTrue("the binding strength should be present", strength.isPresent());
        assertThat(strength.get(), Matchers.equalTo(BindingStrength.REQUIRED));
    }
}

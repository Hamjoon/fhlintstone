// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Enumerations;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4
// public Optional<BindingStrength> getStrength()
public class ElementDefinitionBindingComponentAccessorR4_getStrength_2_STest {

    @Test
    public void testGetStrength() {
        // The accessor needs a cache; a mock is sufficient because getStrength()
        // does not resolve any referenced resources.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Build a binding component that carries an explicit strength.
        ElementDefinition.BindingComponent bindingComponent = new ElementDefinition.BindingComponent();
        bindingComponent.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(bindingComponent, cache);

        Optional<Enumerations.BindingStrength> strength = accessor.getStrength();

        // The result must never be null - it is either a value or an empty Optional.
        assertThat(strength, Matchers.notNullValue());

        // A configured strength has to be exposed as a present Optional carrying
        // exactly the value that was set on the underlying component.
        assertThat(strength.isPresent(), Matchers.is(true));
        assertThat(strength.get(), Matchers.equalTo(Enumerations.BindingStrength.EXTENSIBLE));
        assertThat(strength.get(), Matchers.equalTo(bindingComponent.getStrength()));

        // Sanity check: the accessor reflects changes made after construction.
        bindingComponent.setStrength(Enumerations.BindingStrength.REQUIRED);
        assertThat(accessor.getStrength().get(), Matchers.equalTo(Enumerations.BindingStrength.REQUIRED));
    }
}

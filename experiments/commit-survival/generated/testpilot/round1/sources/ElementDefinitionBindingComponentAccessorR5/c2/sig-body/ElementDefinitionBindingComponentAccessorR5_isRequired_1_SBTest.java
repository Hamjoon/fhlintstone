package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.Enumerations;
import org.junit.Test;

import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5
// public Optional<Boolean> isRequired()
public class ElementDefinitionBindingComponentAccessorR5_isRequired_1_SBTest {

    @Test
    public void testIsRequired() {
        ElementDefinition elementDefinition = new ElementDefinition();
        ElementDefinition.BindingComponent bindingComponent = elementDefinition.addBinding();

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(bindingComponent);

        // No strength present -> Optional.empty()
        assertFalse(bindingComponent.hasStrength());
        assertThat(accessor.isRequired(), Matchers.equalTo(Optional.empty()));

        // Strength REQUIRED -> Optional.of(true)
        bindingComponent.setStrength(Enumerations.BindingStrength.REQUIRED);
        assertTrue(bindingComponent.hasStrength());
        assertThat(accessor.isRequired(), Matchers.equalTo(Optional.of(Boolean.TRUE)));

        // Any other strength -> Optional.of(false)
        bindingComponent.setStrength(Enumerations.BindingStrength.EXAMPLE);
        assertThat(accessor.isRequired(), Matchers.equalTo(Optional.of(Boolean.FALSE)));

        bindingComponent.setStrength(Enumerations.BindingStrength.PREFERRED);
        assertThat(accessor.isRequired(), Matchers.equalTo(Optional.of(Boolean.FALSE)));

        bindingComponent.setStrength(Enumerations.BindingStrength.EXTENSIBLE);
        assertThat(accessor.isRequired(), Matchers.equalTo(Optional.of(Boolean.FALSE)));
    }
}

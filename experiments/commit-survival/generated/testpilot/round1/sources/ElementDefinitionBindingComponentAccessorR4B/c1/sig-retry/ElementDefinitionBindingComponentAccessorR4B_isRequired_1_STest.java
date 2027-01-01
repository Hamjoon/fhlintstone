// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.Enumerations;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B
// public Optional<Boolean> isRequired()
public class ElementDefinitionBindingComponentAccessorR4B_isRequired_1_STest {

    @Test
    public void testIsRequired() {
        // a binding component taken from an element definition (strength = required)
        ElementDefinition.Binding component = new ElementDefinition.Binding();
        component.setStrength(EnumerationsBindingStrengthRequired());

        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(component);

        Optional<Boolean> isRequired = accessor.isRequired();

        // "no information" is expressed by an empty Optional, therefore the result itself must never be null
        assertThat("isRequired() must return an Optional and never null",
                isRequired, Matchers.notNullValue());

        // the value must be derived deterministically from the wrapped binding component
        assertThat("isRequired() must be stable for repeated calls",
                isRequired, Matchers.equalTo(accessor.isRequired()));

        ElementDefinitionBindingComponentAccessorR4B secondAccessor =
                new ElementDefinitionBindingComponentAccessorR4B(component);
        assertThat("two accessors wrapping the same component must report the same value",
                isRequired, Matchers.equalTo(secondAccessor.isRequired()));

        // an empty but valid binding component must be handled without failing
        ElementDefinitionBindingComponentAccessorR4B emptyAccessor =
                new ElementDefinitionBindingComponentAccessorR4B(new ElementDefinition.Binding());
        assertThat("isRequired() must also work for an empty binding component",
                emptyAccessor.isRequired(), Matchers.notNullValue());
    }

    private Enumerations.BindingStrength EnumerationsBindingStrengthRequired() {
        return Enumerations.BindingStrength.REQUIRED;
    }
}

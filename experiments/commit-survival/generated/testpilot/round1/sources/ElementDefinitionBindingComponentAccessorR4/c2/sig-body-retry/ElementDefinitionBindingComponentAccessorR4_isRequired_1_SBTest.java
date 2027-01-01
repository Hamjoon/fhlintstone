// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Enumerations.BindingStrength;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4
// public Optional<Boolean> isRequired()
// @Override
//     public Optional<Boolean> isRequired() {
//         if (this.bindingComponent.hasStrength()) {
//             return Optional.of(
//                     this.bindingComponent.getStrength() == org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED);
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionBindingComponentAccessorR4_isRequired_1_SBTest {

    @Test
    public void testIsRequired() {
        ElementDefinition.ElementDefinitionBindingComponent bindingComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        // the accessor requires an IAccessorCache as first argument; isRequired() does not use it
        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(null, bindingComponent);

        // no strength element at all -> no statement about "required"
        assertThat(accessor.isRequired(), is(Optional.<Boolean>empty()));

        // strength == REQUIRED -> true
        bindingComponent.setStrength(BindingStrength.REQUIRED);
        assertThat(accessor.isRequired(), is(Optional.of(Boolean.TRUE)));

        // any other strength -> false
        bindingComponent.setStrength(BindingStrength.EXAMPLE);
        assertThat(accessor.isRequired(), is(Optional.of(Boolean.FALSE)));

        bindingComponent.setStrength(BindingStrength.EXTENSIBLE);
        assertThat(accessor.isRequired(), is(Optional.of(Boolean.FALSE)));

        bindingComponent.setStrength(BindingStrength.NONE);
        assertThat(accessor.isRequired(), is(Optional.of(Boolean.FALSE)));

        // removing the strength again -> back to "no statement"
        bindingComponent.setStrength(null);
        assertThat(accessor.isRequired(), is(Optional.<Boolean>empty()));
    }
}

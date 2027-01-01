// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5
// public Optional<String> getValueSet()
// @Override
//     public Optional<String> getValueSet() {
//         if (this.bindingComponent.hasValueSet()) {
//             return Optional.of(this.bindingComponent.getValueSet());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionBindingComponentAccessorR5_getValueSet_3_SBTest {

    @Test
    public void testGetValueSet() {
        // --- case 1: the binding component carries a value set -------------------
        ElementDefinition.ElementDefinitionBindingComponentR5 bindingComponent =
                new ElementDefinition.ElementDefinitionBindingComponentR5();
        bindingComponent.setValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(bindingComponent);

        Optional<String> valueSet = accessor.getValueSet();

        assertNotNull("getValueSet() must never return null", valueSet);
        assertTrue("a present value set must be wrapped in an Optional", valueSet.isPresent());
        assertThat(valueSet.get(), Matchers.is(Matchers.equalTo("http://hl7.org/fhir/ValueSet/administrative-gender")));

        // --- case 2: the binding component has no value set ----------------------
        ElementDefinition.ElementDefinitionBindingComponentR5 emptyComponent =
                new ElementDefinition.ElementDefinitionBindingComponentR5();
        assertFalse("precondition: no value set configured", emptyComponent.hasValueSet());

        ElementDefinitionBindingComponentAccessorR5 emptyAccessor =
                new ElementDefinitionBindingComponentAccessorR5(emptyComponent);

        Optional<String> emptyValueSet = emptyAccessor.getValueSet();

        assertNotNull("getValueSet() must never return null", emptyValueSet);
        assertFalse("an absent value set must result in an empty Optional", emptyValueSet.isPresent());
        assertThat(emptyValueSet, Matchers.is(Matchers.<Optional<String>>equalTo(Optional.empty())));
    }
}

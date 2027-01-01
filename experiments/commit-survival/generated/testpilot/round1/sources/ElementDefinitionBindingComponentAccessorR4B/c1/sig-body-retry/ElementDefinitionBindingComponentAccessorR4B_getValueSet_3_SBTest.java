// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B
// public Optional<String> getValueSet()
// @Override
//     public Optional<String> getValueSet() {
//         if (this.bindingComponent.hasValueSet()) {
//             return Optional.of(this.bindingComponent.getValueSet());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionBindingComponentAccessorR4B_getValueSet_3_SBTest {

    @Test
    public void testGetValueSet() {
        // given: a binding component that carries a value set
        final String expectedValueSet = "http://example.com/fhir/ValueSet/binding-strength";

        ElementDefinition.ElementDefinitionBindingComponent bindingComponentWithValueSet =
                new ElementDefinition.ElementDefinitionBindingComponent();
        bindingComponentWithValueSet.setValueSet(expectedValueSet);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionBindingComponentAccessorR4B accessorWithValueSet =
                new ElementDefinitionBindingComponentAccessorR4B(bindingComponentWithValueSet, cache);

        // when
        Optional<String> result = accessorWithValueSet.getValueSet();

        // then: the value set is wrapped into an Optional
        assertNotNull("getValueSet() must never return null", result);
        assertThat("getValueSet() must return a present Optional", result.isPresent(), Matchers.is(true));
        assertThat(result.get(), Matchers.equalTo(expectedValueSet));

        // given: a binding component without any value set
        ElementDefinition.ElementDefinitionBindingComponent bindingComponentWithoutValueSet =
                new ElementDefinition.ElementDefinitionBindingComponent();

        ElementDefinitionBindingComponentAccessorR4B accessorWithoutValueSet =
                new ElementDefinitionBindingComponentAccessorR4B(bindingComponentWithoutValueSet, cache);

        // when
        Optional<String> emptyResult = accessorWithoutValueSet.getValueSet();

        // then: an empty Optional is returned
        assertNotNull("getValueSet() must never return null", emptyResult);
        assertThat("getValueSet() must return an empty Optional if no value set exists",
                emptyResult.isPresent(), Matchers.is(false));
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));
    }
}
